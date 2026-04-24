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
package top.sephy.infra.system.controller.admin;

import static top.sephy.infra.consts.URLConstants.ADMIN_API_PREFIX;

import java.util.Map;

import org.apache.commons.lang3.StringUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import top.sephy.infra.system.service.SysConfigService;
import top.sephy.infra.utils.JacksonUtils;

@Slf4j
@RestController
@RequestMapping(ADMIN_API_PREFIX + "/sys/config")
public class SysConfigController {

    @Resource
    private SysConfigService sysConfigService;

    @GetMapping("/get")
    public Object get(String configKey) {
        String configString = StringUtils.trimToEmpty(sysConfigService.getConfigString(configKey));
        if (StringUtils.startsWith(configString, "{") && StringUtils.endsWith(configString, "}")) {
            try {
                return JacksonUtils.jsonToObject(configString, Map.class);
            } catch (Exception e) {
                log.error("配置项转换失败", e);
            }
        } else if (StringUtils.startsWith(configString, "[") && StringUtils.endsWith(configString, "]")) {
            try {
                return JacksonUtils.jsonToList(configString, Object.class);
            } catch (Exception e) {
                log.error("配置项转换失败", e);
            }
        }
        return configString;
    }
}
