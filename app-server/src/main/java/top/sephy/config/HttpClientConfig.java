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
import java.util.concurrent.TimeUnit;

import javax.net.ssl.SSLContext;

import org.apache.hc.client5.http.ConnectionKeepAliveStrategy;
import org.apache.hc.client5.http.classic.HttpClient;
import org.apache.hc.client5.http.config.RequestConfig;
import org.apache.hc.client5.http.cookie.StandardCookieSpec;
import org.apache.hc.client5.http.impl.DefaultClientConnectionReuseStrategy;
import org.apache.hc.client5.http.impl.classic.CloseableHttpClient;
import org.apache.hc.client5.http.impl.classic.HttpClientBuilder;
import org.apache.hc.client5.http.impl.io.PoolingHttpClientConnectionManager;
import org.apache.hc.client5.http.socket.ConnectionSocketFactory;
import org.apache.hc.client5.http.socket.PlainConnectionSocketFactory;
import org.apache.hc.client5.http.ssl.NoopHostnameVerifier;
import org.apache.hc.client5.http.ssl.SSLConnectionSocketFactory;
import org.apache.hc.client5.http.ssl.TrustAllStrategy;
import org.apache.hc.core5.http.HttpResponse;
import org.apache.hc.core5.http.config.Registry;
import org.apache.hc.core5.http.config.RegistryBuilder;
import org.apache.hc.core5.http.io.SocketConfig;
import org.apache.hc.core5.http.message.BasicHeader;
import org.apache.hc.core5.http.protocol.HttpContext;
import org.apache.hc.core5.ssl.SSLContextBuilder;
import org.apache.hc.core5.util.TimeValue;
import org.apache.hc.core5.util.Timeout;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.HttpComponentsClientHttpRequestFactory;

import top.sephy.infra.httpclient.HttpClientProperties;

/**
 * @author sephy
 * @create 2019-08-18 00:53
 */
@Configuration(proxyBeanMethods = false)
@EnableConfigurationProperties(HttpClientProperties.class)
public class HttpClientConfig {

    private HttpClientProperties properties;

    public HttpClientConfig(HttpClientProperties properties) {
        this.properties = properties;
    }

    public RequestConfig defaultRequestConfig() {
        return RequestConfig.custom() //
            .setConnectTimeout(Timeout.ofMilliseconds(properties.getConnectTimeout())) // 建立连接超时时间
            .setResponseTimeout(Timeout.ofMilliseconds(properties.getSocketTimeout())) // 两者之间如果两个数据包之间的时间大于该时间则认为超时
            .setConnectionRequestTimeout(Timeout.ofMilliseconds(properties.getConnectionRequestTimeout())) // 指从连接池获取到连接的超时时间
            .setRedirectsEnabled(false) // 不允许重定向
            .setCookieSpec(StandardCookieSpec.RELAXED).build();
    }

    @Bean
    public PoolingHttpClientConnectionManager poolingHttpClientConnectionManager() throws Exception {

        // 信任所有证书
        SSLContext sslContext = new SSLContextBuilder().loadTrustMaterial(null, new TrustAllStrategy()).build();
        NoopHostnameVerifier allowAllHosts = NoopHostnameVerifier.INSTANCE;
        SSLConnectionSocketFactory connectionFactory = new SSLConnectionSocketFactory(sslContext, allowAllHosts);
        Registry<ConnectionSocketFactory> socketFactoryRegistry = RegistryBuilder.<ConnectionSocketFactory>create()
            .register("http", PlainConnectionSocketFactory.getSocketFactory()).register("https", connectionFactory)
            .build();

        PoolingHttpClientConnectionManager manager = new PoolingHttpClientConnectionManager(socketFactoryRegistry);
        // 连接池最大连接数
        manager.setMaxTotal(properties.getMaxPoolSize());
        manager.setDefaultMaxPerRoute(properties.getMaxPerRoute()); // 每个route不超过50个连接
        manager.setValidateAfterInactivity(TimeValue.ofMilliseconds(properties.getValidateAfterInactivity())); // 避免
        // org.apache.http.NoHttpResponseException
        // 异常
        manager.setDefaultSocketConfig(SocketConfig.custom()
            .setSoTimeout(Timeout.ofMilliseconds(properties.getConnectTimeout())).setSoKeepAlive(false) // 设置socket超时时间
            .build());

        return manager;
    }

    @Bean
    public CloseableHttpClient httpClient(PoolingHttpClientConnectionManager clientConnectionManager) throws Exception {
        List<BasicHeader> defaultHeaders = new ArrayList<>();
        // 默认重试 1 次
        // final HttpRequestRetryHandler retryHandler = (exception, executionCount, context) -> {
        // if (executionCount >= 1) {
        // return false;
        // }
        // if (exception instanceof InterruptedIOException) {
        // return false;
        // }
        // if (exception instanceof UnknownHostException) {
        // return false;
        // }
        // if (exception instanceof SSLException) {
        // return false;
        // }
        // HttpClientContext clientContext = HttpClientContext.adapt(context);
        // HttpRequest request = clientContext.getRequest();
        // return !(request instanceof HttpEntityEnclosingRequest);
        // };

        HttpClientBuilder builder = HttpClientBuilder.create();

        builder.setDefaultHeaders(defaultHeaders) //
            // .setDefaultConnectionConfig(ConnectionConfig.custom().setBufferSize(4128).build()).evictExpiredConnections()
            // //
            .evictIdleConnections(TimeValue.of(properties.getMaxIdleMilliseconds(), TimeUnit.MILLISECONDS)) // 定期回收空闲连接
            .setKeepAliveStrategy(new ConnectionKeepAliveStrategy() {
                @Override
                public TimeValue getKeepAliveDuration(HttpResponse response, HttpContext context) {
                    return TimeValue.of(0, TimeUnit.MICROSECONDS);
                }
            }) // 使用代理场景不保持连接
            .setConnectionReuseStrategy(new DefaultClientConnectionReuseStrategy()) //
            .setConnectionManager(clientConnectionManager) //
            // .setConnectionTimeToLive(properties.connectionTtlMilliseconds, TimeUnit.MILLISECONDS) // connection的存活时间
            // .setDnsResolver(new SystemDefaultDnsResolver()) //
            // .setRetryHandler(retryHandler) //
            .setDefaultRequestConfig(defaultRequestConfig()) //
            .setUserAgent(properties.getUserAgent());

        return builder.build();
    }

    @Bean
    public HttpComponentsClientHttpRequestFactory httpComponentsClientHttpRequestFactory(HttpClient httpClient) {
        return new HttpComponentsClientHttpRequestFactory(httpClient);
    }
}
