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

import java.sql.DriverManager;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.sql.DataSource;

import org.apache.shardingsphere.driver.ShardingSphereDriver;
import org.apache.shardingsphere.driver.jdbc.core.datasource.ShardingSphereDataSource;
import org.apache.shardingsphere.driver.jdbc.core.driver.DriverDataSourceCache;
import org.apache.shardingsphere.infra.metadata.ShardingSphereMetaData;
import org.apache.shardingsphere.infra.metadata.database.ShardingSphereDatabase;
import org.apache.shardingsphere.infra.metadata.database.resource.ResourceMetaData;
import org.apache.shardingsphere.infra.metadata.database.resource.node.StorageNode;
import org.apache.shardingsphere.mode.manager.ContextManager;
import org.apache.shardingsphere.mode.metadata.MetaDataContexts;
import org.springframework.beans.BeanWrapper;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.jdbc.DataSourceUnwrapper;
import org.springframework.boot.jdbc.metadata.DataSourcePoolMetadataProvider;
import org.springframework.boot.jdbc.metrics.DataSourcePoolMetrics;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.util.DirectFieldAccessFallbackBeanWrapper;

import com.zaxxer.hikari.HikariDataSource;
import com.zaxxer.hikari.metrics.micrometer.MicrometerMetricsTrackerFactory;

import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.binder.MeterBinder;
import lombok.extern.slf4j.Slf4j;

@ConditionalOnClass(ShardingSphereDriver.class)
@Configuration(proxyBeanMethods = false)
@Slf4j
public class ShardingSphereDataSourcePoolMetricsConfig {

    static boolean isShardingSphereDataSource(DataSource dataSource) {
        if (dataSource instanceof HikariDataSource hikariDataSource) {
            return "org.apache.shardingsphere.driver.ShardingSphereDriver"
                .equals(hikariDataSource.getDriverClassName());
        }
        return false;
    }

    static Map<String, HikariDataSource> extractDataSource(DataSource dataSource) {
        Map<String, HikariDataSource> dataSourceToMonitor = new HashMap<>();
        HikariDataSource shardingSphereDataSourceBinder =
            DataSourceUnwrapper.unwrap(dataSource, HikariDataSource.class);
        try {
            if (shardingSphereDataSourceBinder != null && isShardingSphereDataSource(shardingSphereDataSourceBinder)) {
                DriverManager.getDrivers().asIterator().forEachRemaining(driver -> {
                    if (driver.getClass()
                        .isAssignableFrom(org.apache.shardingsphere.driver.ShardingSphereDriver.class)) {
                        ShardingSphereDriver shardingSphereDriver = (ShardingSphereDriver)driver;
                        BeanWrapper driverWrapper = new DirectFieldAccessFallbackBeanWrapper(shardingSphereDriver);
                        DriverDataSourceCache driverDataSourceCache =
                            (DriverDataSourceCache)driverWrapper.getPropertyValue("dataSourceCache");
                        if (driverDataSourceCache != null) {
                            BeanWrapper cacheWrapper = new DirectFieldAccessFallbackBeanWrapper(driverDataSourceCache);
                            Map<String, DataSource> dataSourceMap =
                                (Map<String, DataSource>)cacheWrapper.getPropertyValue("dataSourceMap");
                            for (Map.Entry<String, DataSource> entry : dataSourceMap.entrySet()) {
                                DataSource ds = entry.getValue();
                                if (ds instanceof ShardingSphereDataSource shardingSphereDataSource) {
                                    BeanWrapper shardingSphereDataSourceWrapper =
                                        new DirectFieldAccessFallbackBeanWrapper(shardingSphereDataSource);
                                    ContextManager contextManager = (ContextManager)shardingSphereDataSourceWrapper
                                        .getPropertyValue("contextManager");
                                    MetaDataContexts metaDataContexts = contextManager.getMetaDataContexts();
                                    ShardingSphereMetaData metaData = metaDataContexts.getMetaData();
                                    Map<String, ShardingSphereDatabase> databases = metaData.getDatabases();
                                    for (Map.Entry<String, ShardingSphereDatabase> databaseEntry : databases
                                        .entrySet()) {
                                        ShardingSphereDatabase database = databaseEntry.getValue();
                                        ResourceMetaData resourceMetaData = database.getResourceMetaData();
                                        for (Map.Entry<StorageNode,
                                            DataSource> storageNodeDataSourceEntry : resourceMetaData.getDataSourceMap()
                                                .entrySet()) {
                                            DataSource val = storageNodeDataSourceEntry.getValue();
                                            if (val instanceof HikariDataSource hikariDataSource) {
                                                dataSourceToMonitor.put(storageNodeDataSourceEntry.getKey().getName(),
                                                    hikariDataSource);
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                });
            }
        } catch (Exception e) {
            log.error("Failed to bind ShardingSphere metrics: {}", e.getMessage());
        }
        return dataSourceToMonitor;
    }

    static Map<String, HikariDataSource> extractDataSource(ObjectProvider<DataSource> dataSources) {
        Map<String, HikariDataSource> dataSourceToMonitor = new HashMap<>();
        for (DataSource dataSource : dataSources) {
            dataSourceToMonitor.putAll(extractDataSource(dataSource));
        }
        return dataSourceToMonitor;
    }

    @Bean
    public ShardingSphereHikariMeterBinder shardingSphereHikariMeterBinder(ObjectProvider<DataSource> dataSources) {
        return new ShardingSphereHikariMeterBinder(dataSources);
    }

    @Slf4j
    public static class ShardingSphereHikariMeterBinder implements MeterBinder {

        private final ObjectProvider<DataSource> dataSources;

        public ShardingSphereHikariMeterBinder(ObjectProvider<DataSource> dataSources) {
            this.dataSources = dataSources;
        }

        @Override
        public void bindTo(MeterRegistry registry) {
            Map<String, HikariDataSource> map = extractDataSource(this.dataSources);
            if (!map.isEmpty()) {
                map.forEach((poolName, hikari) -> {
                    bindMetricsRegistryToHikariDataSource(hikari, registry);
                });
            }
        }

        private void bindMetricsRegistryToHikariDataSource(HikariDataSource hikari, MeterRegistry registry) {
            if (hikari.getMetricRegistry() == null && hikari.getMetricsTrackerFactory() == null) {
                try {
                    hikari.setMetricsTrackerFactory(new MicrometerMetricsTrackerFactory(registry));
                } catch (Exception ex) {
                    log.warn("Failed to bind Hikari metrics: {}", ex.getMessage());
                }
            }
        }
    }

    @Bean
    public ShardingSphereDataSourceMeterBinder shardingSphereDataSourceMeterBinder(Map<String, DataSource> dataSources,
        ObjectProvider<DataSourcePoolMetadataProvider> metadataProviders) {
        return new ShardingSphereDataSourceMeterBinder(dataSources, metadataProviders);
    }

    @Slf4j
    public static class ShardingSphereDataSourceMeterBinder implements MeterBinder {

        private final Map<String, DataSource> dataSources;

        private final ObjectProvider<DataSourcePoolMetadataProvider> metadataProviders;

        public ShardingSphereDataSourceMeterBinder(Map<String, DataSource> dataSources,
            ObjectProvider<DataSourcePoolMetadataProvider> metadataProviders) {
            this.dataSources = dataSources;
            this.metadataProviders = metadataProviders;
        }

        @Override
        public void bindTo(MeterRegistry registry) {
            List<DataSourcePoolMetadataProvider> metadataProvidersList = this.metadataProviders.stream().toList();
            for (Map.Entry<String, DataSource> entry : dataSources.entrySet()) {
                DataSource dataSource = entry.getValue();
                if (isShardingSphereDataSource(dataSource)) {
                    Map<String, HikariDataSource> dataSourceToMonitor = extractDataSource(dataSource);
                    if (!dataSourceToMonitor.isEmpty()) {
                        for (Map.Entry<String, HikariDataSource> dataSourceEntry : dataSourceToMonitor.entrySet()) {
                            bindDataSourceToRegistry(entry.getKey(), dataSourceEntry.getValue(), metadataProvidersList,
                                registry);
                        }
                    }
                }
            }
        }

        private void bindDataSourceToRegistry(String dataSourceName, DataSource dataSource,
            Collection<DataSourcePoolMetadataProvider> metadataProviders, MeterRegistry registry) {
            new DataSourcePoolMetrics(dataSource, metadataProviders, dataSourceName, Collections.emptyList())
                .bindTo(registry);
        }

    }
}
