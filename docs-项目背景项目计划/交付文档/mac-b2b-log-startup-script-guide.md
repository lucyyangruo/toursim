# Mac 后台日志方式启动 B2B 微服务

本文说明如何在 Mac 上用脚本启动 `cm-system`、`cm-cloud-b2b`、`cm-cloud-gateway`，并将日志保存到 `code/tourism/logs/`。

脚本位置：

```text
code/tourism/scripts/b2b-stack-log.sh
```

## 一、前置条件

确认 JDK 17：

```bash
/opt/homebrew/opt/openjdk@17/bin/java -version
```

确认 Redis：

```bash
brew services start redis
redis-cli ping
```

确认局域网 IP。你当前真实局域网 IP 是：

```text
192.168.10.123
```

`198.18.0.1` 是代理/TUN/Fake-IP 地址，不用于服务注册。

## 二、编译

```bash
cd /Users/macbook/Documents/workspace/OctoberNew/原型/project/sx-Cultural-Tourism/code/tourism

JAVA_HOME=/opt/homebrew/opt/openjdk@17 mvn package \
  -pl cm-server-cloud/cm-cloud-system,cm-server-cloud/cm-cloud-b2b,cm-server-cloud/cm-cloud-gateway \
  -DskipTests -P dev
```

## 三、授权脚本

```bash
cd /Users/macbook/Documents/workspace/OctoberNew/原型/project/sx-Cultural-Tourism/code/tourism
chmod +x scripts/b2b-stack-log.sh
```

## 四、启动全部服务

局域网联调启动：

```bash
DISCOVERY_IP=192.168.10.123 PREFERRED_NETWORKS=192.168.10 \
  ./scripts/b2b-stack-log.sh start all
```

启动顺序为：

```text
cm-system -> cm-cloud-b2b -> cm-cloud-gateway
```

端口：

```text
cm-system      8001
cm-cloud-b2b   7015
cm-gateway     9991
```

前端同事访问：

```text
http://192.168.10.123:9991
```

## 五、查看状态

```bash
./scripts/b2b-stack-log.sh status all
```

也可以用端口确认：

```bash
lsof -nP -iTCP:8001 -sTCP:LISTEN
lsof -nP -iTCP:7015 -sTCP:LISTEN
lsof -nP -iTCP:9991 -sTCP:LISTEN
```

## 六、查看日志

查看 B2B：

```bash
./scripts/b2b-stack-log.sh logs b2b
```

或直接：

```bash
tail -F /Users/macbook/Documents/workspace/OctoberNew/原型/project/sx-Cultural-Tourism/code/tourism/logs/cm-b2b.log
```

查看 system：

```bash
./scripts/b2b-stack-log.sh logs system
```

查看 gateway：

```bash
./scripts/b2b-stack-log.sh logs gateway
```

## 七、停止和重启

停止全部：

```bash
./scripts/b2b-stack-log.sh stop all
```

重启全部：

```bash
DISCOVERY_IP=192.168.10.123 PREFERRED_NETWORKS=192.168.10 \
  ./scripts/b2b-stack-log.sh restart all
```

只重启 B2B：

```bash
DISCOVERY_IP=192.168.10.123 PREFERRED_NETWORKS=192.168.10 \
  ./scripts/b2b-stack-log.sh restart b2b
```

## 八、脚本中的关键配置

脚本会自动清理终端代理变量：

```bash
unset HTTP_PROXY HTTPS_PROXY ALL_PROXY http_proxy https_proxy all_proxy
```

并设置直连：

```bash
NO_PROXY=localhost,127.0.0.1,::1,*.local,183.201.231.23,183.201.222.122,192.168.10.123
```

Java 启动时会加：

```bash
-Djava.net.useSystemProxies=false
-Dhttp.proxyHost=
-Dhttps.proxyHost=
-DsocksProxyHost=
-Dhttp.nonProxyHosts=localhost|127.*|10.*|172.16.*|172.30.*|192.168.*|183.201.*|*.local
```

Nacos 注册 IP 使用：

```bash
--spring.cloud.nacos.discovery.ip=192.168.10.123
--spring.cloud.inetutils.preferred-networks=192.168.10
--spring.cloud.inetutils.ignored-interfaces=utun.*,tun.*,tap.*,ppp.*,gif.*,stf.*,bridge.*
```

## 九、验证接口

登录：

```bash
curl -X POST http://192.168.10.123:9991/sys/login \
  -H 'Content-Type: application/json' \
  -d '{"username":"admin","password":"Cm@123qwe.."}'
```

带 token 访问：

```bash
curl "http://192.168.10.123:9991/b2b/catalog/list?pageNo=1&pageSize=5" \
  -H "X-Access-Token: <token>"
```

