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
package top.sephy.infra.system.service;

import java.util.List;

import org.mockito.Mockito;
import org.springframework.boot.SpringBootConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.security.crypto.password.PasswordEncoder;

import jakarta.annotation.Resource;
import top.sephy.config.MybatisConfig;
import top.sephy.infra.httpclient.ResourceDownloader;
import top.sephy.infra.system.dto.SysUserQueryDTO;
import top.sephy.infra.system.vo.VueRouterItemVO;
import top.sephy.infra.test.AbstractJdbcSpringBootTest;
import top.sephy.infra.utils.JacksonUtils;
import top.sephy.thirdapi.aria.AriaApi;

class ServiceSpringBootTest extends AbstractJdbcSpringBootTest {

    @Resource
    private RBACService rbacService;

    @Resource
    private SysUserService sysUserService;

    // @Test
    void getRouterItems() {
        List<VueRouterItemVO> routerItems = rbacService.getRouterItems(1L);
        System.out.println(JacksonUtils.toJson(routerItems));
    }

    // @Test
    void querySysUser() {
        SysUserQueryDTO sysUserQuery = new SysUserQueryDTO();
        sysUserQuery.setPageNum(1);
        sysUserQuery.setPageSize(20);
        sysUserQuery.setMobile("13685857377");
        sysUserService.querySysUser(sysUserQuery);
    }

    @Import(MybatisConfig.class)
    @SpringBootConfiguration(proxyBeanMethods = false)
    public static class ConfigTest {

        @Bean
        public AriaApi ariaApi() {
            return Mockito.mock(AriaApi.class);
        }

        @Bean
        public ResourceDownloader resourceDownloader() {
            return Mockito.mock(ResourceDownloader.class);
        }

        @Bean
        public PasswordEncoder passwordEncoder() {
            return Mockito.mock(PasswordEncoder.class);
        }
    }
}