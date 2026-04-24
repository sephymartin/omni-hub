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
package top.sephy.infra.system.security;

import java.util.Set;
import java.util.function.Supplier;

import org.springframework.security.authorization.AuthenticatedAuthorizationManager;
import org.springframework.security.authorization.AuthorizationDecision;
import org.springframework.security.authorization.AuthorizationManager;
import org.springframework.security.core.Authentication;
import org.springframework.security.web.access.intercept.RequestAuthorizationContext;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;

import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import top.sephy.infra.security.CustomSecurityUser;
import top.sephy.infra.system.service.RBACService;

@Slf4j
@Component
public class DynamicAuthorizationManager implements AuthorizationManager<RequestAuthorizationContext> {

    private RBACService rbacService;

    private AuthenticatedAuthorizationManager authenticatedAuthorizationManager =
        AuthenticatedAuthorizationManager.authenticated();

    public DynamicAuthorizationManager(RBACService rbacService) {
        this.rbacService = rbacService;
    }

    @Override
    public AuthorizationDecision check(Supplier<Authentication> authentication, RequestAuthorizationContext object) {
        // 先判断是否登录
        AuthorizationDecision check = authenticatedAuthorizationManager.check(authentication, object);
        // 如果已经登录, 继续进一步判断是否有权限
        if (check.isGranted()) {
            HttpServletRequest request = object.getRequest();
            String requestURI = request.getRequestURI();
            Set<String> permissions = rbacService.resolveResourcePermissions(requestURI);
            if (!CollectionUtils.isEmpty(permissions)) {
                Object principal = authentication.get().getPrincipal();
                if (principal instanceof CustomSecurityUser user) {
                    Long userId = user.getUserId();
                    return new AuthorizationDecision(rbacService.hasPermission(userId, permissions));
                }
            }
            // 默认允许
            return new AuthorizationDecision(true);
        }

        return check;
    }
}
