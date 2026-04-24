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

import static top.sephy.infra.consts.URLConstants.ADMIN_ANT_PATTERN;
import static top.sephy.infra.consts.URLConstants.API_LOGIN_URL;
import static top.sephy.infra.consts.URLConstants.API_LOGOUT_URL;
import static top.sephy.infra.consts.URLConstants.APP_ANT_PATTERN;

import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;

import org.apache.commons.lang3.ArrayUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeansException;
import org.springframework.beans.factory.BeanFactory;
import org.springframework.beans.factory.BeanFactoryAware;
import org.springframework.boot.web.server.autoconfigure.ServerProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.DependsOn;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.jdbc.core.JdbcOperations;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.HttpSecurityBuilder;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractAuthenticationFilterConfigurer;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.annotation.web.configurers.oauth2.server.authorization.OAuth2AuthorizationEndpointConfigurer;
import org.springframework.security.config.annotation.web.configurers.oauth2.server.authorization.OAuth2AuthorizationServerConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.server.authorization.JdbcOAuth2AuthorizationConsentService;
import org.springframework.security.oauth2.server.authorization.JdbcOAuth2AuthorizationService;
import org.springframework.security.oauth2.server.authorization.OAuth2AuthorizationConsentService;
import org.springframework.security.oauth2.server.authorization.OAuth2AuthorizationService;
import org.springframework.security.oauth2.server.authorization.client.JdbcRegisteredClientRepository;
import org.springframework.security.oauth2.server.authorization.client.RegisteredClientRepository;
import org.springframework.security.oauth2.server.authorization.token.DelegatingOAuth2TokenGenerator;
import org.springframework.security.oauth2.server.authorization.token.OAuth2AccessTokenGenerator;
import org.springframework.security.oauth2.server.authorization.token.OAuth2RefreshTokenGenerator;
import org.springframework.security.oauth2.server.authorization.token.OAuth2TokenGenerator;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.security.web.authentication.HttpStatusEntryPoint;
import org.springframework.security.web.authentication.logout.HttpStatusReturningLogoutSuccessHandler;
import org.springframework.security.web.servlet.util.matcher.PathPatternRequestMatcher;
import org.springframework.security.web.util.matcher.RequestMatcher;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.mvc.method.RequestMappingInfo;
import org.springframework.web.servlet.mvc.method.annotation.RequestMappingHandlerMapping;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.common.collect.HashMultimap;
import com.google.common.collect.Multimap;

import jakarta.annotation.security.PermitAll;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;
import top.sephy.infra.system.api.SysUserApi;
import top.sephy.infra.system.security.DynamicAuthorizationManager;
import top.sephy.infra.utils.JacksonUtils;
import top.sephy.security.CustomAuthenticationFailureHandler;
import top.sephy.security.CustomAuthenticationFilter;
import top.sephy.security.CustomDaoAuthenticationProvider;
import top.sephy.security.SysUserDetailsServiceAdapter;
import top.sephy.security.jwt.JwtAuthenticationFilter;
import top.sephy.security.jwt.JwtGenerateTokenAuthenticationSuccessHandler;
import top.sephy.security.jwt.JwtTokenService;
import top.sephy.security.oauth2.OAuth2PasswordGrantAuthenticationConverter;
import top.sephy.security.oauth2.OAuth2PasswordGrantAuthenticationProvider;

/**
 * @author sephy
 * @date 2022-02-19 11:08
 */
@RequiredArgsConstructor
@DependsOn("webMvcConfig")
@Configuration(proxyBeanMethods = false)
@EnableMethodSecurity(securedEnabled = true, jsr250Enabled = true)
@EnableWebSecurity()
public class WebSecurityConfig implements BeanFactoryAware {

    // @Bean
    // public WebSecurityCustomizer webSecurityCustomizer() {
    // return new WebSecurityCustomizer() {
    // @Override
    // public void customize(WebSecurity web) {
    // web.ignoring().requestMatchers(UrlUtils.joinPathSegment(URLConstants.ADMIN_API_PREFIX, "/captcha"));
    // }
    // };
    // }

    private BeanFactory beanFactory;

    private final ObjectMapper objectMapper;

    // private final WechatCodeAuthenticationProvider wechatCodeAuthenticationProvider;
    private final CustomDaoAuthenticationProvider customDaoAuthenticationProvider;

    @Bean
    public SysUserDetailsServiceAdapter sysUserDetailsServiceAdapter(SysUserApi sysUserApi) {
        return new SysUserDetailsServiceAdapter(sysUserApi);
    }

    /**
     * oauth2 配置
     */
    // @Configuration(proxyBeanMethods = false)
    public static class Oauth2Config {

        // 接入客户端查询配置
        @Bean
        public RegisteredClientRepository registeredClientRepository(JdbcOperations jdbcOperations) {
            return new JdbcRegisteredClientRepository(jdbcOperations);
        }

        // token 信息配置
        @Bean
        public OAuth2AuthorizationService oauth2AuthorizationService(JdbcOperations jdbcOperations,
            RegisteredClientRepository registeredClientRepository) {
            return new JdbcOAuth2AuthorizationService(jdbcOperations, registeredClientRepository);
        }

        // 用户授权信息配置
        @Bean
        public OAuth2AuthorizationConsentService oauth2AuthorizationConsentService(JdbcOperations jdbcOperations,
            RegisteredClientRepository registeredClientRepository) {
            return new JdbcOAuth2AuthorizationConsentService(jdbcOperations, registeredClientRepository);
        }

        @Bean
        public OAuth2TokenGenerator<?> oauth2TokenGenerator() {
            // JwtGenerator jwtGenerator = new JwtGenerator(new NimbusJwtEncoder(new ImmutableJWKSet<>()));
            // jwtGenerator.setJwtCustomizer(oAuth2TokenCustomizer);
            OAuth2AccessTokenGenerator accessTokenGenerator = new OAuth2AccessTokenGenerator();
            OAuth2RefreshTokenGenerator refreshTokenGenerator = new OAuth2RefreshTokenGenerator();
            return new DelegatingOAuth2TokenGenerator(accessTokenGenerator, refreshTokenGenerator);
        }

        @Bean
        public OAuth2PasswordGrantAuthenticationProvider oauth2PasswordGrantAuthenticationProvider(
            SysUserDetailsServiceAdapter sysUserDetailsServiceAdapter, PasswordEncoder passwordEncoder,
            OAuth2AuthorizationService oauth2AuthorizationService, OAuth2TokenGenerator<?> oauth2TokenGenerator) {
            return new OAuth2PasswordGrantAuthenticationProvider(sysUserDetailsServiceAdapter, passwordEncoder,
                oauth2AuthorizationService, oauth2TokenGenerator);
        }
    }

    @Bean
    public JwtTokenService jwtTokenService(WebServerProperties webServerProperties) {
        return new JwtTokenService(webServerProperties.getJwt(), null);
    }

    void configureOauth2(HttpSecurity http, RegisteredClientRepository registeredClientRepository,
        OAuth2AuthorizationService oauth2AuthorizationService,
        OAuth2AuthorizationConsentService oauth2AuthorizationConsentService,
        OAuth2PasswordGrantAuthenticationProvider oauth2PasswordGrantAuthenticationProvider) throws Exception {
        http.with(new OAuth2AuthorizationServerConfigurer(), customizer -> {
            customizer //
                .authorizationEndpoint(new Customizer<OAuth2AuthorizationEndpointConfigurer>() {
                    @Override
                    public void customize(OAuth2AuthorizationEndpointConfigurer oAuth2AuthorizationEndpointConfigurer) {
                        oAuth2AuthorizationEndpointConfigurer.consentPage(API_LOGIN_URL);
                    }
                }) //
                .registeredClientRepository(registeredClientRepository) //
                .authorizationService(oauth2AuthorizationService) //
                .authorizationConsentService(oauth2AuthorizationConsentService) //
                .tokenEndpoint(
                    tokenEndpoint -> tokenEndpoint.errorResponseHandler(CustomAuthenticationFailureHandler.INSTANCE)
                        // .accessTokenResponseHandler()
                        .accessTokenRequestConverter(new OAuth2PasswordGrantAuthenticationConverter())
                        .authenticationProvider(oauth2PasswordGrantAuthenticationProvider));
        });
    }

    /**
     * 配置 Security 过滤链
     * <p>
     * 白名单机制（按优先级）：
     * <ol>
     *   <li>@PermitAll 注解 - 用于业务 API 接口（动态扫描）</li>
     *   <li>system-permit-patterns - 系统级路径（error、docs、actuator）</li>
     *   <li>custom-permit-patterns - 项目自定义公开路径</li>
     * </ol>
     *
     * @param http                          HttpSecurity 配置对象
     * @param dynamicAuthorizationManager   动态权限管理器
     * @param serverProperties              服务器配置属性
     * @param webServerProperties           Web 服务器配置属性
     * @param jwtTokenService               JWT Token 服务
     * @return SecurityFilterChain Security 过滤链
     */
    @SneakyThrows
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http,
        DynamicAuthorizationManager dynamicAuthorizationManager, ServerProperties serverProperties,
        WebServerProperties webServerProperties, JwtTokenService jwtTokenService
    // RegisteredClientRepository registeredClientRepository,
    // OAuth2AuthorizationService oauth2AuthorizationService,
    // OAuth2AuthorizationConsentService oauth2AuthorizationConsentService,
    // OAuth2PasswordGrantAuthenticationProvider oauth2PasswordGrantAuthenticationProvider
    ) {

        HttpStatusEntryPoint authenticationEntryPoint = new HttpStatusEntryPoint(HttpStatus.UNAUTHORIZED);

        // 访问权限
        Multimap<HttpMethod, String> multimap = getPermitAllUrlsFromAnnotations();

        RequestMatcher[] requestMatchers =
            multimap.entries().stream().map((Function<Map.Entry<HttpMethod, String>, RequestMatcher>)entry -> {
                return PathPatternRequestMatcher.pathPattern(entry.getKey(), entry.getValue());
            }).toArray(RequestMatcher[]::new);

        if (!ArrayUtils.isEmpty(requestMatchers)) {
            http.authorizeHttpRequests(
                authorizationManagerRequestMatcherRegistry -> authorizationManagerRequestMatcherRegistry
                    .requestMatchers(requestMatchers).permitAll());
        }

        // 从配置文件获取白名单路径
        List<String> permitPatterns = webServerProperties.getSecurity().getAllPermitPatterns();
        if (!permitPatterns.isEmpty()) {
            http.authorizeHttpRequests(
                authorizationManagerRequestMatcherRegistry -> authorizationManagerRequestMatcherRegistry
                    .requestMatchers(permitPatterns.toArray(new String[0])).permitAll());
        }

        // 设置 URL 安全权限
        http.authorizeHttpRequests(
            authorizationManagerRequestMatcherRegistry -> authorizationManagerRequestMatcherRegistry
                // 必须认证
                .requestMatchers(APP_ANT_PATTERN, ADMIN_ANT_PATTERN).access(dynamicAuthorizationManager).anyRequest()
                .authenticated());

        // oauth2 认证配置
        // configureOauth2(http);

        http
            // 禁用 CSRF 保护
            .csrf(AbstractHttpConfigurer::disable)
            // 禁止 rememberMe
            .rememberMe(AbstractHttpConfigurer::disable)
            // 禁止匿名
            .anonymous(AbstractHttpConfigurer::disable)
            // oauth2 认证配置
            // .authenticationProvider(wechatCodeAuthenticationProvider)
            .authenticationProvider(customDaoAuthenticationProvider)

            .with(new CustomUsernamePasswordAuthenticationConfigurer<>(),
                customizer -> customizer.loginProcessingUrl(API_LOGIN_URL).permitAll()
                    .failureHandler(CustomAuthenticationFailureHandler.INSTANCE)
                    .successHandler(new JwtGenerateTokenAuthenticationSuccessHandler(jwtTokenService, objectMapper)))

            // jwt登录认证
            .addFilterBefore(new JwtAuthenticationFilter(jwtTokenService), CustomAuthenticationFilter.class)

            // 退出设置
            .logout(httpSecurityLogoutConfigurer -> httpSecurityLogoutConfigurer.logoutUrl(API_LOGOUT_URL).permitAll()
                .logoutSuccessHandler(new HttpStatusReturningLogoutSuccessHandler()).invalidateHttpSession(true)
                .clearAuthentication(true).deleteCookies("JSESSIONID", "SESSION"))

            // 未登录返回 401
            .exceptionHandling(httpSecurityExceptionHandlingConfigurer -> httpSecurityExceptionHandlingConfigurer
                .authenticationEntryPoint(authenticationEntryPoint)
                // 禁止访问返回 403
                .accessDeniedHandler(new CustomAccessDeniedHandler()))

            // 会话管理
            .sessionManagement(httpSecuritySessionManagementConfigurer -> httpSecuritySessionManagementConfigurer
                // 不使用会话策略
                .sessionCreationPolicy(SessionCreationPolicy.STATELESS)
            // 会话固定保护
            // .sessionFixation().changeSessionId()
            // 单用户同时登录最大会话数
            // .maximumSessions(1)
            // 单用户达到会话上限时允许登录
            // .maxSessionsPreventsLogin(false)
            // 会话查找
            // .sessionRegistry(new SpringSessionBackedSessionRegistry<>(sessionRepository))
            // 会话过期处理
            // .expiredSessionStrategy(event -> {
            // HttpServletResponse response = event.getResponse();
            // response.setCharacterEncoding(StandardCharsets.UTF_8.name());
            // response.setStatus(HttpStatus.UNAUTHORIZED.value());
            // response.getWriter().print("This session has been expired (possibly due to multiple concurrent "
            // + "logins being attempted as the same user).");
            // response.flushBuffer();
            // })
            );

        return http.build();
    }

    /**
     * 查询标注了 {@link PermitAll} 注解的接口, 后续会将这些接口的权限设置为 {@link PermitAll}
     *
     * @return
     */
    private Multimap<HttpMethod, String> getPermitAllUrlsFromAnnotations() {
        Multimap<HttpMethod, String> result = HashMultimap.create();

        // 通过指定 requestMappingHandlerMapping 避免获取到其他的 HandlerMapping
        RequestMappingHandlerMapping handlerMapping =
            beanFactory.getBean("requestMappingHandlerMapping", RequestMappingHandlerMapping.class);
        // 获得接口对应的 HandlerMethod 集合
        Map<RequestMappingInfo, HandlerMethod> handlerMethodMap = handlerMapping.getHandlerMethods();
        // 获得有 @PermitAll 注解的接口
        for (Map.Entry<RequestMappingInfo, HandlerMethod> entry : handlerMethodMap.entrySet()) {
            HandlerMethod handlerMethod = entry.getValue();
            if (!handlerMethod.hasMethodAnnotation(PermitAll.class)) {
                continue;
            }
            RequestMappingInfo mappingInfo = entry.getKey();
            if (mappingInfo.getPathPatternsCondition() == null && mappingInfo.getPatternsCondition() == null) {
                continue;
            }
            if (mappingInfo.getPathPatternsCondition() != null) {
                Set<String> urls = mappingInfo.getPathPatternsCondition().getPatternValues();
                // 根据请求方法，添加到 result 结果
                // 如果使用 @RequestMapping, 以下因为没有指定 method, 所以会默认为 GET
                Set<RequestMethod> methods = mappingInfo.getMethodsCondition().getMethods();
                if (methods.isEmpty()) {
                    methods = Set.of(RequestMethod.values());
                }
                methods.forEach(requestMethod -> {
                    switch (requestMethod) {
                        case GET -> result.putAll(HttpMethod.GET, urls);
                        case HEAD -> result.putAll(HttpMethod.HEAD, urls);
                        case POST -> result.putAll(HttpMethod.POST, urls);
                        case PUT -> result.putAll(HttpMethod.PUT, urls);
                        case PATCH -> result.putAll(HttpMethod.PATCH, urls);
                        case DELETE -> result.putAll(HttpMethod.DELETE, urls);
                        case OPTIONS -> result.putAll(HttpMethod.OPTIONS, urls);
                        case TRACE -> result.putAll(HttpMethod.TRACE, urls);
                    }
                });
            } else {
                Set<String> urls = mappingInfo.getPatternsCondition().getPatterns();
                // 根据请求方法，添加到 result 结果
                mappingInfo.getMethodsCondition().getMethods().forEach(requestMethod -> {
                    switch (requestMethod) {
                        case GET -> result.putAll(HttpMethod.GET, urls);
                        case HEAD -> result.putAll(HttpMethod.HEAD, urls);
                        case POST -> result.putAll(HttpMethod.POST, urls);
                        case PUT -> result.putAll(HttpMethod.PUT, urls);
                        case PATCH -> result.putAll(HttpMethod.PATCH, urls);
                        case DELETE -> result.putAll(HttpMethod.DELETE, urls);
                        case OPTIONS -> result.putAll(HttpMethod.OPTIONS, urls);
                        case TRACE -> result.putAll(HttpMethod.TRACE, urls);
                    }
                });
            }

        }

        return result;
    }

    @Override
    public void setBeanFactory(BeanFactory beanFactory) throws BeansException {
        this.beanFactory = beanFactory;
    }

    static class CustomUsernamePasswordAuthenticationConfigurer<H extends HttpSecurityBuilder<H>>
        extends AbstractAuthenticationFilterConfigurer<H, CustomUsernamePasswordAuthenticationConfigurer<H>,
            CustomAuthenticationFilter> {

        public CustomUsernamePasswordAuthenticationConfigurer() {
            super(new CustomAuthenticationFilter(), API_LOGIN_URL);
            getAuthenticationFilter().setUsernameParameter("username");
            getAuthenticationFilter().setPasswordParameter("password");
        }

        @Override
        protected RequestMatcher createLoginProcessingUrlMatcher(String loginProcessingUrl) {
            return PathPatternRequestMatcher.pathPattern(HttpMethod.POST, loginProcessingUrl);
        }
    }

    static class CustomAccessDeniedHandler implements AccessDeniedHandler {

        @Override
        public void handle(HttpServletRequest request, HttpServletResponse response,
            AccessDeniedException accessDeniedException) throws IOException, ServletException {
            response.setStatus(HttpStatus.FORBIDDEN.value());
            response.setContentType("application/problem+json");
            response.setCharacterEncoding("UTF-8");

            ProblemDetail problemDetail = ProblemDetail.forStatusAndDetail(HttpStatus.FORBIDDEN,
                StringUtils.isNotBlank(accessDeniedException.getMessage()) ? accessDeniedException.getMessage()
                    : "权限不足");
            problemDetail.setTitle("权限不足");
            problemDetail.setInstance(java.net.URI.create(request.getRequestURI()));

            response.getWriter().write(JacksonUtils.toJson(problemDetail));
            response.flushBuffer();
        }
    }
}
