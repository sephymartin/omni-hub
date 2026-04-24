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

import java.time.Duration;

import org.redisson.Redisson;
import org.redisson.api.RedissonClient;
import org.redisson.codec.JsonJackson3Codec;
import org.redisson.config.Config;
import org.redisson.config.NameMapper;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.boot.task.ThreadPoolTaskExecutorBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.connection.stream.ObjectRecord;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.serializer.GenericJacksonJsonRedisSerializer;
import org.springframework.data.redis.serializer.RedisSerializer;
import org.springframework.data.redis.serializer.StringRedisSerializer;
import org.springframework.data.redis.stream.CustomDefaultStreamMessageListenerContainer;
import org.springframework.data.redis.stream.StreamListenerErrorHandler;
import org.springframework.data.redis.stream.StreamMessageListenerContainer;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

import lombok.Data;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import tools.jackson.databind.ObjectMapper;
import top.sephy.infra.redis.stream.DQLStreamListenerErrorHandler;
import top.sephy.infra.redis.stream.RedisStreamListenerAnnotationBeanPostProcessor;
import top.sephy.infra.redis.stream.RedisStreamMessageSender;
import top.sephy.infra.redis.stream.RedisStreamObject;

@EnableConfigurationProperties(RedisConfig.AppRedisConfig.class)
@RequiredArgsConstructor
@Configuration(proxyBeanMethods = false)
public class RedisConfig {

    private final AppRedisConfig appRedisConfig;

    /**
     * spring-session 会话序列化
     * 
     * @param objectMapper
     * @return
     */
    @Bean
    public GenericJacksonJsonRedisSerializer springSessionDefaultRedisSerializer(ObjectMapper objectMapper) {
        return new GenericJacksonJsonRedisSerializer(objectMapper);
    }

    @Bean
    public RedisTemplate<String, Object> redisTemplate(RedisConnectionFactory redisConnectionFactory) {
        RedisTemplate<String, Object> template = new RedisTemplate<String, Object>();
        template.setConnectionFactory(redisConnectionFactory);
        template.setDefaultSerializer(RedisSerializer.string());
        template.setKeySerializer(RedisSerializer.string());
        template.setValueSerializer(RedisSerializer.json());
        template.setHashKeySerializer(RedisSerializer.string());
        template.setHashValueSerializer(RedisSerializer.json());
        return template;
    }

    @Configuration(proxyBeanMethods = false)
    public class RedisStreamConfig {

        @Bean
        public RedisStreamMessageSender redisStreamMessageSender(StringRedisTemplate stringRedisTemplate) {
            return new RedisStreamMessageSender(stringRedisTemplate);
        }

        @Bean
        public ThreadPoolTaskExecutor redisStreamListenerTaskExecutor() {
            ThreadPoolTaskExecutorBuilder taskExecutorBuilder = new ThreadPoolTaskExecutorBuilder();
            return taskExecutorBuilder.corePoolSize(1).maxPoolSize(10).queueCapacity(1000).awaitTermination(true)
                .threadNamePrefix("redis-stream-listener").build();
        }

        @Bean
        public RedissonClient redissonClient(ObjectMapper objectMapper,
            @Value("${spring.redis.redisson.config}") String redissonConfig) throws Exception {
            Config configuration = Config.fromYAML(redissonConfig);
            customize(configuration, objectMapper);
            return Redisson.create(configuration);
        }

        private void customize(Config configuration, ObjectMapper objectMapper) {
            NameMapper nameMapper = new CustomNameMapper(appRedisConfig.getKeyPrefix());

            if (configuration.isClusterConfig()) {
                configuration.useClusterServers().setNameMapper(nameMapper);
            } else if (configuration.isSentinelConfig()) {
                configuration.useSentinelServers().setNameMapper(nameMapper);
            } else {
                configuration.useSingleServer().setNameMapper(nameMapper);
            }
            // 使用 json 序列化
            configuration.setCodec(new JsonJackson3Codec(objectMapper, true));
        }

        @Bean
        public StreamListenerErrorHandler defaultDLQErrorHandler(StringRedisTemplate stringRedisTemplate) {
            return new DQLStreamListenerErrorHandler(stringRedisTemplate);
        }

        /**
         * redis stream 监听容器
         *
         * @param redisConnectionFactory
         * @param redisStreamListenerTaskExecutor
         * @return
         */
        @Bean(initMethod = "start", destroyMethod = "stop")
        public StreamMessageListenerContainer<String, ObjectRecord<String, RedisStreamObject>>
            streamMessageListenerContainer(RedisConnectionFactory redisConnectionFactory,
                @Qualifier("redisStreamListenerTaskExecutor") ThreadPoolTaskExecutor redisStreamListenerTaskExecutor,
                StreamListenerErrorHandler streamListenerErrorHandler) {

            StreamMessageListenerContainer.StreamMessageListenerContainerOptions<String,
                ObjectRecord<String, RedisStreamObject>> options =
                    StreamMessageListenerContainer.StreamMessageListenerContainerOptions.builder()
                        // key 为 string value 为 Object
                        .hashKeySerializer(StringRedisSerializer.UTF_8)
                        // 一次性最多拉取多少条消息
                        .batchSize(100)
                        // 执行消息轮询的执行器
                        .executor(redisStreamListenerTaskExecutor)
                        // 超时时间，设置为0，表示不超时（超时后会抛出异常）
                        .pollTimeout(Duration.ofSeconds(5L))
                        // objectMapper 与 targetType 配合使用
                        // .objectMapper(hashMapper)
                        .targetType(RedisStreamObject.class)
                        //
                        .build();

            return new CustomDefaultStreamMessageListenerContainer<>(redisConnectionFactory, options,
                streamListenerErrorHandler);
        }

        @Bean
        public RedisStreamListenerAnnotationBeanPostProcessor redisStreamListenerAnnotationBeanPostProcessor(
            RedisTemplate<String, Object> redisTemplate, StreamMessageListenerContainer<String,
                ObjectRecord<String, RedisStreamObject>> streamMessageListenerContainer) {
            return new RedisStreamListenerAnnotationBeanPostProcessor(redisTemplate, streamMessageListenerContainer);
        }
    }

    @Data
    @ConfigurationProperties(prefix = "app.redis")
    static class AppRedisConfig {

        private String keyPrefix = "app";
    }

    static class CustomNameMapper implements NameMapper {

        public static final String DEFAULT_NAMESPACE_DELIMITER = ":";

        private final String keyPrefix;
        private final String namespaceDelimiter;
        private final int keyPrefixLength;

        public CustomNameMapper(@NonNull String keyPrefix) {
            this(keyPrefix, DEFAULT_NAMESPACE_DELIMITER);
        }

        public CustomNameMapper(@NonNull String keyPrefix, @NonNull String namespaceDelimiter) {
            this.keyPrefix = keyPrefix;
            this.namespaceDelimiter = namespaceDelimiter;
            this.keyPrefixLength = keyPrefix.length() + namespaceDelimiter.length();
        }

        @Override
        public String map(String name) {
            if (name.startsWith(keyPrefix + namespaceDelimiter)) {
                return name;
            }
            return keyPrefix + namespaceDelimiter + name;
        }

        @Override
        public String unmap(String name) {
            return name.substring(keyPrefixLength);
        }
    }
}
