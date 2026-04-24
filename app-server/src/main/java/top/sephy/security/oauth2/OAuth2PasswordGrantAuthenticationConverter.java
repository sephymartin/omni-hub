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
package top.sephy.security.oauth2;

import java.io.IOException;
import java.util.Map;
import java.util.Set;

import org.springframework.security.authentication.AbstractAuthenticationToken;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.core.endpoint.OAuth2ParameterNames;
import org.springframework.security.web.authentication.AuthenticationConverter;

import jakarta.servlet.http.HttpServletRequest;
import top.sephy.infra.utils.JacksonUtils;
import top.sephy.infra.utils.ServletHttpRequestUtils;
import top.sephy.security.LoginRequest;
import top.sephy.security.WechatCodeAuthenticationToken;

public class OAuth2PasswordGrantAuthenticationConverter implements AuthenticationConverter {

    @Override
    public Authentication convert(HttpServletRequest request) {
        // grant_type (REQUIRED)
        String grantType = request.getParameter(OAuth2ParameterNames.GRANT_TYPE);

        if (!AuthorizationGrantTypePassword.PASSWORD.getValue().equals(grantType)) {
            return null;
        }

        Authentication clientPrincipal = SecurityContextHolder.getContext().getAuthentication();

        Map<String, String> paramsMap = ServletHttpRequestUtils.getParamsMap(request);

        String scope = paramsMap.get(OAuth2ParameterNames.SCOPE);

        Set<String> scopes = scope != null ? Set.of(scope.split(" ")) : null;

        AbstractAuthenticationToken authentication = null;
        // 用户名密码登录
        if (ServletHttpRequestUtils.isJsonApplicationRequest(request)) {
            try {
                LoginRequest loginRequest = JacksonUtils.jsonToObject(request.getInputStream(), LoginRequest.class);
                // 微信小程序登录
                if ("wechat-code".equals(loginRequest.getLoginType())) {
                    authentication = WechatCodeAuthenticationToken.unauthenticated(loginRequest.getCode(),
                        loginRequest.getUserType());
                } else if ("sms-code".equals(loginRequest.getLoginType())) {
                    // 短信验证码登录
                    // authentication = SmsCodeAuthenticationToken.unauthenticated(loginRequest.getUsername(),
                    // loginRequest.getPassword(), loginRequest.getUserType());
                } else {
                    // 用户名密码登录
                    authentication = new OAuth2PasswordGrantAuthenticationToken(loginRequest.getUsername(),
                        loginRequest.getPassword(), clientPrincipal, scopes);
                }
            } catch (IOException e) {
                throw new BadCredentialsException("无法解析用户名密码.");
            }
        }
        return authentication;
    }

}
