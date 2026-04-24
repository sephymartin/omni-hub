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

import java.util.Date;

import org.apache.hc.client5.http.cookie.Cookie;
import org.apache.hc.client5.http.cookie.SetCookie;

import lombok.NonNull;

public class HttpClientCookieWrapper extends CookieWrapper {

    private final Cookie delegate;

    public HttpClientCookieWrapper(@NonNull Cookie delegate) {
        this.delegate = delegate;
    }

    public Cookie getDelegate() {
        return delegate;
    }

    @Override
    public String getName() {
        return delegate.getName();
    }

    @Override
    public String getValue() {
        return delegate.getValue();
    }

    @Override
    public String getDomain() {
        return delegate.getDomain();
    }

    @Override
    public String getPath() {
        return delegate.getPath();
    }

    @Override
    public boolean isSecure() {
        return delegate.isSecure();
    }

    @Override
    public Date getExpiry() {
        return delegate.getExpiryDate();
    }

    @Override
    void setDomain(String domain) {
        if (delegate instanceof SetCookie) {
            ((SetCookie)delegate).setDomain(domain);
        }
    }

    @Override
    void setPath(String path) {
        if (delegate instanceof SetCookie) {
            ((SetCookie)delegate).setPath(path);
        }
    }

    @Override
    void setSecure(boolean secure) {
        if (delegate instanceof SetCookie) {
            ((SetCookie)delegate).setSecure(secure);
        }
    }

    @Override
    void setExpiry(Date expiry) {
        if (delegate instanceof SetCookie) {
            ((SetCookie)delegate).setExpiryDate(expiry);
        }
    }
}
