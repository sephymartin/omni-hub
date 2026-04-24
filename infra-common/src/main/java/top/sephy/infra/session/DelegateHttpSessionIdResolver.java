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

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.springframework.session.web.http.HttpSessionIdResolver;
import org.springframework.util.Assert;
import org.springframework.util.CollectionUtils;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.NonNull;

public class DelegateHttpSessionIdResolver implements HttpSessionIdResolver {

    private List<HttpSessionIdResolver> delegates;

    public DelegateHttpSessionIdResolver(@NonNull List<HttpSessionIdResolver> delegates) {
        Assert.notEmpty(delegates, "delegates must not empty");
        this.delegates = delegates;
    }

    @Override
    public List<String> resolveSessionIds(HttpServletRequest request) {
        Set<String> set = new HashSet<>();
        for (HttpSessionIdResolver delegate : delegates) {
            final List<String> ids = delegate.resolveSessionIds(request);
            if (!CollectionUtils.isEmpty(ids)) {
                set.addAll(ids);
            }
        }
        return new ArrayList<>(set);
    }

    @Override
    public void setSessionId(HttpServletRequest request, HttpServletResponse response, String sessionId) {
        for (HttpSessionIdResolver delegate : delegates) {
            delegate.setSessionId(request, response, sessionId);
        }
    }

    @Override
    public void expireSession(HttpServletRequest request, HttpServletResponse response) {
        for (HttpSessionIdResolver delegate : delegates) {
            delegate.expireSession(request, response);
        }
    }
}
