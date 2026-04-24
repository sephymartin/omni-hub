/*
 * Copyright 2022-2025 sephy.top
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
package top.sephy.archunit.rule;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.fields;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noFields;

import com.tngtech.archunit.core.domain.JavaClass;
import com.tngtech.archunit.lang.ArchRule;

/**
 * 依赖注入规范规则
 *
 * <p>定义依赖注入的使用规范，包括：
 * <ul>
 *   <li>禁止使用 @Autowired 字段注入</li>
 *   <li>禁止使用 @Resource 字段注入</li>
 *   <li>Service/Controller 类应使用 @RequiredArgsConstructor + final 字段</li>
 *   <li>禁止 Service 注入 IService</li>
 * </ul>
 */
public final class DependencyInjectionRules {

    /**
     * 禁止使用 @Autowired 进行字段注入
     */
    public static final ArchRule SHOULD_NOT_USE_AUTOWIRED_FIELD_INJECTION = noFields().that().areDeclaredInClassesThat()
        .resideInAPackage("top.sephy..").and().areDeclaredInClassesThat().areNotAssignableTo(isExcludedJavaClass())
        .should().beAnnotatedWith("org.springframework.beans.factory.annotation.Autowired")
        .because("应该使用构造函数注入（@RequiredArgsConstructor + final 字段），而不是 @Autowired 字段注入");

    /**
     * 禁止使用 @Resource 进行字段注入
     */
    public static final ArchRule SHOULD_NOT_USE_RESOURCE_FIELD_INJECTION =
        noFields().that().areDeclaredInClassesThat().resideInAPackage("top.sephy..").and().areDeclaredInClassesThat()
            .areNotAssignableTo(isExcludedJavaClass()).should().beAnnotatedWith("jakarta.annotation.Resource")
            .because("应该使用构造函数注入（@RequiredArgsConstructor + final 字段），而不是 @Resource 字段注入");

    /**
     * Service 和 Controller 类的依赖字段应该是 final
     */
    public static final ArchRule SERVICE_AND_CONTROLLER_DEPENDENCIES_SHOULD_BE_FINAL =
        fields().that().areDeclaredInClassesThat().resideInAPackage("..service..").or().areDeclaredInClassesThat()
            .resideInAPackage("..controller..").and().areDeclaredInClassesThat().areNotInterfaces().and()
            .areDeclaredInClassesThat().areNotEnums().and().areNotStatic().and().haveRawType(isDependencyType())
            .should().beFinal().because("Service 和 Controller 的依赖字段应该声明为 final，配合 @RequiredArgsConstructor 使用");

    /**
     * 禁止 Service 注入 MyBatis-Plus 的 IService
     */
    public static final ArchRule SERVICE_SHOULD_NOT_INJECT_ISERVICE =
        noFields().that().areDeclaredInClassesThat().resideInAPackage("..service..").should()
            .haveRawType(com.tngtech.archunit.base.DescribedPredicate.describe("IService type",
                javaClass -> javaClass.getName().startsWith("com.baomidou.mybatisplus.extension.service.IService")))
            .because("Service 不应该注入 IService，应该直接注入 Dao");

    /**
     * 判断是否为依赖类型（Service、Dao、Manager、Component 等）
     */
    private static com.tngtech.archunit.base.DescribedPredicate<com.tngtech.archunit.core.domain.JavaClass>
        isDependencyType() {
        return com.tngtech.archunit.base.DescribedPredicate.describe("dependency type", javaClass -> {
            String name = javaClass.getName();
            return name.contains(".service.") || name.contains(".dao.") || name.contains(".manager.")
                || name.contains(".component.") || javaClass.isAnnotatedWith("org.springframework.stereotype.Service")
                || javaClass.isAnnotatedWith("org.springframework.stereotype.Component")
                || javaClass.isAnnotatedWith("org.springframework.stereotype.Repository");
        });
    }

    /**
     * 判断是否为排除的类（配置类、测试类等）
     */
    private static com.tngtech.archunit.base.DescribedPredicate<JavaClass> isExcludedJavaClass() {
        return com.tngtech.archunit.base.DescribedPredicate.describe("excluded class",
            javaClass -> javaClass.getName().contains(".test.") || javaClass.getName().contains(".config.")
                || javaClass.getName().contains(".dto.") || javaClass.getName().contains(".vo.")
                || javaClass.getName().contains(".enums.") || javaClass.getName().contains(".enum."));
    }
}
