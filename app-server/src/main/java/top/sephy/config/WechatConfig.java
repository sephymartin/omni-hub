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

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import cn.binarywang.wx.miniapp.api.WxMaService;
import cn.binarywang.wx.miniapp.api.impl.WxMaServiceImpl;
import cn.binarywang.wx.miniapp.config.WxMaConfig;
import cn.binarywang.wx.miniapp.config.impl.WxMaDefaultConfigImpl;
import top.sephy.infra.system.api.SysConfigApi;
import top.sephy.infra.system.dto.WechatConfigDTO;
import top.sephy.infra.utils.JacksonUtils;

@Configuration(proxyBeanMethods = false)
public class WechatConfig {

    @Bean
    public WxMaService wxMaService(SysConfigApi sysConfigApi) {

        List<WechatConfigDTO> wechatConfig =
            sysConfigApi.getConfigObjects("wechat.miniprogram.configs", WechatConfigDTO.class);

        Map<String, WxMaConfig> configs =
            wechatConfig.stream().map((Function<WechatConfigDTO, WxMaConfig>)wechatConfigDTO -> {
                WxMaDefaultConfigImpl config = new WxMaDefaultConfigImpl();
                config.setAppid(wechatConfigDTO.getAppId());
                config.setSecret(wechatConfigDTO.getSecret());
                return config;
            }).collect(Collectors.toMap(WxMaConfig::getAppid, Function.identity()));

        // todo 使用 spring 容器中的 httpclient
        WxMaServiceImpl service = new WxMaServiceImpl();
        service.setMultiConfigs(configs);
        return service;
    }

    public static void main(String[] args) {
        WechatConfigDTO configDTO = new WechatConfigDTO();
        configDTO.setAppName("虾米信息科技");
        configDTO.setAppId("wx87717324a93713d2");
        configDTO.setSecret("468d229266805dc426d53518bec4959c");
        System.out.println(JacksonUtils.toJson(configDTO));
    }
}
