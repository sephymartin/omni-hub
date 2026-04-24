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

import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import top.sephy.infra.web.filter.CustomRequestLoggingFilter;
import top.sephy.infra.web.filter.ExcludePatternFilterWrapper;
import top.sephy.infra.web.filter.TraceIdFilter;

@Configuration(proxyBeanMethods = false)
public class WebConfig {

    /**
     * 在日志记录中添加 traceId
     * 
     * @return
     */
    @Bean
    public FilterRegistrationBean<TraceIdFilter> traceIdFilter() {
        FilterRegistrationBean<TraceIdFilter> registrationBean = new FilterRegistrationBean<>();
        registrationBean.setFilter(new TraceIdFilter());
        registrationBean.setOrder(Integer.MIN_VALUE);
        registrationBean.addUrlPatterns("/*");
        return registrationBean;
    }

    @Bean
    public FilterRegistrationBean<ExcludePatternFilterWrapper> requestLoggingFilter() {
        FilterRegistrationBean<ExcludePatternFilterWrapper> registrationBean = new FilterRegistrationBean<>();

        CustomRequestLoggingFilter filter = new CustomRequestLoggingFilter();
        filter.setIncludeQueryString(true);
        filter.setIncludeClientInfo(true);
        filter.setIncludeHeaders(true);
        filter.setIncludePayload(true);
        filter.setMaxPayloadLength(1024 * 1024);

        filter.setIncludeClientInfo(true);

        // 排除的路径
        registrationBean.setFilter(new ExcludePatternFilterWrapper(filter,
            List.of("/actuator/**", "/swagger-ui/**", "/swagger-resources/**", "/v2/**", "/v3/api-docs/**")));
        registrationBean.setOrder(Integer.MIN_VALUE + 1);
        registrationBean.addUrlPatterns("/*");
        return registrationBean;
    }
}
