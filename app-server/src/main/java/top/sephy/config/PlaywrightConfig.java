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

import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;

import top.sephy.infra.playwright.PlaywrightProperties;
import top.sephy.infra.playwright.PlaywrightWorkerEngine;

/**
 * @author sephy
 * @date 2022-02-27 16:45
 */
@EnableConfigurationProperties(PlaywrightProperties.class)
// @Configuration(proxyBeanMethods = false)
public class PlaywrightConfig {

    @Bean
    public PlaywrightWorkerEngine playwrightPoolEngine(PlaywrightProperties playwrightProperties) {
        return new PlaywrightWorkerEngine(playwrightProperties);
    }
}
