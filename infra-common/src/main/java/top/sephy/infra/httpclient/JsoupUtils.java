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

import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;

/**
 * @author sephy
 * @create 2019-08-24 21:54
 */
public abstract class JsoupUtils {

    public static String getFirstText(Document document, String cssSelector) {
        return getFirstText(document, cssSelector, null);
    }

    public static String getFirstText(Document document, String cssSelector, String defaultVal) {
        final Element element = document.selectFirst(cssSelector);
        return element != null ? element.text() : null;
    }

    public static String getFirstVal(Document document, String cssSelector) {
        return getFirstVal(document, cssSelector, null);
    }

    public static String getFirstVal(Document document, String cssSelector, String defaultVal) {
        final Element element = document.selectFirst(cssSelector);
        return element != null ? element.val() : defaultVal;
    }
}
