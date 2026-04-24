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
package top.sephy.infra.system.service.notify.handler;

import org.springframework.stereotype.Component;

import lombok.extern.slf4j.Slf4j;
import top.sephy.infra.system.exception.NotifyException;
import top.sephy.infra.system.service.notify.NotifyChannelHandler;

/**
 * 飞书通道处理器
 *
 * <p>占位实现，待后续完善具体发送逻辑
 */
@Component
@Slf4j
public class FeishuChannelHandler implements NotifyChannelHandler {

    @Override
    public String getChannelType() {
        return "feishu";
    }

    @Override
    public boolean sendMessage(String channelConfig, String messageContent) throws NotifyException {
        // TODO: 实现飞书消息发送逻辑
        log.info("飞书消息发送（占位实现）: content={}", messageContent);
        return true;
    }
}
