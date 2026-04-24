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
package top.sephy.infra.test;

import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.boot.SpringBootConfiguration;
import org.springframework.boot.autoconfigure.ImportAutoConfiguration;
import org.springframework.boot.autoconfigure.jdbc.DataSourceAutoConfiguration;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.FilterType;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import org.springframework.web.bind.annotation.RestController;

import com.baomidou.mybatisplus.autoconfigure.MybatisPlusAutoConfiguration;

// import com.baomidou.mybatisplus.autoconfigure.MybatisPlusAutoConfigurationMigrator;

@ExtendWith(SpringExtension.class)
@ComponentScan(basePackages = "io.sephy.*",
    excludeFilters = {@ComponentScan.Filter(type = FilterType.ANNOTATION, classes = RestController.class)})
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.NONE,
    classes = AbstractJdbcSpringBootTest.ConfigTest.class)
@ImportAutoConfiguration({DataSourceAutoConfiguration.class, MybatisPlusAutoConfiguration.class})
public abstract class AbstractJdbcSpringBootTest {

    @Import(MybatisConfig.class)
    @SpringBootConfiguration(proxyBeanMethods = false)
    public static class ConfigTest {

    }
}
