# infra-system-serv 模块 ArchUnit 测试集成

## ✅ 已完成

1. **添加依赖**：在 `infra-system-serv/pom.xml` 中添加了 `infra-archunit` 依赖

```xml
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
```

## 🚀 使用方法

### 方法 1：直接运行 ArchUnit 测试（推荐）

由于 `infra-archunit` 的测试类已经打包在 test-jar 中，可以直接运行：

```bash
cd /Users/sephy/workspace/top.sephy/sephy-app

# 运行所有 ArchUnit 测试
mise exec -- mvn test -pl infra-system/infra-system-serv -Dtest='top.sephy.archunit.**'

# 运行单个测试类
mise exec -- mvn test -pl infra-system/infra-system-serv -Dtest=top.sephy.archunit.ArchitectureTest
mise exec -- mvn test -pl infra-system/infra-system-serv -Dtest=top.sephy.archunit.NamingConventionTest
```

### 方法 2：创建本地测试套件（可选）

如果需要更好的控制，可以在模块中创建测试套件：

1. 创建目录：
```bash
mkdir -p infra-system/infra-system-serv/src/test/java/top/sephy/infra/system
```

2. 创建测试套件类：

```java
package top.sephy.infra.system;

import org.junit.platform.suite.api.SelectPackages;
import org.junit.platform.suite.api.Suite;

/**
 * infra-system-serv 模块架构测试套件
 */
@Suite
@SelectPackages("top.sephy.archunit")
public class ArchitectureTestSuite {
}
```

3. 运行测试套件：
```bash
mise exec -- mvn test -pl infra-system/infra-system-serv -Dtest=ArchitectureTestSuite
```

## 📋 测试范围

ArchUnit 会扫描 `infra-system-serv` 模块及其所有依赖的代码，包括：

- `infra-system-serv` 自身的代码
- `infra-system-api` 模块
- `mod-third-api` 模块
- `infra-base-dependency` 及其传递依赖

## ⚠️ 当前状态

### 编译问题

模块当前有编译错误（与 ArchUnit 无关），需要修复：

```
RBACServiceImpl.java: cannot find symbol - method toMpPage()
ScheduleServiceImpl.java: cannot find symbol - method toMpPage()
SysDictServiceImpl.java: cannot find symbol - method toMpPage()
SysUserServiceImpl.java: cannot find symbol - method toMpPage()
```

这些错误与 `PagingQuery.toMpPage()` 和 `PagingResult.from()` 方法有关。

### 解决方案

修复编译错误后，即可正常运行架构测试。或者：

1. 使用 `web-server` 模块运行测试（该模块编译正常）
2. 在 CI/CD 中对所有模块运行测试

## 📊 预期测试结果

修复编译问题后，运行测试将验证以下规则（共 49 个）：

### 1. 分层架构规约
- Controller/Service/Dao 的依赖关系
- 禁止反向依赖

### 2. 命名规约
- Controller 类以 `Controller` 结尾
- Service 类以 `Service`/`ServiceImpl` 结尾
- Dao 类以 `Dao` 结尾
- Entity 类以 `DO` 结尾

### 3. Lombok 使用规范
- DO 类使用 `@Data`
- Service 使用 `@Slf4j` + `@RequiredArgsConstructor`

### 4. MyBatis-Plus 规范
- Dao 继承 `CustomBaseMapper`
- Entity 继承 `AbstractBaseEntity`/`AbstractAuditableEntity`
- 禁止使用 `IService`

### 5. 依赖注入规范
- 禁止 `@Autowired`/`@Resource` 字段注入
- 使用构造函数注入

### 6. Utils 类规约
- Utils 类必须 `final`/`abstract`
- 方法必须 `public static`

### 7. 循环依赖检查
- 包、模块、层级别的循环依赖检查

## 🔗 相关文档

- [infra-archunit/README.md](../../infra-archunit/README.md) - 模块详细说明
- [infra-archunit/USAGE_GUIDE.md](../../infra-archunit/USAGE_GUIDE.md) - 使用指南
- 项目规范：`/Users/sephy/.cursor/rules/java/`

## 📝 总结

`infra-system-serv` 模块已成功引入 `infra-archunit`，修复编译错误后即可运行架构测试。

建议在 `web-server` 模块（该模块依赖所有业务模块）运行完整的架构测试，可以验证整个项目的代码规范。
