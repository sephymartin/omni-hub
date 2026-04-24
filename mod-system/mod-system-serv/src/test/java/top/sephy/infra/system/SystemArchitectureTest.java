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
package top.sephy.infra.system;

import org.junit.platform.suite.api.SelectPackages;
import org.junit.platform.suite.api.Suite;

/**
 * infra-system-serv 模块架构测试套件
 *
 * <p>运行 infra-archunit 模块中的所有架构规则测试，验证 infra-system-serv 模块的代码是否符合架构规范。
 *
 * <p>运行方式：
 * <pre>
 * cd /Users/sephy/workspace/top.sephy/sephy-app
 * mise exec -- mvn test -pl infra-system/infra-system-serv -Dtest=SystemArchitectureTest
 * </pre>
 */
@Suite
@SelectPackages("top.sephy.archunit")
public class SystemArchitectureTest {
    // 测试套件会自动运行 top.sephy.archunit 包下的所有测试
}
