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

import java.util.Map;

import org.springframework.boot.context.properties.ConfigurationProperties;

import lombok.Data;

/**
 * WebClient 配置属性
 * 
 * @author sephy
 */
@ConfigurationProperties(prefix = "webclient")
@Data
public class WebClientProperties {

    /**
     * 用户代理
     */
    private String userAgent =
        "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/100.0.4896.127 Safari/537.36";

    /**
     * 默认请求头
     */
    private Map<String, String> headers;

    /**
     * 连接超时时间（毫秒）
     */
    private long connectTimeout = 10000;

    /**
     * 读取超时时间（毫秒）
     */
    private long readTimeout = 30000;

    /**
     * 写入超时时间（毫秒）
     */
    private long writeTimeout = 30000;

    /**
     * 连接池最大连接数（每个主机）
     */
    private int maxConnections = 500;

    /**
     * 连接池最大空闲时间（秒）
     */
    private int maxIdleTimeSeconds = 30;

    /**
     * 连接最大存活时间（分钟）
     */
    private int maxLifeTimeMinutes = 5;

    /**
     * 获取连接超时时间（秒）
     */
    private int pendingAcquireTimeoutSeconds = 20;

    /**
     * 后台清理间隔（秒）
     */
    private int evictInBackgroundSeconds = 60;

    /**
     * 是否启用连接池指标
     */
    private boolean metricsEnabled = false;

    /**
     * 是否启用 wiretap（网络层面的日志记录）
     * 启用后可以记录 HTTP 请求和响应的详细信息
     */
    private boolean wiretapEnabled = false;
}
