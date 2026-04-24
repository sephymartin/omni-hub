/*
 * Copyright 2022-2026 sephy.top
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      https://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package top.sephy.infra.system.service.impl;

import java.time.LocalDateTime;
import java.util.Map;

import org.apache.commons.lang3.StringUtils;
import org.springframework.expression.EvaluationContext;
import org.springframework.expression.common.TemplateParserContext;
import org.springframework.expression.spel.standard.SpelExpressionParser;
import org.springframework.expression.spel.support.StandardEvaluationContext;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import top.sephy.infra.system.dao.SysNotifyChannelDao;
import top.sephy.infra.system.dao.SysNotifyMessageDao;
import top.sephy.infra.system.dao.SysNotifyTemplateDao;
import top.sephy.infra.system.dto.cmd.SendNotifyCmd;
import top.sephy.infra.system.entity.SysNotifyChannelDO;
import top.sephy.infra.system.entity.SysNotifyMessageDO;
import top.sephy.infra.system.entity.SysNotifyTemplateDO;
import top.sephy.infra.system.exception.NotifyException;
import top.sephy.infra.system.service.SysNotifyService;
import top.sephy.infra.system.service.notify.NotifyChannelHandler;

@Service
@Slf4j
@RequiredArgsConstructor
public class SysNotifyServiceImpl implements SysNotifyService {

    private final SysNotifyChannelDao channelDao;
    private final SysNotifyTemplateDao templateDao;
    private final SysNotifyMessageDao messageDao;
    private final Map<String, NotifyChannelHandler> channelHandlers;
    private final ThreadPoolTaskExecutor notifyExecutor;

    private static final SpelExpressionParser EXPRESSION_PARSER = new SpelExpressionParser();

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long sendNotify(SendNotifyCmd cmd) {
        Long messageId = saveMessage(cmd);
        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
            @Override
            public void afterCommit() {
                try {
                    doSend(messageId, cmd);
                } catch (Exception e) {
                    log.error("事务提交后消息发送失败: messageId={}", messageId, e);
                }
            }
        });
        return messageId;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long sendNotifyAsync(SendNotifyCmd cmd) {
        Long messageId = saveMessage(cmd);
        notifyExecutor.execute(() -> {
            try {
                doSend(messageId, cmd);
            } catch (Exception e) {
                log.error("异步消息发送失败: messageId={}", messageId, e);
            }
        });
        return messageId;
    }

    /**
     * 保存消息记录
     */
    private Long saveMessage(SendNotifyCmd cmd) {
        SysNotifyChannelDO channel = channelDao.loadByChannelCode(cmd.getChannelCode());
        SysNotifyTemplateDO template = templateDao.loadByTemplateCode(cmd.getTemplateCode());

        String content = renderTemplate(template.getTemplateContent(), cmd.getParams());

        SysNotifyMessageDO message = new SysNotifyMessageDO();
        message.setChannelId(channel.getId());
        message.setChannelCode(cmd.getChannelCode());
        message.setTemplateCode(cmd.getTemplateCode());
        message.setMessageContent(content);
        message.setBizType(cmd.getBizType() == null ? "" : cmd.getBizType());
        message.setBizNo(cmd.getBizNo() == null ? "" : cmd.getBizNo());
        message.setSendStatus(0);

        if (StringUtils.isNotBlank(cmd.getBizType()) && StringUtils.isNotBlank(cmd.getBizNo())) {
            Integer hours = cmd.getDedupWindowHours() != null ? cmd.getDedupWindowHours() : 24;
            message.setDedupExpireTime(LocalDateTime.now().plusHours(hours));
        }

        messageDao.insert(message);
        return message.getId();
    }

    /**
     * 执行发送
     */
    private void doSend(Long messageId, SendNotifyCmd cmd) {
        if (StringUtils.isNotBlank(cmd.getBizType()) && StringUtils.isNotBlank(cmd.getBizNo())) {
            boolean isDuplicate = messageDao.existsByBizTypeAndBizNo(cmd.getBizType(), cmd.getBizNo(), messageId);
            if (isDuplicate) {
                log.info("消息已发送，跳过重复发送: bizType={}, bizNo={}", cmd.getBizType(), cmd.getBizNo());
                return;
            }
        }

        SysNotifyChannelDO channel = channelDao.loadByChannelCode(cmd.getChannelCode());
        SysNotifyMessageDO message = messageDao.selectById(messageId);

        if (channel.getChannelStatus() == null || !channel.getChannelStatus()) {
            throw new NotifyException(cmd.getChannelCode(), "CHANNEL_DISABLED", "通道已禁用");
        }

        String handlerKey = channel.getChannelType() + "ChannelHandler";
        NotifyChannelHandler handler = channelHandlers.get(handlerKey);
        if (handler == null) {
            throw new NotifyException(cmd.getChannelCode(), "HANDLER_NOT_FOUND",
                "通道处理器不存在: " + channel.getChannelType());
        }

        try {
            updateSendStatus(messageId, 1, null, null);

            log.info("准备发送消息: messageId={}, channelCode={}, templateCode={}", messageId, cmd.getChannelCode(),
                cmd.getTemplateCode());
            handler.sendMessage(channel.getChannelConfig(), message.getMessageContent());

            updateSendStatus(messageId, 2, LocalDateTime.now(), null);
            log.info("消息发送成功: messageId={}", messageId);

        } catch (Exception e) {
            String errorMsg = e.getMessage();
            if (errorMsg != null && errorMsg.length() > 1000) {
                errorMsg = errorMsg.substring(0, 1000);
            }
            updateSendStatus(messageId, 3, null, errorMsg);
            log.error("消息发送失败: messageId={}", messageId, e);
            throw e;
        }
    }

    /**
     * 更新发送状态
     */
    private void updateSendStatus(Long messageId, Integer status, LocalDateTime sendTime, String errorMsg) {
        SysNotifyMessageDO update = new SysNotifyMessageDO();
        update.setId(messageId);
        update.setSendStatus(status);
        if (sendTime != null) {
            update.setSendTime(sendTime);
        }
        if (errorMsg != null) {
            update.setErrorMsg(errorMsg);
        }
        messageDao.updateById(update);
    }

    /**
     * 渲染模板
     */
    private String renderTemplate(String template, Map<String, String> params) {
        EvaluationContext context = new StandardEvaluationContext();
        if (params != null) {
            for (Map.Entry<String, String> entry : params.entrySet()) {
                context.setVariable(entry.getKey(), entry.getValue());
            }
        }
        return EXPRESSION_PARSER.parseExpression(template, new TemplateParserContext()).getValue(context, String.class);
    }
}
