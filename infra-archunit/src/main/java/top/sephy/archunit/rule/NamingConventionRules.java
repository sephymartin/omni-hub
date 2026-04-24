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
import com.tngtech.archunit.core.domain.JavaModifier;
import com.tngtech.archunit.lang.ArchRule;

/**
 * 命名规约规则
 *
 * <p>定义项目的命名规范，包括：
 * <ul>
 *   <li>Controller 类命名规范</li>
 *   <li>Service 类命名规范</li>
 *   <li>Dao 类命名规范</li>
 *   <li>Entity 类命名规范</li>
 *   <li>Command 类命名规范</li>
 *   <li>Query 类命名规范</li>
 * </ul>
 */
public final class NamingConventionRules {

    /**
     * Controller 类必须以 Controller 结尾
     */
    public static final ArchRule CONTROLLERS_SHOULD_BE_SUFFIXED_WITH_CONTROLLER = classes().that()
        .resideInAPackage("..controller..").and().areNotInterfaces().and().areNotEnums().and().areTopLevelClasses()
        .should().haveSimpleNameEndingWith("Controller").because("Controller 类必须以 Controller 结尾");

    /**
     * 以 Controller 结尾的类必须位于 controller 包中
     */
    public static final ArchRule CONTROLLER_SUFFIX_SHOULD_BE_IN_CONTROLLER_PACKAGE =
        classes().that().haveSimpleNameEndingWith("Controller").and().areNotInterfaces().and().areTopLevelClasses()
            .should().resideInAPackage("..controller..").because("以 Controller 结尾的类必须位于 controller 包中");

    /**
     * Service 类必须以 Service 或 ServiceImpl 结尾
     */
    public static final ArchRule SERVICES_SHOULD_BE_SUFFIXED_CORRECTLY =
        classes().that().resideInAPackage("..service..").and().areNotInterfaces().and().areNotEnums().and()
            .areTopLevelClasses().should().haveSimpleNameEndingWith("Service").orShould()
            .haveSimpleNameEndingWith("ServiceImpl").because("Service 类必须以 Service 或 ServiceImpl 结尾");

    /**
     * 以 Service 或 ServiceImpl 结尾的类必须位于 service 包中
     */
    public static final ArchRule SERVICE_SUFFIX_SHOULD_BE_IN_SERVICE_PACKAGE =
        classes().that().haveSimpleNameEndingWith("Service").or().haveSimpleNameEndingWith("ServiceImpl").and()
            .areNotInterfaces().and().areTopLevelClasses().should().resideInAPackage("..service..")
            .because("以 Service 或 ServiceImpl 结尾的类必须位于 service 包中");

    /**
     * Dao 类必须以 Dao 结尾
     */
    public static final ArchRule DAOS_SHOULD_BE_SUFFIXED_WITH_DAO =
        classes().that().resideInAPackage("..dao..").and().areInterfaces().and().areTopLevelClasses().should()
            .haveSimpleNameEndingWith("Dao").because("Dao 接口必须以 Dao 结尾");

    /**
     * 禁止 Dao 类以 Mapper 结尾
     */
    public static final ArchRule DAOS_SHOULD_NOT_BE_SUFFIXED_WITH_MAPPER =
        noClasses().that().resideInAPackage("..dao..").and().areInterfaces().should().haveSimpleNameEndingWith("Mapper")
            .because("Dao 接口应该以 Dao 结尾，而不是 Mapper");

    /**
     * 以 Dao 结尾的接口必须位于 dao 包中
     */
    public static final ArchRule DAO_SUFFIX_SHOULD_BE_IN_DAO_PACKAGE =
        classes().that().haveSimpleNameEndingWith("Dao").and().areInterfaces().and().areTopLevelClasses().should()
            .resideInAPackage("..dao..").because("以 Dao 结尾的接口必须位于 dao 包中");

    /**
     * Entity 类必须以 DO 结尾
     */
    public static final ArchRule ENTITIES_SHOULD_BE_SUFFIXED_WITH_DO =
        classes().that().resideInAPackage("..entity..").and().areNotInterfaces().and().areNotEnums().and()
            .areTopLevelClasses().and().doNotHaveModifier(JavaModifier.ABSTRACT)
            .and(com.tngtech.archunit.base.DescribedPredicate.not(isAbstractBaseEntity())).should()
            .haveSimpleNameEndingWith("DO").because("Entity 类必须以 DO 结尾");

    /**
     * 以 DO 结尾的类必须位于 entity 包中
     */
    public static final ArchRule DO_SUFFIX_SHOULD_BE_IN_ENTITY_PACKAGE =
        classes().that().haveSimpleNameEndingWith("DO").and().areNotInterfaces().and().areTopLevelClasses().should()
            .resideInAPackage("..entity..").because("以 DO 结尾的类必须位于 entity 包中");

    /**
     * Command 类必须以 Cmd 结尾
     */
    public static final ArchRule COMMANDS_SHOULD_BE_SUFFIXED_WITH_CMD =
        classes().that().resideInAPackage("..cmd..").and().areNotInterfaces().and().areNotEnums().and()
            .areTopLevelClasses().should().haveSimpleNameEndingWith("Cmd").because("Command 类必须以 Cmd 结尾");

    /**
     * 以 Cmd 结尾的类必须位于 cmd 包中
     */
    public static final ArchRule CMD_SUFFIX_SHOULD_BE_IN_CMD_PACKAGE =
        classes().that().haveSimpleNameEndingWith("Cmd").and().areNotInterfaces().and().areTopLevelClasses().should()
            .resideInAPackage("..cmd..").because("以 Cmd 结尾的类必须位于 cmd 包中");

    /**
     * Query 类必须以 Query 结尾
     */
    public static final ArchRule QUERIES_SHOULD_BE_SUFFIXED_WITH_QUERY =
        classes().that().resideInAPackage("..query..").and().areNotInterfaces().and().areNotEnums().and()
            .areTopLevelClasses().should().haveSimpleNameEndingWith("Query").because("Query 类必须以 Query 结尾");

    /**
     * 以 Query 结尾的类必须位于 query 包中
     */
    public static final ArchRule QUERY_SUFFIX_SHOULD_BE_IN_QUERY_PACKAGE =
        classes().that().haveSimpleNameEndingWith("Query").and().areNotInterfaces().and().areTopLevelClasses().should()
            .resideInAPackage("..query..").because("以 Query 结尾的类必须位于 query 包中");

    /**
     * 判断是否为抽象基类（排除基类本身）
     */
    private static com.tngtech.archunit.base.DescribedPredicate<JavaClass> isAbstractBaseEntity() {
        return com.tngtech.archunit.base.DescribedPredicate.describe("abstract base entity",
            javaClass -> javaClass.getName().contains("AbstractBaseEntity")
                || javaClass.getName().contains("AbstractAuditableEntity")
                || javaClass.getName().contains("AbstractTenantBaseEntity")
                || javaClass.getName().contains("AbstractTenantAuditableEntity"));
    }
}
