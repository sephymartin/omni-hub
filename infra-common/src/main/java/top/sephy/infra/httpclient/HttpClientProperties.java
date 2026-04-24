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
package top.sephy.infra.httpclient;

import java.util.Map;
import java.util.concurrent.TimeUnit;

import org.apache.hc.client5.http.config.RequestConfig;
import org.apache.hc.client5.http.cookie.StandardCookieSpec;
import org.springframework.boot.context.properties.ConfigurationProperties;

import lombok.Data;

@ConfigurationProperties(prefix = "httpclient")
@Data
public class HttpClientProperties {

    private String userAgent;

    private Map<String, String> headers;

    private long connectTimeout = 1000 * 10;

    private long socketTimeout = 1000 * 10;

    private int connectionRequestTimeout = 1000 * 5;

    private int maxPoolSize = 50;

    private int maxPerRoute = 50;

    private long maxIdleMilliseconds = 1000 * 10;

    private long validateAfterInactivity = 1000 * 2;

    private long connectionTtlMilliseconds = 1000 * 30;

    public RequestConfig defaultRequestConfig() {
        return RequestConfig.custom() //
            .setConnectTimeout(connectTimeout, TimeUnit.MILLISECONDS) // 建立连接超时时间
            .setResponseTimeout(socketTimeout, TimeUnit.MILLISECONDS) // 两者之间如果两个数据包之间的时间大于该时间则认为超时
            .setConnectionRequestTimeout(connectionRequestTimeout, TimeUnit.MILLISECONDS) // 指从连接池获取到连接的超时时间
            .setRedirectsEnabled(true) // 允许重定向
            .setCookieSpec(StandardCookieSpec.RELAXED).build();
    }
}