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
package top.sephy.config;

import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.InitializingBean;
import org.springframework.boot.context.properties.ConfigurationProperties;

import lombok.Data;
import top.sephy.security.jwt.JwtTokenProperties;

/**
 * Web 服务器配置属性
 * <p>
 * URL 路径常量已移至 {@link top.sephy.infra.consts.URLConstants}
 */
@Data
@ConfigurationProperties(prefix = "web-server")
public class WebServerProperties implements InitializingBean {

    /**
     * JWT 相关配置
     */
    private JwtTokenProperties jwt = new JwtTokenProperties();

    /**
     * Security 相关配置
     */
    private SecurityProperties security = new SecurityProperties();

    @Override
    public void afterPropertiesSet() throws Exception {
        jwt.afterPropertiesSet();
    }

    /**
     * Security 配置属性
     */
    @Data
    public static class SecurityProperties {

        /**
         * 系统级白名单路径（可覆盖默认值）
         * <p>
         * 用于配置错误页面、OpenAPI 文档、健康检查等系统路径
         */
        private List<String> systemPermitPatterns = new ArrayList<>(List.of("/error", "/v3/api-docs", "/v3/api-docs/**",
            "/v3/api-docs.yaml", "/swagger-ui/**", "/swagger-ui.html", "/openapi/**", "/actuator/**"));

        /**
         * 自定义白名单路径（额外添加）
         * <p>
         * 用于配置项目特定的公开访问路径
         */
        private List<String> customPermitPatterns = new ArrayList<>();

        /**
         * 获取所有白名单路径（系统 + 自定义）
         *
         * @return 所有白名单路径列表
         */
        public List<String> getAllPermitPatterns() {
            List<String> allPatterns = new ArrayList<>(systemPermitPatterns);
            allPatterns.addAll(customPermitPatterns);
            return allPatterns;
        }
    }
}
