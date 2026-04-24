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

import java.sql.SQLException;
import java.util.Collection;
import java.util.Map;

import javax.sql.DataSource;

import org.apache.shardingsphere.driver.api.ShardingSphereDataSourceFactory;
import org.apache.shardingsphere.infra.config.mode.ModeConfiguration;
import org.apache.shardingsphere.infra.config.rule.RuleConfiguration;
import org.apache.shardingsphere.infra.yaml.config.pojo.YamlRootConfiguration;
import org.apache.shardingsphere.infra.yaml.config.swapper.mode.YamlModeConfigurationSwapper;
import org.apache.shardingsphere.infra.yaml.config.swapper.resource.YamlDataSourceConfigurationSwapper;
import org.apache.shardingsphere.infra.yaml.config.swapper.rule.YamlRuleConfigurationSwapperEngine;
import org.springframework.boot.jdbc.autoconfigure.DataSourceProperties;
import org.springframework.context.annotation.Bean;

// @EnableConfigurationProperties(ShardingSphereConfiguration.SpringShardingSphereProperties.class)
// @Configuration(proxyBeanMethods = false)
public class ShardingSphereConfiguration {

    private static final YamlRuleConfigurationSwapperEngine SWAPPER_ENGINE = new YamlRuleConfigurationSwapperEngine();

    private static final YamlDataSourceConfigurationSwapper DATA_SOURCE_SWAPPER =
        new YamlDataSourceConfigurationSwapper();

    // @Bean
    // public SpringShardingSphereProperties springShardingSphereConfiguration() {
    // return new SpringShardingSphereProperties();
    // }

    @Bean
    public DataSource dataSource(DataSourceProperties properties) throws Exception {

        // try (InputStream inputStream = ResourceUtils.getURL(properties.getYamlFile()).openStream()) {
        // YamlRootConfiguration rootConfig =
        // YamlEngine.unmarshal(StreamUtils.copyToByteArray(inputStream), YamlRootConfiguration.class);
        // // rootConfig.setDataSources(properties.getDataSources());
        // return createDataSource(DATA_SOURCE_SWAPPER.swapToDataSources(rootConfig.getDataSources()), rootConfig);
        // }
        return null;
    }

    private static DataSource createDataSource(final Map<String, DataSource> dataSourceMap,
        final YamlRootConfiguration rootConfig) throws SQLException {
        ModeConfiguration modeConfig =
            null == rootConfig.getMode() ? null : new YamlModeConfigurationSwapper().swapToObject(rootConfig.getMode());
        Collection<RuleConfiguration> ruleConfigs = SWAPPER_ENGINE.swapToRuleConfigurations(rootConfig.getRules());
        return ShardingSphereDataSourceFactory.createDataSource(rootConfig.getDatabaseName(), modeConfig, dataSourceMap,
            ruleConfigs, rootConfig.getProps());
    }
}
