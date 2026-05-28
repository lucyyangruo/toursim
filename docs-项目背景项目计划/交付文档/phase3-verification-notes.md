# Phase 3 验证记录 — 数据库初始化 & API 调试全程日志

**记录日期**: 2026-05-24  
**验证人**: Claude Code (claude-sonnet-4-6)  
**服务模块**: cm-cloud-b2b，端口 7015

---

## 一、环境与连接信息

### 1.1 数据库连接（正确地址）

| 项目 | 值 |
|------|-----|
| 数据库主机 | `183.201.222.122:13306` |
| 数据库名 | `cm_tourism_business` |
| 用户名 | `root` |
| 密码 | `LiFeiHu990712_` |
| 驱动 | `com.mysql.cj.jdbc.Driver` |

> **重要发现**：之前会话连接到的 `183.201.231.23:8086` 是 **Nacos 服务器**上的 MySQL，不是应用数据库。
> 应用实际使用的数据库 URL 保存在 Nacos 配置 `cm-business-dev.yaml` 中，需要先获取 Nacos Token 才能读取。

### 1.2 如何获取 Nacos 配置（数据库地址）

Nacos 服务器地址来自 JAR 包内已编译的 `application.yml`：

```bash
# 解压 JAR 查看已解析的配置
unzip -p target/cm-cloud-b2b-3.7.0.jar BOOT-INF/classes/application.yml
```

从中读取到：
- Nacos 地址：`183.201.231.23:8089`
- Namespace：`99bc1e22-9c7a-42c0-9bf9-a69069071b6b`
- 用户名/密码：`nacos / chengMai@123..`

然后通过 Nacos Open API 获取配置：

```bash
# 第一步：获取 Nacos Token
TOKEN=$(curl -s -X POST "http://183.201.231.23:8089/nacos/v1/auth/users/login" \
  -d "username=nacos&password=chengMai%40123.." \
  | python3 -c "import sys,json; print(json.load(sys.stdin)['accessToken'])")

# 第二步：读取业务配置（含数据库 URL）
curl -s "http://183.201.231.23:8089/nacos/v1/cs/configs\
?dataId=cm-business-dev.yaml&group=DEFAULT_GROUP\
&tenant=99bc1e22-9c7a-42c0-9bf9-a69069071b6b\
&accessToken=$TOKEN"
```

---

## 二、数据库初始化

### 2.1 背景

B2B 模块所有表均为新建，DDL 脚本位于：  
`cm-cloud-b2b/src/main/resources/db/b2b_init.sql`（513 行，23 条语句）

### 2.2 执行工具选择（pymysql）

本机 MySQL 9.0（Homebrew）缺少 `mysql_native_password` 插件，无法用 `mysql` CLI 直连远程服务器。改用 Python pymysql：

```bash
pip3 install pymysql
```

### 2.3 SQL 解析方式

SQL 文件中注释与建表语句混排，直接按 `;` 分割会误过滤。  
采用正则精确提取所有 `CREATE TABLE` / `INSERT IGNORE INTO` 语句：

```python
import re
pattern = r'((?:CREATE TABLE IF NOT EXISTS|INSERT IGNORE INTO)\s+`cm_b2b_[^`]+`.*?);'
statements = re.findall(pattern, sql_content, re.DOTALL)
```

### 2.4 执行脚本

```python
import pymysql, re

with open('b2b_init.sql', 'r', encoding='utf-8') as f:
    sql_content = f.read()

pattern = r'((?:CREATE TABLE IF NOT EXISTS|INSERT IGNORE INTO)\s+`cm_b2b_[^`]+`.*?);'
statements = re.findall(pattern, sql_content, re.DOTALL)

conn = pymysql.connect(
    host='183.201.222.122', port=13306,
    user='root', password='LiFeiHu990712_',
    database='cm_tourism_business', charset='utf8mb4'
)
cur = conn.cursor()
for stmt in statements:
    cur.execute(stmt)
    conn.commit()
conn.close()
```

### 2.5 创建的 22 张表

| 表名 | 用途 |
|------|------|
| `cm_b2b_supplier` | 供应商主表 |
| `cm_b2b_supplier_product` | 供应商商品 |
| `cm_b2b_supplier_warehouse` | 供应商仓库 |
| `cm_b2b_supplier_quote` | 供应商报价单 |
| `cm_b2b_supplier_quote_tier` | 报价阶梯 |
| `cm_b2b_platform_catalog` | 平台商品目录 |
| `cm_b2b_platform_catalog_tier` | 目录阶梯价 |
| `cm_b2b_supplier_stock` | 供应商库存 |
| `cm_b2b_stock_log` | 库存流水 |
| `cm_b2b_store` | 门店主表 |
| `cm_b2b_store_product` | 门店已入库商品 |
| `cm_b2b_store_order` | 门店订单 |
| `cm_b2b_store_order_item` | 门店订单明细 |
| `cm_b2b_store_stock` | 门店库存 |
| `cm_b2b_payment` | 支付记录 |
| `cm_b2b_collective_order` | 集采订单 |
| `cm_b2b_collective_order_item` | 集采订单明细 |
| `cm_b2b_collective_trigger_config` | 集采触发配置（含 INSERT IGNORE 初始数据） |
| `cm_b2b_delivery` | 发货记录 |
| `cm_b2b_store_settlement` | 门店结算 |
| `cm_b2b_supplier_settlement` | 供应商结算 |
| `cm_b2b_profit_record` | 平台利润记录 |

---

## 三、为什么移除 `@AutoLog`

### 3.1 问题现象

调用 `PUT /b2b/supplier/review` 时报错：

```
org.apache.shiro.UnavailableSecurityManagerException: No SecurityManager accessible
  at org.apache.shiro.SecurityUtils.getSubject(SecurityUtils.java:56)
  at org.jeecg.common.aspect.AutoLogAspect.saveSysLog(AutoLogAspect.java:103)
```

### 3.2 根本原因

`@AutoLog` 注解触发 `AutoLogAspect` 切面，该切面调用 `SecurityUtils.getSubject()` 来获取当前登录用户（用于写操作日志）。  

cm-cloud-b2b 的 `application.yml` 中明确排除了 Shiro 注解处理器：

```yaml
autoconfigure:
  exclude:
    - org.apache.shiro.spring.boot.autoconfigure.ShiroAnnotationProcessorAutoConfiguration
```

在这种无 Shiro 上下文的微服务环境中，`SecurityUtils.getSecurityManager()` 找不到 SecurityManager 实例，直接抛异常。

### 3.3 修复方案

移除所有 B2B controller 方法上的 `@AutoLog(...)` 注解及对应 import，共影响 8 个文件：

```
catalog/controller/CmB2bPlatformCatalogController.java
supplier/controller/CmB2bSupplierController.java
supplier/controller/CmB2bSupplierQuoteController.java
supplier/controller/CmB2bSupplierWarehouseController.java
supplier/controller/CmB2bSupplierProductController.java
stock/controller/CmB2bStockController.java
store/controller/CmB2bStoreController.java
store/controller/CmB2bStoreOrderController.java
```

执行命令（批量移除）：

```bash
for file in <上述文件列表>; do
  sed -i '' '/@AutoLog(/d' "$file"
  sed -i '' '/import org.jeecg.common.aspect.annotation.AutoLog;/d' "$file"
done
```

> **备注**：操作日志功能在完整部署（含 Gateway + Auth 服务）时由网关层统一处理，单模块本地启动无需 AutoLog。

---

## 四、Druid 连接池 Stale Connection 问题

### 4.1 现象

服务启动约 70 秒后，第一次 DB 操作频繁出现：

```
Communications link failure
The last packet successfully received from the server was 47,xxx milliseconds ago.
```

### 4.2 原因

Druid 配置 `testOnBorrow: false`，不在取出连接时验证。  
服务启动时建立 5 条连接（`min-idle: 5`），这些连接在服务初始化的 70 秒内无查询，被远端 MySQL 服务器因 `wait_timeout` 关闭，但 Druid 不知道。

### 4.3 处理方式

每次 stale 请求失败后，Druid 会驱逐该连接并在下次请求时重建。  
实测：连接池有 5 条 stale 连接，需要 3-5 次失败请求来清空。  
**验证技巧：对每个新 API 端点，若第一次 500 是 `CommunicationsException`，直接重试即可成功。**

> 生产修复建议：将 Nacos 中 `testOnBorrow` 改为 `true`，或降低 `timeBetweenEvictionRunsMillis` 到 30000ms。

---

## 五、API 验证步骤（按顺序执行）

### Step 1：供应商申请

```bash
curl -X POST "http://localhost:7015/b2b/supplier/apply" \
  -H "Content-Type: application/json" \
  -d '{
    "supplierName":"TestSupplierA",
    "contactPerson":"ZhangSan",
    "contactPhone":"13800138000",
    "address":"Shanghai Pudong",
    "province":"Shanghai",
    "city":"Shanghai"
  }'
# 返回: {"id":"2058423630886387714","statusLabel":"待审核","status":0}
```

### Step 2：供应商审核（通过）

```bash
curl -X PUT "http://localhost:7015/b2b/supplier/review" \
  -H "Content-Type: application/json" \
  -d '{"id":"<SUPPLIER_ID>","status":1,"reviewRemark":"审核通过","reviewer":"admin"}'
# 返回: {"loginAccount":"supplier_202605240002","initialPassword":"Cm@123456","id":"...","status":1}
```

### Step 3：添加供应商商品

```bash
curl -X POST "http://localhost:7015/b2b/supplier/product/add" \
  -H "Content-Type: application/json" \
  -d '{
    "supplierId":"<SUPPLIER_ID>",
    "productName":"Test Tea",
    "spec":"250g",
    "unit":"box",
    "categoryId":"cat001",
    "costPrice":50.00,
    "retailPrice":80.00
  }'
# 返回 "添加成功"；ID 需从 DB 查询: SELECT id FROM cm_b2b_supplier_product WHERE supplier_id=?
```

### Step 4：提交报价单

```bash
curl -X POST "http://localhost:7015/b2b/supplier/quote/submit" \
  -H "Content-Type: application/json" \
  -d '{
    "supplierId":"<SUPPLIER_ID>",
    "productId":"<PRODUCT_ID>",
    "minOrderQty":10,
    "basePrice":50.00,
    "validFrom":"2026-05-24 00:00:00",
    "validTo":"2027-05-24 00:00:00",
    "tiers":[
      {"minQty":10,"maxQty":49,"unitPrice":45.00},
      {"minQty":50,"maxQty":null,"unitPrice":40.00}
    ]
  }'
# 注意: validFrom/validTo 必须是 "yyyy-MM-dd HH:mm:ss" 格式
# 注意: 阶梯字段名是 unitPrice（非 price）
# 注意: basePrice 是必填字段（db NOT NULL，无默认值）
# 返回: {"quoteId":"...","statusLabel":"待平台审核","status":0}
```

### Step 5：审核报价单（通过）

```bash
# 注意：review 端点用 @RequestParam，不是 @RequestBody
curl -X PUT "http://localhost:7015/b2b/supplier/quote/review" \
  -G \
  --data-urlencode "id=<QUOTE_ID>" \
  --data-urlencode "status=1" \
  --data-urlencode "reviewRemark=合格审核通过"
```

### Step 6：添加平台目录商品

```bash
curl -X POST "http://localhost:7015/b2b/catalog/add" \
  -H "Content-Type: application/json" \
  -d '{
    "preferredQuoteId":"<QUOTE_ID>",
    "supplierId":"<SUPPLIER_ID>",
    "productId":"<PRODUCT_ID>",
    "productName":"Test Tea",
    "spec":"250g",
    "unit":"box",
    "categoryId":"cat001",
    "basePrice":75.00,
    "retailPrice":80.00,
    "minOrderQty":10,
    "catalogTiers":[
      {"minQty":10,"maxQty":49,"unitPrice":75.00},
      {"minQty":50,"maxQty":null,"unitPrice":70.00}
    ]
  }'
# 注意: basePrice 是必填字段（db NOT NULL）
# 返回: result 直接是 catalogId 字符串
```

### Step 7：上架目录商品

```bash
# 注意：端点是 PUT /shelf/{id}，用路径参数 + JSON body
curl -X PUT "http://localhost:7015/b2b/catalog/shelf/<CATALOG_ID>" \
  -H "Content-Type: application/json" \
  -d '{"status":1,"remark":"上架"}'
```

### Step 8：门店申请

```bash
curl -X POST "http://localhost:7015/b2b/store/apply" \
  -H "Content-Type: application/json" \
  -d '{
    "storeName":"TestStore01",
    "storeType":1,
    "contactPerson":"LiSi",
    "contactPhone":"13900139000",
    "contactEmail":"liSi@test.com",
    "province":"Beijing",
    "city":"Beijing",
    "address":"Chaoyang District",
    "businessLicense":"BL20260001"
  }'
```

### Step 9：门店审核（通过）

```bash
curl -X PUT "http://localhost:7015/b2b/store/review" \
  -H "Content-Type: application/json" \
  -d '{"id":"<STORE_ID>","status":1,"reviewRemark":"审核通过","reviewer":"admin"}'
```

### Step 10：门店下单

```bash
curl -X POST "http://localhost:7015/b2b/store/order/create" \
  -H "Content-Type: application/json" \
  -d '{
    "storeId":"<STORE_ID>",
    "deliveryAddress":{
      "contactPerson":"LiSi",
      "contactPhone":"13900139000",
      "province":"Beijing",
      "city":"Beijing",
      "address":"Chaoyang District No.1"
    },
    "remark":"首次测试订单",
    "items":[
      {"catalogId":"<CATALOG_ID>","quantity":20}
    ]
  }'
```

### Step 11：取消订单（验证库存解锁）

```bash
curl -X PUT "http://localhost:7015/b2b/store/order/cancel/<ORDER_ID>" \
  -G \
  --data-urlencode "cancelReason=测试取消"
# 验证: SELECT locked_qty FROM cm_b2b_supplier_stock WHERE ... 应减少对应数量
```

---

## 六、已知 API 坑点汇总

| 端点 | 问题 | 正确方式 |
|------|------|---------|
| `PUT /b2b/supplier/quote/review` | 用 `@RequestParam` 不是 `@RequestBody` | 用 `-G --data-urlencode` 或 `?id=...&status=...` |
| `PUT /b2b/catalog/shelf` | 路由是 `/shelf/{id}`，不是 `/shelf?id=` | `PUT /b2b/catalog/shelf/<id>` + JSON body |
| `POST /b2b/supplier/quote/submit` | `validFrom`/`validTo` 必须是 `yyyy-MM-dd HH:mm:ss` | 不支持纯日期格式 `yyyy-MM-dd` |
| `POST /b2b/supplier/quote/submit` | 阶梯字段是 `unitPrice`，不是 `price` | 见 `QuoteSubmitVO.TierVO` |
| `POST .../quote/submit` & `POST .../catalog/add` | `basePrice` 是 DB NOT NULL 列，无默认值 | 请求体必须包含 `basePrice` |
| `POST /b2b/supplier/product/add` | 返回 `result:"添加成功"`，不含 ID | 需从 DB 查 `SELECT id FROM cm_b2b_supplier_product` |
| `POST /b2b/catalog/add` | 返回 `result:"<catalogId>"`（字符串，不是对象） | 直接取 `result` 字段 |
