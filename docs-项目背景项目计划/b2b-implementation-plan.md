# B2B 集采模块 — 后端开发实施计划

> 基于：b2b-module-detail-design.md + b2b-api-contract.md  
> 参考模式：`cm-cloud-supply` 模块（JeecgBoot 3.7.0）  
> Token 管控原则：**每个 Phase 独立执行，单次 Claude Code 会话完成**

---

## 执行前必读

### ⚠️ 构建环境须知（必须先配置，否则 Lombok 完全失效）

**问题根源**：系统 `mvn` 命令默认使用 Homebrew 最新 JDK（当前为 **Java 25**），而 Spring Boot 2.7.18 BOM 管理的 **Lombok 1.18.30 不支持 Java 25**，导致所有 `@Data`、`@Slf4j` 等注解处理器静默失效，编译产生数百个"找不到符号"错误。

**每次执行 `mvn` 前必须先运行**：

```bash
export JAVA_HOME=/opt/homebrew/Cellar/openjdk@17/17.0.18/libexec/openjdk.jdk/Contents/Home
```

验证：`mvn -version` 输出应包含 `Java version: 17.0.18`。

**离线模式额外步骤**：每次切换到离线构建（`-o`）前，需清理 Maven 的远程仓库标记文件：

```bash
find ~/.m2/repository -name "_remote.repositories" -delete
```

> 详细排查过程见：`docs-项目背景项目计划/交付文档/build-troubleshooting.md`

---

### 代码模式约定（来自 cm-cloud-supply）

```
Entity    → @Data @TableName @Accessors(chain=true) @EqualsAndHashCode
            @TableId(type=IdType.ASSIGN_ID)  // UUID
            @TableLogic 用于 del_flag
            Date 字段加 @JsonFormat + @DateTimeFormat
            BigDecimal/金额字段不加 @Excel（涉密）

Mapper    → extends BaseMapper<T>，无需额外方法时保持空接口

Service   → interface extends IService<T>，只声明非 CRUD 的业务方法

ServiceImpl → extends ServiceImpl<Mapper, Entity> implements IService

Controller → extends JeecgController<Entity, IService>
             统一返回 Result<T>
             @Api(tags=...) + @ApiOperation + @AutoLog
             @RequestMapping("/b2b/xxx")
```

### 目录根路径

```
后端根路径：/Users/macbook/Documents/workspace/OctoberNew/原型/project/sx-Cultural-Tourism/code/tourism/cm-server-cloud/
```

---

## Phase 0 — 工程脚手架 + SQL 初始化

**目标**：建立 `cm-cloud-b2b` 模块骨架，可编译启动（各 Controller 先为空壳）。

### 0.1 需要创建的文件清单

```
cm-server-cloud/
└── cm-cloud-b2b/
    ├── pom.xml
    └── src/
        ├── main/
        │   ├── java/org/jeecg/
        │   │   ├── B2bCloudApplication.java
        │   │   └── b2b/
        │   │       └── common/
        │   │           ├── enums/
        │   │           │   ├── OrderStatusEnum.java
        │   │           │   ├── CollectiveOrderStatusEnum.java
        │   │           │   ├── DeliveryStatusEnum.java
        │   │           │   └── PaymentStatusEnum.java
        │   │           ├── util/
        │   │           │   ├── OrderNoGenerator.java
        │   │           │   └── PriceTierCalculator.java
        │   │           └── constant/
        │   │               └── B2bConstants.java
        │   └── resources/
        │       └── application.yml
        └── test/java/org/jeecg/B2bApplicationTests.java
```

同时修改：`cm-server-cloud/pom.xml`（新增 `<module>cm-cloud-b2b</module>`）

### 0.2 SQL 初始化脚本

创建文件：`cm-server-cloud/cm-cloud-b2b/src/main/resources/db/b2b_init.sql`

内容：完整复制 b2b-module-detail-design.md 第三章所有 CREATE TABLE 语句（20张表）+ 初始化数据。

### 0.3 pom.xml 内容

```xml
<project xmlns="http://maven.apache.org/POM/4.0.0"
         xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
         xsi:schemaLocation="http://maven.apache.org/POM/4.0.0
         http://maven.apache.org/xsd/maven-4.0.0.xsd">
    <modelVersion>4.0.0</modelVersion>
    <parent>
        <groupId>org.jeecgframework.boot</groupId>
        <artifactId>cm-server-cloud</artifactId>
        <version>3.7.0</version>
    </parent>
    <artifactId>cm-cloud-b2b</artifactId>
    <description>B2B集采平台——微服务</description>
    <dependencies>
        <dependency>
            <groupId>org.jeecgframework.boot</groupId>
            <artifactId>jeecg-boot-starter-cloud</artifactId>
        </dependency>
        <dependency>
            <groupId>org.jeecgframework.boot</groupId>
            <artifactId>cm-boot-base-core</artifactId>
        </dependency>
        <dependency>
            <groupId>org.jeecgframework.boot</groupId>
            <artifactId>cm-system-cloud-api</artifactId>
        </dependency>
        <!-- Redisson 分布式锁（库存扣减防并发） -->
        <dependency>
            <groupId>org.redisson</groupId>
            <artifactId>redisson-spring-boot-starter</artifactId>
            <version>3.17.7</version>
        </dependency>
    </dependencies>
    <build>
        <plugins>
            <plugin>
                <groupId>org.springframework.boot</groupId>
                <artifactId>spring-boot-maven-plugin</artifactId>
            </plugin>
        </plugins>
    </build>
</project>
```

### 0.4 application.yml

完整复制 b2b-module-detail-design.md 9.3 节内容，端口改为 **7015**，application.name 为 `cm-cloud-b2b`，nacos config import 参照 cm-cloud-supply 的 `@config.*@` 占位符格式。

### 0.5 启动类 B2bCloudApplication.java

参照 SupplyCloudApplication.java，包名 `org.jeecg`，服务名改为"B2B集采平台"，加 `@MapperScan("org.jeecg.b2b.**.mapper")`。

### 0.6 枚举类（4个）

路径：`org.jeecg.b2b.common.enums`

```java
// OrderStatusEnum.java
public enum OrderStatusEnum {
    WAIT_PAY(0, "待支付"),
    PAID_WAIT_COLLECTIVE(1, "已支付，待集采"),
    COLLECTING(2, "集采中"),
    DELIVERING(3, "发货中"),
    PARTIAL_RECEIVED(4, "部分收货"),
    COMPLETED(5, "已完成"),
    CANCELLED(6, "已取消"),
    REFUNDING(7, "退款中"),
    REFUNDED(8, "已退款");
    
    private final int code;
    private final String label;
    // 构造器 + getter
}

// CollectiveOrderStatusEnum.java — 0~6 状态（见设计文档）
// DeliveryStatusEnum.java — 0~3 状态
// PaymentStatusEnum.java — 0~3 状态
```

### 0.7 B2bConstants.java

```java
public class B2bConstants {
    public static final String ORDER_NO_PREFIX = "B2B";
    public static final String COLLECTIVE_NO_PREFIX = "CL";
    public static final String DELIVERY_NO_PREFIX = "DL";
    public static final String STORE_SETTLEMENT_NO_PREFIX = "SS";
    public static final String SUPPLIER_SETTLEMENT_NO_PREFIX = "PS";
    public static final String STOCK_LOCK_KEY_PREFIX = "b2b:stock:lock:";
    public static final int ORDER_EXPIRE_HOURS = 24;
    public static final String TRIGGER_TYPE_QTY = "QTY_THRESHOLD";
    public static final String TRIGGER_TYPE_TIME = "TIME_THRESHOLD";
    public static final String TRIGGER_TYPE_MANUAL = "MANUAL";
    public static final String TRIGGER_MODE_BY_CATALOG = "BY_CATALOG";
    public static final String TRIGGER_MODE_BY_ORDERS = "BY_ORDERS";
}
```

### 0.8 OrderNoGenerator.java

```java
// 使用 SnowflakeIdUtil 或日期+AtomicLong 生成唯一号
// 格式：B2B + yyyyMMdd + 6位序号
// 参照 JeecgBoot IdWorker 工具
```

### 0.9 PriceTierCalculator.java（核心工具）

```java
/**
 * 根据 tiers 列表和数量计算阶梯单价
 * tiers 按 minQty 升序排列，maxQty=null 表示无上限
 */
public static BigDecimal calcPrice(List<? extends HasTier> tiers, 
                                   BigDecimal basePrice, int qty) {
    if (tiers == null || tiers.isEmpty()) return basePrice;
    for (HasTier tier : tiers) {
        if (qty >= tier.getMinQty() 
            && (tier.getMaxQty() == null || qty <= tier.getMaxQty())) {
            return tier.getUnitPrice();
        }
    }
    return basePrice;
}
```

**Phase 0 完成标志**：`mvn compile -pl cm-cloud-b2b` 编译通过。

---

## Phase 1 — 供应商模块（Supplier）

**对应 API 契约**：第二章（供应商管理）、第三章（商品档案）、第四章（仓库管理）、第五章（报价管理）

**Token 预估**：5 Entity + 5 Mapper + 5 Service + 5 ServiceImpl + 3 Controller，中等体量。

### 1.1 需要创建的文件

```
b2b/supplier/
├── entity/
│   ├── CmB2bSupplier.java
│   ├── CmB2bSupplierProduct.java
│   ├── CmB2bSupplierWarehouse.java
│   ├── CmB2bSupplierQuote.java
│   └── CmB2bSupplierQuoteTier.java
├── mapper/
│   ├── CmB2bSupplierMapper.java
│   ├── CmB2bSupplierProductMapper.java
│   ├── CmB2bSupplierWarehouseMapper.java
│   ├── CmB2bSupplierQuoteMapper.java
│   └── CmB2bSupplierQuoteTierMapper.java
├── service/
│   ├── ICmB2bSupplierService.java
│   ├── ICmB2bSupplierProductService.java
│   ├── ICmB2bSupplierWarehouseService.java
│   ├── ICmB2bSupplierQuoteService.java
│   └── impl/
│       ├── CmB2bSupplierServiceImpl.java
│       ├── CmB2bSupplierProductServiceImpl.java
│       ├── CmB2bSupplierWarehouseServiceImpl.java
│       └── CmB2bSupplierQuoteServiceImpl.java
├── controller/
│   ├── CmB2bSupplierController.java
│   ├── CmB2bSupplierProductController.java
│   └── CmB2bSupplierQuoteController.java
└── vo/
    ├── SupplierApplyVO.java
    ├── SupplierReviewVO.java
    └── QuoteSubmitVO.java        ← 含 tiers 列表
```

资源文件（Mapper XML，路径 `resources/mapper/supplier/`）：
- CmB2bSupplierMapper.xml（仅 BaseResultMap，简单查询用 QueryWrapper）
- 其余同上

### 1.2 关键业务逻辑

**CmB2bSupplierServiceImpl**

```
apply(SupplierApplyVO vo)：
  → save(supplier)，status=0，createTime=now
  → 返回 id + statusLabel

review(SupplierReviewVO vo)：
  → getById 检查 status=0（非0抛 400）
  → 更新 status/reviewRemark/reviewer/reviewTime
  → 若 status=1（通过）：
      生成 loginAccount = "supplier_" + yyyyMMdd + 序号
      生成随机初始密码（bcrypt 加密后存 jeecg 用户表，TODO: Feign 调 system 服务）
      V1 简化：loginAccount 写入 cm_b2b_supplier.login_account，密码固定 Cm@123456
  → 返回 loginAccount + initialPassword

changeStatus(id, status, remark)：status 只允许 1 或 3
```

**CmB2bSupplierQuoteServiceImpl**

```
submit(QuoteSubmitVO vo)：
  → 校验 productId 属于该供应商
  → 校验 validFrom < validTo，tiers 连续不重叠
  → save quote（status=0）
  → 批量 save tiers
  → 返回 quote id

review(id, status, reviewRemark)：
  → 更新 quote.status
  → 若 status=1（通过）：检查是否有重叠的已生效报价，有则提示（不阻断）

withdraw(id)：
  → 校验 status=0（只能撤回待审报价）
  → status=3

list(supplierId, ...)：
  → 查 quote 列表
  → 每条追加 tiers（selectList where quote_id in ids）
```

### 1.3 Controller 路径映射

```java
// CmB2bSupplierController.java
@RequestMapping("/b2b/supplier")

POST  /apply           → applySupplier(@RequestBody SupplierApplyVO)  公开
GET   /list            → queryPageList(...)                            管理员
GET   /{id}            → detail(@PathVariable id)                     管理员/本人
PUT   /review          → review(@RequestBody SupplierReviewVO)         管理员
PUT   /update          → update(@RequestBody CmB2bSupplier)            供应商
PUT   /status          → changeStatus(...)                             管理员

// CmB2bSupplierProductController.java
@RequestMapping("/b2b/supplier/product")
POST  /add    PUT /edit    GET /list    DELETE /{id}

// CmB2bSupplierQuoteController.java
@RequestMapping("/b2b/supplier/quote")
POST  /submit    GET /list    PUT /review    PUT /withdraw/{id}
```

**Phase 1 完成标志**：Postman 能调通 `POST /b2b/supplier/apply`，数据写入 `cm_b2b_supplier`。

---

## Phase 2 — 平台商品目录 + 库存管理

**对应 API 契约**：第六章（平台目录）、第七章（库存）

**Token 预估**：4 Entity + 4 Mapper + 4 Service + 4 ServiceImpl + 2 Controller，体量适中。

### 2.1 需要创建的文件

```
b2b/catalog/
├── entity/
│   ├── CmB2bPlatformCatalog.java
│   └── CmB2bPlatformCatalogTier.java
├── mapper/ + service/ + controller/
│   └── CmB2bPlatformCatalogController.java
└── vo/
    ├── CatalogAddVO.java           ← 含 catalogTiers 列表
    ├── CatalogAdminVO.java         ← 额外含 supplierBasePrice/margin
    └── CatalogStoreVO.java         ← 不含 preferredQuoteId

b2b/stock/
├── entity/
│   ├── CmB2bSupplierStock.java
│   └── CmB2bStockLog.java
├── mapper/ + service/
│   └── ICmB2bStockService.java     ← 含 lockStock / unlockStock / deductStock
└── controller/
    └── CmB2bStockController.java
```

### 2.2 关键业务逻辑

**CmB2bPlatformCatalogServiceImpl**

```
add(CatalogAddVO vo)：
  → save catalog
  → 若 catalogTiers 不为空：批量 save tiers

edit(CatalogAddVO vo)：
  → updateById catalog
  → 删除旧 tiers（delete where catalog_id=id）
  → 重新插入 tiers

shelf(id, status)：
  → updateById(CmB2bPlatformCatalog).status

listForStore(query)：
  → 查 status=1 的目录（上架），分页
  → 追加 catalogTiers
  → 返回 CatalogStoreVO（不含 preferredQuoteId）

listForAdmin(query)：
  → 查全部，分页
  → 追加 catalogTiers
  → JOIN 查询 preferredQuoteId 对应的 quote.base_price（供应商报价）
  → 计算 margin = basePrice - supplierBasePrice
  → 返回 CatalogAdminVO（含敏感字段）
```

**ICmB2bStockService（核心接口）**

```java
// 下单时锁定库存（Redisson 分布式锁）
void lockStock(String supplierId, String productId, int qty, String bizId);

// 取消订单时归还锁定库存
void unlockStock(String supplierId, String productId, int qty, String bizId);

// 发货时正式扣减（available_qty -= qty, locked_qty -= qty）
void deductStock(String supplierId, String productId, int qty, String bizId);

// 供应商补货（available_qty += qty）
void replenish(String supplierId, String productId, String warehouseId, 
               int qty, String remark);

// 查询可用库存
int getAvailableQty(String supplierId, String productId);
```

**lockStock 实现要点**

```java
String lockKey = B2bConstants.STOCK_LOCK_KEY_PREFIX + supplierId + ":" + productId;
RLock lock = redissonClient.getLock(lockKey);
try {
    lock.lock(5, TimeUnit.SECONDS);
    CmB2bSupplierStock stock = getBySupplierProduct(supplierId, productId);
    if (stock.getAvailableQty() < qty) {
        throw new JeecgBootException("库存不足，可售量：" + stock.getAvailableQty());
    }
    stock.setAvailableQty(stock.getAvailableQty() - qty);
    stock.setLockedQty(stock.getLockedQty() + qty);
    updateById(stock);
    // 写 stock_log（LOCK）
    writeStockLog(stock, "LOCK", -qty, "STORE_ORDER", bizId);
} finally {
    lock.unlock();
}
```

### 2.3 Controller 路径映射

```
// CmB2bPlatformCatalogController.java
@RequestMapping("/b2b/catalog")
POST  /add           管理员
PUT   /edit          管理员
PUT   /shelf/{id}    管理员（body: {status, remark}）
GET   /list          门店（返回 CatalogStoreVO）
GET   /detail/{id}   门店
GET   /admin/list    管理员（返回 CatalogAdminVO）

// CmB2bStockController.java
@RequestMapping("/b2b/stock")
POST  /replenish            供应商
GET   /supplier/list        供应商/管理员
PUT   /alert-qty            供应商/管理员
GET   /log                  管理员
```

**Phase 2 完成标志**：能创建目录商品并上架，能查到门店侧列表（不含供应商价格）和管理员侧列表（含利润空间）。

---

## Phase 3 — 门店模块 + 门店订单

**对应 API 契约**：第八章（门店管理）、第九章（门店订单）

**Token 预估**：5 Entity + 5 Mapper + 4 Service + 4 ServiceImpl + 2 Controller，含下单核心逻辑，体量较大。

**⚠️ 本 Phase 最复杂，若 token 紧张可拆为 Phase 3A（门店管理）+ Phase 3B（订单）。**

### 3.1 需要创建的文件

```
b2b/store/
├── entity/
│   ├── CmB2bStore.java
│   ├── CmB2bStoreProduct.java
│   ├── CmB2bStoreOrder.java
│   ├── CmB2bStoreOrderItem.java
│   └── CmB2bStoreStock.java
├── mapper/ （各对应 Mapper + XML）
├── service/
│   ├── ICmB2bStoreService.java
│   ├── ICmB2bStoreOrderService.java
│   └── impl/
│       ├── CmB2bStoreServiceImpl.java
│       └── CmB2bStoreOrderServiceImpl.java
└── controller/
    ├── CmB2bStoreController.java
    └── CmB2bStoreOrderController.java
└── vo/
    ├── StoreApplyVO.java
    ├── StoreReviewVO.java
    ├── StoreOrderCreateVO.java
    │   ├── DeliveryAddressVO.java（内嵌）
    │   └── OrderItemVO.java（内嵌，含 catalogId + quantity）
    ├── StoreOrderDetailVO.java
    └── ConfirmReceiveVO.java
```

### 3.2 关键业务逻辑

**CmB2bStoreOrderServiceImpl.create（核心主流程，步骤1）**

```
@Transactional
create(StoreOrderCreateVO vo):

1. 校验门店 status=1（已通过入驻）
2. for 每个 item：
   a. 查 catalog（status=1，库存检查）
   b. 查 catalogTiers，调 PriceTierCalculator.calcPrice()
   c. 校验 quantity >= catalog.minOrderQty
   d. 计算 subtotal = actualPrice × quantity
3. 累加 totalAmount
4. 生成订单号：OrderNoGenerator.genOrderNo(B2B)
5. save CmB2bStoreOrder（status=0，expiredTime=now+24h）
6. batch save CmB2bStoreOrderItem（collective_item_id=null）
7. for 每个 item：
   查 preferredQuoteId → 得到 supplierId + productId
   调 stockService.lockStock(supplierId, productId, quantity, orderId)
8. save CmB2bPayment（status=0，paymentMethod=OFFLINE）
9. 返回 StoreOrderCreateResultVO（含 paymentInfo）

注意：步骤 7 中，锁库存用供应商商品维度，不是 catalog 维度。
若 preferredQuoteId 为空，仍下单但标记"库存未锁定"（V1 简化）。
```

**cancel（付款前取消）**

```
@Transactional
cancel(id, cancelReason):
1. 查 order，校验 status=0（只能取消待支付）
2. 查 orderItems
3. for 每个 item：
   根据 item 反查 preferredQuoteId → supplierId
   调 stockService.unlockStock(...)
4. 更新 order：status=6，cancel_reason，cancel_time=now
```

**confirmReceive（步骤5）**

```
@Transactional
confirmReceive(ConfirmReceiveVO vo):
1. 查 delivery，校验 status=1（已发货）
2. 更新 delivery：status=2，received_qty，received_time=now，receive_remark
3. 更新 order_item.received_qty += vo.receivedQty
4. 写入/更新 cm_b2b_store_stock（available_qty += receivedQty）
5. 若 cm_b2b_store_product 不存在该商品 → 自动写入（从 catalog snapshot）
6. 检查该 order 所有 item.received_qty == item.quantity：
   → 全部收货 → order.status=5（已完成）
   → 否则 → order.status=4（部分收货）
7. 若 status=5：发送结算生成事件（调 settlementService.genSettlement，或 Phase 6 实现后补充）
```

### 3.3 Controller 路径映射

```
// CmB2bStoreController.java
@RequestMapping("/b2b/store")
POST  /apply           公开
GET   /list            管理员
PUT   /review          管理员
GET   /stock/list      门店
GET   /product/list    门店

// CmB2bStoreOrderController.java
@RequestMapping("/b2b/store/order")
POST  /create              门店
GET   /list                门店
GET   /detail/{id}         门店/管理员
PUT   /cancel/{id}         门店（body: {cancelReason}）
PUT   /confirm-receive     门店（body: ConfirmReceiveVO）
GET   /admin/list          管理员
```

**Phase 3 完成标志**：完整跑通"下单 → 锁库存 → 取消 → 解锁库存"流程。

---

## Phase 4 — 支付模块

**对应 API 契约**：第十章（支付管理）

**Token 预估**：1 Entity + 1 Mapper + 1 Service + 2 ServiceImpl（Manual实现 + 3个TODO桩） + 1 Controller，体量小。

### 4.1 需要创建的文件

```
b2b/payment/
├── entity/
│   └── CmB2bPayment.java
├── mapper/
│   └── CmB2bPaymentMapper.java + XML
├── service/
│   ├── ICmB2bPaymentService.java
│   └── impl/
│       ├── ManualB2bPaymentServiceImpl.java    ← V1 核心
│       ├── TongLianB2bPaymentServiceImpl.java  ← TODO 桩
│       ├── WechatB2bPaymentServiceImpl.java    ← TODO 桩
│       └── AlipayB2bPaymentServiceImpl.java    ← TODO 桩
└── controller/
    └── CmB2bPaymentController.java
└── vo/
    ├── PaymentCreateVO.java
    ├── ManualConfirmVO.java
    └── PaymentQueryVO.java
```

### 4.2 关键业务逻辑

**ICmB2bPaymentService 接口**

```java
// 创建支付记录
CmB2bPayment createPayment(String storeOrderId);

// V1：人工确认收款（核心）
void manualConfirm(ManualConfirmVO vo);

// 查询支付状态
CmB2bPayment queryByOrderNo(String orderNo);

// 待确认收款列表
IPage<PaymentPendingVO> pendingList(PaymentPendingQueryVO query, Page page);
```

**ManualB2bPaymentServiceImpl.manualConfirm**

```
@Transactional
manualConfirm(ManualConfirmVO vo):
1. 查 payment，校验 status=0
2. 更新 payment：status=1，actualAmount，confirm_by=当前用户，paid_time=now，remark
3. 更新 store_order：status=1（已支付待集采），payment_time=now，payment_id
4. 检查是否满足集采触发条件（调 collectiveService.checkAndAutoTrigger，Phase 5 实现）
   V1 简化：仅记录日志，不实际触发（Phase 5 实现后补充）
5. 返回 {paymentStatus, orderStatus, collectiveTriggerChecked}
```

**TODO 桩格式（其他支付实现）**

```java
@Service
public class WechatB2bPaymentServiceImpl {
    // TODO: 微信支付接入后实现
    public void handleCallback(String requestBody) {
        throw new UnsupportedOperationException("微信支付尚未接入");
    }
}
```

### 4.3 Controller 路径映射

```
// CmB2bPaymentController.java
@RequestMapping("/b2b/payment")
POST  /create                门店
PUT   /manual/confirm        管理员
GET   /query/{orderNo}       门店/管理员
GET   /pending/list          管理员
POST  /callback/tonglian     公开（TODO）
POST  /callback/wechat       公开（TODO）
POST  /callback/alipay       公开（TODO）
```

**Phase 4 完成标志**：调通"创建支付记录 → 人工确认 → 订单变为已支付待集采"。

---

## Phase 5 — 集采管理 + 发货收货

**对应 API 契约**：第十一章（集采）、第十二章（发货收货）

**Token 预估**：4 Entity + 4 Mapper + 3 Service + 3 ServiceImpl + 2 Controller + 1 Job，**本 Phase 最重**，若 token 紧张拆为 5A（集采触发）+ 5B（发货收货）。

### 5.1 需要创建的文件

```
b2b/collective/
├── entity/
│   ├── CmB2bCollectiveOrder.java
│   ├── CmB2bCollectiveOrderItem.java
│   ├── CmB2bDelivery.java
│   └── CmB2bCollectiveTriggerConfig.java
├── mapper/
│   └── （各 Mapper + XML，含 pending-orders 聚合查询 XML）
├── service/
│   ├── ICmB2bCollectiveOrderService.java
│   ├── ICmB2bDeliveryService.java
│   └── impl/
│       ├── CmB2bCollectiveOrderServiceImpl.java
│       └── CmB2bDeliveryServiceImpl.java
├── job/
│   └── CollectiveTriggerJob.java
└── controller/
    ├── CmB2bCollectiveOrderController.java
    └── CmB2bDeliveryController.java
└── vo/
    ├── PendingOrderGroupVO.java       ← 按商品分组聚合
    ├── TriggerVO.java                 ← triggerMode + catalogId/orderIds
    ├── CollectiveDetailVO.java        ← 含 storeBreakdown（管理员可见）
    ├── SupplierConfirmVO.java
    └── ShipVO.java
```

### 5.2 关键业务逻辑

**ICmB2bCollectiveOrderService 核心方法**

```java
// 查询待集采订单（按商品分组聚合）
List<PendingOrderGroupVO> getPendingOrders(String catalogId, String supplierId);

// 集采触发（手动 + 自动共用同一方法）
List<CmB2bCollectiveOrder> trigger(TriggerVO vo);

// 幂等检查：同一 catalog 是否已有未完成集采单
boolean hasActiveCollective(String catalogId);

// 自动触发检查（供 Payment 确认后调用 + 定时任务调用）
void checkAndAutoTrigger(String catalogId);
```

**trigger 核心逻辑**

```
@Transactional
trigger(TriggerVO vo):

1. 收集待集采的 store_order_item 列表：
   BY_CATALOG：查 catalog_id=vo.catalogId, order.status=1
   BY_ORDERS：查 order_id in vo.orderIds（可能跨多个 catalog）

2. 按 catalog_id 分组

3. for 每个 catalog 组：
   a. 幂等检查 hasActiveCollective(catalogId) → 已有则跳过此组
   b. 获取 preferredQuoteId（vo.supplierQuoteId 优先，否则 catalog.preferred_quote_id）
   c. 检查 quote.status=1（生效）且 validTo >= today：
      → 过期则将此组置为"报价已过期"状态，抛出警告（不阻断其他组）
   d. 通过 quoteId 获取 supplierId、报价阶梯
   e. 汇总各 item 数量 → totalQty
   f. 用 PriceTierCalculator 计算集采单价（按 supplier 报价阶梯）
   g. 生成 collective_order（collectiveNo, supplierId, status=0, triggerType, totalAmount）
   h. 生成 collective_order_item（product_id, totalQty, unitPrice, quote_id）
   i. 回填所有相关 store_order_item.collective_item_id
   j. 批量更新 store_order.status=2（集采中）

4. 返回生成的 collective_orders 列表
```

**CollectiveTriggerJob（定时任务，每小时整点）**

```java
@Component
@Slf4j
public class CollectiveTriggerJob {

    @Scheduled(cron = "0 0 * * * ?")  // 每小时整点
    public void execute() {
        // 1. 查询 is_active=1 的触发配置
        // 2. 查询所有 status=1(已支付待集采) 的 store_order_item，按 catalog_id 分组
        // 3. 对每个 catalog_id：
        //    a. 检查累计数量 >= qty_threshold → 触发 QTY_THRESHOLD
        //    b. 检查最早订单时间距今 >= time_threshold_hours → 触发 TIME_THRESHOLD
        //    c. 两者同时满足：优先标记 QTY_THRESHOLD
        // 4. 调用 collectiveService.trigger(vo)
    }
}
```

**供应商确认接单**

```
supplierConfirm(id, expectedDeliveryDate, remark):
1. 查 collective_order，校验 status=0 且 supplier_id=当前供应商
2. 更新 status=1，confirm_time=now，expected_delivery_date，remark
3. 自动创建 delivery 记录（每个门店一条，status=0 待发货）
   查 collective_order_items → 查关联 store_order_items → 得到每门店分配数量
   批量 save cm_b2b_delivery
```

**录入发货（ship）**

```
@Transactional
ship(ShipVO vo):
1. 查 delivery，校验 status=0
2. 更新 delivery：status=1，logistics_company，tracking_no，shipped_time=now
3. 调 stockService.deductStock(supplierId, productId, deliveryQty, deliveryId)
4. 更新 collective_order_item.delivered_qty += deliveryQty
5. 检查 collective_order 所有 item 是否全部发货完成 → 更新 collective_order.status
6. 返回 {deliveryId, deliveryNo, stockDeducted}
```

### 5.3 CmB2bCollectiveOrderMapper.xml 关键查询

```xml
<!-- getPendingOrders：按商品分组聚合待集采订单 -->
<select id="getPendingOrders" resultType="PendingOrderGroupVO">
  SELECT 
    oi.catalog_id,
    pc.product_name,
    pc.unit,
    SUM(oi.quantity) AS total_qty,
    COUNT(DISTINCT so.store_id) AS store_count,
    COUNT(DISTINCT so.id) AS order_count,
    MIN(so.payment_time) AS earliest_order_time,
    pc.preferred_quote_id,
    -- 供应商名称通过 JOIN 取
    ...
  FROM cm_b2b_store_order_item oi
  JOIN cm_b2b_store_order so ON oi.store_order_id = so.id
  JOIN cm_b2b_platform_catalog pc ON oi.catalog_id = pc.id
  WHERE so.order_status = 1   -- 已支付待集采
    AND oi.collective_item_id IS NULL
    AND so.del_flag = 0
  GROUP BY oi.catalog_id, pc.product_name, pc.unit, pc.preferred_quote_id
</select>
```

### 5.4 Controller 路径映射

```
// CmB2bCollectiveOrderController.java
@RequestMapping("/b2b/collective")
GET   /pending-orders          管理员（非分页，分组聚合）
POST  /trigger                 管理员
GET   /list                    管理员
GET   /detail/{id}             管理员/供应商（供应商不含 storeBreakdown）
PUT   /supplier/confirm/{id}   供应商
POST  /delivery/ship           供应商
GET   /config                  管理员
PUT   /config                  管理员

// CmB2bDeliveryController.java
@RequestMapping("/b2b/delivery")
GET   /list          管理员/供应商/门店（各自过滤）
GET   /detail/{id}   管理员/供应商/门店
PUT   /exception/{id} 管理员
```

**Phase 5 完成标志**：手动触发集采，生成集采单，供应商接单+发货，门店确认收货，库存正式扣减。

---

## Phase 6 — 结算 + 利润

**对应 API 契约**：第十三章（结算与利润）

**Token 预估**：3 Entity + 3 Mapper + 1 Service + 1 ServiceImpl + 1 Controller，体量小。

### 6.1 需要创建的文件

```
b2b/settlement/
├── entity/
│   ├── CmB2bStoreSettlement.java
│   ├── CmB2bSupplierSettlement.java
│   └── CmB2bProfitRecord.java
├── mapper/ （各 Mapper + XML）
├── service/
│   ├── ICmB2bSettlementService.java
│   └── impl/
│       └── CmB2bSettlementServiceImpl.java
└── controller/
    └── CmB2bSettlementController.java
└── vo/
    ├── ProfitSummaryVO.java
    └── ProfitTrendVO.java
```

### 6.2 关键业务逻辑

**genSettlement（订单完成时触发，由 Phase 3 confirmReceive 调用）**

```
@Transactional
genSettlement(String storeOrderId, String collectiveOrderId):

1. 查 store_order + store_order_items → 计算门店侧结算金额（按 actual_price，即目录价）
2. 生成 cm_b2b_store_settlement：
   settlementNo = SS + yyyyMMdd + seq
   settlement_amount = Σ(actual_price × quantity)
   commission_amount = settlement_amount × catalog.commission_rate（若>0）
   total_payable = settlement_amount + commission_amount
   status = 1（V1：下单已付款即视为已结算）

3. 查 collective_order_items → 计算供应商侧结算金额（按 unit_price，即报价）
4. 生成 cm_b2b_supplier_settlement：
   settlementNo = PS + yyyyMMdd + seq
   settlement_amount = Σ(unit_price × total_qty)
   status = 0（待付款）

5. 生成 cm_b2b_profit_record：
   gross_profit = store_settlement.total_payable - supplier_settlement.settlement_amount
   profit_rate = gross_profit / store_settlement.total_payable
   calc_time = now
```

**paySupplier（平台确认付款给供应商）**

```
paySupplier(id, actualPaidAmount, remark):
1. 查 supplier_settlement，校验 status=0
2. 更新 status=1，paid_amount=actualPaidAmount，settle_time=now，remark
```

**profitSummary（汇总统计）**

```
profitSummary(startTime, endTime):
1. 聚合查询 profit_record（时间范围）
2. SUM gross_profit, SUM store_settlement_total, SUM supplier_settlement_total
3. 按天分组生成 trend 列表
4. 返回 ProfitSummaryVO
```

### 6.3 Controller 路径映射

```
// CmB2bSettlementController.java
@RequestMapping("/b2b")
GET /settlement/store/list         管理员/门店
GET /settlement/supplier/list      管理员/供应商
PUT /settlement/supplier/pay/{id}  管理员
GET /profit/list                   管理员
GET /profit/summary                管理员
```

### 6.4 补充：Phase 3 & Phase 4 回调点

Phase 6 完成后，需补充：
- Phase 3 `confirmReceive`：在 status=5 时调用 `settlementService.genSettlement(storeOrderId, collectiveOrderId)`
- Phase 4 `manualConfirm`：在确认后调用 `collectiveService.checkAndAutoTrigger(catalogId)`

**Phase 6 完成标志**：收货确认后自动生成结算单，利润统计接口返回正确数据。

---

## 跨 Phase 集成验证（最终验收）

### 完整主流程 E2E 验证

```
1. POST /b2b/supplier/apply         → 供应商申请
2. PUT  /b2b/supplier/review        → 平台审核通过
3. POST /b2b/supplier/product/add   → 供应商添加商品
4. POST /b2b/supplier/warehouse/add → 供应商添加仓库
5. POST /b2b/stock/replenish        → 供应商申报库存 200
6. POST /b2b/supplier/quote/submit  → 供应商提交报价（含阶梯）
7. PUT  /b2b/supplier/quote/review  → 平台审核报价
8. POST /b2b/catalog/add            → 平台创建商品目录（引用 preferredQuoteId）
9. PUT  /b2b/catalog/shelf/{id}     → 上架
10. POST /b2b/store/apply           → 门店申请
11. PUT  /b2b/store/review          → 平台审核通过
12. POST /b2b/store/order/create    → 门店下单 50 箱（触发阶梯价+锁库存）
13. GET  /b2b/stock/supplier/list   → 验证库存 locked_qty += 50
14. POST /b2b/payment/create        → 创建支付记录
15. PUT  /b2b/payment/manual/confirm → 人工确认收款
16. GET  /b2b/collective/pending-orders → 查待集采订单
17. POST /b2b/collective/trigger    → 手动发起集采
18. PUT  /b2b/collective/supplier/confirm/{id} → 供应商接单
19. POST /b2b/collective/delivery/ship → 供应商发货（50箱）
20. GET  /b2b/stock/supplier/list   → 验证库存 available_qty -= 50
21. PUT  /b2b/store/order/confirm-receive → 门店收货确认
22. GET  /b2b/settlement/store/list → 验证门店结算单生成
23. GET  /b2b/profit/summary        → 验证差价利润
```

---

## 执行约定

| 规则 | 说明 |
|------|------|
| 每次只做一个 Phase | 不要跨 Phase 同时实现，保持 token 可控 |
| Phase 间依赖 | Phase N+1 假设 Phase N 代码已存在，可直接 import |
| 参考模式 | 严格遵循 cm-cloud-supply 已有代码风格 |
| 路径 | 所有代码创建在 `cm-server-cloud/cm-cloud-b2b/` 下 |
| 权限注解 | V1 简化：`@RequiresPermissions` 暂注释，改用 `@ApiOperation` 标注预期权限说明 |
| 事务 | 涉及多表写入的 Service 方法必须加 `@Transactional` |
| 分布式锁 | 仅库存 lockStock/unlockStock/deductStock 使用 Redisson |
| Mapper XML | 仅包含需要自定义 SQL 的查询（复杂聚合），简单 CRUD 用 QueryWrapper |
| 不修改现有表 | cm_supply_*、cm_shop_* 等现有表零修改 |

---

## 快速启动命令

每个 Phase 开始时，执行人员在新会话发送：

```
请执行 B2B 集采模块后端开发 Phase [N]。

参考文档：
- 设计文档：code/tourism/docs/b2b-module-detail-design.md
- API 契约：code/tourism/docs/b2b-api-contract.md  
- 实施计划：code/tourism/docs/b2b-implementation-plan.md（本文件）

参考代码模式：
- cm-server-cloud/cm-cloud-supply/ 下的 entity/mapper/service/controller 结构

工作目录：
- cm-server-cloud/cm-cloud-b2b/

请严格按照 Phase [N] 的文件清单和业务逻辑说明创建所有文件，
完成后验证编译通过，并报告已创建的文件列表。
```
