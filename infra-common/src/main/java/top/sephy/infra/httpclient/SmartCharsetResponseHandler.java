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

import java.io.IOException;
import java.nio.charset.Charset;
import java.nio.charset.UnsupportedCharsetException;

import org.apache.commons.lang3.StringUtils;
import org.apache.hc.client5.http.impl.classic.AbstractHttpClientResponseHandler;
import org.apache.hc.core5.http.HttpEntity;
import org.apache.hc.core5.http.io.entity.EntityUtils;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.jsoup.select.Elements;

import lombok.extern.slf4j.Slf4j;

/**
 * @author sephy
 * @date 2020-04-12 18:49
 */
@Slf4j
public class SmartCharsetResponseHandler extends AbstractHttpClientResponseHandler<TextResource> {

    private final Charset defaultCharset;

    public SmartCharsetResponseHandler(Charset defaultCharset) {
        this.defaultCharset = defaultCharset;
    }

    private Charset tryToResolveCharset(String html) {
        try {
            Document doc = Jsoup.parse(html);
            Elements metaTags = doc.getElementsByTag("meta");
            for (Element metaTag : metaTags) {
                String charset = metaTag.attr("charset");
                if (StringUtils.isNotBlank(charset)) {
                    if (log.isDebugEnabled()) {
                        log.debug("Detect charset in meta:" + charset);
                    }
                    return Charset.forName(charset);
                }

                if ("content-type".equalsIgnoreCase(metaTag.attr("name"))) {
                    String content = metaTag.attr("content");
                    charset = extractCharset(content);
                    if (log.isDebugEnabled()) {
                        log.debug("Detect charset in http-equiv:" + charset);
                    }
                    return Charset.forName(charset);
                }

                String httpEquiv = metaTag.attr("http-equiv");
                if ("content-type".equalsIgnoreCase(httpEquiv)) {
                    String content = metaTag.attr("content");
                    charset = extractCharset(content);
                    if (log.isDebugEnabled()) {
                        log.debug("Detect charset in http-equiv:" + charset);
                    }
                    return Charset.forName(charset);
                }
            }
        } catch (UnsupportedCharsetException ex) {
            log.error("识别网页编码失败", ex);
        }
        return null;
    }

    static String extractCharset(String content) {
        return content.substring(content.toLowerCase().indexOf("charset") + "charset=".length());
    }

    @Override
    public TextResource handleEntity(HttpEntity entity) throws IOException {
        TextResource resource = new TextResource();
        String contentType = entity.getContentType();

        Charset charset = null;
        if (contentType != null) {
            String[] tokens = contentType.split(";");
            if (tokens.length > 0) {
                String mimeType = tokens[0].trim();
                resource.setMimeType(mimeType);
            }
            if (tokens.length > 1) {
                charset = Charset.forName(extractCharset(tokens[1].trim()));
            }
        }

        byte[] bytes = EntityUtils.toByteArray(entity);
        String html = new String(bytes, charset == null ? defaultCharset : charset);

        if (charset == null) {
            charset = tryToResolveCharset(html);
            if (charset != null && !charset.equals(defaultCharset)) {
                html = new String(bytes, charset);
            }
        }

        resource.setCharset(charset == null ? defaultCharset : charset);
        resource.setContent(html);
        return resource;
    }
}
