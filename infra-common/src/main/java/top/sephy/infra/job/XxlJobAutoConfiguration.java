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
package top.sephy.infra.job;

import org.springframework.beans.BeansException;
import org.springframework.beans.factory.config.BeanPostProcessor;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.core.env.Environment;
import org.springframework.util.StringUtils;

import com.xxl.job.core.executor.XxlJobExecutor;
import com.xxl.job.core.handler.IJobHandler;

import lombok.Data;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@AutoConfiguration
@ConditionalOnClass(XxlJobExecutor.class)
@ConditionalOnProperty(prefix = "xxl.job", name = "enable", havingValue = "true", matchIfMissing = false)
@EnableConfigurationProperties(XxlJobAutoConfiguration.XxlJobProperties.class)
public class XxlJobAutoConfiguration implements BeanPostProcessor {

    // private Map<String, IJobHandler> jobHandlerMap = new LinkedHashMap<>();

    @Override
    public Object postProcessAfterInitialization(Object bean, String beanName) throws BeansException {
        if (bean instanceof IJobHandler) {
            log.info("注册 xxl-job 任务: {}", beanName);
            XxlJobExecutor.registJobHandler(beanName, (IJobHandler)bean);
        }
        return bean;
    }

    @ConditionalOnMissingBean(XxlJobExecutor.class)
    @Bean(initMethod = "start", destroyMethod = "destroy")
    public XxlJobExecutor xxlJobExecutor(XxlJobProperties xxlJobProperties, Environment environment) {
        log.info("Init xxl-job config: {}", xxlJobProperties);
        XxlJobExecutor xxlJobExecutor = new XxlJobExecutor();
        final Executor executorProps = xxlJobProperties.executor;
        xxlJobExecutor.setIp(executorProps.ip);
        xxlJobExecutor.setPort(executorProps.port);
        if (StringUtils.hasText(executorProps.appname)) {
            xxlJobExecutor.setAppname(executorProps.appname);
        } else {
            xxlJobExecutor.setAppname(environment.getProperty("spring.application.name"));
        }
        Admin admin = xxlJobProperties.admin;
        xxlJobExecutor.setAdminAddresses(admin.addresses);
        xxlJobExecutor.setAccessToken(admin.accessToken);
        xxlJobExecutor.setLogPath(executorProps.logpath);
        xxlJobExecutor.setLogRetentionDays(executorProps.logretentiondays);

        return xxlJobExecutor;
    }

    @ConfigurationProperties(prefix = XxlJobProperties.PREFIX)
    @Data
    public static class XxlJobProperties {

        public static final String PREFIX = "xxl.job";

        private Executor executor;
        private Admin admin;
    }

    @Data
    public static class Executor {
        private int coreThreadPoolSize = 1;
        private int maxThreadPoolSize = 20;
        private long keepAliveSeconds = 60L;
        private String appname;
        private String ip;
        private int port;
        private String logpath;

        private int logretentiondays;
    }

    @Data
    public static class Admin {
        private String addresses;

        private String accessToken;
    }
}
