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

import java.io.IOException;

import org.apache.hc.core5.http.ClassicHttpResponse;
import org.apache.hc.core5.http.Header;
import org.apache.hc.core5.http.io.HttpClientResponseHandler;

/**
 * @author sephy
 * @create 2019-10-22 21:58
 */
public class RedirectResponseHandler implements HttpClientResponseHandler<String> {

    public static final RedirectResponseHandler INSTANCE = new RedirectResponseHandler();

    @Override
    public String handleResponse(ClassicHttpResponse response) throws IOException {
        if (response.getCode() != 302) {
            throw new RuntimeException("未检测到重定向");
        }
        final Header[] locations = response.getHeaders("Location");
        if (locations != null && locations.length > 0) {
            return locations[0].getValue();
        }
        return null;
    }
}
