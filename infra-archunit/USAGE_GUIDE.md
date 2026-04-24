# infra-archunit 使用指南

## 🎯 模块说明

`infra-archunit` 是一个独立的 ArchUnit 架构测试规则模块，包含 7 个测试类共 49 个架构规则，用于验证项目代码是否符合架构规范。

## ✅ 已完成的工作

1. ✅ 创建独立的 `infra-archunit` 模块
2. ✅ 包含 7 个完整的测试类（49个规则）
3. ✅ 配置 Maven 打包 test-jar
4. ✅ 在 web-server 模块中引入依赖
5. ✅ 所有测试类可以成功编译

## 📦 使用方式

### 方式 1：直接在业务模块中运行（推荐）

由于 ArchUnit 测试类已经打包到 test-jar 中，业务模块可以直接运行这些测试。

#### 1.1 添加依赖

在业务模块（如 `web-server`）的 `pom.xml` 中添加：

```xml
<dependencies>
    <!-- ArchUnit 架构测试 -->
    <dependency>
        <groupId>top.sephy</groupId>
        <artifactId>infra-archunit</artifactId>
        <type>test-jar</type>
        <scope>test</scope>
    </dependency>

    <!-- JUnit Platform Suite -->
    <dependency>
        <groupId>org.junit.platform</groupId>
        <artifactId>junit-platform-suite</artifactId>
        <scope>test</scope>
    </dependency>
</dependencies>
```

#### 1.2 运行测试

```bash
# 进入项目根目录
cd /Users/sephy/workspace/top.sephy/sephy-app

# 运行所有 ArchUnit 测试（推荐）
mise exec -- mvn test -pl web-server -Dtest='top.sephy.archunit.**'

# 或运行单个测试类
mise exec -- mvn test -pl web-server -Dtest=top.sephy.archunit.ArchitectureTest
mise exec -- mvn test -pl web-server -Dtest=top.sephy.archunit.NamingConventionTest
mise exec -- mvn test -pl web-server -Dtest=top.sephy.archunit.LombokUsageTest
```

### 方式 2：创建本地测试类（可选）

如果需要在业务模块中创建自己的测试类，可以继承或组合 infra-archunit 的测试：

```java
package top.sephy.webserver;

import org.junit.jupiter.api.Test;
import top.sephy.archunit.ArchitectureTest;
import top.sephy.archunit.NamingConventionTest;

/**
 * Web Server 模块架构测试
 */
public class WebServerArchitectureTest {
    
    private final ArchitectureTest architectureTest = new ArchitectureTest();
    private final NamingConventionTest namingTest = new NamingConventionTest();
    
    @Test
    void testArchitecture() {
        // 运行分层架构测试
        ArchitectureTest.layered_architecture_should_be_respected.check(
            new com.tngtech.archunit.core.importer.ClassFileImporter()
                .importPackages("top.sephy")
        );
    }
}
```

## 📋 测试规则列表

### 1. ArchitectureTest - 分层架构规约（8个规则）
- `layered_architecture_should_be_respected` - 基础分层架构
- `dao_should_not_depend_on_service` - Dao 不依赖 Service
- `dao_should_not_depend_on_manager` - Dao 不依赖 Manager
- `dao_should_not_depend_on_controller` - Dao 不依赖 Controller
- `service_should_not_depend_on_manager` - Service 不依赖 Manager
- `service_should_not_depend_on_controller` - Service 不依赖 Controller
- `manager_should_not_depend_on_controller` - Manager 不依赖 Controller
- `command_should_only_be_handled_by_service` - Command 只在 Service 处理

### 2. NamingConventionTest - 命名规约（14个规则）
- Controller、Service、Dao、Entity、Command、Query 的命名规范
- 包名与类名后缀的双向验证

### 3. LombokUsageTest - Lombok 规范（7个规则）
- DO、DTO、Service、Controller 的 Lombok 注解规范

### 4. MyBatisPlusUsageTest - MyBatis-Plus 规范（6个规则）
- Dao 接口继承、实体类基类、@TableName 注解、禁止 IService

### 5. DependencyInjectionTest - 依赖注入规范（4个规则）
- 禁止 @Autowired/@Resource 字段注入

### 6. UtilsClassTest - Utils 类规约（4个规则）
- Utils 类必须 final/abstract、public static 方法、私有构造函数

### 7. CyclicDependencyTest - 循环依赖检查（6个规则）
- 包、模块、层级别的循环依赖检查

## 🚀 快速开始

### 在 web-server 模块运行测试

```bash
# 1. 确保 infra-archunit 已安装
cd /Users/sephy/workspace/top.sephy/sephy-app
mise exec -- mvn install -pl infra-archunit -DskipTests

# 2. 运行 web-server 的架构测试
mise exec -- mvn test -pl web-server -Dtest='top.sephy.archunit.**'
```

### 在其他业务模块中使用

1. 在模块的 `pom.xml` 中添加 `infra-archunit` 依赖（test-jar 类型）
2. 运行测试：`mvn test -Dtest='top.sephy.archunit.**'`

## 📊 测试结果示例

### 成功的测试
```
[INFO] Tests run: 49, Failures: 0, Errors: 0, Skipped: 0
```

### 失败的测试
```
[ERROR] Architecture Violation [Priority: MEDIUM] - Rule 'no classes that reside in 
a package '..service..' should depend on classes that reside in a package '..controller..'
was violated (1 times):
Method <top.sephy.payment.service.PaymentServiceImpl.processPayment()> 
calls method <top.sephy.payment.controller.PaymentController.validate()> 
in (PaymentServiceImpl.java:45)
```

## 🔧 配置说明

### archunit.properties

默认配置（已包含在模块中）：

```properties
# 允许规则在没有匹配类时不失败
archRule.failOnEmptyShould=false

# 缓存策略
archRule.cacheMode=PER_CLASS
```

## 📝 注意事项

1. **首次运行较慢**：ArchUnit 需要扫描和分析所有类，首次运行会构建缓存
2. **测试范围**：测试会扫描当前模块及其所有依赖模块的代码
3. **内存占用**：大型项目可能需要增加测试的内存配置

## 🎓 推荐实践

### 1. 在 CI/CD 中集成

```yaml
# .woodpecker.yml 示例
steps:
  - name: architecture-tests
    image: maven:3.9-eclipse-temurin-25
    commands:
      - mvn test -pl web-server -Dtest='top.sephy.archunit.**'
```

### 2. 定期运行

建议在以下场景运行架构测试：
- 每次提交前
- Pull Request 审查时
- 定期的代码质量检查

### 3. 逐步引入

如果项目已有大量代码，可以：
1. 先运行测试，了解当前违规情况
2. 逐步修复违规代码
3. 将测试加入 CI/CD 流程

## 📚 相关文档

- [ArchUnit 官方文档](https://www.archunit.org/)
- [README.md](./README.md) - 模块详细说明
- 项目规范：`/Users/sephy/.cursor/rules/java/`

## 🔄 更新日志

### v0.0.1-SNAPSHOT (2026-02-12)
- ✅ 创建独立的 infra-archunit 模块
- ✅ 包含 7 个测试类，49 个架构规则
- ✅ 支持 test-jar 打包和引用
- ✅ 在 web-server 模块中集成示例
