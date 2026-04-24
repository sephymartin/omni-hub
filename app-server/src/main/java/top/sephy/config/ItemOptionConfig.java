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
package top.sephy.config;

import org.springframework.beans.factory.ObjectProvider;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import top.sephy.infra.option.CompositeCachedDictEntryProvider;
import top.sephy.infra.option.DictEntryListProvider;
import top.sephy.infra.option.DictEntryTranslator;
import top.sephy.infra.option.MultiDictEntryListProvider;

@Configuration(proxyBeanMethods = false)
public class ItemOptionConfig {

    @Bean
    public CompositeCachedDictEntryProvider compositeCachedDictEntryProvider(
        ObjectProvider<MultiDictEntryListProvider> multiListobjectProvider,
        ObjectProvider<DictEntryListProvider> singleListProvider) {
        return new CompositeCachedDictEntryProvider(multiListobjectProvider, singleListProvider);
    }

    @Bean
    public DictEntryTranslator itemOptionTranslator(CompositeCachedDictEntryProvider compositeCachedDictEntryProvider) {
        return new DictEntryTranslator(compositeCachedDictEntryProvider);
    }
}
