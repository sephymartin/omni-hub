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
 * MyBatis-Plus 使用规范规则
 *
 * <p>定义 MyBatis-Plus 的使用规范，包括：
 * <ul>
 *   <li>Dao 接口必须继承 CustomBaseMapper 或 BaseMapper</li>
 *   <li>实体类必须继承指定基类（AbstractBaseEntity、AbstractAuditableEntity 等）</li>
 *   <li>实体类必须使用 @TableName 注解</li>
 *   <li>禁止使用 IService 和 ServiceImpl（com.baomidou.mybatisplus.extension.service 包）</li>
 * </ul>
 */
public final class MyBatisPlusUsageRules {

    /**
     * Dao 接口必须继承 CustomBaseMapper 或 BaseMapper
     */
    public static final ArchRule DAO_INTERFACES_SHOULD_EXTEND_BASE_MAPPER =
        classes().that().resideInAPackage("..dao..").and().areInterfaces().and().haveSimpleNameEndingWith("Dao")
            .should(extendCustomBaseMapperOrBaseMapper()).because("Dao 接口必须继承 CustomBaseMapper 或 BaseMapper");

    /**
     * 实体类必须继承指定的基类
     */
    public static final ArchRule ENTITY_CLASSES_SHOULD_EXTEND_BASE_ENTITY = classes().that()
        .resideInAPackage("..entity..").and().haveSimpleNameEndingWith("DO").and().areNotInterfaces().and()
        .areTopLevelClasses().should(extendAbstractBaseEntity()).because(
            "实体类必须继承 AbstractBaseEntity、AbstractAuditableEntity、AbstractTenantBaseEntity 或 AbstractTenantAuditableEntity");

    /**
     * 实体类必须使用 @TableName 注解
     */
    public static final ArchRule ENTITY_CLASSES_SHOULD_HAVE_TABLE_NAME = classes().that().resideInAPackage("..entity..")
        .and().haveSimpleNameEndingWith("DO").and().areNotInterfaces().and().areTopLevelClasses().should()
        .beAnnotatedWith("com.baomidou.mybatisplus.annotation.TableName").because("实体类必须使用 @TableName 注解指定表名");

    /**
     * 禁止使用 MyBatis-Plus 的 IService
     */
    public static final ArchRule SHOULD_NOT_USE_MYBATIS_PLUS_ISERVICE =
        noClasses().should().dependOnClassesThat().resideInAPackage("com.baomidou.mybatisplus.extension.service..")
            .because("禁止使用 MyBatis-Plus 的 IService 和 ServiceImpl，Service 应该直接注入 Dao");

    /**
     * 禁止 Service 类实现 IService 接口
     */
    public static final ArchRule SERVICE_SHOULD_NOT_IMPLEMENT_ISERVICE =
        noClasses().that().resideInAPackage("..service..").should()
            .implement("com.baomidou.mybatisplus.extension.service.IService").because("Service 类不应该实现 IService 接口");

    /**
     * 禁止 Service 类继承 ServiceImpl
     */
    public static final ArchRule SERVICE_SHOULD_NOT_EXTEND_SERVICE_IMPL =
        noClasses().that().resideInAPackage("..service..").should()
            .beAssignableTo("com.baomidou.mybatisplus.extension.service.impl.ServiceImpl")
            .because("Service 类不应该继承 ServiceImpl");

    /**
     * 自定义条件：检查是否继承 CustomBaseMapper 或 BaseMapper
     */
    private static ArchCondition<JavaClass> extendCustomBaseMapperOrBaseMapper() {
        return new ArchCondition<JavaClass>("extend CustomBaseMapper or BaseMapper") {
            @Override
            public void check(JavaClass javaClass, ConditionEvents events) {
                boolean extendsCustomBaseMapper = javaClass.getAllRawInterfaces().stream()
                    .anyMatch(i -> "top.sephy.infra.mybatis.plus.CustomBaseMapper".equals(i.getName()));

                boolean extendsBaseMapper = javaClass.getAllRawInterfaces().stream()
                    .anyMatch(i -> "com.baomidou.mybatisplus.core.mapper.BaseMapper".equals(i.getName()));

                if (!extendsCustomBaseMapper && !extendsBaseMapper) {
                    String message = String.format("Dao 接口 %s 必须继承 CustomBaseMapper 或 BaseMapper", javaClass.getName());
                    events.add(SimpleConditionEvent.violated(javaClass, message));
                }
            }
        };
    }

    /**
     * 自定义条件：检查是否继承 AbstractBaseEntity 相关基类
     */
    private static ArchCondition<JavaClass> extendAbstractBaseEntity() {
        return new ArchCondition<JavaClass>("extend AbstractBaseEntity or its subclasses") {
            @Override
            public void check(JavaClass javaClass, ConditionEvents events) {
                boolean extendsBaseEntity = false;

                JavaClass currentClass = javaClass;
                while (currentClass.getSuperclass().isPresent()) {
                    com.tngtech.archunit.core.domain.JavaType superType = currentClass.getSuperclass().get();
                    String superClassName = superType.getName();

                    if ("top.sephy.infra.entity.AbstractBaseEntity".equals(superClassName)
                        || "top.sephy.infra.entity.AbstractAuditableEntity".equals(superClassName)
                        || "top.sephy.infra.entity.AbstractTenantBaseEntity".equals(superClassName)
                        || "top.sephy.infra.entity.AbstractTenantAuditableEntity".equals(superClassName)) {
                        extendsBaseEntity = true;
                        break;
                    }

                    // 尝试获取父类的 JavaClass
                    if (superType instanceof JavaClass) {
                        currentClass = (JavaClass)superType;
                    } else {
                        break;
                    }
                }

                if (!extendsBaseEntity) {
                    String message = String.format(
                        "实体类 %s 必须继承 AbstractBaseEntity、AbstractAuditableEntity、AbstractTenantBaseEntity 或 AbstractTenantAuditableEntity",
                        javaClass.getName());
                    events.add(SimpleConditionEvent.violated(javaClass, message));
                }
            }
        };
    }
}
