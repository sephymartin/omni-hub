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
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.methods;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;

import com.tngtech.archunit.core.domain.JavaClass;
import com.tngtech.archunit.core.domain.JavaModifier;
import com.tngtech.archunit.lang.ArchCondition;
import com.tngtech.archunit.lang.ArchRule;
import com.tngtech.archunit.lang.ConditionEvents;
import com.tngtech.archunit.lang.SimpleConditionEvent;

/**
 * Utils 类规约规则
 *
 * <p>定义 Utils 工具类的规范，包括：
 * <ul>
 *   <li>Utils 类识别：类名以 Utils/Util 结尾，或位于 ..util../..utils.. 包</li>
 *   <li>禁止 Spring 组件注解（@Component、@Service 等）</li>
 *   <li>方法必须是 public static</li>
 *   <li>类必须是 final 或 abstract</li>
 *   <li>必须有私有构造函数</li>
 * </ul>
 */
public final class UtilsClassRules {

    /**
     * Utils 类不应该被 Spring 管理（禁止 @Component 等注解）
     */
    public static final ArchRule UTILS_CLASSES_SHOULD_NOT_BE_SPRING_COMPONENTS =
        noClasses().that(isUtilsClass()).should().beAnnotatedWith("org.springframework.stereotype.Component").orShould()
            .beAnnotatedWith("org.springframework.stereotype.Service").orShould()
            .beAnnotatedWith("org.springframework.stereotype.Repository").because("Utils 类应该是纯静态工具类，不应该被 Spring 管理");

    /**
     * Utils 类必须是 final 或 abstract
     */
    public static final ArchRule UTILS_CLASSES_SHOULD_BE_FINAL_OR_ABSTRACT =
        classes().that(isUtilsClass()).and().areTopLevelClasses().should().bePublic().andShould(beFinalOrAbstract())
            .because("Utils 类必须是 final（不可继承）或 abstract（抽象工具类）");

    /**
     * Utils 类的方法必须是 public static
     */
    public static final ArchRule UTILS_CLASS_METHODS_SHOULD_BE_PUBLIC_STATIC =
        methods().that().areDeclaredInClassesThat(isUtilsClass()).and().areNotPrivate()
            .and(com.tngtech.archunit.base.DescribedPredicate.describe("not constructor",
                method -> !"<init>".equals(method.getName())))
            .should().bePublic().andShould().beStatic().because("Utils 类的方法必须是 public static");

    /**
     * Utils 类应该有私有构造函数
     */
    public static final ArchRule UTILS_CLASSES_SHOULD_HAVE_PRIVATE_CONSTRUCTOR =
        classes().that(isUtilsClass()).and().areTopLevelClasses().and().doNotHaveModifier(JavaModifier.ABSTRACT)
            .should(haveOnlyPrivateConstructors()).because("Utils 类应该有私有构造函数以防止实例化");

    /**
     * 判断是否为 Utils 类
     */
    private static com.tngtech.archunit.base.DescribedPredicate<JavaClass> isUtilsClass() {
        return com.tngtech.archunit.base.DescribedPredicate.describe("Utils class", javaClass -> {
            String simpleName = javaClass.getSimpleName();
            String packageName = javaClass.getPackageName();

            // 类名以 Utils 或 Util 结尾
            boolean nameMatch = simpleName.endsWith("Utils") || simpleName.endsWith("Util");

            // 或位于 util/utils 包中
            boolean packageMatch = packageName.contains(".util.") || packageName.contains(".utils.");

            return nameMatch || packageMatch;
        });
    }

    /**
     * 自定义条件：类必须是 final 或 abstract
     */
    private static ArchCondition<JavaClass> beFinalOrAbstract() {
        return new ArchCondition<JavaClass>("be final or abstract") {
            @Override
            public void check(JavaClass javaClass, ConditionEvents events) {
                boolean isFinal = javaClass.getModifiers().contains(JavaModifier.FINAL);
                boolean isAbstract = javaClass.getModifiers().contains(JavaModifier.ABSTRACT);

                if (!isFinal && !isAbstract) {
                    String message = String.format("Utils 类 %s 必须是 final 或 abstract", javaClass.getName());
                    events.add(SimpleConditionEvent.violated(javaClass, message));
                }
            }
        };
    }

    /**
     * 自定义条件：只能有私有构造函数
     */
    private static ArchCondition<JavaClass> haveOnlyPrivateConstructors() {
        return new ArchCondition<JavaClass>("have only private constructors") {
            @Override
            public void check(JavaClass javaClass, ConditionEvents events) {
                if (javaClass.getConstructors().isEmpty()) {
                    // 没有显式构造函数，Java 会提供默认的 public 构造函数
                    String message = String.format("Utils 类 %s 必须显式声明私有构造函数", javaClass.getName());
                    events.add(SimpleConditionEvent.violated(javaClass, message));
                    return;
                }

                boolean hasNonPrivateConstructor = javaClass.getConstructors().stream()
                    .anyMatch(constructor -> !constructor.getModifiers().contains(JavaModifier.PRIVATE));

                if (hasNonPrivateConstructor) {
                    String message = String.format("Utils 类 %s 的所有构造函数必须是 private", javaClass.getName());
                    events.add(SimpleConditionEvent.violated(javaClass, message));
                }
            }
        };
    }
}
