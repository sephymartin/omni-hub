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
package top.sephy.test;

import java.util.HashMap;
import java.util.Map;

import cn.binarywang.wx.miniapp.api.WxMaService;
import cn.binarywang.wx.miniapp.api.WxMaUserService;
import cn.binarywang.wx.miniapp.api.impl.WxMaServiceImpl;
import cn.binarywang.wx.miniapp.bean.WxMaJscode2SessionResult;
import cn.binarywang.wx.miniapp.config.WxMaConfig;
import cn.binarywang.wx.miniapp.config.impl.WxMaDefaultConfigImpl;

public class WxJavaTest {

    public static void main(String[] args) throws Exception {
        WxMaService wxMaService = new WxMaServiceImpl();
        Map<String, WxMaConfig> configMap = new HashMap<>();
        WxMaDefaultConfigImpl config1 = new WxMaDefaultConfigImpl();

        config1.setAppid("wx87717324a93713d2");
        config1.setSecret("468d229266805dc426d53518bec4959c");
        configMap.put("wx87717324a93713d2", config1);

        wxMaService.setMultiConfigs(configMap, "wx87717324a93713d2");
        WxMaUserService userService = wxMaService.getUserService();
        WxMaJscode2SessionResult sessionInfo = userService.getSessionInfo("0c1fRQ0w3zhpB036w52w3xssXf0fRQ0D");
        System.out.println(sessionInfo);
    }
}
