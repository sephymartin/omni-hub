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

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import org.apache.commons.lang3.StringUtils;
import org.springframework.util.CollectionUtils;

import com.microsoft.playwright.BrowserContext;
import com.microsoft.playwright.ElementHandle;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.options.Cookie;

import lombok.extern.slf4j.Slf4j;
import top.sephy.infra.playwright.PlaywrightPageWorker;
import top.sephy.infra.playwright.PlaywrightUtils;
import top.sephy.infra.playwright.PlaywrightWorkerEngine;

/**
 * @author sephy
 * @date 2022-05-01 14:32
 */
@Slf4j
public class PlaywrightResourceDownloader implements ResourceDownloader {

    private PlaywrightWorkerEngine playwrightWorkerEngine;

    public PlaywrightResourceDownloader(PlaywrightWorkerEngine playwrightWorkerEngine) {
        this.playwrightWorkerEngine = playwrightWorkerEngine;
    }

    @Override
    public TextResource downloadText(DownloadRequest request) {
        return playwrightWorkerEngine.doWithPlaywright(new PageDownloadWorker(request));
    }

    @Override
    public BinaryResource downloadBinary(DownloadRequest request) {
        return null;
    }

    private static class PageDownloadWorker implements PlaywrightPageWorker<TextResource> {

        private final DownloadRequest request;

        public PageDownloadWorker(DownloadRequest request) {
            this.request = request;
        }

        @Override
        public TextResource doWithPage(Page page, BrowserContext browserContext) {

            List<CommonCookie> cookies = request.getCookies();
            if (!CollectionUtils.isEmpty(cookies)) {
                List<Cookie> list = new ArrayList<>(cookies.size());
                for (CommonCookie cookie : cookies) {
                    Cookie c = new Cookie(cookie.getName(), cookie.getValue());
                    c.setDomain(cookie.getDomain());
                    c.setPath(cookie.getPath());

                    c.setExpires((cookie.getExpireTime().getTime() / 1000D));
                    c.setHttpOnly(cookie.getSecure());
                    c.setSecure(cookie.getSecure());
                    list.add(c);
                }
                browserContext.addCookies(list);
            }

            PlaywrightUtils.pageRouteSettings(page);
            if (request.getHeaders() != null) {
                page.setExtraHTTPHeaders(request.getHeaders());
            }
            log.info("request url: {}", request.getUrl());
            page.navigate(request.getUrl());

            try {
                if (StringUtils.isNoneBlank(request.getValidateSelector())) {
                    ElementHandle elementHandle =
                        PlaywrightUtils.querySelector(page, request.getValidateSelector(), 10, false);
                    if (elementHandle == null) {
                        return null;
                    }
                }
                TextResource resource = new TextResource();
                resource.setContent(page.content());
                resource.setMimeType(null);
                return resource;
            } finally {
                List<Cookie> list = browserContext.cookies();
                if (!CollectionUtils.isEmpty(list)) {
                    List<CommonCookie> cookieList = new ArrayList<>(list.size());
                    for (Cookie cookie : list) {
                        CommonCookie c = new CommonCookie();
                        c.setName(cookie.name);
                        c.setValue(cookie.value);
                        c.setDomain(cookie.domain);
                        c.setPath(cookie.path);
                        c.setExpireTime(new Date((long)(cookie.expires * 1000)));
                        c.setSecure(cookie.secure);
                        cookieList.add(c);
                    }
                    request.setCookies(cookieList);
                }
            }
        }
    }
}
