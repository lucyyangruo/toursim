# B2B 公开入驻接口与账号认领计划

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** 支持商家通过二维码或公开链接提前提交 B2B 供应商/门店入驻资料，审核通过后通过手机号完成账号注册、登录或认领绑定。

**Architecture:** 公开入驻接口归属 `cm-cloud-b2b`，允许未登录用户提交申请。申请阶段只写 B2B 主体资料和联系人手机号，不默认生成系统账号；审核通过后进入“待认领/待绑定”阶段。联系人通过手机号验证码注册或登录 System 后，使用绑定 token 认领主体，系统再写入 `cm_b2b_merchant_user` 并授予 `b2b_supplier` 或 `b2b_store` 角色。

**Tech Stack:** Spring Boot, JeecgBoot, MyBatis-Plus, Shiro `@IgnoreAuth`, MySQL, Redis/短信验证码, System Feign API。

---

## 一、业务边界

### 本计划解决的问题

- 招商人员可以生成二维码或公开链接。
- 未登录商家扫码后填写 B2B 入驻资料。
- 资料写入 `cm_b2b_supplier` 或 `cm_b2b_store`。
- 管理员可审核公开提交的申请。
- 审核通过后，联系人手机号对应的用户可以认领该主体。
- 认领成功后，该用户获得 B2B 角色并可登录系统管理对应主体。

### 与登录用户入驻计划的关系

同目录 `b2b-merchant-onboarding-permission-plan.md` 是主流程，优先实现“登录用户申请入驻”。本计划是公开入口扩展，复用同一套主体表、审核状态、业务启停状态和账号绑定表。

核心原则保持一致：

```text
审核管主体，绑定管账号，启停管业务可用性。
```

### 本期不做

- 不自动给公开申请人分配 `supplier_yyyyMMddNNNN` 或 `store_yyyyMMddNNNN` 账号。
- 不新建通用主体资质表。
- 不实现多员工邀请，公开认领成功后只创建 `OWNER` 绑定。
- 不把公开 B2B 入驻写入 `cm_shop_supplier`。

---

## 二、状态模型

### B2B 主体表

公开申请提交后：

```text
cm_b2b_supplier / cm_b2b_store:
  review_status = 0      待审核
  operation_status = 0   待启用
  apply_source = QR_CODE 或 PUBLIC_FORM
```

审核拒绝：

```text
review_status = 2
operation_status = 0
review_remark = 拒绝原因
```

审核通过但未认领：

```text
review_status = 1
operation_status = 0
```

认领成功：

```text
review_status = 1
operation_status = 1
```

### 账号绑定表

公开申请提交时，联系人还不一定是系统用户，因此先创建待认领记录：

```text
cm_b2b_merchant_user:
  merchant_type = SUPPLIER / STORE
  merchant_id = 主体ID
  phone = 表单联系电话
  user_id = NULL
  username = NULL
  member_role = OWNER
  bind_status = 0      待认领/待绑定
```

认领成功后：

```text
user_id = sys_user.id
username = sys_user.username
bind_status = 1
bind_time = 当前时间
```

---

## 三、公开入驻表单字段

公开表单字段与登录用户申请保持一致：

| 字段 | 建议字段名 | 是否必填 | 说明 |
|------|------------|----------|------|
| 入驻类型 | `merchantType` | 是 | `SUPPLIER=供应商`，`STORE=门店` |
| 认证类型 | `authType` | 是 | `PERSONAL=个人`，`MERCHANT=商户`，`SUPPLIER=供应商` |
| 名称 | `name` | 是 | 供应商名称或门店名称 |
| logo（照片） | `logoId` | 否 | 文件 ID 或 URL |
| 营业执照（照片） | `businessLicense` | 条件必填 | 商户/供应商认证时必填 |
| 主营类别 | `mainCategory` | 是 | 生鲜类、粮油类、快消类、其他 |
| 店铺类别 | `storeType` | 供应商/门店暂统一 | 供应商/门店：`1=普通`、`2=自营`、`3=文旅优选`；不默认复用 `cm-cloud-shop` |
| 联系人 | `contactPerson` | 是 | 负责人姓名 |
| 联系电话 | `contactPhone` | 是 | 用于后续账号认领 |
| 联系地址 | `address` | 是 | 详细地址 |
| 银行账号 | `bankAccount` | 否 | 结算打款使用 |
| 开户行 | `bankName` | 否 | 结算打款使用 |
| 开户行号 | `bankNo` | 否 | 结算打款使用 |
| 简介 | `description` | 否 | 入驻主体介绍 |
| 店铺照片 | `storePhotos` | 否 | 多张照片，JSON 数组字符串或逗号分隔文件 ID |
| 地图地址 | `mapAddress` | 否 | 地图选点展示地址 |
| 坐标 | `coordinate` | 否 | 经纬度，例如 `lng,lat` |

---

## 四、接口设计

### 1. 提交公开入驻申请

```text
POST /b2b/public/onboarding/apply
```

权限：

- `@IgnoreAuth`
- Gateway 白名单放行
- 需要业务级防护：图形验证码或短信验证码、频率限制、手机号格式校验

请求示例：

```json
{
  "merchantType": "SUPPLIER",
  "authType": "MERCHANT",
  "name": "山西优选供应链有限公司",
  "logoId": "file_001",
  "businessLicense": "file_002",
  "mainCategory": "生鲜类",
  "storeType": "1",
  "contactPerson": "张三",
  "contactPhone": "13800000000",
  "address": "山西省太原市小店区示例路 1 号",
  "bankAccount": "6222000000000000",
  "bankName": "中国工商银行太原分行",
  "bankNo": "102161000000",
  "description": "主营生鲜配送",
  "storePhotos": "[\"file_003\",\"file_004\"]",
  "mapAddress": "山西省太原市小店区示例路 1 号",
  "coordinate": "112.548879,37.87059"
}
```

返回示例：

```json
{
  "success": true,
  "message": "入驻申请已提交，请等待审核",
  "result": {
    "merchantType": "SUPPLIER",
    "merchantId": "2000000000000000001",
    "reviewStatus": 0
  }
}
```

### 2. 发送认领短信

```text
POST /b2b/public/onboarding/send-claim-code
```

请求：

```json
{
  "merchantType": "SUPPLIER",
  "merchantId": "2000000000000000001",
  "phone": "13800000000"
}
```

规则：

- 主体必须 `reviewStatus=1`。
- 主体必须 `operationStatus=0`。
- `phone` 必须匹配 `cm_b2b_merchant_user.phone`。
- 生成一次性 `claimToken` 或短信验证码，写 Redis，设置有效期。

### 3. 认领主体

```text
POST /b2b/onboarding/claim
```

权限：

- 需要登录
- 当前登录用户手机号必须与绑定记录手机号一致，或通过短信验证码证明手机号归属

请求：

```json
{
  "merchantType": "SUPPLIER",
  "merchantId": "2000000000000000001",
  "smsCode": "123456"
}
```

认领成功后：

- `cm_b2b_merchant_user.user_id = 当前用户ID`
- `cm_b2b_merchant_user.username = 当前用户名`
- `cm_b2b_merchant_user.bind_status = 1`
- `cm_b2b_merchant_user.bind_time = 当前时间`
- `cm_b2b_supplier.operation_status = 1` 或 `cm_b2b_store.operation_status = 1`
- System 绑定 `b2b_supplier` 或 `b2b_store` 角色

---

## 五、数据表调整

本计划依赖主计划中的字段：

- `cm_b2b_supplier.review_status`
- `cm_b2b_supplier.operation_status`
- `cm_b2b_store.review_status`
- `cm_b2b_store.operation_status`
- `cm_b2b_merchant_user`

公开入驻需要额外增加来源和认领字段：

```sql
ALTER TABLE cm_b2b_supplier
  ADD COLUMN apply_source VARCHAR(30) NULL COMMENT '申请来源 LOGIN/QR_CODE/PUBLIC_FORM',
  ADD COLUMN claim_token VARCHAR(100) NULL COMMENT '认领令牌，必要时保存摘要',
  ADD COLUMN claim_expire_time DATETIME NULL COMMENT '认领令牌过期时间';

ALTER TABLE cm_b2b_store
  ADD COLUMN apply_source VARCHAR(30) NULL COMMENT '申请来源 LOGIN/QR_CODE/PUBLIC_FORM',
  ADD COLUMN claim_token VARCHAR(100) NULL COMMENT '认领令牌，必要时保存摘要',
  ADD COLUMN claim_expire_time DATETIME NULL COMMENT '认领令牌过期时间';
```

说明：

- `claim_token` 推荐只保存摘要，明文 token 放短信链接或 Redis。
- 如果只用短信验证码认领，可不落库 `claim_token`，改用 Redis 保存验证码。

---

## 六、实施任务

### Task 1：新增公开入驻 VO

**Files:**

- Create: `code/tourism/cm-server-cloud/cm-cloud-b2b/src/main/java/org/jeecg/b2b/onboarding/vo/PublicOnboardingApplyVO.java`
- Create: `code/tourism/cm-server-cloud/cm-cloud-b2b/src/main/java/org/jeecg/b2b/onboarding/vo/PublicClaimVO.java`

- [ ] `PublicOnboardingApplyVO` 包含公开表单全部字段。
- [ ] `PublicOnboardingApplyVO` 校验 `merchantType/authType/name/contactPerson/contactPhone/address/mainCategory` 必填。
- [ ] 当 `merchantType=SUPPLIER` 或 `merchantType=STORE` 时校验 `storeType` 取值限定为 `1=普通`、`2=自营`、`3=文旅优选`。
- [ ] 后续如门店确认独立类别，再调整 `STORE` 分支校验、前端选项和存量数据映射。
- [ ] 当 `authType=MERCHANT` 或 `authType=SUPPLIER` 时校验 `businessLicense` 必填。
- [ ] `PublicClaimVO` 包含 `merchantType`、`merchantId`、`smsCode`。

### Task 2：新增公开入驻 Controller

**Files:**

- Create: `code/tourism/cm-server-cloud/cm-cloud-b2b/src/main/java/org/jeecg/b2b/onboarding/controller/CmB2bPublicOnboardingController.java`

- [ ] 新增 `POST /b2b/public/onboarding/apply`。
- [ ] 新增 `POST /b2b/public/onboarding/send-claim-code`。
- [ ] 新增 `POST /b2b/onboarding/claim`。
- [ ] 公开接口使用 `@IgnoreAuth`，认领接口要求登录。

### Task 3：新增公开入驻 Service

**Files:**

- Create: `code/tourism/cm-server-cloud/cm-cloud-b2b/src/main/java/org/jeecg/b2b/onboarding/service/ICmB2bPublicOnboardingService.java`
- Create: `code/tourism/cm-server-cloud/cm-cloud-b2b/src/main/java/org/jeecg/b2b/onboarding/service/impl/CmB2bPublicOnboardingServiceImpl.java`
- Modify: `code/tourism/cm-server-cloud/cm-cloud-b2b/src/main/java/org/jeecg/b2b/merchant/service/ICmB2bMerchantUserService.java`

- [ ] `apply()` 根据 `merchantType` 写 `cm_b2b_supplier` 或 `cm_b2b_store`。
- [ ] `apply()` 设置 `reviewStatus=0`、`operationStatus=0`、`applySource=PUBLIC_FORM`。
- [ ] `apply()` 创建 `cm_b2b_merchant_user` 待认领记录：`userId=NULL`、`phone=contactPhone`、`memberRole=OWNER`、`bindStatus=0`。
- [ ] `sendClaimCode()` 校验主体已审核通过且未启用。
- [ ] `sendClaimCode()` 校验手机号匹配待认领记录。
- [ ] `claim()` 校验当前登录用户手机号或短信验证码。
- [ ] `claim()` 更新绑定记录为当前登录用户。
- [ ] `claim()` 调用 System 给当前用户绑定 B2B 角色。
- [ ] `claim()` 将主体 `operationStatus=1`。

### Task 4：审核逻辑兼容公开申请

**Files:**

- Modify: `code/tourism/cm-server-cloud/cm-cloud-b2b/src/main/java/org/jeecg/b2b/supplier/service/impl/CmB2bSupplierServiceImpl.java`
- Modify: `code/tourism/cm-server-cloud/cm-cloud-b2b/src/main/java/org/jeecg/b2b/store/service/impl/CmB2bStoreServiceImpl.java`

- [ ] 审核通过登录用户申请时：有 `userId` 的 `OWNER` 绑定，直接激活并授权。
- [ ] 审核通过公开申请时：`OWNER` 绑定 `userId=NULL`，主体保持 `operationStatus=0`，等待认领。
- [ ] 审核拒绝公开申请时：主体 `reviewStatus=2`，绑定记录 `bindStatus=2`。
- [ ] 审核返回中明确 `needClaim=true/false`。

### Task 5：公开接口安全控制

**Files:**

- Modify: Gateway 白名单配置或 Nacos 配置
- Modify: `code/tourism/cm-server-cloud/cm-cloud-b2b/src/main/java/org/jeecg/b2b/onboarding/controller/CmB2bPublicOnboardingController.java`

- [ ] 将 `POST /b2b/public/onboarding/apply` 加入公开白名单。
- [ ] 将 `POST /b2b/public/onboarding/send-claim-code` 加入公开白名单。
- [ ] `POST /b2b/onboarding/claim` 不加入公开白名单，必须登录。
- [ ] 对公开提交增加图形验证码或短信验证码校验。
- [ ] 对同手机号、同名称、同营业执照的重复提交增加拦截或人工提示。

### Task 6：文档与验证

**Files:**

- Modify: `code/tourism/docs-项目背景项目计划/b2b-api-contract.md`
- Modify: `code/tourism/docs-项目背景项目计划/交付文档/TODO事项/b2b-design-todos.md`
- Test: `code/tourism/cm-server-cloud/cm-cloud-b2b/src/test/java/org/jeecg/b2b/onboarding/*`

- [ ] 补充公开入驻接口文档。
- [ ] 补充认领接口文档。
- [ ] 新增公开提交测试：未登录可提交，主体待审，绑定待认领。
- [ ] 新增审核通过测试：公开申请审核通过后主体待启用，不创建账号。
- [ ] 新增认领测试：登录用户通过手机号验证码认领后主体启用、绑定激活、角色授权。
- [ ] 新增拒绝测试：公开申请审核拒绝后主体拒绝、绑定失效。

---

## 七、验收标准

- 未登录用户可通过公开接口提交供应商/门店入驻申请。
- 公开申请不会自动创建 `sys_user`。
- 公开申请审核通过后，不会自动启用主体，必须等待手机号认领。
- 联系人手机号对应用户登录并认领后，绑定记录写入当前 `userId`。
- 认领成功后，当前用户获得 `b2b_supplier` 或 `b2b_store` 角色。
- 已认领主体才允许本人侧业务操作。
- 忘记账号时，用户优先通过手机号登录/找回密码；不需要重新申请入驻。
