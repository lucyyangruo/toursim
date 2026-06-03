# Docker 微服务隔离部署指南

本文用于在 Mac 上用 Docker 隔离启动 B2B 联调所需的后端微服务，参考了 `b2b-service-startup-guide.md` 中“八、自己复现过程”和“九、全流程启动服务”。

## 一、适用场景

当前联调路径建议为：

```text
前端同事 -> http://192.168.10.123:9991 -> Docker gateway -> Docker b2b/system -> 远程 Nacos/MySQL
```

你的网卡里出现了两个 IPv4：

```text
198.18.0.1      代理/TUN/Fake-IP 地址，不用于服务注册和前端联调
192.168.10.123 真实局域网 IP，前端同事访问 gateway 使用它
```

Docker 隔离的核心收益是：容器内 Java 进程看到的是容器网卡，例如 `eth0 -> 172.30.10.x`，不会像宿主机 Java 进程那样枚举到 macOS 的 `utun`、`198.18.0.1` 等代理虚拟网卡。

## 二、检测 Docker 是否安装

```bash
docker --version
docker compose version
docker info
```

预期能看到 Docker 版本和 Compose 版本。如果 `docker info` 报 Docker daemon 未运行，先启动 Docker Desktop。

如果未安装 Docker Desktop，可用 Homebrew 安装：

```bash
brew install --cask docker
open -a Docker
```

启动后再次执行：

```bash
docker info
```

## 三、检测 Docker 是否被宿主机代理影响

### 1. 查看容器内是否有代理变量

```bash
docker run --rm alpine env | grep -i proxy
```

如果看到 `HTTP_PROXY`、`HTTPS_PROXY`、`ALL_PROXY`，说明 Docker 或容器可能被注入代理。

### 2. 查看 Docker Desktop 代理配置

```bash
docker info | grep -i proxy
```

### 3. 对比宿主机和容器公网出口

宿主机：

```bash
curl -s https://ipinfo.io/ip
```

容器：

```bash
docker run --rm curlimages/curl:latest curl -s https://ipinfo.io/ip
```

判断：

```text
两者都是代理出口：Docker 出站可能也被 TUN/代理接管
宿主机是代理出口，Docker 是真实出口：Docker 基本没有被代理接管
两者都是真实出口：当前没有明显代理接管
```

### 4. 检测容器访问 Nacos 和 MySQL

Nacos：

```bash
docker run --rm curlimages/curl:latest \
  curl -v --connect-timeout 5 http://183.201.231.23:8089/nacos
```

MySQL 端口：

```bash
docker run --rm alpine sh -c "apk add --no-cache busybox-extras >/dev/null && nc -vz 183.201.222.122 13306"
```

如果这些命令超时，而宿主机可以访问，优先检查 Docker Desktop 代理配置和代理软件 TUN 规则。

## 四、代理软件建议

在 Clash、Surge、Proxifier 等代理软件中，建议把以下地址加入 DIRECT：

```text
127.0.0.0/8
192.168.0.0/16
172.30.10.0/24
183.201.231.23/32   # Nacos
183.201.222.122/32  # B2B 业务 MySQL
```

如果代理软件开启了 TUN、Fake-IP、Auto Route、Strict Route、Route All，这些规则尤其重要。

## 五、准备后端 JAR

在 `code/tourism` 根目录编译：

```bash
cd /Users/macbook/Documents/workspace/OctoberNew/原型/project/sx-Cultural-Tourism/code/tourism

JAVA_HOME=/opt/homebrew/opt/openjdk@17 mvn package \
  -pl cm-server-cloud/cm-cloud-system,cm-server-cloud/cm-cloud-b2b,cm-server-cloud/cm-cloud-gateway \
  -DskipTests -P dev
```

确认产物存在：

```bash
ls -lh cm-server-cloud/cm-cloud-system/target/cm-cloud-system-3.7.0.jar
ls -lh cm-server-cloud/cm-cloud-b2b/target/cm-cloud-b2b-3.7.0.jar
ls -lh cm-server-cloud/cm-cloud-gateway/target/cm-cloud-gateway-3.7.0.jar
```

## 六、推荐 Docker Compose 配置

新建 `docker-compose-b2b-dev.yml`：

```yaml
services:
  redis:
    image: redis:5.0
    container_name: b2b-dev-redis
    ports:
      - "6379:6379"
    networks:
      b2b-dev:
        ipv4_address: 172.30.10.10

  system:
    image: eclipse-temurin:17-jre
    container_name: b2b-dev-system
    working_dir: /app
    volumes:
      - ./cm-server-cloud/cm-cloud-system/target/cm-cloud-system-3.7.0.jar:/app/app.jar
      - ./logs/docker:/app/logs
    command: >
      java
      -Djava.net.useSystemProxies=false
      -Dhttp.proxyHost=
      -Dhttps.proxyHost=
      -DsocksProxyHost=
      -Dhttp.nonProxyHosts=localhost|127.*|10.*|172.*|192.168.*|183.201.*|*.local
      -jar app.jar
      --spring.profiles.active=dev
      --spring.cloud.nacos.discovery.ip=172.30.10.11
      --spring.cloud.inetutils.preferred-networks=172.30.10
      --spring.cloud.inetutils.ignored-interfaces=utun.*,tun.*,tap.*,ppp.*,gif.*,stf.*,bridge.*
    ports:
      - "8001:8001"
    environment:
      HTTP_PROXY:
      HTTPS_PROXY:
      ALL_PROXY:
      http_proxy:
      https_proxy:
      all_proxy:
      NO_PROXY: localhost,127.0.0.1,redis,system,b2b,gateway,183.201.231.23,183.201.222.122
      no_proxy: localhost,127.0.0.1,redis,system,b2b,gateway,183.201.231.23,183.201.222.122
    networks:
      b2b-dev:
        ipv4_address: 172.30.10.11

  b2b:
    image: eclipse-temurin:17-jre
    container_name: b2b-dev-b2b
    working_dir: /app
    volumes:
      - ./cm-server-cloud/cm-cloud-b2b/target/cm-cloud-b2b-3.7.0.jar:/app/app.jar
      - ./logs/docker:/app/logs
    command: >
      java
      -Djava.net.useSystemProxies=false
      -Dhttp.proxyHost=
      -Dhttps.proxyHost=
      -DsocksProxyHost=
      -Dhttp.nonProxyHosts=localhost|127.*|10.*|172.*|192.168.*|183.201.*|*.local
      -jar app.jar
      --spring.profiles.active=dev
      --mybatis-plus.mapper-locations=classpath*:mapper/**/*Mapper.xml,classpath*:org/jeecg/modules/**/xml/*Mapper.xml
      --spring.datasource.dynamic.primary=master
      --spring.datasource.dynamic.datasource.master.url=jdbc:mysql://183.201.222.122:13306/cm_tourism_business?characterEncoding=UTF-8&useUnicode=true&useSSL=false&tinyInt1isBit=false&allowPublicKeyRetrieval=true&serverTimezone=Asia/Shanghai
      --spring.datasource.dynamic.datasource.master.username=root
      --spring.datasource.dynamic.datasource.master.password=LiFeiHu990712_
      --spring.datasource.dynamic.datasource.master.driver-class-name=com.mysql.cj.jdbc.Driver
      --spring.cloud.nacos.discovery.ip=172.30.10.12
      --spring.cloud.inetutils.preferred-networks=172.30.10
      --spring.cloud.inetutils.ignored-interfaces=utun.*,tun.*,tap.*,ppp.*,gif.*,stf.*,bridge.*
    ports:
      - "7015:7015"
    environment:
      HTTP_PROXY:
      HTTPS_PROXY:
      ALL_PROXY:
      http_proxy:
      https_proxy:
      all_proxy:
      NO_PROXY: localhost,127.0.0.1,redis,system,b2b,gateway,183.201.231.23,183.201.222.122
      no_proxy: localhost,127.0.0.1,redis,system,b2b,gateway,183.201.231.23,183.201.222.122
    depends_on:
      - redis
      - system
    networks:
      b2b-dev:
        ipv4_address: 172.30.10.12

  gateway:
    image: eclipse-temurin:17-jre
    container_name: b2b-dev-gateway
    working_dir: /app
    volumes:
      - ./cm-server-cloud/cm-cloud-gateway/target/cm-cloud-gateway-3.7.0.jar:/app/app.jar
      - ./logs/docker:/app/logs
    command: >
      java
      -Djava.net.useSystemProxies=false
      -Dhttp.proxyHost=
      -Dhttps.proxyHost=
      -DsocksProxyHost=
      -Dhttp.nonProxyHosts=localhost|127.*|10.*|172.*|192.168.*|183.201.*|*.local
      -jar app.jar
      --spring.profiles.active=dev
      --spring.cloud.nacos.discovery.ip=172.30.10.13
      --spring.cloud.inetutils.preferred-networks=172.30.10
      --spring.cloud.inetutils.ignored-interfaces=utun.*,tun.*,tap.*,ppp.*,gif.*,stf.*,bridge.*
    ports:
      - "9991:9991"
    environment:
      HTTP_PROXY:
      HTTPS_PROXY:
      ALL_PROXY:
      http_proxy:
      https_proxy:
      all_proxy:
      NO_PROXY: localhost,127.0.0.1,redis,system,b2b,gateway,183.201.231.23,183.201.222.122
      no_proxy: localhost,127.0.0.1,redis,system,b2b,gateway,183.201.231.23,183.201.222.122
    depends_on:
      - system
      - b2b
    networks:
      b2b-dev:
        ipv4_address: 172.30.10.13

networks:
  b2b-dev:
    driver: bridge
    ipam:
      config:
        - subnet: 172.30.10.0/24
```

## 七、启动与查看日志

```bash
cd /Users/macbook/Documents/workspace/OctoberNew/原型/project/sx-Cultural-Tourism/code/tourism
mkdir -p logs/docker

docker compose -f docker-compose-b2b-dev.yml up -d redis
docker compose -f docker-compose-b2b-dev.yml up -d system
docker compose -f docker-compose-b2b-dev.yml up -d b2b
docker compose -f docker-compose-b2b-dev.yml up -d gateway
```

查看状态：

```bash
docker compose -f docker-compose-b2b-dev.yml ps
```

查看日志：

```bash
docker logs -f b2b-dev-system
docker logs -f b2b-dev-b2b
docker logs -f b2b-dev-gateway
```

停止：

```bash
docker compose -f docker-compose-b2b-dev.yml down
```

## 八、验证联调

本机验证 gateway：

```bash
curl http://127.0.0.1:9991
curl http://192.168.10.123:9991
```

前端同事访问：

```text
http://192.168.10.123:9991
```

登录后访问 B2B 接口：

```bash
curl -X POST http://192.168.10.123:9991/sys/login \
  -H 'Content-Type: application/json' \
  -d '{"username":"admin","password":"Cm@123qwe.."}'

curl "http://192.168.10.123:9991/b2b/catalog/list?pageNo=1&pageSize=5" \
  -H "X-Access-Token: <token>"
```

## 九、排查重点

Nacos 中不应出现：

```text
198.18.0.1
```

本 Docker Compose 方案下，Nacos 里预期看到：

```text
cm-system     172.30.10.11
cm-cloud-b2b  172.30.10.12
cm-gateway    172.30.10.13
```

如果 gateway 路由不到 B2B，先检查：

```bash
docker logs -f b2b-dev-gateway
docker logs -f b2b-dev-b2b
docker run --rm curlimages/curl:latest curl -v --connect-timeout 5 http://183.201.231.23:8089/nacos
```

