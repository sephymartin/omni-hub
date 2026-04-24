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
package top.sephy.infra.session;

import java.util.Collections;
import java.util.List;

import org.springframework.session.web.http.HttpSessionIdResolver;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

public class AuthorizationTokenResolver implements HttpSessionIdResolver {

    private static String HEADER_NAME = "Authorization";

    @Override
    public List<String> resolveSessionIds(HttpServletRequest request) {
        // 从请求头中获取 Authorization Token
        String headerValue = request.getHeader(HEADER_NAME);
        // 去掉 Bearer 前缀
        if (headerValue != null && headerValue.startsWith("Bearer ")) {
            headerValue = headerValue.substring(7);
        }
        return (headerValue != null) ? Collections.singletonList(headerValue) : Collections.emptyList();
    }

    @Override
    public void setSessionId(HttpServletRequest request, HttpServletResponse response, String sessionId) {

    }

    @Override
    public void expireSession(HttpServletRequest request, HttpServletResponse response) {
        response.setHeader(HEADER_NAME, "");
    }
}
