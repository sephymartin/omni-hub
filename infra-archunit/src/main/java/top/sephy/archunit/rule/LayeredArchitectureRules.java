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
import static com.tngtech.archunit.library.Architectures.layeredArchitecture;

import com.tngtech.archunit.core.domain.JavaClass;
import com.tngtech.archunit.lang.ArchCondition;
import com.tngtech.archunit.lang.ArchRule;
import com.tngtech.archunit.lang.ConditionEvents;
import com.tngtech.archunit.lang.SimpleConditionEvent;

/**
 * 分层架构规则
 *
 * <p>定义项目的分层架构规则，包括：
 * <ul>
 *   <li>基础分层架构规则（Controller → Manager/Service/Dao）</li>
 *   <li>禁止反向依赖（Dao → Service/Manager/Controller）</li>
 *   <li>禁止跨层依赖（Service → Manager/Controller）</li>
 *   <li>禁止跨层依赖（Manager → Controller）</li>
 *   <li>Command 类只能在 Service 层处理</li>
 * </ul>
 */
public final class LayeredArchitectureRules {

    private LayeredArchitectureRules() {
        throw new UnsupportedOperationException("This is a utility class and cannot be instantiated");
    }

    /**
     * 基础分层架构规则
     *
     * <p>定义了标准的分层架构依赖关系：
     * <ul>
     *   <li>Controller 层：可被任何层访问</li>
     *   <li>Manager 层：只能被 Controller 层访问</li>
     *   <li>Service 层：只能被 Controller 和 Manager 层访问</li>
     *   <li>Dao 层：只能被 Controller、Manager 和 Service 层访问</li>
     * </ul>
     */
    public static final ArchRule LAYERED_ARCHITECTURE_SHOULD_BE_RESPECTED =
        layeredArchitecture().consideringAllDependencies().layer("Controller").definedBy("..controller..")
            .layer("Manager").definedBy("..manager..").layer("Service").definedBy("..service..").layer("Dao")
            .definedBy("..dao..").whereLayer("Controller").mayNotBeAccessedByAnyLayer().whereLayer("Manager")
            .mayOnlyBeAccessedByLayers("Controller").whereLayer("Service")
            .mayOnlyBeAccessedByLayers("Controller", "Manager").whereLayer("Dao")
            .mayOnlyBeAccessedByLayers("Controller", "Manager", "Service")
            .ignoreDependency(isExcludedPackage(), isExcludedPackage()).allowEmptyShould(true)
            .because("分层架构规则：Controller → Manager/Service/Dao，Manager → Service/Dao，Service → Dao");

    /**
     * 禁止 Dao 层依赖 Service 层
     */
    public static final ArchRule DAO_SHOULD_NOT_DEPEND_ON_SERVICE = noClasses().that().resideInAPackage("..dao..").and()
        .areNotAssignableTo(isExcludedClass()).should().dependOnClassesThat().resideInAPackage("..service..")
        .allowEmptyShould(true).because("Dao 层不应该依赖 Service 层");

    /**
     * 禁止 Dao 层依赖 Manager 层
     */
    public static final ArchRule DAO_SHOULD_NOT_DEPEND_ON_MANAGER = noClasses().that().resideInAPackage("..dao..").and()
        .areNotAssignableTo(isExcludedClass()).should().dependOnClassesThat().resideInAPackage("..manager..")
        .allowEmptyShould(true).because("Dao 层不应该依赖 Manager 层");

    /**
     * 禁止 Dao 层依赖 Controller 层
     */
    public static final ArchRule DAO_SHOULD_NOT_DEPEND_ON_CONTROLLER = noClasses().that().resideInAPackage("..dao..")
        .and().areNotAssignableTo(isExcludedClass()).should().dependOnClassesThat().resideInAPackage("..controller..")
        .allowEmptyShould(true).because("Dao 层不应该依赖 Controller 层");

    /**
     * 禁止 Service 层依赖 Manager 层
     */
    public static final ArchRule SERVICE_SHOULD_NOT_DEPEND_ON_MANAGER = noClasses().that()
        .resideInAPackage("..service..").and().areNotAssignableTo(isExcludedClass()).should().dependOnClassesThat()
        .resideInAPackage("..manager..").allowEmptyShould(true).because("Service 层不应该依赖 Manager 层");

    /**
     * 禁止 Service 层依赖 Controller 层
     */
    public static final ArchRule SERVICE_SHOULD_NOT_DEPEND_ON_CONTROLLER = noClasses().that()
        .resideInAPackage("..service..").and().areNotAssignableTo(isExcludedClass()).should().dependOnClassesThat()
        .resideInAPackage("..controller..").allowEmptyShould(true).because("Service 层不应该依赖 Controller 层");

    /**
     * 禁止 Manager 层依赖 Controller 层
     */
    public static final ArchRule MANAGER_SHOULD_NOT_DEPEND_ON_CONTROLLER = noClasses().that()
        .resideInAPackage("..manager..").and().areNotAssignableTo(isExcludedClass()).should().dependOnClassesThat()
        .resideInAPackage("..controller..").allowEmptyShould(true).because("Manager 层不应该依赖 Controller 层");

    /**
     * Command 类只能在 Service 层处理
     *
     * <p>Controller/Manager 调用 Dao 时不能传递 Command 对象
     */
    public static final ArchRule COMMAND_SHOULD_ONLY_BE_HANDLED_BY_SERVICE =
        classes().that().resideInAPackage("..controller..").or().resideInAPackage("..manager..").and()
            .areNotAssignableTo(isExcludedClass()).should(notDirectlyCallDaoWithCommand()).allowEmptyShould(true)
            .because("Command 类应该通过 Service 层处理，不应该直接在 Controller/Manager 中调用 Dao");

    /**
     * 自定义条件：检查是否直接调用 Dao 并传递 Command 参数
     */
    private static ArchCondition<JavaClass> notDirectlyCallDaoWithCommand() {
        return new ArchCondition<JavaClass>("not directly call Dao with Command parameters") {
            @Override
            public void check(JavaClass javaClass, ConditionEvents events) {
                javaClass.getMethodCallsFromSelf().forEach(call -> {
                    JavaClass targetClass = call.getTargetOwner();
                    // 检查是否调用 Dao 层
                    if (targetClass.getPackageName().contains(".dao.")) {
                        // 检查参数是否包含 Command
                        call.getTarget().getRawParameterTypes().forEach(paramType -> {
                            if (isCommandClass(paramType)) {
                                String message = String.format("类 %s 直接调用 Dao 方法 %s 并传递 Command 参数 %s",
                                    javaClass.getName(), call.getTarget().getFullName(), paramType.getName());
                                events.add(SimpleConditionEvent.violated(call, message));
                            }
                        });
                    }
                });
            }
        };
    }

    /**
     * 判断是否为 Command 类
     */
    private static boolean isCommandClass(JavaClass javaClass) {
        return javaClass.getSimpleName().endsWith("Cmd") || javaClass.getPackageName().contains(".cmd.");
    }

    /**
     * 判断是否为排除的包
     */
    private static com.tngtech.archunit.base.DescribedPredicate<JavaClass> isExcludedPackage() {
        return com.tngtech.archunit.base.DescribedPredicate.describe("excluded packages",
            javaClass -> javaClass.getPackageName().contains(".test.")
                || javaClass.getPackageName().contains(".config.") || javaClass.getPackageName().contains(".dto.")
                || javaClass.getPackageName().contains(".vo.") || javaClass.getPackageName().contains(".enums.")
                || javaClass.getPackageName().contains(".enum.") || javaClass.getPackageName().startsWith("java.")
                || javaClass.getPackageName().startsWith("jakarta.")
                || javaClass.getPackageName().startsWith("org.springframework.")
                || javaClass.getPackageName().startsWith("com.baomidou."));
    }

    /**
     * 判断是否为排除的类
     */
    private static com.tngtech.archunit.base.DescribedPredicate<JavaClass> isExcludedClass() {
        return isExcludedPackage();
    }
}
