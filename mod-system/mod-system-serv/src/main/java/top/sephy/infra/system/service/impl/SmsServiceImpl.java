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

import java.util.Map;

import org.springframework.expression.EvaluationContext;
import org.springframework.expression.common.TemplateParserContext;
import org.springframework.expression.spel.standard.SpelExpressionParser;
import org.springframework.expression.spel.support.StandardEvaluationContext;
import org.springframework.stereotype.Service;
import org.springframework.transaction.TransactionStatus;
import org.springframework.transaction.support.TransactionCallback;
import org.springframework.transaction.support.TransactionOperations;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;

import jakarta.annotation.Resource;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import top.sephy.infra.system.dao.SmsMessageDao;
import top.sephy.infra.system.dao.SmsTemplateDao;
import top.sephy.infra.system.dao.SmsTplChannelDao;
import top.sephy.infra.system.dto.SmsContextDTO;
import top.sephy.infra.system.entity.SmsMessageDO;
import top.sephy.infra.system.entity.SmsTemplateDO;
import top.sephy.infra.system.entity.SmsTplChannelDO;
import top.sephy.infra.system.service.SmsService;
import top.sephy.infra.system.service.sms.filter.CheckResult;
import top.sephy.infra.system.service.sms.filter.SmsFilter;

@Slf4j
@Service
public class SmsServiceImpl implements SmsService {
    @Resource
    private SmsTplChannelDao smsTplChannelDao;
    @Resource
    private SmsTemplateDao smsTemplateDao;
    @Resource
    private SmsMessageDao smsMessageDao;
    @Resource
    private TransactionOperations transactionOperations;
    @Resource
    private SmsFilter smsFilter;

    private static SpelExpressionParser EXPRESSION_PARSER = new SpelExpressionParser();

    private static final int STATUS_UN_SEND = 0;

    private static final int STATUS_SENT = 1;

    @Override
    public void sendSms(SmsContextDTO smsContextDTO) {

        SmsTemplateDO smsTemplateDO = smsTemplateDao.selectByTplCode(smsContextDTO.getTplCode());

        EvaluationContext context = new StandardEvaluationContext();
        for (Map.Entry<String, String> entry : smsContextDTO.getParams().entrySet()) {
            context.setVariable(entry.getKey(), entry.getValue());
        }
        String message = EXPRESSION_PARSER.parseExpression(smsTemplateDO.getTemplate(), new TemplateParserContext())
            .getValue(context, String.class);

        CheckResult result = smsFilter.canSend(smsContextDTO);
        String denyMessage = result.getDenyMessage();
        SmsMessageDO smsMessageDO = beforeSend(smsContextDTO, message, denyMessage);
        boolean canSent = result.isPass();
        if (!canSent) {
            log.info("{} 未通过发送规则校验: {}", smsContextDTO.getMobile(), denyMessage);
            return;
        }
        // 短信模板发送配置
        SmsTplChannelDO sendConfigDo = smsTplChannelDao.selectByTplCode(smsContextDTO.getTplCode());
        // CallBack callBack = new CallBack() {
        // @Override
        // public void callBack(SmsResponse smsResponse) {
        // // todo 回写发送结果
        // transactionOperations.execute(new TransactionCallback<Void>() {
        // @Override
        // public Void doInTransaction(TransactionStatus status) {
        // SmsMessageDO update = new SmsMessageDO();
        // update.setDeliverResult(JacksonUtils.toJson(smsResponse));
        // smsMessageDao.update(update,
        // Wrappers.lambdaUpdate(SmsMessageDO.class).eq(SmsMessageDO::getId, smsMessageDO.getId())
        // .eq(SmsMessageDO::getSendStatus, STATUS_SENT));
        // return null;
        // }
        // });
        // }
        // };
        //
        // // 需要使用通道的模板 id 来发送
        // if (sendConfigDo.getUseTemplate()) {
        // TplSendConfig tplSendConfig =
        // JacksonUtils.jsonToObject(sendConfigDo.getChannelSendConfig(), TplSendConfig.class);
        //
        // smsBlend.sendMessageAsync(smsContextDTO.getMobile(), tplSendConfig.getTemplateId(),
        // new LinkedHashMap<>(smsContextDTO.getParams()), callBack);
        // } else {
        // smsBlend.sendMessageAsync(smsContextDTO.getMobile(), message, callBack);
        // }

        // 标记为发送已发送
        markAsSent(smsMessageDO.getId());

        // 使用延迟发送
        // if (smsContextDTO.getDelayTime() == null || smsContextDTO.getDelayTime() < 0) {
        // smsBlend.delayedMessage(smsContextDTO.getPhone(), smsContextDTO.getTplCode(), smsContextDTO.getParams());
        // return;
        // }
    }

    /**
     * 发送前保存到数据库
     * 
     * @param smsContextDTO
     * @param message
     */
    private SmsMessageDO beforeSend(SmsContextDTO smsContextDTO, String message, String error) {

        SmsMessageDO entity = new SmsMessageDO();
        entity.setMobile(smsContextDTO.getMobile());
        entity.setTemplateKey(smsContextDTO.getTplCode());
        entity.setMessage(message);
        entity.setError(error);
        entity.setSendStatus(STATUS_UN_SEND);
        entity.setChannel(smsContextDTO.getTplCode());
        transactionOperations.execute(new TransactionCallback<SmsMessageDO>() {
            @Override
            public SmsMessageDO doInTransaction(TransactionStatus status) {
                smsMessageDao.insert(entity);
                return entity;
            }
        });

        return entity;
    }

    /**
     * 更新为已发送
     * 
     * @param messageId
     */
    private void markAsSent(Long messageId) {
        transactionOperations.execute(new TransactionCallback<Void>() {
            @Override
            public Void doInTransaction(TransactionStatus status) {
                SmsMessageDO update = new SmsMessageDO();
                update.setSendStatus(STATUS_SENT);
                smsMessageDao.update(update, Wrappers.lambdaUpdate(SmsMessageDO.class)
                    .eq(SmsMessageDO::getId, messageId).eq(SmsMessageDO::getSendStatus, STATUS_UN_SEND));
                return null;
            }
        });
    }

    @Data
    static class TplSendConfig {
        private String templateId;
    }

    public static void main(String[] args) {}
}
