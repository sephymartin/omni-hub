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

// @EnableConfigurationProperties()
// @Configuration(proxyBeanMethods = false)
public class ESConfig {
    // public class ESConfig extends ElasticsearchConfiguration {

    // @Resource
    // ElasticsearchProperties properties;
    //
    // @Value("${spring.elasticsearch.use-ssl:false}")
    // private boolean useSSL = false;
    //
    // @SneakyThrows
    // @Override
    // public ClientConfiguration clientConfiguration() {
    //
    // List<String> uris = properties.getUris();
    // String[] connectUris = uris.toArray(new String[0]);
    //
    // ClientConfiguration.MaybeSecureClientConfigurationBuilder secureClientConfigurationBuilder =
    // ClientConfiguration.builder().connectedTo(connectUris);
    //
    // // 检测是否使用https
    // if (useSSL) {
    // secureClientConfigurationBuilder.usingSsl(
    // new SSLContextBuilder().loadTrustMaterial(null, TrustAllStrategy.INSTANCE).build(),
    // NoopHostnameVerifier.INSTANCE);
    // }
    //
    // secureClientConfigurationBuilder.withBasicAuth(properties.getUsername(), properties.getPassword())
    // .withSocketTimeout(properties.getSocketTimeout())
    // .withClientConfigurer(ElasticsearchClients.ElasticsearchRestClientConfigurationCallback
    // .from(new Function<RestClientBuilder, RestClientBuilder>() {
    // @Override
    // public RestClientBuilder apply(RestClientBuilder restClientBuilder) {
    // return restClientBuilder;
    // }
    // }))
    // .withConnectTimeout(properties.getConnectionTimeout());
    //
    // return secureClientConfigurationBuilder.build();
    // }
}
