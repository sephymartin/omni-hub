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
package top.sephy.security;

import java.io.IOException;

import org.springframework.security.authentication.AbstractAuthenticationToken;
import org.springframework.security.authentication.AuthenticationServiceException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import top.sephy.infra.utils.JacksonUtils;
import top.sephy.infra.utils.ServletHttpRequestUtils;

@Slf4j
public class CustomAuthenticationFilter extends UsernamePasswordAuthenticationFilter {

    @Override
    public Authentication attemptAuthentication(HttpServletRequest request, HttpServletResponse response)
        throws AuthenticationException {

        if (!"POST".equals(request.getMethod())) {
            throw new AuthenticationServiceException("Authentication method not supported: " + request.getMethod());
        }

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
                    authentication = new CustomUsernamePasswordAuthenticationToken(loginRequest.getUsername(),
                        loginRequest.getPassword(), loginRequest.getUserType(), loginRequest.getLoginType());
                }
            } catch (IOException e) {
                throw new BadCredentialsException("无法解析用户名密码.");
            }
        }

        // Allow subclasses to set the "details" property
        authentication.setDetails(this.authenticationDetailsSource.buildDetails(request));

        return this.getAuthenticationManager().authenticate(authentication);
    }
}