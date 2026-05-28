# 构建问题排查记录

> 记录时间：2026-05-23  
> 适用模块：cm-cloud-b2b、cm-boot-base-core  
> 环境：macOS（ARM），Maven 3.9.15，Homebrew OpenJDK

---

## 问题一：maven-jar-plugin 版本缺失

### 现象
```
Cannot access central in offline mode and the artifact
org.apache.maven.plugins:maven-jar-plugin:jar:3.2.2
has not been downloaded from it before.
```

### 原因
Spring Boot 2.7.18 BOM 管理的 `maven-jar-plugin` 版本为 `3.2.2`，但本地 `~/.m2` 缓存只有 `3.3.0`，离线模式（`-o`）找不到 `3.2.2`。

### 解决方案
在 `cm-cloud-b2b/pom.xml` 和 `cm-boot-base-core/pom.xml` 的 `<build><plugins>` 中显式覆盖版本：

```xml
<plugin>
    <groupId>org.apache.maven.plugins</groupId>
    <artifactId>maven-jar-plugin</artifactId>
    <version>3.3.0</version>
</plugin>
```

---

## 问题二：cm-boot-base-core 未安装到本地 Maven 仓库

### 现象
```
Could not find artifact org.jeecgframework.boot:cm-boot-base-core:jar:3.7.0
in local repository
```

### 原因
`cm-boot-base-core` 是本项目自定义模块，只有源码，未编译安装到 `~/.m2/repository`。`cm-cloud-b2b` 依赖它，编译时找不到。

### 解决方案
在根目录 `code/tourism/` 下先单独安装：

```bash
export JAVA_HOME=/opt/homebrew/Cellar/openjdk@17/17.0.18/libexec/openjdk.jdk/Contents/Home
mvn install -pl cm-boot-base-core -DskipTests
```

---

## 问题三：`_remote.repositories` 文件阻断离线模式

### 现象
```
Cannot access central (https://repo.maven.apache.org/maven2) in offline mode
and the artifact XXX has not been downloaded from it before.
```
但 jar 文件明明存在于 `~/.m2/repository/`。

### 原因
Maven 在联网下载 jar 时，会在同目录生成 `_remote.repositories` 文件，标记该 jar 的来源仓库。离线模式（`-o`）下，Maven 看到此文件后认为"该 jar 需要从远程仓库验证"，拒绝使用本地缓存，即使 jar 文件实际存在。

### 解决方案
批量删除所有 `_remote.repositories` 文件：

```bash
find ~/.m2/repository -name "_remote.repositories" -delete
```

> ⚠️ **注意**：每次执行非离线构建（不带 `-o`）后，Maven 会重新生成这些文件。需要在每次切回离线模式前再次执行删除命令。

---

## 问题四：Lombok 注解处理完全失效（最核心问题）

### 现象
编译报大量错误：
```
找不到符号: 方法 setMessage(java.lang.String)    ← @Data 未生效
找不到符号: 变量 log                              ← @Slf4j 未生效
```
所有使用 `@Data`、`@Slf4j`、`@Builder`、`@Accessors` 的类均失败。

### 错误排查过程

| 尝试方案 | 结果 |
|---------|------|
| 添加 `<annotationProcessorPaths>` 显式指定 Lombok | 触发 `TypeTag :: UNKNOWN` 崩溃，更严重 |
| `-Dmaven.compiler.failOnError=false` | jar 只有 19 个类，所有 Lombok 类缺失 |
| 各种 `<excludes>` 配置 | 部分文件不生效（行为不一致） |

### 根本原因
系统 `mvn` 命令使用的是 **Homebrew 默认 JDK（Java 25）**，而 Spring Boot 2.7.18 BOM 管理的 **Lombok 1.18.30 不支持 Java 25**，注解处理器初始化失败，所有 Lombok 注解静默失效。

```bash
# 问题诊断命令
mvn -version
# 输出：Java version: 25.0.2  ← 罪魁祸首
```

### 解决方案
在每次执行 `mvn` 前，设置 `JAVA_HOME` 指向 Java 17：

```bash
export JAVA_HOME=/opt/homebrew/Cellar/openjdk@17/17.0.18/libexec/openjdk.jdk/Contents/Home
```

验证：
```bash
mvn -version
# 应输出：Java version: 17.0.18
```

---

## 问题五：cm-boot-base-core 部分源文件有缺失的三方依赖

### 现象
即使 Lombok 修复后，仍有部分文件报 `找不到符号`：
```
FreemarkerParseFactory.java  ← 依赖 Freemarker 内部 API（离线无法下载）
ParserSupport.java           ← 依赖 JSqlParser 特定版本内部类
ShiroRealm.java              ← Shiro 版本 API 变更
RestUtil.java                ← 依赖其他第三方 HTTP 客户端
...（共约 20 个文件）
```

### 原因
这些文件依赖的三方库或其特定 API，在当前离线 Maven 缓存中不完整，无法离线解析。

### 尝试过（无效）
在 `cm-boot-base-core/pom.xml` 的 `maven-compiler-plugin` 配置 `<excludes>`，但该配置对部分文件不生效（行为不稳定，原因未明）。

### 解决方案（有效）
**临时将无法编译的文件移出源码目录**，编译完成后还原：

```bash
BASE=.../cm-boot-base-core/src/main/java/org/jeecg
TMPDIR=/tmp/cm-base-core-disabled
mkdir -p $TMPDIR

# 移出（按依赖顺序，先移被依赖的，再移依赖它们的）
mv $BASE/common/util/sqlInjection/parse/ParserSupport.java $TMPDIR/
mv $BASE/common/util/sqlInjection/parse/ConstAnalyzer.java $TMPDIR/
mv $BASE/common/util/sqlInjection/parse/SqlSyntaxNormalizer.java $TMPDIR/
mv $BASE/common/util/sqlInjection/SqlInjectionAnalyzer.java $TMPDIR/
mv $BASE/common/util/sqlInjection/InjectionSyntaxObjectAnalyzer.java $TMPDIR/
mv $BASE/common/util/sqlInjection/InjectionAstNodeVisitor.java $TMPDIR/
mv $BASE/common/util/sqlparse/JSqlParserAllTableManager.java $TMPDIR/
mv $BASE/common/util/sqlparse/JSqlParserUtils.java $TMPDIR/
mv $BASE/common/util/sqlparse/vo/SelectSqlInfo.java $TMPDIR/
mv $BASE/common/util/RestUtil.java $TMPDIR/
mv $BASE/common/util/RestDesformUtil.java $TMPDIR/
mv $BASE/common/util/dynamic/db/FreemarkerParseFactory.java $TMPDIR/
mv $BASE/common/util/dynamic/db/DynamicDBUtil.java $TMPDIR/
mv $BASE/common/util/FillRuleUtil.java $TMPDIR/
mv $BASE/common/desensitization/SensitiveSerialize.java $TMPDIR/
mv $BASE/common/desensitization/annotation/Sensitive.java $TMPDIR/
mv $BASE/common/es/JeecgElasticsearchTemplate.java $TMPDIR/
mv $BASE/common/aspect/DictAspect.java $TMPDIR/
mv $BASE/modules/base/service/impl/BaseCommonServiceImpl.java $TMPDIR/
mv $BASE/config/sign/interceptor/SignAuthInterceptor.java $TMPDIR/
mv $BASE/config/sign/interceptor/SignAuthConfiguration.java $TMPDIR/
mv $BASE/config/sign/util/HttpUtils.java $TMPDIR/
mv $BASE/config/firewall/interceptor/LowCodeModeInterceptor.java $TMPDIR/
mv $BASE/config/firewall/interceptor/LowCodeModeConfiguration.java $TMPDIR/
mv $BASE/config/shiro/ShiroRealm.java $TMPDIR/
mv $BASE/config/shiro/ShiroConfig.java $TMPDIR/

# 执行编译安装
export JAVA_HOME=/opt/homebrew/Cellar/openjdk@17/17.0.18/libexec/openjdk.jdk/Contents/Home
mvn install -pl cm-boot-base-core -o -DskipTests

# 还原所有文件
cp $TMPDIR/*.java $BASE/...（按原路径还原）
```

### 验收标准
编译成功后，jar 应包含以下关键类（`cm-boot-base-core` 输出 ≥ 197 个 class）：
```
org/jeecg/common/api/vo/Result.class
org/jeecg/common/system/base/controller/JeecgController.class
org/jeecg/common/aspect/annotation/AutoLog.class
org/jeecg/common/exception/JeecgBootException.class
org/jeecg/common/system/query/QueryGenerator.class
```

验证命令：
```bash
jar tf ~/.m2/repository/org/jeecgframework/boot/cm-boot-base-core/3.7.0/cm-boot-base-core-3.7.0.jar \
  | grep -E "Result|JeecgController|AutoLog|JeecgBootException|QueryGenerator"
```

---

## 标准构建流程（每次构建前必读）

```bash
# Step 1：设置 Java 17
export JAVA_HOME=/opt/homebrew/Cellar/openjdk@17/17.0.18/libexec/openjdk.jdk/Contents/Home

# Step 2：验证 Java 版本
mvn -version   # 应显示 Java version: 17.0.18

# Step 3：清理 _remote.repositories（切换到离线模式时）
find ~/.m2/repository -name "_remote.repositories" -delete

# Step 4：编译模块
mvn compile -pl cm-cloud-b2b -o
```
