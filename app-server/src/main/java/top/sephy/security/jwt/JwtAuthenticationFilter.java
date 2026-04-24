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
package top.sephy.security.jwt;

import java.io.IOException;
import java.util.Collections;
import java.util.Map;

import org.apache.commons.collections4.MapUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.Setter;
import top.sephy.infra.auth.AuthenticationInfo;
import top.sephy.infra.security.CustomSecurityUser;

public class JwtAuthenticationFilter extends OncePerRequestFilter {

    public static final String DEFAULT_TOKEN_HEADER = "Authorization";
    public static final String DEFAULT_TOKEN_PREFIX = "Bearer ";

    @Setter
    private String tokenHeader = DEFAULT_TOKEN_HEADER;

    @Setter
    private String tokenPrefix = DEFAULT_TOKEN_PREFIX;

    private final JwtTokenService tokenService;

    public JwtAuthenticationFilter(JwtTokenService tokenService) {
        this.tokenService = tokenService;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
        throws ServletException, IOException {
        String authHeader = request.getHeader(tokenHeader);
        if (StringUtils.isEmpty(authHeader) || !authHeader.startsWith(tokenPrefix)) {
            filterChain.doFilter(request, response);
            return;
        }

        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String token = authHeader.substring(7);
        Map<String, Object> claims = tokenService.parse(token);
        if (claims != null && authentication == null) {
            String username = MapUtils.getString(claims, AuthenticationInfo.KEY_USERNAME);
            CustomSecurityUser securityUser =
                new CustomSecurityUser(username, "", true, true, true, true, Collections.emptyList(), claims);
            authentication =
                UsernamePasswordAuthenticationToken.authenticated(securityUser, null, Collections.emptyList());
            SecurityContextHolder.getContext().setAuthentication(authentication);
        }

        filterChain.doFilter(request, response);
    }
}
