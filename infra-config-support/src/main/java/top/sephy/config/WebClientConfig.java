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

import java.time.Duration;

import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.reactive.ReactorClientHttpConnector;
import org.springframework.web.reactive.function.client.WebClient;

import io.netty.channel.ChannelOption;
import io.netty.handler.logging.LogLevel;
import io.netty.handler.timeout.ReadTimeoutHandler;
import io.netty.handler.timeout.WriteTimeoutHandler;
import reactor.netty.http.client.HttpClient;
import reactor.netty.resources.ConnectionProvider;
import reactor.netty.transport.logging.AdvancedByteBufFormat;
import top.sephy.infra.webclient.WebClientLoggingFilter;
import top.sephy.infra.webclient.WebClientTraceIdFilter;

/**
 * WebClient 全局配置 参考 HttpClientConfig 的实现，提供统一的 WebClient 构建器
 * 
 * @author sephy
 */
@Configuration(proxyBeanMethods = false)
@EnableConfigurationProperties(WebClientProperties.class)
public class WebClientConfig {

    private final WebClientProperties properties;

    public WebClientConfig(WebClientProperties properties) {
        this.properties = properties;
    }

    /**
     * 配置连接池管理器（ConnectionProvider） 参考 HttpClientConfig 中的 PoolingHttpClientConnectionManager
     * 
     * @return ConnectionProvider
     */
    @Bean
    public ConnectionProvider connectionProvider() {
        return ConnectionProvider.builder("webclient-pool").maxConnections(properties.getMaxConnections())
            .maxIdleTime(Duration.ofSeconds(properties.getMaxIdleTimeSeconds()))
            .maxLifeTime(Duration.ofMinutes(properties.getMaxLifeTimeMinutes()))
            .pendingAcquireTimeout(Duration.ofSeconds(properties.getPendingAcquireTimeoutSeconds()))
            .evictInBackground(Duration.ofSeconds(properties.getEvictInBackgroundSeconds()))
            .metrics(properties.isMetricsEnabled()).build();
    }

    /**
     * 配置 Reactor Netty HttpClient 参考 HttpClientConfig 中的 httpClient 方法
     * 
     * @param connectionProvider 连接池管理器
     * @return HttpClient
     */
    @Bean
    public HttpClient nettyHttpClient(ConnectionProvider connectionProvider) {
        HttpClient httpClient = HttpClient.create(connectionProvider)
            .option(ChannelOption.CONNECT_TIMEOUT_MILLIS, (int)properties.getConnectTimeout())
            .responseTimeout(Duration.ofMillis(properties.getReadTimeout())).doOnConnected(
                conn -> conn.addHandlerLast(new ReadTimeoutHandler((int)(properties.getReadTimeout() / 1000)))
                    .addHandlerLast(new WriteTimeoutHandler((int)(properties.getWriteTimeout() / 1000))));

        // 启用 wiretap（网络层面的日志记录）
        if (properties.isWiretapEnabled()) {
            httpClient = httpClient.wiretap("reactor.netty.http.client.HttpClient", LogLevel.DEBUG,
                AdvancedByteBufFormat.TEXTUAL);
        }

        return httpClient;
    }

    /**
     * 创建全局统一的 WebClient.Builder 参考 HttpClientConfig 中的 httpComponentsClientHttpRequestFactory
     * 
     * @param nettyHttpClient Reactor Netty HttpClient
     * @return WebClient.Builder
     */
    @Bean
    public WebClient.Builder webClientBuilder(HttpClient nettyHttpClient) {
        WebClient.Builder builder =
            WebClient.builder().clientConnector(new ReactorClientHttpConnector(nettyHttpClient));

        // 设置用户代理
        if (properties.getUserAgent() != null && !properties.getUserAgent().isEmpty()) {
            builder.defaultHeader("User-Agent", properties.getUserAgent());
        }

        // 设置默认请求头
        if (properties.getHeaders() != null && !properties.getHeaders().isEmpty()) {
            properties.getHeaders().forEach(builder::defaultHeader);
        }

        // 透传 traceId 到下游请求
        builder.filter(new WebClientTraceIdFilter());

        // 添加日志记录过滤器
        builder.filter(new WebClientLoggingFilter());

        return builder;
    }

    @Bean
    public WebClient webClient(WebClient.Builder webClientBuilder) {
        return webClientBuilder.build();
    }
}
