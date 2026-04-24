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

import org.apache.hc.client5.http.config.RequestConfig;
import org.apache.hc.core5.http.HttpEntity;

import lombok.Data;

/**
 * @author sephy
 * @create 2019-08-16 14:57
 */
@Data
public class HttpUrl {

    public static final HttpUrl get(String url) {
        return new HttpUrl(url);
    }

    public static final HttpUrl post(String url) {
        return new HttpUrl(url, "POST");
    }

    private String url;

    private String method;

    private HttpEntity httpEntity;

    private RequestConfig requestConfig;

    private Map<String, String> headers;

    @Deprecated
    private int retryTimes = 1;

    public HttpUrl(String url) {
        this(url, "GET");
    }

    public HttpUrl(String url, String method) {
        this.url = url;
        this.method = method;
    }

    public HttpUrl(String url, String method, int retryTimes) {
        this.url = url;
        this.method = method;
        this.retryTimes = retryTimes;
    }
}
