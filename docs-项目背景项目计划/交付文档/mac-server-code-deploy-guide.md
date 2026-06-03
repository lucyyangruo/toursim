# Mac 联调服务器拉取代码与启动指南

本文用于在一台 Mac 服务器上拉取前后端代码、确认分支、编译后端，并启动 B2B 联调服务。

## 一、仓库地址

前端仓库：

```text
https://github.com/Monica-max-cpu/tourism
```

后端仓库：

```text
http://192.168.10.173/MaYu/tourism
```

后端目标分支：

```text
cm_lyr
```

## 二、准备目录

```bash
mkdir -p ~/workspace/tourism-dev
cd ~/workspace/tourism-dev
```

## 三、拉取前端代码

```bash
git clone https://github.com/Monica-max-cpu/tourism tourism-frontend
cd tourism-frontend
git branch -a
git status
```

如果需要切换指定分支：

```bash
git fetch --all --prune
git switch <branch-name>
```

更新代码：

```bash
git pull --ff-only
```

## 四、拉取后端代码

```bash
cd ~/workspace/tourism-dev
git clone -b cm_lyr http://192.168.10.173/MaYu/tourism tourism-backend
cd tourism-backend
git branch -vv
git status
```

如果已经 clone 过：

```bash
cd ~/workspace/tourism-dev/tourism-backend
git fetch --all --prune
git switch cm_lyr
git pull --ff-only
```

判断当前分支：

```bash
git branch --show-current
git branch -vv
```

查看远程地址：

```bash
git remote -v
```

## 五、安装基础环境

JDK 17：

```bash
brew install openjdk@17
/opt/homebrew/opt/openjdk@17/bin/java -version
```

Maven：

```bash
brew install maven
mvn -version
```

Redis：

```bash
brew install redis
brew services start redis
redis-cli ping
```

Docker 可选：

```bash
brew install --cask docker
open -a Docker
docker info
```

## 六、确认 Mac 服务器 IP

```bash
ifconfig | grep "inet "
```

选择真实局域网 IP，例如：

```text
192.168.10.123
```

不要使用代理/TUN/Fake-IP 地址，例如：

```text
198.18.0.1
```

## 七、编译后端

```bash
cd ~/workspace/tourism-dev/tourism-backend

JAVA_HOME=/opt/homebrew/opt/openjdk@17 mvn package \
  -pl cm-server-cloud/cm-cloud-system,cm-server-cloud/cm-cloud-b2b,cm-server-cloud/cm-cloud-gateway \
  -DskipTests -P dev
```

确认 JAR：

```bash
ls -lh cm-server-cloud/cm-cloud-system/target/cm-cloud-system-3.7.0.jar
ls -lh cm-server-cloud/cm-cloud-b2b/target/cm-cloud-b2b-3.7.0.jar
ls -lh cm-server-cloud/cm-cloud-gateway/target/cm-cloud-gateway-3.7.0.jar
```

## 八、后台日志方式启动后端

如果仓库中已有脚本：

```bash
chmod +x scripts/b2b-stack-log.sh

DISCOVERY_IP=192.168.10.123 PREFERRED_NETWORKS=192.168.10 \
  ./scripts/b2b-stack-log.sh start all
```

查看状态：

```bash
./scripts/b2b-stack-log.sh status all
```

查看日志：

```bash
./scripts/b2b-stack-log.sh logs gateway
./scripts/b2b-stack-log.sh logs b2b
./scripts/b2b-stack-log.sh logs system
```

停止：

```bash
./scripts/b2b-stack-log.sh stop all
```

## 九、Docker 方式启动后端

如果使用 Docker Compose 隔离环境，参考：

```text
docs-项目背景项目计划/交付文档/docker-microservice-deployment-guide.md
```

常用命令：

```bash
docker compose -f docker-compose-b2b-dev.yml up -d redis
docker compose -f docker-compose-b2b-dev.yml up -d system
docker compose -f docker-compose-b2b-dev.yml up -d b2b
docker compose -f docker-compose-b2b-dev.yml up -d gateway
docker compose -f docker-compose-b2b-dev.yml ps
```

停止：

```bash
docker compose -f docker-compose-b2b-dev.yml down
```

## 十、前端联调地址

前端同事只需要访问 gateway：

```text
http://192.168.10.123:9991
```

不要直接访问：

```text
http://192.168.10.123:7015
```

因为登录权限加入后，联调应走 gateway，由 gateway 处理 token 校验和路由。

## 十一、常用验证

端口：

```bash
lsof -nP -iTCP:8001 -sTCP:LISTEN
lsof -nP -iTCP:7015 -sTCP:LISTEN
lsof -nP -iTCP:9991 -sTCP:LISTEN
```

Redis：

```bash
redis-cli ping
```

登录：

```bash
curl -X POST http://192.168.10.123:9991/sys/login \
  -H 'Content-Type: application/json' \
  -d '{"username":"admin","password":"Cm@123qwe.."}'
```

B2B：

```bash
curl "http://192.168.10.123:9991/b2b/catalog/list?pageNo=1&pageSize=5" \
  -H "X-Access-Token: <token>"
```

## 十二、更新流程

后端更新：

```bash
cd ~/workspace/tourism-dev/tourism-backend
git fetch --all --prune
git switch cm_lyr
git pull --ff-only

JAVA_HOME=/opt/homebrew/opt/openjdk@17 mvn package \
  -pl cm-server-cloud/cm-cloud-system,cm-server-cloud/cm-cloud-b2b,cm-server-cloud/cm-cloud-gateway \
  -DskipTests -P dev

DISCOVERY_IP=192.168.10.123 PREFERRED_NETWORKS=192.168.10 \
  ./scripts/b2b-stack-log.sh restart all
```

前端更新：

```bash
cd ~/workspace/tourism-dev/tourism-frontend
git fetch --all --prune
git pull --ff-only
```

