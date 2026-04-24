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

/**
 * spring 自带的 HeaderHttpSessionIdResolver 会使用 system.out 输出日志，这里重写了一下，去掉了日志输出
 */
public class HeaderHttpSessionIdResolver implements HttpSessionIdResolver {

    private static final String HEADER_X_AUTH_TOKEN = "X-Auth-Token";

    private static final String HEADER_AUTHENTICATION_INFO = "Authentication-Info";

    private final String headerName;

    /**
     * Convenience factory to create {@link org.springframework.session.web.http.HeaderHttpSessionIdResolver} that uses
     * "X-Auth-Token" header.
     * 
     * @return the instance configured to use "X-Auth-Token" header
     */
    public static org.springframework.session.web.http.HeaderHttpSessionIdResolver xAuthToken() {
        return new org.springframework.session.web.http.HeaderHttpSessionIdResolver(HEADER_X_AUTH_TOKEN);
    }

    /**
     * Convenience factory to create {@link org.springframework.session.web.http.HeaderHttpSessionIdResolver} that uses
     * "Authentication-Info" header.
     * 
     * @return the instance configured to use "Authentication-Info" header
     */
    public static org.springframework.session.web.http.HeaderHttpSessionIdResolver authenticationInfo() {
        return new org.springframework.session.web.http.HeaderHttpSessionIdResolver(HEADER_AUTHENTICATION_INFO);
    }

    /**
     * The name of the header to obtain the session id from.
     * 
     * @param headerName the name of the header to obtain the session id from.
     */
    public HeaderHttpSessionIdResolver(String headerName) {
        if (headerName == null) {
            throw new IllegalArgumentException("headerName cannot be null");
        }
        this.headerName = headerName;
    }

    @Override
    public List<String> resolveSessionIds(HttpServletRequest request) {
        String headerValue = request.getHeader(this.headerName);
        return (headerValue != null) ? Collections.singletonList(headerValue) : Collections.emptyList();
    }

    @Override
    public void setSessionId(HttpServletRequest request, HttpServletResponse response, String sessionId) {
        response.setHeader(this.headerName, sessionId);
    }

    @Override
    public void expireSession(HttpServletRequest request, HttpServletResponse response) {
        response.setHeader(this.headerName, "");
    }
}
