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

import java.io.Serial;
import java.util.Collection;

import org.springframework.security.authentication.AbstractAuthenticationToken;
import org.springframework.security.core.GrantedAuthority;

import lombok.Getter;

public class WechatCodeAuthenticationToken extends AbstractAuthenticationToken {

    @Serial
    private static final long serialVersionUID = -8822236313249355339L;

    protected final Object principal;

    @Getter
    protected final String authCode;

    @Getter
    protected final String userType;

    public WechatCodeAuthenticationToken(String authCode, String userType) {
        this(authCode, userType, null, null);
    }

    public WechatCodeAuthenticationToken(String authCode, String userType,
        Collection<? extends GrantedAuthority> authorities, Object principal) {
        super(authorities);
        this.authCode = authCode;
        this.userType = userType;
        this.principal = principal;
        setAuthenticated(false);
    }

    public static WechatCodeAuthenticationToken unauthenticated(String authCode, String userType) {
        return new WechatCodeAuthenticationToken(authCode, userType);
    }

    public static WechatCodeAuthenticationToken authenticated(String authCode, String userType, Object principal,
        Collection<? extends GrantedAuthority> authorities) {
        return new WechatCodeAuthenticationToken(authCode, userType, authorities, principal);
    }

    @Override
    public Object getCredentials() {
        return null;
    }

    @Override
    public Object getPrincipal() {
        return null;
    }
}
