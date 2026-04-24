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
package top.sephy.infra.system.config;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import top.sephy.infra.system.service.notify.NotifyChannelHandler;

/**
 * 通道处理器注册配置
 *
 * <p>自动将所有 NotifyChannelHandler 实现类注入到 Map 中， 支持通过通道类型动态获取处理器
 */
@Configuration
public class NotifyChannelHandlerConfig {

    /**
     * 自动注入所有通道处理器到 Map
     *
     * <p>Key: channelType + "ChannelHandler"（如 "dingtalkChannelHandler"）<br>
     * Value: 通道处理器实例
     *
     * @param handlers Spring 自动注入的所有通道处理器实现
     * @return 通道处理器 Map
     */
    @Bean
    public Map<String, NotifyChannelHandler> channelHandlers(List<NotifyChannelHandler> handlers) {
        return handlers.stream()
            .collect(Collectors.toMap(handler -> handler.getChannelType() + "ChannelHandler", Function.identity()));
    }
}
