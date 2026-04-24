# ArchUnit 架构规则验证模块

本模块提供可复用的架构规范测试规则，通过 ArchUnit Maven Plugin 在构建时自动验证代码是否符合架构规范。

## 📋 目录

- [架构规则说明](#架构规则说明)
- [使用方式](#使用方式)
- [配置说明](#配置说明)
- [常见场景](#常见场景)
- [故障排查](#故障排查)

## 架构规则说明

本模块包含以下 7 类架构规则：

### 1. CyclicDependencyRules - 循环依赖检查

- 禁止包之间的循环依赖
- 禁止基础设施模块之间的循环依赖
- 禁止业务模块之间的循环依赖
- 禁止各层（Controller/Service/Dao）内部的循环依赖

### 2. DependencyInjectionRules - 依赖注入规范

- ❌ 禁止使用 `@Autowired` 字段注入
- ❌ 禁止使用 `@Resource` 字段注入
- ✅ 推荐使用构造函数注入（`@RequiredArgsConstructor` + `final` 字段）
- ❌ 禁止 Service 注入 IService 接口

### 3. LayeredArchitectureRules - 分层架构规范

- Controller → Service/Manager/Dao（允许）
- Service → Dao（允许）
- Manager → Service/Dao（允许）
- ❌ Dao → Service/Manager/Controller（禁止反向依赖）
- ❌ Service → Manager/Controller（禁止跨层依赖）
- ❌ Command 类不应直接传递给 Dao（应通过 Service 处理）

### 4. LombokUsageRules - Lombok 使用规范

- ✅ 推荐使用 `@Data` 用于 DTO/VO/DO 类
- ✅ 推荐使用 `@RequiredArgsConstructor` + `final` 字段用于 Service/Controller
- ❌ 禁止对 Entity 类使用 `@Data`（应使用 `@Getter`/`@Setter`）
- ❌ 禁止使用 `@AllArgsConstructor`（不安全，字段顺序变化会导致隐式错误）
- ❌ 禁止使用 `@ToString`/`@EqualsAndHashCode` 包含懒加载字段

### 5. MyBatisPlusUsageRules - MyBatis-Plus 使用规范

- ✅ Dao 接口必须继承 `CustomBaseMapper<T>`
- ❌ 禁止直接继承 `BaseMapper<T>`
- ❌ Mapper XML 文件必须与 Dao 接口在同一包路径
- ✅ 使用 `LambdaQueryWrapperX` 替代 `QueryWrapper`
- ✅ 分页查询使用 `selectPage` 方法

### 6. NamingConventionRules - 命名规范

- Controller 类命名以 `Controller` 结尾
- Service 接口命名以 `Service` 结尾
- Service 实现类命名以 `ServiceImpl` 结尾
- Dao 接口命名以 `Dao` 或 `Mapper` 结尾
- Manager 类命名以 `Manager` 结尾
- DTO 类命名以 `DTO` 结尾
- VO 类命名以 `VO` 结尾
- DO 类命名以 `DO` 结尾
- Cmd 类命名以 `Cmd` 结尾
- Query 类命名以 `Query` 结尾
- Config 类命名以 `Config` 结尾
- Utils 类命名以 `Util` 或 `Utils` 结尾

### 7. UtilsClassRules - 工具类规范

- 工具类必须是 `final` 类
- 工具类必须有私有构造函数（防止实例化）
- 工具类的所有方法必须是 `static`
- 工具类不应有非 `static final` 字段

## 使用方式

### 本地开发（默认行为）

本地开发时，ArchUnit 检查**默认跳过**，不影响开发速度：

```bash
# 默认跳过架构检查（快速开发）
mise exec -- mvn test
mise exec -- mvn clean test

# 显式跳过（等同于上面）
mise exec -- mvn test -DskipArchUnit=true
```

### 本地强制执行（提交前检查）

在提交代码前，建议手动执行一次架构检查：

```bash
# 强制执行架构检查
mise exec -- mvn test -DskipArchUnit=false

# 或者只在特定模块执行
cd biz-saobei
mise exec -- mvn clean test -DskipArchUnit=false
```

### CI 环境（强制执行）

在 CI/CD 流程中，应该强制执行架构检查作为质量门禁：

```yaml
# .gitlab-ci.yml 示例
test:
  stage: test
  script:
    # 方式1：通过命令行参数强制执行
    - mvn clean test -DskipArchUnit=false
    
    # 方式2：通过环境变量设置
    - export skipArchUnit=false
    - mvn clean test
```

```groovy
// Jenkinsfile 示例
stage('Test') {
    steps {
        sh 'mvn clean test -DskipArchUnit=false'
    }
}
```

## 配置说明

### 根 POM 配置

架构规则验证在根 `pom.xml` 的 `<pluginManagement>` 中统一配置：

```xml
<properties>
    <!-- 默认本地开发跳过，CI 环境通过 -DskipArchUnit=false 强制执行 -->
    <skipArchUnit>true</skipArchUnit>
</properties>

<build>
    <pluginManagement>
        <plugins>
            <plugin>
                <groupId>com.societegenerale.commons</groupId>
                <artifactId>arch-unit-maven-plugin</artifactId>
                <version>4.0.2</version>
                <configuration>
                    <skip>${skipArchUnit}</skip>
                    <rules>
                        <preConfiguredRules>
                            <rule>top.sephy.archunit.rule.CyclicDependencyRules</rule>
                            <rule>top.sephy.archunit.rule.DependencyInjectionRules</rule>
                            <rule>top.sephy.archunit.rule.LayeredArchitectureRules</rule>
                            <rule>top.sephy.archunit.rule.LombokUsageRules</rule>
                            <rule>top.sephy.archunit.rule.MyBatisPlusUsageRules</rule>
                            <rule>top.sephy.archunit.rule.NamingConventionRules</rule>
                            <rule>top.sephy.archunit.rule.UtilsClassRules</rule>
                        </preConfiguredRules>
                    </rules>
                    <projectPath>main</projectPath>
                </configuration>
            </plugin>
        </plugins>
    </pluginManagement>
</build>
```

### 模块 POM 配置

在需要验证的模块的 `pom.xml` 中引用插件：

```xml
<build>
    <plugins>
        <!-- ArchUnit 架构验证 -->
        <plugin>
            <groupId>com.societegenerale.commons</groupId>
            <artifactId>arch-unit-maven-plugin</artifactId>
            <!-- 版本和配置继承自父 POM -->
        </plugin>
    </plugins>
</build>
```

### 已启用的模块

当前已为以下模块启用 ArchUnit 自动验证：

**业务模块（biz-*）**：
- biz-crawler
- biz-invest-serv
- biz-mall-serv
- biz-marketing
- biz-member-serv
- biz-payment
- biz-prop
- biz-saobei

**基础设施模块（infra-*）**：
- infra-base-dependency
- infra-common
- infra-devops
- infra-download
- infra-mobile
- infra-system-api
- infra-system-serv
- infra-test
- mod-third-api
- infra-web
- infra-workflow

## 常见场景

### 场景 1：在单个模块中临时禁用检查

如果某个模块暂时无法满足架构规则，可以在该模块的 `pom.xml` 中覆盖配置：

```xml
<plugin>
    <groupId>com.societegenerale.commons</groupId>
    <artifactId>arch-unit-maven-plugin</artifactId>
    <configuration>
        <skip>true</skip>  <!-- 强制跳过此模块 -->
    </configuration>
</plugin>
```

### 场景 2：在 IDE 中直接运行测试套件

部分模块（如 `biz-saobei`）保留了测试套件类（使用 `@Suite` 注解），可以在 IDE 中直接运行：

```java
@Suite
@SelectPackages("top.sephy.archunit")
public class BizSaobeiArchitectureTest {
    // 会自动运行 top.sephy.archunit 包下的所有规则
}
```

这种方式与 Maven plugin 互补：
- **测试套件**：适合本地 IDE 开发调试
- **Maven plugin**：适合 CI/CD 自动化流程

### 场景 3：为新模块添加验证

要为新模块启用 ArchUnit 验证，只需在其 `pom.xml` 中添加插件引用：

```xml
<build>
    <plugins>
        <plugin>
            <groupId>com.societegenerale.commons</groupId>
            <artifactId>arch-unit-maven-plugin</artifactId>
        </plugin>
    </plugins>
</build>
```

### 场景 4：添加自定义规则

1. 在 `infra-archunit/src/main/java/top/sephy/archunit/rule/` 下创建新的规则类
2. 定义 `public static final ArchRule` 字段
3. 在根 `pom.xml` 的 `<preConfiguredRules>` 中添加规则类

```xml
<rules>
    <preConfiguredRules>
        <!-- 现有规则... -->
        <rule>top.sephy.archunit.rule.YourCustomRules</rule>
    </preConfiguredRules>
</rules>
```

## 故障排查

### 问题 1：构建失败，提示架构违规

**现象**：执行 `mvn test -DskipArchUnit=false` 时构建失败，输出 ArchUnit 违规信息。

**解决方案**：
1. 仔细阅读错误信息，定位违规的类和行号
2. 根据规则说明修复代码
3. 重新运行测试验证

**示例错误**：
```
Architecture Violation [Priority: MEDIUM] - Rule 'no fields that are declared...' was violated:
Field <com.example.UserService.userDao> is annotated with @Autowired in (UserService.java:15)
```

**修复方式**：
```java
// ❌ 错误：使用字段注入
@Service
public class UserService {
    @Autowired
    private UserDao userDao;
}

// ✅ 正确：使用构造函数注入
@Service
@RequiredArgsConstructor
public class UserService {
    private final UserDao userDao;
}
```

### 问题 2：ArchUnit 检查耗时过长

**现象**：架构检查导致测试时间显著增加。

**解决方案**：
1. 本地开发时使用默认配置（跳过检查）
2. 仅在提交前或 CI 环境中执行
3. 检查是否有过多的排除规则导致性能下降

### 问题 3：插件无法找到规则类

**现象**：Maven 构建时提示找不到规则类。

**解决方案**：
1. 确认 `infra-archunit` 模块已编译
2. 检查插件配置中的规则类全限定名是否正确
3. 确认规则类是 `public` 且包含 `public static final ArchRule` 字段

### 问题 4：CI 环境中误跳过了检查

**现象**：CI 流程没有执行架构检查。

**解决方案**：
1. 确认 CI 脚本中使用了 `-DskipArchUnit=false`
2. 或者在 CI 环境中设置环境变量 `skipArchUnit=false`
3. 检查 Maven 命令是否正确执行了 `test` 阶段

## 性能影响

- **本地开发**：默认跳过，无性能影响
- **CI 执行**：每个模块约增加 5-15 秒（取决于代码量）
- **缓存机制**：ArchUnit 会缓存类加载结果（`archRule.cacheMode=PER_CLASS`）

## 相关资源

- [ArchUnit 官方文档](https://www.archunit.org/userguide/html/000_Index.html)
- [arch-unit-maven-plugin GitHub](https://github.com/societe-generale/arch-unit-maven-plugin)
- [项目架构规范文档](../docs/architecture-guidelines.md)（如有）

## 联系与反馈

如有问题或建议，请：
1. 提交 Issue 到项目仓库
2. 联系架构组进行咨询
3. 在团队会议中讨论改进方案
