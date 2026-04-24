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
import org.springframework.context.annotation.Configuration;

//import top.sephy.thirdapi.dingding.DingDingRobotProperties;

/**
 * @author sephy
 * @date 2021-07-31 23:17
 */
//@Configuration(proxyBeanMethods = false)
//@EnableConfigurationProperties(DingDingRobotProperties.class)
//public class DingDingConfig {

    // TODO: 修复 Spring Boot 4.0.1 的 RestTemplateBuilder 依赖问题
    // 临时注释，等待修复
    // @Bean
    // public DingDingRobotOperationsTemplate dingDingRobotOperationsTemplate() {
    // WebClient webClient = WebClient.create();
    // return new DingDingRobotOperationsTemplate(webClient);
    // }
//}
