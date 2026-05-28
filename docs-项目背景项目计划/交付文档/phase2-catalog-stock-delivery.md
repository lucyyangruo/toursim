# Phase 2 交付文档 — 平台商品目录 + 库存管理

**交付日期**: 2026-05-23  
**状态**: ✅ 完成 — 编译通过（50 个源文件）

---

## 交付范围

### catalog 模块（平台商品目录）

#### 实体类
| 文件 | 表 | 说明 |
|------|-----|------|
| `catalog/entity/CmB2bPlatformCatalog.java` | `cm_b2b_platform_catalog` | 平台商品目录主表（门店侧货架） |
| `catalog/entity/CmB2bPlatformCatalogTier.java` | `cm_b2b_platform_catalog_tier` | 平台目录阶梯价（实现 PriceTierCalculator.TierItem） |

#### VO 类
| 文件 | 说明 |
|------|------|
| `catalog/vo/CatalogAddVO.java` | 新增/编辑目录商品（含内嵌 TierVO 列表） |
| `catalog/vo/CatalogStoreVO.java` | 门店侧视图（不含 preferredQuoteId 等敏感字段） |
| `catalog/vo/CatalogAdminVO.java` | 管理员视图（含 supplierBasePrice、margin 利润空间） |

#### Mapper
| 文件 | 说明 |
|------|------|
| `catalog/mapper/CmB2bPlatformCatalogMapper.java` | 空接口，继承 BaseMapper |
| `catalog/mapper/CmB2bPlatformCatalogTierMapper.java` | 自定义：`selectByCatalogIds(List<String>)` 批量查询 |

#### Mapper XML
| 文件 | 说明 |
|------|------|
| `resources/mapper/catalog/CmB2bPlatformCatalogMapper.xml` | BaseResultMap |
| `resources/mapper/catalog/CmB2bPlatformCatalogTierMapper.xml` | BaseResultMap + selectByCatalogIds |

#### Service / Impl
| 文件 | 说明 |
|------|------|
| `catalog/service/ICmB2bPlatformCatalogService.java` | add / edit / shelf / listForStore / detailForStore / listForAdmin |
| `catalog/service/impl/CmB2bPlatformCatalogServiceImpl.java` | 完整业务实现 |

#### Controller
| 文件 | 路径前缀 | 主要端点 |
|------|---------|---------|
| `catalog/controller/CmB2bPlatformCatalogController.java` | `/b2b/catalog` | POST /add, PUT /edit, PUT /shelf/{id}, GET /list, GET /detail/{id}, GET /admin/list |

---

### stock 模块（库存管理）

#### 实体类
| 文件 | 表 | 说明 |
|------|-----|------|
| `stock/entity/CmB2bSupplierStock.java` | `cm_b2b_supplier_stock` | 供应商可售库存虚拟账本 |
| `stock/entity/CmB2bStockLog.java` | `cm_b2b_stock_log` | 库存变动日志（审计） |

#### Mapper
| 文件 | 说明 |
|------|------|
| `stock/mapper/CmB2bSupplierStockMapper.java` | 自定义：`selectBySupplierProduct(supplierId, productId)` |
| `stock/mapper/CmB2bStockLogMapper.java` | 空接口，继承 BaseMapper |

#### Mapper XML
| 文件 | 说明 |
|------|------|
| `resources/mapper/stock/CmB2bSupplierStockMapper.xml` | BaseResultMap + selectBySupplierProduct |

#### Service / Impl
| 文件 | 说明 |
|------|------|
| `stock/service/ICmB2bStockService.java` | replenish / lockStock / unlockStock / deductStock / getAvailableQty / updateAlertQty / queryStockLog |
| `stock/service/impl/CmB2bStockServiceImpl.java` | Redisson 分布式锁实现（所有写操作） |

#### Controller
| 文件 | 路径前缀 | 主要端点 |
|------|---------|---------|
| `stock/controller/CmB2bStockController.java` | `/b2b/stock` | POST /replenish, GET /supplier/list, PUT /alert-qty, GET /log |

---

## 关键业务逻辑

### Catalog 模块

1. **新增目录商品** (`add`): save catalog，若 catalogTiers 不为空批量插入阶梯
2. **编辑目录商品** (`edit`): updateById，删除旧阶梯后全量重新插入
3. **上下架** (`shelf`): 更新 status（1=上架 0=下架 2=售罄）
4. **门店侧列表** (`listForStore`): 仅查 status=1 已上架商品，附加阶梯价，返回 CatalogStoreVO（不含供应商价格）
5. **管理员侧列表** (`listForAdmin`): 查全部，附加阶梯价，批量查询 preferredQuoteId 对应的供应商报价 `basePrice`，计算 `margin = catalog.basePrice - supplierBasePrice`

### Stock 模块（含 Redisson 分布式锁）

| 操作 | available_qty | locked_qty | 触发场景 |
|------|--------------|-----------|---------|
| `replenish` | +qty | 不变 | 供应商补货申报 |
| `lockStock` | -qty | +qty | 门店下单时锁定 |
| `unlockStock` | +qty | -qty | 订单取消归还 |
| `deductStock` | 不变 | -qty | 发货时正式扣减（锁定量消耗） |

所有写操作使用 `B2bConstants.STOCK_LOCK_KEY_PREFIX + supplierId + ":" + productId` 加 Redisson 锁（5秒超时），操作后写入 `cm_b2b_stock_log` 审计日志。

---

## 编译环境说明

| 项目 | 值 |
|------|-----|
| JDK | OpenJDK 17.0.18 (Homebrew) |
| Maven | 离线 `-o` |
| 总编译文件数 | 50 个源文件 |
| 编译结果 | BUILD SUCCESS |

---

## 验收标准 (Phase 2)

- [x] 所有 20 个新增源文件编译成功
- [x] `cm-cloud-b2b` 整体编译通过（50 文件，含 Phase 0/1）
- [ ] 运行时验证: POST /b2b/catalog/add 写入 cm_b2b_platform_catalog 表 (需部署环境)
- [ ] 运行时验证: 门店侧 GET /b2b/catalog/list 不含 preferredQuoteId 字段
- [ ] 运行时验证: 管理员侧 GET /b2b/catalog/admin/list 含 margin 利润空间
- [ ] 运行时验证: POST /b2b/stock/replenish 后 GET /b2b/stock/supplier/list 库存增加

---

## 核心数据模型关系

### 表关联链路

```
cm_b2b_supplier                          供应商主体
    └── cm_b2b_supplier_product          供应商商品档案（品名/规格/条码）
            └── cm_b2b_supplier_quote    供应商报价单（含价格/有效期/阶梯价）
                        │ preferredQuoteId（平台选品后填入）
                        ↓
            cm_b2b_platform_catalog      平台目录商品（面向门店的货架）
                        │
                        └── cm_b2b_platform_catalog_tier  阶梯价
            
cm_b2b_supplier_product + cm_b2b_supplier
            ↓ supplierId + productId
cm_b2b_supplier_stock                    供应商可售库存账本（平台维护的虚拟台账）
```

### catalog 与 supplier_product 的本质区别

| 表 | 管理方 | 是什么 |
|---|---|---|
| `cm_b2b_supplier_product` | 供应商自己维护 | 供应商批发商品档案（原始品） |
| `cm_b2b_platform_catalog` | 平台运营维护 | 平台选品后对门店展示的统一货架 |

一个 supplier_product 可对应零个或多个 catalog 条目（平台可能把同一原料以不同规格上架）。  
catalog 通过 `preferredQuoteId` 指向平台当前选定的供应商报价，门店只看到 catalog，对供应商无感知。

---

## 完整业务流

### 一、供应商侧准备流程

```
1. 供应商入驻申请 → 平台审核（status: 0待审→1通过）
2. 供应商录入商品档案 (cm_b2b_supplier_product)
3. 供应商提交报价单 (cm_b2b_supplier_quote, status=0待审)
   └── 含阶梯价 (cm_b2b_supplier_quote_tier)
4. 平台审核报价 (status: 0待审→1已生效)
5. 供应商申报可售库存 (POST /b2b/stock/replenish)
   └── available_qty += qty，写 REPLENISH 流水（无需审核，直接生效）
   ⚠️  warehouseId 单仓时可为空，多仓时填写用于区分
```

> **注**：步骤 5 在代码中不强制要求在步骤 4 之后，但在报价未生效前申报库存对下单流程没有实际意义（因为门店下单时锁库存走的是 `catalog.preferredQuoteId` 对应的供应商，报价未被平台选中则不会触发任何锁定）。

### 二、平台选品流程

```
6. 平台从已生效报价中选品，创建 catalog 目录商品
   └── 填入 preferredQuoteId（指向选定供应商报价）
   └── 设置平台刊价 (basePrice = 供应商报价 + 加价)
   └── 配置阶梯价（可选，cm_b2b_platform_catalog_tier）
7. 平台上架 (PUT /b2b/catalog/shelf/{id}, status=1)
```

### 三、门店下单流程（Phase 3 实现）

```
8. 门店浏览目录 (GET /b2b/catalog/list)
   └── 仅返回 status=1 上架商品（CatalogStoreVO，隐藏 preferredQuoteId/供应商价）
9. 门店提交订单 (POST /b2b/store-order/create)
   ├── 校验门店状态（status=1 审核通过）
   ├── 按阶梯价计算各商品实际单价
   ├── 生成 cm_b2b_store_order（status=0 待支付）
   ├── 保存订单明细快照 cm_b2b_store_order_item
   ├── 按 preferredQuoteId 锁供应商库存（available↓ locked↑）
   │   ⚠️  V1 库存不足时仅打警告日志，不阻断下单
   └── 生成支付记录 cm_b2b_payment（初始 OFFLINE）
10. 门店支付 → 订单 status: 0→1（待支付→已支付）
11. 门店取消（仅限 status=0）
    └── unlockStock（available↑ locked↓）→ 订单 status=6
```

### 四、集采流程（Phase 5 实现）

```
12. 平台触发集采 (POST /b2b/collective/trigger)
    可触发方式：手动、数量阈值自动、时间阈值自动
    ├── 收集 status=1（已支付）且未关联集采单的门店订单明细
    ├── 按 catalogId 分组汇总总量
    ├── 幂等检查：同供应商+catalog 不重复生成
    ├── 用供应商阶梯价重新计算集采单价
    ├── 生成 cm_b2b_collective_order + cm_b2b_collective_order_item
    ├── 回填 store_order_item.collective_item_id
    └── 门店订单 status: 1→2（已支付→集采中）
    ⚠️  此步骤不修改 cm_b2b_supplier_stock（locked_qty 已在下单时设置）

13. 供应商接单确认
    ├── 更新集采单 status: 0→1
    ├── 按门店拆分集采明细
    └── 生成发货记录 cm_b2b_delivery（status=0 待发货）

14. 供应商发货 (PUT /b2b/delivery/ship)
    └── deductStock（locked↓，total↓），写 DEDUCT 流水
    └── 发货单 status: 0→1（待发货→已发货）

15. 门店确认收货 (PUT /b2b/store-order/confirm-receive)
    ├── 累加 store_order_item.received_qty
    ├── 写入/更新门店库存 cm_b2b_store_stock
    ├── 全部收货 → 订单 status=5，触发结算单生成
    └── 部分收货 → 订单 status=4
```

### 五、库存账本变化全景

| 操作 | available_qty | locked_qty | total_qty | 触发时机 |
|------|:---:|:---:|:---:|------|
| 供应商补货 replenish | +qty | — | +qty | 供应商申报 |
| 门店下单 lockStock | −qty | +qty | — | create() |
| 订单取消 unlockStock | +qty | −qty | — | cancel() |
| 发货扣减 deductStock | — | −qty | −qty | ship() |

---

## V1 已知设计局限（详见 TODO 文档）

- **单优选供应商**：每个 catalog 只能指定一家供应商（`preferredQuoteId` 单值字段），门店无法自选供应商 → [TODO-002](TODO事项/b2b-design-todos.md#todo-002)
- **集采时无法调整采购量**：集采触发仅汇总下单数量，无 MOQ 校验和数量调整入口 → [TODO-001](TODO事项/b2b-design-todos.md#todo-001)
- **库存申报无审核**：供应商直接修改 available_qty，无防虚报机制 → [TODO-003](TODO事项/b2b-design-todos.md#todo-003)
- **锁库存软约束**：库存不足时 V1 仅打警告，不阻断下单

---

## 下一阶段

Phase 3: 门店模块 + 门店订单（`cm-cloud-b2b` 下单核心流程）  
⚠️ Phase 3 最复杂，含下单锁库存核心逻辑，token 紧张可拆分为 3A（门店管理）+ 3B（订单）
