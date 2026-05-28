# Phase 0 交付文档 — B2B 集采模块工程骨架

> 交付日期：2026-05-22  
> 阶段：Phase 0 — 工程脚手架 + SQL 初始化  
> 状态：✅ 已完成

---

## 一、交付目标

建立 `cm-cloud-b2b` 微服务模块骨架，可编译启动（各业务 Controller 为后续 Phase 填充）。包含：启动类、枚举、公共常量、工具类、数据库初始化脚本。

---

## 二、文件交付清单

### 2.1 模块结构

```
cm-server-cloud/
├── pom.xml                          ← 新增 <module>cm-cloud-b2b</module>
└── cm-cloud-b2b/
    ├── pom.xml
    └── src/
        ├── main/
        │   ├── java/org/jeecg/
        │   │   ├── B2bCloudApplication.java
        │   │   └── b2b/common/
        │   │       ├── constant/B2bConstants.java
        │   │       ├── enums/OrderStatusEnum.java
        │   │       ├── enums/CollectiveOrderStatusEnum.java
        │   │       ├── enums/DeliveryStatusEnum.java
        │   │       ├── enums/PaymentStatusEnum.java
        │   │       ├── util/OrderNoGenerator.java
        │   │       └── util/PriceTierCalculator.java
        │   └── resources/
        │       ├── application.yml
        │       ├── logback-spring.xml
        │       └── db/b2b_init.sql
        └── test/java/org/jeecg/
            └── B2bApplicationTests.java
```

### 2.2 各文件说明

| 文件路径（相对 cm-cloud-b2b） | 类型 | 说明 |
|-------------------------------|------|------|
| `pom.xml` | 配置 | 依赖：jeecg-boot-starter-cloud、cm-boot-base-core、cm-system-cloud-api、redisson 3.17.7 |
| `src/main/resources/application.yml` | 配置 | 端口 7015，Nacos `183.201.231.23:8089`，namespace `99bc1e22-9c7a-42c0-9bf9-a69069071b6b`，共享配置 `cm.yaml` + `cm-business-dev.yaml` |
| `src/main/resources/logback-spring.xml` | 配置 | 日志滚动输出到 `../logs/cm-cloud-b2b-*.log`，保留 30 天 |
| `src/main/resources/db/b2b_init.sql` | SQL | 20 张表 CREATE TABLE（含 IF NOT EXISTS），触发配置初始数据 1 条 |
| `src/main/java/org/jeecg/B2bCloudApplication.java` | Java | 启动类，含 `@MapperScan`、`@EnableFeignClients`、`@EnableScheduling`、网关刷新逻辑 |
| `b2b/common/constant/B2bConstants.java` | Java | 全模块公共常量：单号前缀、锁key、状态码、支付方式等 |
| `b2b/common/enums/OrderStatusEnum.java` | Java | 门店采购单状态（0~8），含 `getLabelByCode()` |
| `b2b/common/enums/CollectiveOrderStatusEnum.java` | Java | 集采汇总单状态（0~6） |
| `b2b/common/enums/DeliveryStatusEnum.java` | Java | 发货收货单状态（0~3） |
| `b2b/common/enums/PaymentStatusEnum.java` | Java | 支付状态（0~3） |
| `b2b/common/util/OrderNoGenerator.java` | Java | 单据号生成器：日期 + 原子自增，支持 B2B/CL/DL/SS/PS 前缀 |
| `b2b/common/util/PriceTierCalculator.java` | Java | 阶梯价计算工具：`TierItem` 接口 + `calcPrice()` + `calcSubtotal()` |
| `src/test/java/org/jeecg/B2bApplicationTests.java` | 测试 | Spring Boot 上下文加载测试桩 |

---

## 三、关键配置参数

| 参数 | 值 |
|------|-----|
| 服务端口 | `7015` |
| 服务名（Nacos） | `cm-cloud-b2b` |
| Nacos 地址 | `183.201.231.23:8089` |
| Nacos 命名空间 | `99bc1e22-9c7a-42c0-9bf9-a69069071b6b` |
| Nacos 分组 | `DEFAULT_GROUP` |
| Nacos 用户名 | `nacos` |
| 共享 Nacos 配置 | `cm.yaml`、`cm-business-dev.yaml` |
| Redis/Redisson | `jeecg-boot-redis:6379`（Docker 内网，无密码，STANDALONE） |
| 数据库地址 | `183.201.222.122:13306` |
| 数据库名 | `cm_tourism_business`，表前缀 `cm_b2b_` |
| 数据库用户名 | `root` |
| 数据库密码 | `LiFeiHu990712_` |
| ⚠️ 注意 | `183.201.231.23` 是 Nacos 服务器，其 8086 端口为 Nacos 自身的元数据库，**不是业务库** |
| MapperScan | `org.jeecg.b2b.**.mapper` |

---

## 四、数据库表清单（共 20 张，均新建）

| 分类 | 表名 | 说明 |
|------|------|------|
| 供应商端 | `cm_b2b_supplier` | 供应商主表 |
| | `cm_b2b_supplier_product` | 供应商商品档案 |
| | `cm_b2b_supplier_warehouse` | 供应商实际仓库 |
| | `cm_b2b_supplier_quote` | 供应商报价单（内部价） |
| | `cm_b2b_supplier_quote_tier` | 供应商报价阶梯 |
| 平台目录 | `cm_b2b_platform_catalog` | 平台商品目录（外部价） |
| | `cm_b2b_platform_catalog_tier` | 平台目录阶梯价 |
| 库存 | `cm_b2b_supplier_stock` | 供应商可售库存虚拟账本 |
| | `cm_b2b_stock_log` | 库存变动日志 |
| 门店端 | `cm_b2b_store` | 门店主表 |
| | `cm_b2b_store_product` | 门店商品档案 |
| | `cm_b2b_store_order` | 门店采购单 |
| | `cm_b2b_store_order_item` | 门店订单明细 |
| | `cm_b2b_store_stock` | 门店虚拟库存 |
| 支付 | `cm_b2b_payment` | 支付记录（V1 人工确认，预留第三方字段） |
| 集采流程 | `cm_b2b_collective_order` | 集采汇总单 |
| | `cm_b2b_collective_order_item` | 集采明细 |
| | `cm_b2b_collective_trigger_config` | 集采触发配置（含初始数据） |
| | `cm_b2b_delivery` | 发货收货单 |
| 结算 | `cm_b2b_store_settlement` | 门店付平台结算单 |
| | `cm_b2b_supplier_settlement` | 平台付供应商结算单 |
| | `cm_b2b_profit_record` | 差价利润记录（审计） |

> 注：实际共 20 张业务表（`cm_b2b_profit_record` 计入结算分类，未重复计算触发配置）。  
> SQL 文件位置：`cm-cloud-b2b/src/main/resources/db/b2b_init.sql`

---

## 五、验证方式

```bash
# 编译验证（在 cm-server-cloud 根目录执行）
mvn compile -pl cm-cloud-b2b -am

# 执行 SQL 初始化（连接目标库 cm_tourism_business）
mysql -u root -p cm_tourism_business < cm-cloud-b2b/src/main/resources/db/b2b_init.sql

# 验证表创建
mysql -u root -p -e "SHOW TABLES LIKE 'cm_b2b_%';" cm_tourism_business
```

---

## 六、后续 Phase 规划

| Phase | 内容 | 依赖 |
|-------|------|------|
| **Phase 1** | 供应商模块（Supplier + Product + Warehouse + Quote） | Phase 0 ✅ |
| **Phase 2** | 平台商品目录 + 库存管理 | Phase 1 |
| **Phase 3** | 门店模块 + 门店订单（含下单/锁库存/收货核心逻辑） | Phase 2 |
| **Phase 4** | 支付模块（V1 人工确认 + 第三方 TODO 桩） | Phase 3 |
| **Phase 5** | 集采管理 + 发货收货 + 定时任务 | Phase 4 |
| **Phase 6** | 结算 + 利润统计 | Phase 5 |
