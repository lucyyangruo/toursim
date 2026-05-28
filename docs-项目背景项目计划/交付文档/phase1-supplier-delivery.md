# Phase 1 交付文档 — 供应商模块 (Supplier Module)

**交付日期**: 2026-05-23  
**状态**: ✅ 完成 — 编译通过

---

## 交付范围

### 实体类 (Entity)
| 文件 | 表 | 说明 |
|------|-----|------|
| `supplier/entity/CmB2bSupplier.java` | `cm_b2b_supplier` | 供应商主体 |
| `supplier/entity/CmB2bSupplierProduct.java` | `cm_b2b_supplier_product` | 供应商商品 |
| `supplier/entity/CmB2bSupplierWarehouse.java` | `cm_b2b_supplier_warehouse` | 仓库信息 |
| `supplier/entity/CmB2bSupplierQuote.java` | `cm_b2b_supplier_quote` | 报价单 |
| `supplier/entity/CmB2bSupplierQuoteTier.java` | `cm_b2b_supplier_quote_tier` | 阶梯报价 |

### VO 类
| 文件 | 说明 |
|------|------|
| `supplier/vo/SupplierApplyVO.java` | 供应商入驻申请 |
| `supplier/vo/SupplierReviewVO.java` | 审核操作（通过/拒绝）|
| `supplier/vo/QuoteSubmitVO.java` | 报价提交（含阶梯列表）|

### Mapper
| 文件 | 说明 |
|------|------|
| `supplier/mapper/CmB2bSupplierMapper.java` | |
| `supplier/mapper/CmB2bSupplierProductMapper.java` | |
| `supplier/mapper/CmB2bSupplierWarehouseMapper.java` | |
| `supplier/mapper/CmB2bSupplierQuoteMapper.java` | 自定义：按 supplierId+status 查询 |
| `supplier/mapper/CmB2bSupplierQuoteTierMapper.java` | 自定义：按 quoteId/quoteIds 批量查询 |

### Mapper XML
| 文件 | 说明 |
|------|------|
| `resources/mapper/supplier/CmB2bSupplierQuoteMapper.xml` | |
| `resources/mapper/supplier/CmB2bSupplierQuoteTierMapper.xml` | |

### Service
| 文件 | 说明 |
|------|------|
| `supplier/service/ICmB2bSupplierService.java` | apply / review / changeStatus |
| `supplier/service/ICmB2bSupplierQuoteService.java` | submit / review / withdraw / listWithTiers |
| `supplier/service/ICmB2bSupplierProductService.java` | CRUD |
| `supplier/service/ICmB2bSupplierWarehouseService.java` | CRUD |
| `supplier/service/impl/CmB2bSupplierServiceImpl.java` | 业务实现 |
| `supplier/service/impl/CmB2bSupplierQuoteServiceImpl.java` | 阶梯报价验证、重叠检测 |
| `supplier/service/impl/CmB2bSupplierProductServiceImpl.java` | |
| `supplier/service/impl/CmB2bSupplierWarehouseServiceImpl.java` | |

### Controller
| 文件 | 路径前缀 | 主要端点 |
|------|---------|---------|
| `supplier/controller/CmB2bSupplierController.java` | `/b2b/supplier` | POST /apply, GET /list, GET /{id}, PUT /review, PUT /update, PUT /status |
| `supplier/controller/CmB2bSupplierProductController.java` | `/b2b/supplier/product` | POST /add, PUT /edit, GET /list, DELETE /{id} |
| `supplier/controller/CmB2bSupplierWarehouseController.java` | `/b2b/supplier/warehouse` | CRUD |
| `supplier/controller/CmB2bSupplierQuoteController.java` | `/b2b/supplier/quote` | POST /submit, GET /list, PUT /review, PUT /withdraw/{id} |

---

## Phase 1 业务流总览

Phase 1 包含 4 条独立业务流，流之间存在明确依赖关系：

```
供应商入驻审核流（Flow 1）
        │
        ▼（必须先通过审核，status=1）
商品档案管理流（Flow 2）── 依赖 supplierId
仓库管理流（Flow 3）────── 依赖 supplierId
        │
        ▼（商品 ID 必须归属当前供应商）
报价单提交与审核流（Flow 4）── 依赖 productId + supplierId
```

### Flow 1 — 供应商入驻审核流

**入口**: `POST /b2b/supplier/apply`  
**角色**: 供应商自助申请 → 平台管理员审核

| 步骤 | 接口 | 说明 |
|------|------|------|
| 申请入驻 | `POST /apply` | 创建 `status=0`（待审）供应商记录 |
| 查看列表 | `GET /list` | 管理员查看待审/全部供应商 |
| 查看详情 | `GET /{id}` | 查看单个供应商详情 |
| 审核 | `PUT /review` | 通过（`status=1`）自动生成 `loginAccount = supplier_YYYYMMDD_序号`，初始密码 `Cm@123456`；拒绝（`status=2`）需填写拒因 |
| 更新信息 | `PUT /update` | 供应商自行更新资料，**无需重新审核** |
| 停用/启用 | `PUT /status` | 管理员切换 `status=3`（停用）↔ `status=1`（启用） |

**供应商 status 枚举**:  `0=待审` / `1=已通过` / `2=已拒绝` / `3=已停用`

---

### Flow 2 — 商品档案管理流

**入口**: `POST /b2b/supplier/product/add`  
**角色**: 供应商自助维护  
**前置依赖**: 供应商必须存在（`supplierId` 由调用方传入，未做 status 校验，业务约定前端保证）

| 步骤 | 接口 | 说明 |
|------|------|------|
| 添加商品 | `POST /add` | 自动设 `status=1`（启用），无审核 |
| 编辑商品 | `PUT /edit` | 直接更新，无审核 |
| 查询列表 | `GET /list` | 支持按 `supplierId`、`status` 过滤 |
| 删除商品 | `DELETE /{id}` | 逻辑删除（`del_flag=1`） |

**字段说明**:
- `categoryId`：商品分类 ID，**非必填**（当前无校验）
- `status`：`1=启用` / `0=停用`
- 无独立审核流，CRUD 直接生效

---

### Flow 3 — 仓库管理流

**入口**: `POST /b2b/supplier/warehouse/add`  
**角色**: 供应商自助维护  
**前置依赖**: 供应商必须存在（同 Flow 2，约定前端保证）

| 步骤 | 接口 | 说明 |
|------|------|------|
| 添加仓库 | `POST /add` | 无审核，直接创建 |
| 编辑仓库 | `PUT /edit` | 直接更新 |
| 查询列表 | `GET /list` | 按 `supplierId` 过滤 |
| 删除仓库 | `DELETE /{id}` | 逻辑删除 |

**说明**: 仓库是 Phase 2 库存管理的基础数据，本阶段只做 CRUD，无业务校验。

---

### Flow 4 — 报价单提交与审核流

**入口**: `POST /b2b/supplier/quote/submit`  
**角色**: 供应商提交 → 平台管理员审核  
**前置依赖**: 商品档案（Flow 2）必须存在，`productId` 必须归属当前供应商

| 步骤 | 接口 | 说明 |
|------|------|------|
| 提交报价 | `POST /submit` | 创建报价单 + 阶梯明细，`status=0`（待审） |
| 查询列表 | `GET /list` | 按 `supplierId`、`status` 分页查询（含阶梯数据） |
| 审核 | `PUT /review` | 通过（`status=1`）/ 拒绝（`status=2`），通过时检测已激活重叠报价（非阻断，仅警告） |
| 撤回 | `PUT /withdraw/{id}` | 仅允许 `status=0`（待审）状态撤回，设为 `status=3` |

**提交校验（service 层）**:
1. 商品 `supplierId` 必须与当前供应商一致
2. `validFrom < validTo`
3. 阶梯 `minQty` 严格递增且价格区间不重叠

**报价单 status 枚举**: `0=待审` / `1=已通过(生效)` / `2=已拒绝` / `3=已撤回`

---

## 流间依赖关系说明

| 下游 | 依赖上游 | 依赖字段 | 缺失时行为 |
|------|---------|---------|-----------|
| Flow 2（商品档案） | Flow 1（供应商） | `supplierId` | 前端保证，service 未做 status 校验 |
| Flow 3（仓库） | Flow 1（供应商） | `supplierId` | 同上 |
| Flow 4（报价单） | Flow 2（商品档案） | `productId` | service 校验商品归属，不一致则返回 400 |
| Phase 2（库存） | Flow 3（仓库）+ Flow 2（商品） | `warehouseId` + `productId` | Phase 2 实现 |

---

## 关键业务逻辑（摘要）

1. **供应商入驻** (`apply`): 创建 status=0 待审供应商记录
2. **审核通过** (`review`, status=1): 自动生成 loginAccount = `supplier_YYYYMMDD_序号`, 初始密码 `Cm@123456` (V1 简化)
3. **报价提交** (`submit`):
   - 校验商品归属当前供应商
   - 校验 validFrom < validTo
   - 校验阶梯 minQty 严格递增且不重叠
4. **报价审核** (`review`): 检测是否有已激活的重叠报价（非阻断，仅警告）
5. **报价撤回** (`withdraw`): 仅允许 status=0 (待审) 报价撤回

---

## 编译环境说明

| 项目 | 值 |
|------|-----|
| JDK | OpenJDK 17.0.18 (Homebrew) |
| Maven | 3.9.15 |
| 编译方式 | 离线 `-o` |
| 关键依赖 | Lombok 1.18.30 (需 JDK 17，不兼容 JDK 25) |

**注意**: 编译时需设置 `JAVA_HOME` 指向 JDK 17:
```bash
export JAVA_HOME=/opt/homebrew/Cellar/openjdk@17/17.0.18/libexec/openjdk.jdk/Contents/Home
```

---

## 验收标准 (Phase 1)

- [x] 所有 29 个源文件编译成功
- [x] `cm-boot-base-core` jar 包含 Result、JeecgController、AutoLog、JeecgBootException、QueryGenerator
- [x] `cm-cloud-b2b` 编译通过 (mvn compile -pl cm-cloud-b2b -o)
- [ ] 运行时验证: POST /b2b/supplier/apply 写入 cm_b2b_supplier 表 (需部署环境)

---

## 下一阶段

Phase 2: 平台商品目录 + 库存管理 (`cm-cloud-b2b` 商品目录模块)
