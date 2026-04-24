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
package top.sephy.module.spider.common;

import java.util.LinkedHashMap;
import java.util.Map;

import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.junit.jupiter.SpringExtension;

import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import top.sephy.config.HttpClientConfig;
import top.sephy.infra.httpclient.DownloadRequest;
import top.sephy.infra.httpclient.ProxySettings;
import top.sephy.infra.httpclient.ResourceDownloader;
import top.sephy.infra.httpclient.TextResource;

@Slf4j
@ExtendWith(SpringExtension.class)
class HttpClientResourceDownloaderTest {

    @Resource
    private ResourceDownloader resourceDownloader;

    // @Test
    public void downloadText() {
        Map<String, String> headers = new LinkedHashMap<>();
        headers.put("User-Agent",
            "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/100.0.4896.127 Safari/537.36 Edg/100.0.1185.50");
        headers.put("accept",
            "text/html,application/xhtml+xml,application/xml;q=0.9,image/webp,image/apng,*/*;q=0.8,application/signed-exchange;v=b3;q=0.9");
        headers.put("accept-encoding", "gzip, deflate, br");
        headers.put("accept-language", "zh-CN,zh;q=0.9,en;q=0.8,en-GB;q=0.7,en-US;q=0.6");
        headers.put("cache-control", "max-age=0");
        headers.put("upgrade-insecure-requests", "1");
        headers.put("referer", "https://www.v2ex.com/");
        // Do Not Track Enabled
        headers.put("dnt", "1");
        headers.put("sec-ch-ua", "\" Not A;Brand\";v=\"99\", \"Chromium\";v=\"100\", \"Microsoft Edge\";v=\"100\"");
        headers.put("sec-ch-ua-mobile", "?0");
        headers.put("sec-ch-ua-platform", "Windows");
        headers.put("sec-fetch-dest", "document");
        headers.put("sec-fetch-mode", "navigate");
        headers.put("sec-fetch-site", "same-origin");
        headers.put("sec-fetch-user", "?1");

        DownloadRequest request = new DownloadRequest();
        request.setUrl("https://www.v2ex.com/recent?p=10001");
        request.setProxySettings(new ProxySettings("192.168.50.3", 7890));
        request.setHeaders(headers);

        TextResource textResource = resourceDownloader.downloadText(request);
        log.info("{}", textResource.getContent());
    }

    @Configuration
    @Import({HttpClientConfig.class})
    public static class Config {

    }
}