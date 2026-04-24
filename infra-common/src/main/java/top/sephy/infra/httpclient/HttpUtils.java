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

import java.io.UnsupportedEncodingException;
import java.net.URLDecoder;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.apache.hc.client5.http.classic.methods.HttpGet;
import org.apache.hc.client5.http.classic.methods.HttpPost;
import org.apache.hc.client5.http.classic.methods.HttpUriRequest;
import org.apache.hc.client5.http.cookie.Cookie;
import org.apache.hc.client5.http.entity.UrlEncodedFormEntity;
import org.apache.hc.client5.http.impl.cookie.BasicClientCookie;
import org.apache.hc.core5.http.message.BasicNameValuePair;

import top.sephy.infra.exception.SystemException;

public abstract class HttpUtils {

    public static org.apache.hc.client5.http.cookie.Cookie toHttpClientCookie(HttpCookie httpCookie) {
        if (httpCookie instanceof HttpClientCookieWrapper httpClientCookieWrapper) {
            return httpClientCookieWrapper.getDelegate();
        } else {
            final BasicClientCookie cookie = new BasicClientCookie(httpCookie.getName(), httpCookie.getValue());
            cookie.setDomain(httpCookie.getDomain());
            cookie.setAttribute(Cookie.DOMAIN_ATTR, httpCookie.getDomain());
            cookie.setPath(httpCookie.getPath());
            cookie.setAttribute(Cookie.PATH_ATTR, httpCookie.getPath());
            if (httpCookie.getExpiry() != null) {
                cookie.setExpiryDate(httpCookie.getExpiry());
                cookie.setAttribute(Cookie.EXPIRES_ATTR,
                    new SimpleDateFormat("EEE, dd MMM yyyy HH:mm:ss zzz").format(httpCookie.getExpiry()));
            }
            cookie.setSecure(httpCookie.isSecure());
            return cookie;
        }
    }

    public static HttpCookie toHttpCookie(org.apache.hc.client5.http.cookie.Cookie cookie) {
        return new HttpClientCookieWrapper(cookie);
    }

    public static HttpUriRequest createHttpUriRequest(HttpUrl httpUrl) {
        final String url = httpUrl.getUrl();
        switch (httpUrl.getMethod().toUpperCase()) {
            case HttpGet.METHOD_NAME:
                return new HttpGet(url);
            case HttpPost.METHOD_NAME:
                HttpPost post = new HttpPost(url);
                post.setEntity(httpUrl.getHttpEntity());
                return post;
        }
        return null;
    }

    public static String urlEncode(String str) {
        try {
            return URLEncoder.encode(str, StandardCharsets.UTF_8.name());
        } catch (UnsupportedEncodingException ex) {
            throw new SystemException("URL 编码失败", ex);
        }
    }

    public static String urlDecode(String str) {
        try {
            return URLDecoder.decode(str, StandardCharsets.UTF_8.name());
        } catch (UnsupportedEncodingException ex) {
            throw new SystemException("URL 解码失败", ex);
        }
    }

    public static UrlEncodedFormEntity mapToHttpForm(Map<String, String> map) {
        List<BasicNameValuePair> params = new ArrayList<>();
        for (Map.Entry<String, String> entry : map.entrySet()) {
            params.add(new BasicNameValuePair(entry.getKey(), entry.getValue()));
        }
        return new UrlEncodedFormEntity(params);
    }
}
