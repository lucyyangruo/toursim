# cm-cloud-b2b 微服务本地启动指南

**记录日期**: 2026-05-24  
**服务端口**: 7015  
**状态**: ✅ 本地启动成功

---

## 一、前置依赖

在启动 `cm-cloud-b2b` 之前，以下基础服务必须处于运行状态：

| 依赖 | 说明 | 验证方式 |
|------|------|---------|
| **Redis**（本地） | Shiro 会话缓存、Redisson 分布式锁 | `redis-cli ping` → 返回 `PONG` |
| **Nacos**（远端） | 配置中心 + 服务注册发现 | 地址: `183.201.231.23:8089` |
| **MySQL**（远端） | 业务数据持久化 | Nacos 配置中 `cm_tourism_business` |

启动本地 Redis：
```bash
brew services start redis
redis-cli ping   # 预期: PONG
```

---

## 二、编译打包

```bash
cd code/tourism/cm-server-cloud/cm-cloud-b2b

JAVA_HOME=/opt/homebrew/opt/openjdk@17 mvn clean package -DskipTests -P dev
```

**命令说明：**
- `JAVA_HOME=/opt/homebrew/opt/openjdk@17` — 强制使用 JDK 17（系统默认为 Java 25，Lombok 1.18.30 不支持，编译会报错）
- `clean package` — 清理旧产物后重新打包为可执行 fat JAR
- `-DskipTests` — 跳过单元测试（服务测试依赖远端数据库，本地无法运行）
- `-P dev` — 激活 `dev` Maven Profile，用于将 `application.yml` 中的 `@config.*@` 占位符替换为 Nacos 地址等真实配置

**预期输出：**
```
[INFO] BUILD SUCCESS
[INFO] Building jar: target/cm-cloud-b2b-3.7.0.jar
```

---

## 三、启动服务

```bash
JAVA_HOME=/opt/homebrew/opt/openjdk@17 java -jar target/cm-cloud-b2b-3.7.0.jar \
  --spring.profiles.active=dev \
  --mybatis-plus.mapper-locations="classpath*:mapper/**/*Mapper.xml,classpath*:org/jeecg/modules/**/xml/*Mapper.xml"
```

**命令说明：**
- `--spring.profiles.active=dev` — 激活 dev 环境配置，Spring Boot 会从 Nacos 拉取 `cm.yaml` 和 `cm-business-dev.yaml` 中的配置
- `--mybatis-plus.mapper-locations=...` — **必须加**：Nacos 的 `cm.yaml` 中 `mapper-locations` 只扫 `org/jeecg/modules/**/xml/` 路径，B2B 的 XML 放在 `mapper/**/` 路径下，需用命令行参数（最高优先级）覆盖

**启动成功标志：**
```
Started B2bCloudApplication in 68.436 seconds (JVM running for 68.962)
B2B集采平台-启动成功  Port: 7015
```

---

## 四、验证服务状态

```bash
# 健康检查（UP = 启动正常，已连接 Nacos 和 MySQL）
curl http://localhost:7015/actuator/health

# 验证接口可访问（期望返回 JSON，非 404/连接拒绝）
curl "http://localhost:7015/b2b/catalog/list?pageNo=1&pageSize=5"
```

---

## 五、启动过程中遇到的问题及解决方案

### 问题 1：Shiro NoRealmBeanConfiguredException

**现象：**
```
NoRealmBeanConfiguredException: Shiro requires at least one Realm to be configured
```

**根本原因：**  
`DynamicDataSourceAopConfiguration` 是 `BeanPostProcessor`，在 BeanPostProcessor 初始化阶段触发了 `ShiroAnnotationProcessorAutoConfiguration` 的加载。此时 `ShiroRealm @Component` 尚未注册，导致 Shiro 找不到 Realm。

**解决方案：**  
在 `B2bCloudApplication.java` 中通过 `@SpringBootApplication(excludeNames = {...})` 排除 Shiro 和缓存相关的自动配置类：

```java
@SpringBootApplication(excludeName = {
    "org.apache.shiro.spring.boot.autoconfigure.ShiroAnnotationProcessorAutoConfiguration",
    "com.alibaba.druid.spring.boot.autoconfigure.DruidDataSourceAutoConfigure",
    "org.springframework.boot.autoconfigure.flyway.FlywayAutoConfiguration",
    "org.springframework.boot.autoconfigure.cache.JCacheManagerCustomizerConfiguration",
    "org.springframework.cache.jcache.config.ProxyJCacheConfiguration"
})
```

---

### 问题 2：LettuceConnectionFactory 不存在

**现象：**
```
No qualifying bean of type 'LettuceConnectionFactory' available
Error creating bean with name 'redisConfig'
```

**根本原因（三层）：**

1. `RedissonAutoConfiguration` 将 `RedissonConnectionFactory` 注册为 `RedisConnectionFactory` bean
2. Spring Boot 的 `LettuceConnectionConfiguration` 带有 `@ConditionalOnMissingBean(RedisConnectionFactory.class)`，检测到已有 Redisson 提供的 `RedisConnectionFactory`，**不再创建** `LettuceConnectionFactory`
3. `jeecg-boot-common` 的 `RedisConfig` 类通过 `@Resource private LettuceConnectionFactory lettuceConnectionFactory` 强依赖 `LettuceConnectionFactory`，注入时找不到 bean → 启动失败

同时，`lettuce-core` 库本身也不在 classpath 中（Redisson 使用 Netty 直连 Redis，不依赖 Lettuce）。

**解决方案：**  
新建 `org/jeecg/b2b/config/LettuceConnectionConfig.java`（普通 `@Configuration`，非 AutoConfiguration），显式提供 `LettuceConnectionFactory` bean：

- POM 中补充 `io.lettuce:lettuce-core` 依赖（让 Lettuce 类库进入 classpath）
- `@Bean("lettuceConnectionFactory") @Primary` 用 `RedisProperties` 创建 Lettuce 工厂
- 密码为空时不调用 `setPassword()`，避免触发下一个问题

```xml
<!-- pom.xml -->
<dependency>
    <groupId>io.lettuce</groupId>
    <artifactId>lettuce-core</artifactId>
</dependency>
```

---

### 问题 3：Redisson 发送空密码 AUTH 被拒绝

**现象：**
```
RedisException: ERR AUTH <password> called without any password configured for the default user
RedisConnectionException: Unable to connect to Redis server: localhost/127.0.0.1:6379
```

**根本原因：**  
`RedissonAutoConfiguration` 内部直接调用 `redisProperties.getPassword()` 并无条件传给 Redisson config，即使值为空字符串 `""` 也会发送 `AUTH ""` 命令。本地 Redis 未配置密码，Redis 拒绝任何 AUTH 请求，导致 Redisson 连接失败。

**解决方案：**  
在 `LettuceConnectionConfig.java` 中同时提供自定义 `RedissonClient` bean（名称 `redisson`）。由于 `RedissonAutoConfiguration` 带有 `@ConditionalOnMissingBean`，会跳过自动配置，使用我们提供的实例：

```java
@Bean(name = "redisson", destroyMethod = "shutdown")
public RedissonClient redisson(RedisProperties redisProperties) {
    Config config = new Config();
    String address = "redis://" + redisProperties.getHost() + ":" + redisProperties.getPort();
    SingleServerConfig singleServer = config.useSingleServer()
            .setAddress(address)
            .setDatabase(redisProperties.getDatabase());
    // 仅在密码非空时才设置，避免对无密码 Redis 发送 AUTH
    String password = redisProperties.getPassword();
    if (password != null && !password.isEmpty()) {
        singleServer.setPassword(password);
    }
    return Redisson.create(config);
}
```

---

### 问题 4：BaseCommonService 找不到 bean

**现象：**
```
No qualifying bean of type 'org.jeecg.modules.base.service.BaseCommonService' available
Error creating bean with name 'autoLogAspect'
```

**根本原因：**  
`AutoLogAspect`（操作日志切面）通过 `@Resource` 注入 `BaseCommonService`。该接口的实现类 `BaseCommonServiceImpl`（写操作日志到数据库）存在于 `cm-boot-base-core` 源码目录，但**未包含在已安装的 JAR 包中**（JAR 版本与源码不同步）。由于 `cm-boot-base-core` 源码存在编译错误（缺少部分依赖），无法重新 `mvn install`。

**解决方案：**  
在 `cm-cloud-b2b` 内提供一个轻量级本地实现 `B2bBaseCommonService.java`，将操作日志写到 SLF4J（而非数据库），满足 `autoLogAspect` 的注入需求：

```java
// org/jeecg/b2b/config/B2bBaseCommonService.java
@Slf4j
@Service
public class B2bBaseCommonService implements BaseCommonService {
    @Override
    public void addLog(LogDTO logDTO) {
        log.info("[AutoLog] module={} content={}", logDTO.getLogType(), logDTO.getLogContent());
    }
    // ... 其他 addLog 重载
}
```

> **说明**：生产环境中如需将日志写入数据库，应确保 `cm-boot-base-core-3.7.0.jar` 包含 `BaseCommonServiceImpl`，或通过 Feign 调用 `cm-cloud-system` 服务的日志接口。

---

### 问题 5：第一次 API 请求报 Communications link failure

**现象：**
```
Communications link failure
The last packet successfully received from the server was 49,270 milliseconds ago
```

**根本原因：**  
Druid 连接池在启动时建立数据库 TCP 连接。服务启动后，约 49 秒内无查询请求，中间网络设备（NAT/防火墙）将空闲 TCP 连接断开。第一次查询打到已断开的连接，报通信错误。

**行为说明：**  
这是预期行为。Druid 会自动检测并重建连接，第二次请求即可正常访问。健康检查接口（`/actuator/health`）始终返回 `db: UP`，确认数据库可达。

**永久规避（可选）：**  
可在 Nacos 的 `cm-business-dev.yaml` 数据源配置中添加连接保活参数：
```yaml
spring:
  datasource:
    druid:
      test-while-idle: true
      keep-alive: true
      validation-query: SELECT 1
```

---

## 六、新增的关键文件

| 文件 | 作用 |
|------|------|
| [`b2b/config/LettuceConnectionConfig.java`](../../cm-server-cloud/cm-cloud-b2b/src/main/java/org/jeecg/b2b/config/LettuceConnectionConfig.java) | 显式提供 `LettuceConnectionFactory`（解决问题2）和自定义 `RedissonClient`（解决问题3） |
| [`b2b/config/B2bBaseCommonService.java`](../../cm-server-cloud/cm-cloud-b2b/src/main/java/org/jeecg/b2b/config/B2bBaseCommonService.java) | `BaseCommonService` 本地实现，将操作日志写到 SLF4J（解决问题4） |

POM 新增依赖：
```xml
<dependency>
    <groupId>io.lettuce</groupId>
    <artifactId>lettuce-core</artifactId>
</dependency>
```

---

## 七、注意事项

1. **JDK 版本**：所有 `mvn` 和 `java` 命令必须使用 `JAVA_HOME=/opt/homebrew/opt/openjdk@17`，否则 Lombok 注解处理器失败
2. **Redis 必须先启动**：`brew services start redis`，否则 Shiro 会话、Redisson 锁均无法初始化
3. **B2B 数据表**：远端 MySQL 中尚未建 `cm_b2b_*` 系列表，SQL 查询会报 `Table not found`，需手动执行建表 DDL 或通过 Flyway 迁移
4. **本地与生产差异**：`LettuceConnectionConfig` 和 `B2bBaseCommonService` 仅为本地开发适配；生产环境（Docker）使用完整的 `jeecg-boot-redis` 容器和 `cm-cloud-system` 服务，不存在这些问题


## 八、自己复现过程
在 code/tourism 下编译
在 code/tourism/cm-server-cloud/cm-cloud-b2b 下启动


1. 查看是否启动服务
lsof -nP -iTCP:7015 -sTCP:LISTEN

2. 关闭服务
kill 20777 #(xxxx)

3. 使用cm-system-cloud-api服务

根因有两个叠在一起：

你之前从 cm-server-cloud 编译 B2B，只会使用本地 Maven 仓库里的 cm-system-cloud-api 旧 jar，里面没有 ISysBaseAPI。
我从 tourism 根目录用 -am 编译时，又把 cm-boot-base-core 源码拉进来重编了，而这个模块当前源码会因为 Lombok/注解处理问题编译失败。
我采用的可用流程是：先单独安装 cm-system-cloud-api，再单独编译 B2B，不重编 base-core。

3. 在toursim目录下,关闭代理
unset http_proxy https_proxy all_proxy HTTP_PROXY HTTPS_PROXY ALL_PROXY

4. 编译api服务(可选)
JAVA_HOME=/opt/homebrew/opt/openjdk@17 mvn -pl cm-module-system/cm-system-api/cm-system-cloud-api install -DskipTests -P dev

5. 编译b2b服务
JAVA_HOME=/opt/homebrew/opt/openjdk@17 mvn package -pl cm-server-cloud/cm-cloud-b2b -DskipTests -P dev

6. 进入 B2B 模块目录,启动服务

JAVA_HOME=/opt/homebrew/opt/openjdk@17 \                                
java \
  -Djava.net.useSystemProxies=false \
  -Dhttp.proxyHost= \
  -Dhttps.proxyHost= \
  -DsocksProxyHost= \
  -jar target/cm-cloud-b2b-3.7.0.jar \
  --spring.profiles.active=dev \
  --mybatis-plus.mapper-locations="classpath*:mapper/**/*Mapper.xml,classpath*:org/jeecg/modules/**/xml/*Mapper.xml"


7. 验证健康检查

curl http://127.0.0.1:7015/actuator/health

8. 注意:两个mysql数据库

- jdbc:mysql://183.201.222.122:13306/cm_tourism_business
- 183.201.231.23:8086 # 183.201.231.23:8086 是 Nacos 服务器上的 MySQL，不是 B2B 业务库。

安装了兼容旧认证的 MySQL 8 客户端:(没有删掉mysql9)
-  连接远程mysql
/opt/homebrew/opt/mysql-client@8.0/bin/mysql \
  -h 183.201.222.122 \
  -P 13306 \
  -uroot \
  -p \
  cm_tourism_business

  密码:chengMai@123..

- 测试数据库
nc -vz 183.201.222.122 13306


9. 确认自己ip
curl ipinfo.io/ip

10. 启动顺序

启动顺序
严格说 Gateway 和 B2B 谁先启动都可以，但推荐顺序是：

Nacos / MySQL / Redis
cm-cloud-system
cm-cloud-b2b
cm-cloud-gateway
原因：登录、用户信息、权限码、角色权限都在 system；B2B 启用 Shiro 后，请求鉴权时可能会调用 system 查询用户/权限。Gateway 只校验 Redis token，不负责权限码。

## 九、全流程启动服务

1. 校验本地redis服务
brew services start redis
redis-cli ping

2. 编译服务
在 code/tourism 根目录编译

(可选)
JAVA_HOME=/opt/homebrew/opt/openjdk@17 mvn \
  -pl cm-module-system/cm-system-api/cm-system-cloud-api install \
  -DskipTests -P dev

JAVA_HOME=/opt/homebrew/opt/openjdk@17 mvn package \
  -pl cm-server-cloud/cm-cloud-system,cm-server-cloud/cm-cloud-b2b,cm-server-cloud/cm-cloud-gateway \
  -DskipTests -P dev


3. 终端启动，顺序是 system -> b2b -> gateway

cd /Users/macbook/Documents/workspace/OctoberNew/原型/project/sx-Cultural-Tourism/code/tourism/cm-server-cloud/cm-cloud-system

JAVA_HOME=/opt/homebrew/opt/openjdk@17 java \
  -Djava.net.useSystemProxies=false \
  -Dhttp.proxyHost= \
  -Dhttps.proxyHost= \
  -DsocksProxyHost= \
  -jar target/cm-cloud-system-3.7.0.jar \
  --spring.profiles.active=dev

cd /Users/macbook/Documents/workspace/OctoberNew/原型/project/sx-Cultural-Tourism/code/tourism/cm-server-cloud/cm-cloud-b2b

JAVA_HOME=/opt/homebrew/opt/openjdk@17 java \
  -Djava.net.useSystemProxies=false \
  -Dhttp.proxyHost= \
  -Dhttps.proxyHost= \
  -DsocksProxyHost= \
  -jar target/cm-cloud-b2b-3.7.0.jar \
  --spring.profiles.active=dev \
  --mybatis-plus.mapper-locations="classpath*:mapper/**/*Mapper.xml,classpath*:org/jeecg/modules/**/xml/*Mapper.xml"

cd /Users/macbook/Documents/workspace/OctoberNew/原型/project/sx-Cultural-Tourism/code/tourism/cm-server-cloud/cm-cloud-gateway

JAVA_HOME=/opt/homebrew/opt/openjdk@17 java \
  -Djava.net.useSystemProxies=false \
  -Dhttp.proxyHost= \
  -Dhttps.proxyHost= \
  -DsocksProxyHost= \
  -jar target/cm-cloud-gateway-3.7.0.jar \
  --spring.profiles.active=dev

端口是：cm-system 8001，cm-cloud-b2b 7015，cm-gateway 9991。
登录权限加入后，业务联调应走网关 http://127.0.0.1:9991/b2b/**，不要直接打 7015，因为 Gateway 会校验 X-Access-Token。

4. 验证

curl http://127.0.0.1:7015/actuator/health
# Cm@123qwe..

# eyJ0eXAiOiJKV1QiLCJhbGciOiJIUzI1NiJ9.eyJleHAiOjE3ODAxOTgxOTYsInVzZXJuYW1lIjoiYWRtaW4ifQ.VhOVefyo4dUZVnLdoJ0JoALZtMXzV7lT1xBVljzUPSE

# eyJ0eXAiOiJKV1QiLCJhbGciOiJIUzI1NiJ9.eyJleHAiOjE3ODAxOTg0ODAsInVzZXJuYW1lIjoiYWRtaW4ifQ.saLYAxb_OjoQp0V5CWa9QCZfOlaxbbbnpatlDn08er0

curl -X POST http://127.0.0.1:8001/sys/login \
  -H 'Content-Type: application/json' \
  -d '{"username":"admin","password":"Cm@123qwe.."}'

拿到返回里的 token 后：
curl "http://127.0.0.1:9991/b2b/catalog/list?pageNo=1&pageSize=5" \
  -H "X-Access-Token: eyJ0eXAiOiJKV1QiLCJhbGciOiJIUzI1NiJ9.eyJleHAiOjE3ODAxOTg0ODAsInVzZXJuYW1lIjoiYWRtaW4ifQ.saLYAxb_OjoQp0V5CWa9QCZfOlaxbbbnpatlDn08er0"

5. 以后台日志保存的形式启动程序

cd /Users/macbook/Documents/workspace/OctoberNew/原型/project/sx-Cultural-Tourism/code/tourism
# 准备日志目录
mkdir -p logs
# no hang up “即使终端关闭，程序也不要挂掉。”
# log位于tourism目录下,system是在serve/cloud/
cd /Users/macbook/Documents/workspace/OctoberNew/原型/project/sx-Cultural-Tourism/code/tourism/cm-server-cloud/cm-cloud-system

nohup env JAVA_HOME=/opt/homebrew/opt/openjdk@17 java \
  -Djava.net.useSystemProxies=false \
  -Dhttp.proxyHost= \
  -Dhttps.proxyHost= \
  -DsocksProxyHost= \
  -jar target/cm-cloud-system-3.7.0.jar \
  --spring.profiles.active=dev \
  --spring.cloud.nacos.discovery.ip=127.0.0.1 \
  --spring.cloud.inetutils.preferred-networks=127.0.0.1 \
  > ../../logs/cm-system.log 2>&1 & echo $! > ../../logs/cm-system.pid

# 查看日志
tail -f /Users/macbook/Documents/workspace/OctoberNew/原型/project/sx-Cultural-Tourism/code/tourism/logs/cm-system.log

# 后台启动b2b
cd /Users/macbook/Documents/workspace/OctoberNew/原型/project/sx-Cultural-Tourism/code/tourism/cm-server-cloud/cm-cloud-b2b

nohup env JAVA_HOME=/opt/homebrew/opt/openjdk@17 java \
  -Djava.net.useSystemProxies=false \
  -Dhttp.proxyHost= \
  -Dhttps.proxyHost= \
  -DsocksProxyHost= \
  -jar target/cm-cloud-b2b-3.7.0.jar \
  --spring.profiles.active=dev \
  '--mybatis-plus.mapper-locations=classpath*:mapper/**/*Mapper.xml,classpath*:org/jeecg/modules/**/xml/*Mapper.xml' \
  '--spring.datasource.dynamic.primary=master' \
  '--spring.datasource.dynamic.datasource.master.url=jdbc:mysql://183.201.222.122:13306/cm_tourism_business?characterEncoding=UTF-8&useUnicode=true&useSSL=false&tinyInt1isBit=false&allowPublicKeyRetrieval=true&serverTimezone=Asia/Shanghai' \
  '--spring.datasource.dynamic.datasource.master.username=root' \
  '--spring.datasource.dynamic.datasource.master.password=LiFeiHu990712_' \
  '--spring.datasource.dynamic.datasource.master.driver-class-name=com.mysql.cj.jdbc.Driver' \
  --spring.cloud.nacos.discovery.ip=127.0.0.1 \
  --spring.cloud.inetutils.preferred-networks=127.0.0.1 \
  > ../../logs/cm-b2b.log 2>&1 & echo $! > ../../logs/cm-b2b.pid

# 查看日志
tail -f /Users/macbook/Documents/workspace/OctoberNew/原型/project/sx-Cultural-Tourism/code/tourism/logs/cm-b2b.log

# 后台启动gateway

cd /Users/macbook/Documents/workspace/OctoberNew/原型/project/sx-Cultural-Tourism/code/tourism/cm-server-cloud/cm-cloud-gateway

nohup env JAVA_HOME=/opt/homebrew/opt/openjdk@17 java \
  -Djava.net.useSystemProxies=false \
  -Dhttp.proxyHost= \
  -Dhttps.proxyHost= \
  -DsocksProxyHost= \
  -jar target/cm-cloud-gateway-3.7.0.jar \
  --spring.profiles.active=dev \
  --spring.cloud.nacos.discovery.ip=127.0.0.1 \
  --spring.cloud.inetutils.preferred-networks=127.0.0.1 \
  > ../../logs/cm-gateway.log 2>&1 & echo $! > ../../logs/cm-gateway.pid

# 查看日志
tail -f /Users/macbook/Documents/workspace/OctoberNew/原型/project/sx-Cultural-Tourism/code/tourism/logs/cm-gateway.log

# 停止服务
kill $(cat /Users/macbook/Documents/workspace/OctoberNew/原型/project/sx-Cultural-Tourism/code/tourism/logs/cm-b2b.pid)
kill $(cat /Users/macbook/Documents/workspace/OctoberNew/原型/project/sx-Cultural-Tourism/code/tourism/logs/cm-system.pid)
kill $(cat /Users/macbook/Documents/workspace/OctoberNew/原型/project/sx-Cultural-Tourism/code/tourism/logs/cm-gateway.pid)

# 验证端口
lsof -nP -iTCP:8001 -sTCP:LISTEN
lsof -nP -iTCP:7015 -sTCP:LISTEN
lsof -nP -iTCP:9991 -sTCP:LISTEN




