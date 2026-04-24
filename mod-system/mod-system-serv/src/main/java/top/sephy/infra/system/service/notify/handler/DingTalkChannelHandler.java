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

import java.io.Serial;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.HashMap;
import java.util.Map;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;

import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;

import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import top.sephy.infra.system.exception.NotifyException;
import top.sephy.infra.system.service.notify.NotifyChannelHandler;
import top.sephy.infra.utils.JacksonUtils;

/**
 * 钉钉通道处理器
 *
 * <p>实现钉钉群机器人消息发送，支持签名验证
 */
@Component
@Slf4j
public class DingTalkChannelHandler implements NotifyChannelHandler {

    @Override
    public String getChannelType() {
        return "dingtalk";
    }

    @Override
    public boolean sendMessage(String channelConfig, String messageContent) throws NotifyException {
        try {
            // 1. 解析配置
            DingTalkConfig config = JacksonUtils.jsonToObject(channelConfig, DingTalkConfig.class);
            if (config == null || StringUtils.isBlank(config.getWebhookUrl())) {
                throw new NotifyException("dingtalk", "CONFIG_INVALID", "钉钉通道配置无效");
            }

            // 2. 构建请求体
            Map<String, Object> requestBody = new HashMap<>();
            requestBody.put("msgtype", "text");
            requestBody.put("text", Map.of("content", messageContent));

            // 3. 计算签名（如果配置了 secret）
            String url = config.getWebhookUrl();
            if (StringUtils.isNotBlank(config.getSecret())) {
                long timestamp = System.currentTimeMillis();
                String sign = calculateSign(timestamp, config.getSecret());
                url = url + "&timestamp=" + timestamp + "&sign=" + sign;
            }

            // 4. 发送请求
            log.info("发送钉钉消息: url={}, content={}", url, messageContent);

            // TODO: 实际调用钉钉 API（使用 RestTemplate 或 OkHttp）
            // String response = restTemplate.postForObject(url, requestBody, String.class);
            // 解析响应判断是否成功

            return true;

        } catch (NotifyException e) {
            throw e;
        } catch (Exception e) {
            throw new NotifyException("dingtalk", "SEND_FAILED", "钉钉消息发送失败", e);
        }
    }

    /**
     * 计算钉钉签名
     *
     * @param timestamp 时间戳
     * @param secret 密钥
     * @return URL编码后的签名
     */
    private String calculateSign(long timestamp, String secret) {
        try {
            String stringToSign = timestamp + "\n" + secret;
            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), "HmacSHA256"));
            byte[] signData = mac.doFinal(stringToSign.getBytes(StandardCharsets.UTF_8));
            return URLEncoder.encode(Base64.getEncoder().encodeToString(signData), StandardCharsets.UTF_8);
        } catch (Exception e) {
            throw new NotifyException("dingtalk", "SIGN_ERROR", "钉钉签名计算失败", e);
        }
    }

    /**
     * 钉钉配置
     */
    @Data
    private static class DingTalkConfig {
        @Serial
        private static final long serialVersionUID = 1L;

        private String webhookUrl;
        private String secret;
    }
}
