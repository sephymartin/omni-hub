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

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.apache.commons.lang3.StringUtils;
import org.apache.hc.client5.http.auth.AuthScope;
import org.apache.hc.client5.http.auth.UsernamePasswordCredentials;
import org.apache.hc.client5.http.classic.HttpClient;
import org.apache.hc.client5.http.config.RequestConfig;
import org.apache.hc.client5.http.cookie.BasicCookieStore;
import org.apache.hc.client5.http.cookie.Cookie;
import org.apache.hc.client5.http.impl.auth.BasicCredentialsProvider;
import org.apache.hc.client5.http.impl.cookie.BasicClientCookie;
import org.apache.hc.client5.http.protocol.HttpClientContext;
import org.apache.hc.core5.http.ClassicHttpRequest;
import org.apache.hc.core5.http.HttpHost;
import org.apache.hc.core5.http.io.support.ClassicRequestBuilder;
import org.springframework.http.HttpMethod;
import org.springframework.util.CollectionUtils;

import lombok.extern.slf4j.Slf4j;

@Slf4j
public class HttpClientResourceDownloader implements ResourceDownloader {

    private final HttpClientProperties properties;

    private final HttpClient httpClient;

    public HttpClientResourceDownloader(HttpClientProperties properties, HttpClient httpClient) {
        this.properties = properties;
        this.httpClient = httpClient;
    }

    @Override
    public TextResource downloadText(DownloadRequest downloadRequest) {
        if (downloadRequest.getMethod() == null) {
            downloadRequest.setMethod(HttpMethod.GET);
        }

        log.info("request: {}, method: {}", downloadRequest.getUrl(), downloadRequest.getMethod());

        ClassicRequestBuilder requestBuilder =
            ClassicRequestBuilder.create(downloadRequest.getMethod().name()).setUri(downloadRequest.getUrl());

        Map<String, String> headers = properties.getHeaders();
        if (!CollectionUtils.isEmpty(headers)) {
            headers.forEach(requestBuilder::setHeader);
        }

        if (!CollectionUtils.isEmpty(downloadRequest.getHeaders())) {
            downloadRequest.getHeaders().forEach(requestBuilder::setHeader);
        }

        BasicCookieStore cookieStore = new BasicCookieStore();

        HttpClientContext context = HttpClientContext.create();
        if (!CollectionUtils.isEmpty(downloadRequest.getCookies())) {
            for (CommonCookie cookie : downloadRequest.getCookies()) {
                BasicClientCookie bcc = new BasicClientCookie(cookie.getName(), cookie.getValue());
                bcc.setExpiryDate(cookie.getExpireTime());
                bcc.setDomain(cookie.getDomain());
                // 这行不加会导致发送请求时，cookie不发送
                bcc.setAttribute(Cookie.DOMAIN_ATTR, bcc.getDomain());
                bcc.setSecure(cookie.getSecure());
                bcc.setAttribute(Cookie.SECURE_ATTR, String.valueOf(bcc.isSecure()));
                bcc.setPath(cookie.getPath());
                bcc.setAttribute(Cookie.PATH_ATTR, bcc.getPath());
                cookieStore.addCookie(bcc);
            }
            context.setCookieStore(cookieStore);
        }
        ProxySettings proxySettings = downloadRequest.getProxySettings();
        if (proxySettings != null) {
            HttpHost proxy = new HttpHost(proxySettings.getHost(), proxySettings.getPort());
            context.setRequestConfig(RequestConfig.copy(properties.defaultRequestConfig()).setProxy(proxy).build());
            if (StringUtils.isNotBlank(proxySettings.getUsername())) {
                BasicCredentialsProvider credentialsProvider = new BasicCredentialsProvider();
                credentialsProvider.setCredentials(new AuthScope(proxySettings.getHost(), proxySettings.getPort()),
                    new UsernamePasswordCredentials(proxySettings.getUsername(),
                        proxySettings.getPassword().toCharArray()));
                context.setCredentialsProvider(credentialsProvider);
            }
        }

        try {
            ClassicHttpRequest request = requestBuilder.build();
            return httpClient.execute(request, context, new SmartCharsetResponseHandler(StandardCharsets.UTF_8));
        } catch (Exception e) {
            List<Cookie> cookies = cookieStore.getCookies();
            if (!cookies.isEmpty()) {
                List<CommonCookie> cookieList = new ArrayList<>(cookies.size());
                for (Cookie cookie : cookies) {
                    CommonCookie cc = new CommonCookie();
                    cc.setName(cookie.getName());
                    cc.setValue(cookie.getValue());
                    cc.setDomain(cookie.getDomain());
                    cc.setPath(cookie.getPath());
                    cc.setExpireTime(cookie.getExpiryDate());
                    cc.setSecure(cookie.isSecure());
                    cookieList.add(cc);
                }
                downloadRequest.setCookies(cookieList);
            }
            throw new RuntimeException(e);
        }
    }

    @Override
    public BinaryResource downloadBinary(DownloadRequest request) {
        return null;
    }

}
