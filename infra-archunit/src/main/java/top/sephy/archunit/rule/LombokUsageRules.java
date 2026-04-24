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

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.classes;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;

import com.tngtech.archunit.core.domain.JavaClass;
import com.tngtech.archunit.lang.ArchCondition;
import com.tngtech.archunit.lang.ArchRule;
import com.tngtech.archunit.lang.ConditionEvents;
import com.tngtech.archunit.lang.SimpleConditionEvent;

/**
 * Lombok 使用规范规则
 *
 * <p>定义 Lombok 注解的使用规范，包括：
 * <ul>
 *   <li>DO 实体类：必须使用 @Data</li>
 *   <li>DTO 类：使用 @Data + @NoArgsConstructor + @AllArgsConstructor</li>
 *   <li>Service 实现类：使用 @Slf4j + @RequiredArgsConstructor</li>
 *   <li>Controller 类：使用 @RequiredArgsConstructor</li>
 *   <li>禁止 @Builder + @NoArgsConstructor + @AllArgsConstructor 组合</li>
 * </ul>
 */
public final class LombokUsageRules {

    /**
     * DO 实体类必须使用 @Data 注解
     */
    public static final ArchRule ENTITY_CLASSES_SHOULD_BE_ANNOTATED_WITH_DATA =
        classes().that().resideInAPackage("..entity..").and().haveSimpleNameEndingWith("DO").and().areNotInterfaces()
            .and().areTopLevelClasses().should().beAnnotatedWith("lombok.Data").because("DO 实体类必须使用 @Data 注解");

    /**
     * DTO 类应该使用 @Data 注解
     */
    public static final ArchRule DTO_CLASSES_SHOULD_BE_ANNOTATED_WITH_DATA =
        classes().that().resideInAPackage("..dto..").and().areNotInterfaces().and().areNotEnums().and()
            .areTopLevelClasses().should().beAnnotatedWith("lombok.Data").because("DTO 类应该使用 @Data 注解");

    /**
     * Service 实现类应该使用 @RequiredArgsConstructor
     */
    public static final ArchRule SERVICE_IMPL_SHOULD_USE_REQUIRED_ARGS_CONSTRUCTOR = classes().that()
        .resideInAPackage("..service..").and().haveSimpleNameEndingWith("ServiceImpl").and().areNotInterfaces().should()
        .beAnnotatedWith("lombok.RequiredArgsConstructor").because("Service 实现类应该使用 @RequiredArgsConstructor 进行构造函数注入");

    /**
     * Controller 类应该使用 @RequiredArgsConstructor
     */
    public static final ArchRule CONTROLLERS_SHOULD_USE_REQUIRED_ARGS_CONSTRUCTOR =
        classes().that().resideInAPackage("..controller..").and().haveSimpleNameEndingWith("Controller").and()
            .areNotInterfaces().should().beAnnotatedWith("lombok.RequiredArgsConstructor")
            .because("Controller 类应该使用 @RequiredArgsConstructor 进行构造函数注入");

    /**
     * 禁止 @Builder + @NoArgsConstructor + @AllArgsConstructor 的冗余组合
     */
    public static final ArchRule SHOULD_NOT_USE_BUILDER_WITH_ALL_CONSTRUCTORS = noClasses()
        .should(haveBuilderWithAllConstructors()).because("@Builder 与 @NoArgsConstructor + @AllArgsConstructor 组合是冗余的");

    /**
     * Service 实现类应该使用 @Slf4j 注解
     */
    public static final ArchRule SERVICE_IMPL_SHOULD_USE_SLF4J = classes().that().resideInAPackage("..service..").and()
        .haveSimpleNameEndingWith("ServiceImpl").and().areNotInterfaces().should()
        .beAnnotatedWith("lombok.extern.slf4j.Slf4j").because("Service 实现类应该使用 @Slf4j 注解进行日志记录");

    /**
     * 检查 DTO 类是否正确使用构造函数注解
     * DTO 类通常需要 @NoArgsConstructor 和 @AllArgsConstructor
     */
    public static final ArchRule DTO_CLASSES_SHOULD_HAVE_CONSTRUCTORS =
        classes().that().resideInAPackage("..dto..").and().areNotInterfaces().and().areNotEnums().and()
            .areTopLevelClasses().and().areNotAnnotatedWith("lombok.Builder").should(haveNoArgsAndAllArgsConstructors())
            .because("DTO 类应该使用 @NoArgsConstructor 和 @AllArgsConstructor");

    /**
     * 自定义条件：检查是否同时使用了 @Builder、@NoArgsConstructor 和 @AllArgsConstructor
     */
    private static ArchCondition<JavaClass> haveBuilderWithAllConstructors() {
        return new ArchCondition<JavaClass>("have @Builder with @NoArgsConstructor and @AllArgsConstructor") {
            @Override
            public void check(JavaClass javaClass, ConditionEvents events) {
                boolean hasBuilder = javaClass.isAnnotatedWith("lombok.Builder");
                boolean hasNoArgs = javaClass.isAnnotatedWith("lombok.NoArgsConstructor");
                boolean hasAllArgs = javaClass.isAnnotatedWith("lombok.AllArgsConstructor");

                if (hasBuilder && hasNoArgs && hasAllArgs) {
                    String message = String.format(
                        "类 %s 同时使用了 @Builder、@NoArgsConstructor 和 @AllArgsConstructor，这是冗余的组合", javaClass.getName());
                    events.add(SimpleConditionEvent.violated(javaClass, message));
                }
            }
        };
    }

    /**
     * 自定义条件：检查是否同时拥有 @NoArgsConstructor 和 @AllArgsConstructor
     */
    private static ArchCondition<JavaClass> haveNoArgsAndAllArgsConstructors() {
        return new ArchCondition<JavaClass>("have @NoArgsConstructor and @AllArgsConstructor") {
            @Override
            public void check(JavaClass javaClass, ConditionEvents events) {
                boolean hasNoArgs = javaClass.isAnnotatedWith("lombok.NoArgsConstructor");
                boolean hasAllArgs = javaClass.isAnnotatedWith("lombok.AllArgsConstructor");

                if (!hasNoArgs || !hasAllArgs) {
                    String message = String.format(
                        "DTO 类 %s 应该同时使用 @NoArgsConstructor 和 @AllArgsConstructor (当前: NoArgs=%s, AllArgs=%s)",
                        javaClass.getName(), hasNoArgs, hasAllArgs);
                    events.add(SimpleConditionEvent.violated(javaClass, message));
                }
            }
        };
    }
}
