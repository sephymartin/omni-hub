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

import static com.tngtech.archunit.library.dependencies.SlicesRuleDefinition.slices;

import com.tngtech.archunit.lang.ArchRule;

/**
 * 循环依赖检查规则
 *
 * <p>定义循环依赖检查规则，包括：
 * <ul>
 *   <li>禁止包之间的循环依赖</li>
 *   <li>禁止模块之间的循环依赖</li>
 *   <li>禁止业务模块之间的循环依赖</li>
 *   <li>禁止各层内部的循环依赖</li>
 * </ul>
 */
public final class CyclicDependencyRules {

    /**
     * 禁止包之间的循环依赖
     */
    public static final ArchRule NO_CYCLES_IN_PACKAGES =
        slices().matching("top.sephy.(*)..").should().beFreeOfCycles().because("包之间不应该存在循环依赖");

    /**
     * 禁止基础设施模块之间的循环依赖
     */
    public static final ArchRule NO_CYCLES_IN_INFRA_MODULES =
        slices().matching("top.sephy.infra.(*)..").should().beFreeOfCycles().because("基础设施模块之间不应该存在循环依赖");

    /**
     * 禁止业务模块之间的循环依赖
     */
    public static final ArchRule NO_CYCLES_IN_BUSINESS_MODULES =
        slices().matching("top.sephy.(biz|payment|saobei|marketing|invest|mall|member|call)..").should()
            .beFreeOfCycles().because("业务模块之间不应该存在循环依赖");

    /**
     * 禁止 Service 层内部的循环依赖
     */
    public static final ArchRule NO_CYCLES_IN_SERVICE_LAYER =
        slices().matching("top.sephy..service.(*)..").should().beFreeOfCycles().because("Service 层内部不应该存在循环依赖");

    /**
     * 禁止 Controller 层内部的循环依赖
     */
    public static final ArchRule NO_CYCLES_IN_CONTROLLER_LAYER =
        slices().matching("top.sephy..controller.(*)..").should().beFreeOfCycles().because("Controller 层内部不应该存在循环依赖");

    /**
     * 禁止 Dao 层内部的循环依赖
     */
    public static final ArchRule NO_CYCLES_IN_DAO_LAYER =
        slices().matching("top.sephy..dao.(*)..").should().beFreeOfCycles().because("Dao 层内部不应该存在循环依赖");
}
