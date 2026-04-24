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

import java.math.BigDecimal;
import java.time.LocalDateTime;

import org.springframework.beans.factory.ObjectProvider;
import org.springframework.boot.jackson2.autoconfigure.Jackson2ObjectMapperBuilderCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.convert.support.DefaultConversionService;

import com.fasterxml.jackson.databind.ser.SerializerFactory;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;

import top.sephy.infra.jackson.CustomPOJOSerializerModifier;
import top.sephy.infra.jackson.deser.CustomLocalDateTimeDeserializer;
import top.sephy.infra.jackson.deser.JsoupXssDeserializer;
import top.sephy.infra.jackson.ser.CustomBigDecimalSerializer;
import top.sephy.infra.jackson.ser.CustomLocalDateTimeSerializer;
import top.sephy.infra.option.CompositeCachedDictEntryProvider;

@Configuration(proxyBeanMethods = false)
public class JacksonConfig {

    @Bean
    public Jackson2ObjectMapperBuilderCustomizer
        jackson2ObjectMapperBuilderCustomizer(ObjectProvider<CompositeCachedDictEntryProvider> objectProvider) {
        return jacksonObjectMapperBuilder -> {
            jacksonObjectMapperBuilder.serializerByType(Long.class, ToStringSerializer.instance);
            jacksonObjectMapperBuilder.serializerByType(Long.TYPE, ToStringSerializer.instance);
            jacksonObjectMapperBuilder.serializerByType(LocalDateTime.class, CustomLocalDateTimeSerializer.INSTANCE);
            jacksonObjectMapperBuilder.deserializerByType(LocalDateTime.class,
                CustomLocalDateTimeDeserializer.INSTANCE);
            jacksonObjectMapperBuilder.serializerByType(BigDecimal.class, CustomBigDecimalSerializer.INSTANCE);
            jacksonObjectMapperBuilder.deserializerByType(String.class, JsoupXssDeserializer.INSTANCE);
            jacksonObjectMapperBuilder.postConfigurer(objectMapper -> {
                SerializerFactory serializerFactory =
                    objectMapper.getSerializerFactory().withSerializerModifier(new CustomPOJOSerializerModifier(
                        objectProvider.getObject(), DefaultConversionService.getSharedInstance()));
                objectMapper.setSerializerFactory(serializerFactory);
            });
        };
    }
}
