# sx-Cultural-Tourism 项目概述

## 技术栈

| 层次 | 技术 |
|------|------|
| 基础框架 | JeecgBoot 3.7.0，Spring Boot 2.7.18 |
| 微服务 | Spring Cloud 2021.0.3 + Spring Cloud Alibaba 2021.0.1.0 |
| 服务注册/配置 | Nacos 2.0.4 |
| ORM | MyBatis-Plus 3.5.3.2 + Druid 连接池 |
| 分布式事务 | SEATA 1.5.2 |
| 数据库 | MySQL（主），兼容 PostgreSQL / Oracle / SQLServer / DM8 / KingbaseES |
| 缓存 | Redis 5.0 |
| 文件存储 | MinIO / 阿里云 OSS |
| 支付 | 通联支付 + 微信支付 + 支付宝 |
| 设备集成 | 大华 SDK（闸机/摄像头） |
| 小程序 | 微信小程序（weixin-java-miniapp） |
| Java 版本 | JDK 17（tickets 模块），其余 JDK 8/17 均可 |

---

## 微服务列表

| 服务名 | 端口 | 说明 |
|--------|------|------|
| cm-cloud-gateway | 9999 | API 网关，统一路由 |
| cm-cloud-nacos | 8848 | 服务注册与配置中心 |
| cm-cloud-system | 8001 | 系统管理（用户/权限/菜单/定时任务） |
| cm-cloud-tickets | 9876 | 票务核心（景区+博物馆+闸机+支付） |
| cm-cloud-supply | 7014 | 供应链管理 |
| cm-cloud-inventory | — | 库存管理 |
| cm-cloud-demand | — | 需求/采购管理 |
| cm-cloud-shop | — | 电商商城 |

---

## 数据库配置

### 业务数据库（主库）

**配置文件路径：**
```
cm-server-cloud/cm-cloud-system/src/main/resources/jeecg/jeecg_database.properties
```

```properties
url=jdbc:mysql://183.201.231.23:8086/cm_tourism_business
username=root
password=chengMai@123..
database_name=cm_tourism_business
```

### 运行时配置（Nacos 下发）

```
cm-server-cloud/cm-cloud-nacos/docs/config/jeecg-dev.yaml      # 业务库 + Redis 地址
cm-server-cloud/cm-cloud-nacos/docs/config/jeecg.yaml          # 全局公共配置
cm-server-cloud/cm-cloud-nacos/src/main/resources/application-mysql.yml  # Nacos 自身 MySQL
```

---

## 数据库表清单

### 票务模块（cm-cloud-tickets）

| 表名 | 说明 |
|------|------|
| cm_scenic_spot | 景区信息 |
| cm_scenic_ticket | 景区门票配置 |
| cm_scenic_device | 景区设备 |
| cm_museum | 博物馆信息 |
| cm_museum_reserve | 博物馆预约记录 |
| cm_museum_interval | 预约时间段配置 |
| cm_museum_machine | 博物馆闸机设备 |
| cm_museum_reserve_group | 预约分组 |
| cm_museum_reserve_ticket | 预约票据 |
| cm_ticket_order | 票务订单（支付主体） |
| cm_ticket_stub | 票根/核销凭证 |
| cm_ticket_item | 订单票项明细 |
| cm_ticket_refund_info | 退票信息 |
| cm_ticket_verification | 核销记录 |
| cm_ticket_command | 闸机控制指令 |
| cm_dh_user_write_off | 大华设备核销日志 |
| cm_combined_ticket | 套票配置 |
| cm_union_ticket_info | 联票信息 |

### 库存模块（cm-cloud-inventory）

| 表名 | 说明 |
|------|------|
| cm_inventory_product_archive | 商品档案 |
| cm_inventory_product_category | 商品分类 |
| cm_inventory_warehouse | 仓库信息 |
| cm_inventory_procurement_plan | 采购计划 |
| cm_inventory_procurement_plan_item | 采购计划明细 |
| cm_inventory_order | 采购订单 |
| cm_inventory_order_item | 采购订单明细 |
| cm_inventory_receipt | 收货单（入库） |
| cm_inventory_receipt_item | 收货单明细 |
| cm_inventory_sales_order | 销售订单 |
| cm_inventory_sales_order_item | 销售订单明细 |
| cm_inventory_sales_return_order | 销售退货单 |
| cm_inventory_sales_return_order_item | 销售退货明细 |
| cm_inventory_return | 采购退货单 |
| cm_inventory_return_item | 采购退货明细 |
| cm_inventory_inventory | 库存台账 |
| cm_inventory_alert | 库存预警 |
| cm_inventory_device | 设备管理 |
| cm_inventory_device_type | 设备类型 |
| cm_inventory_supplier | 供应商档案 |
| cm_inventory_customer_archive | 客户档案 |
| cm_inventory_agreement | 供应商协议 |

### 供应链模块（cm-cloud-supply）

| 表名 | 说明 |
|------|------|
| cm_supply_supplier | 供应商（含审批工作流字段） |
| cm_supply_warehouse | 仓库 |
| cm_inventory_product_archive | 商品档案（复用库存表） |
| cm_inventory_product_category | 商品分类（复用库存表） |

### 需求/采购模块（cm-cloud-demand）

| 表名 | 说明 |
|------|------|
| cm_demand_activity | 活动（需求的上级容器） |
| cm_demand_demand | 需求单（含审批状态、竞标状态） |
| cm_demand_supplier | 供应商候选记录（含中标标志） |
| cm_demand_contract | 合同 |
| cm_demand_supply_market | 供应市场信息 |
| cm_demand_demand_market | 需求市场信息 |

### 电商模块（cm-cloud-shop）

| 表名 | 说明 |
|------|------|
| cm_shop_product | 商品 |
| cm_shop_product_sku | 商品 SKU |
| cm_shop_product_image | 商品图片 |
| cm_shop_product_category | 商品分类 |
| cm_shop_main_category | 主分类 |
| cm_shop_product_comment | 商品评价 |
| cm_shop_order | 订单主表 |
| cm_shop_order_product | 订单商品明细 |
| cm_shop_order_address | 订单收货地址 |
| cm_shop_order_refund | 退款申请 |
| cm_shop_order_refund_address | 退货地址 |
| cm_shop_order_settled | 订单结算记录 |
| cm_shop_order_extract | 自提记录 |
| cm_shop_order_tourism_product | 旅游订单商品 |
| cm_shop_tourism_order | 旅游订单 |
| cm_shop_tourism_order_traveler | 旅游订单出行人 |
| cm_shop_tourism_product | 旅游产品 |
| cm_shop_group_buying_product | 拼团商品 |
| cm_shop_group_order | 拼团订单 |
| cm_shop_group_member | 拼团成员 |
| cm_shop_coupon | 优惠券 |
| cm_shop_user_coupon | 用户领券记录 |
| cm_shop_user | 商城用户 |
| cm_shop_user_address | 用户地址 |
| cm_shop_user_cart | 购物车 |
| cm_shop_user_balance | 用户余额 |
| cm_shop_user_points | 用户积分 |
| cm_shop_user_grade | 用户等级/VIP |
| cm_shop_supplier | 供应商 |
| cm_shop_supplier_account | 供应商账户 |
| cm_shop_supplier_capital | 供应商资金流水 |
| cm_shop_supplier_cash | 供应商提现 |
| cm_shop_supplier_service_apply | 供应商服务申请 |
| cm_shop_supplier_service_security | 供应商保证金 |
| cm_shop_app | 应用配置 |
| cm_shop_app_wx | 微信小程序配置 |
| cm_shop_setting | 商城全局设置 |
| cm_member_recharge_record | 会员充值记录 |
| cm_live_serve_provider_sync | 服务提供商同步 |

---

## Cursor 快速启动

### 环境要求

- JDK 17
- Maven 3.8+
- MySQL 8.x（或远程连接 183.201.231.23:8086）
- Redis 5.0+
- Nacos（内嵌于 cm-cloud-nacos，无需单独安装）

### 启动顺序

**第 1 步：确认 MySQL / Redis 可用**

若本地无 MySQL/Redis，可用 Docker 快速启动：
```bash
docker-compose up -d jeecg-boot-mysql jeecg-boot-redis
```

也可直接使用远程库（`183.201.231.23:8086/cm_tourism_business`），确认网络可达即可。

**第 2 步：启动 Nacos（服务注册与配置中心）**

```bash
cd cm-server-cloud/cm-cloud-nacos
mvn spring-boot:run -Dspring-boot.run.profiles=mysql
```

启动后访问：http://localhost:8848/nacos（默认账号 nacos/nacos）

> 注意：需将 `cm-cloud-nacos/docs/config/` 下的 yaml 配置文件导入 Nacos，各业务服务启动时会从 Nacos 拉取数据库/Redis 等配置。

**第 3 步：在 Cursor 中启动各业务服务**

在 Cursor Terminal 中分别执行，或在各模块添加 Run Configuration：

```bash
# 系统服务（端口 8001）
cd cm-server-cloud/cm-cloud-system
mvn spring-boot:run

# 票务服务（端口 9876）
cd cm-server-cloud/cm-cloud-tickets
mvn spring-boot:run

# 网关（端口 9999，最后启动）
cd cm-server-cloud/cm-cloud-gateway
mvn spring-boot:run
```

其他服务按需启动：
| 服务目录 | 启动类 |
|---------|--------|
| cm-cloud-supply | SupplyCloudApplication |
| cm-cloud-inventory | InventoryCloudApplication |
| cm-cloud-demand | DemandCloudApplication |
| cm-cloud-shop | ShopCloudApplication |

**默认账号：** admin / 123456

### Cursor 推荐配置

在 `.vscode/launch.json` 或 Cursor Run 面板中配置各服务的 Maven 启动命令，设置环境变量：
```json
{
  "type": "java",
  "name": "cm-cloud-tickets",
  "mainClass": "org.jeecg.TicketsCloudApplication",
  "projectName": "cm-cloud-tickets",
  "vmArgs": "-Dspring.profiles.active=dev"
}
```
