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

import java.util.Iterator;
import java.util.concurrent.TimeUnit;
import java.util.regex.Pattern;

import org.apache.hc.client5.http.ConnectionKeepAliveStrategy;
import org.apache.hc.client5.http.config.RequestConfig;
import org.apache.hc.client5.http.protocol.HttpClientContext;
import org.apache.hc.core5.http.HeaderElement;
import org.apache.hc.core5.http.HeaderElements;
import org.apache.hc.core5.http.HttpResponse;
import org.apache.hc.core5.http.message.MessageSupport;
import org.apache.hc.core5.http.protocol.HttpContext;
import org.apache.hc.core5.util.Args;
import org.apache.hc.core5.util.TimeValue;

public class CustomConnectionKeepAliveStrategy implements ConnectionKeepAliveStrategy {

    private static final Pattern PATTERN =
        Pattern.compile("^(([01]?\\d\\d?|2[0-4]\\d|25[0-5])\\.){3}([01]?\\d\\d?|2[0-4]\\d|25[0-5])$");

    private final long keepAliveMills;

    public CustomConnectionKeepAliveStrategy(long keepAliveMills) {
        this.keepAliveMills = keepAliveMills;
    }

    @Override
    public TimeValue getKeepAliveDuration(final HttpResponse response, final HttpContext context) {

        // 参考 org.apache.http.impl.conn.DefaultRoutePlanner.determineRoute
        final HttpClientContext clientContext = HttpClientContext.adapt(context);
        // 代理模式不使用 keep-alive
        RequestConfig requestConfig = clientContext.getRequestConfig();

        if (requestConfig.getProxy() != null) {
            return TimeValue.of(0L, TimeUnit.MICROSECONDS);
        }

        if (requestConfig.getConnectionKeepAlive() != null) {
            return requestConfig.getConnectionKeepAlive();
        }

        Args.notNull(response, "HTTP response");
        final Iterator<HeaderElement> it = MessageSupport.iterate(response, HeaderElements.KEEP_ALIVE);
        while (it.hasNext()) {
            final HeaderElement he = it.next();
            final String param = he.getName();
            final String value = he.getValue();
            if (value != null && "timeout".equalsIgnoreCase(param)) {
                try {
                    return TimeValue.ofSeconds(Long.parseLong(value));
                } catch (final NumberFormatException ignore) {
                }
            }
        }
        return requestConfig.getConnectionKeepAlive();
    }
}
