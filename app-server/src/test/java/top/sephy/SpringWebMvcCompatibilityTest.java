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
package top.sephy;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

class SpringWebMvcCompatibilityTest {

    @Test
    void apiVersionConfigurerIsAvailableOnRuntimeClasspath() {
        assertDoesNotThrow(
            () -> Class.forName("org.springframework.web.servlet.config.annotation.ApiVersionConfigurer"));
    }

    @Test
    void incompatibleSpringCloudMvcAutoConfigurationIsNotOnRuntimeClasspath() {
        assertThrows(ClassNotFoundException.class,
            () -> Class.forName("org.springframework.cloud.autoconfigure.LifecycleMvcEndpointAutoConfiguration"));
    }

    @Test
    void aspectjAnnotationsAreAvailableWhenAspectAutoProxyIsEnabled() {
        assertDoesNotThrow(() -> Class.forName("org.aspectj.lang.annotation.Pointcut"));
    }
}
