# 实现计划：童装私域选款租赁小程序

**分支**: `001-private-kids-saas` | **日期**: 2026-12-18 | **规格**: [spec.md](./spec.md)

**输入**: 功能规格 + 用户技术栈与版本/交付顺序约束

## 摘要

构建多租户私域童装 SaaS：**基础版**闭环（商品多尺码 SKU、库存、意向单、订单录入、毛利统计 + 买家选款），**阶段二**拼单凑一手，**阶段三**微信支付/营销/CRM 与 SaaS 租户运营。后端 **Spring Boot + MyBatis + MySQL**（行级 `tenant_id`），前端买家 **微信小程序（TypeScript 严格模式）**，卖家与平台 **Web 管理端（TypeScript）**；领域层承载 SKU/库存/拼单/订单/毛利逻辑，仓储封装数据访问；版本通过 **功能开关 + 权限** 控制，无代码分叉。

## 技术上下文

| 项 | 选择 |
|----|------|
| **语言/运行时** | 后端 Java 17+；前端 TypeScript `strict`（小程序 + 管理端） |
| **后端框架** | Spring Boot 3.x、Spring 依赖注入、MyBatis 3.x |
| **数据存储** | MySQL 8.x；业务表必备 `tenant_id`；金额字段 `BIGINT`（分）或 `DECIMAL` |
| **架构风格** | 整洁架构分包：interfaces → application → domain ← infrastructure |
| **前端** | 微信原生小程序（买家）；卖家后台 + SaaS 后台 Web SPA（Vue 3 + TS，Airbnb ESLint） |
| **测试** | 后端 JUnit 5 + Mockito（领域单测）、Spring Boot Test（API 集成）；前端 Jest/Vitest；覆盖率目标 ≥80% |
| **目标平台** | 微信云托管或自建 Linux 部署 API；小程序发行微信平台 |
| **性能目标** | 规格 SC-005/SC-006：万人同时在线可完成核心流程；鉴权链路边界 &lt;200ms（规格 NFR 在计划中保留为 API p95 目标） |
| **约束** | 函数 ≤50 行（TS/Java 均遵守，Java 以方法计）；禁止浮点金额运算；查询必带 `tenant_id` |
| **规模/范围** | 3 客户端 + 1 API；阶段一约 15–20 张业务表；阶段二 +3–5；阶段三 +8–10 |

## 章程符合性检查

*门禁：Phase 0 前必须通过；Phase 1 设计后复核。*

| 章程原则 | 计划对齐 | 状态 |
|----------|----------|------|
| I 私域边界 | 无公域/分销模块；API 与路由不预留搜索推荐 | 通过 |
| II 租户隔离 | MyBatis 租户插件 + 仓储强制 `tenantId`；集成测试越权用例 | 通过 |
| III 整洁架构/DDD | domain 包独立；SKU/拼单/订单/毛利领域服务 | 通过 |
| IV 金额精确 | DB 存分；Java `long`/`BigDecimal`；TS 前端展示格式化不入域 | 通过 |
| V 测试门禁 | 分层测试策略写入 quickstart；CI 覆盖率阈值 | 通过 |
| 版本开关 | `tenant_plan` + `feature_flag` 表与注解/拦截器校验 | 通过 |
| 交付顺序 | 本计划分阶段与章程阶段一/二/三一致 | 通过 |

**Phase 1 复核**：数据模型所有业务表含 `tenant_id`；合同 API 标注 `[专业版]` 端点受开关保护——仍 **通过**。无需填写 Complexity Tracking。

## 项目结构

### 文档（本功能）

```text
specs/001-private-kids-saas/
├── plan.md
├── research.md
├── data-model.md
├── quickstart.md
├── contracts/
│   └── openapi.yaml
└── tasks.md          # 由 /speckit-tasks 生成
```

### 源代码（仓库根目录）

```text
backend/
├── pom.xml
└── src/
    ├── main/java/com/saasshangc/
    │   ├── SaasshangcApplication.java
    │   ├── domain/              # 实体、值对象、领域服务、仓储接口
    │   │   ├── catalog/         # 商品、SKU
    │   │   ├── inventory/
    │   │   ├── order/
    │   │   ├── groupbuy/
    │   │   ├── finance/         # 毛利
    │   │   ├── tenant/
    │   │   └── shared/          # Money、TenantId
    │   ├── application/         # 用例、DTO 编排、事务边界
    │   ├── infrastructure/
    │   │   ├── persistence/mybatis/  # Mapper、Repository 实现
    │   │   ├── tenant/          # TenantContext、SQL 拦截器
    │   │   └── feature/         # FeatureFlag 解析
    │   └── interfaces/
    │       ├── api/admin/       # 卖家后台 REST
    │       ├── api/buyer/       # 买家小程序 BFF
    │       ├── api/platform/    # SaaS 平台（阶段三）
    │       └── config/
    └── test/

miniapp/                         # 微信小程序 TypeScript
├── src/
│   ├── pages/
│   ├── services/
│   └── utils/
└── project.config.json

admin-web/                       # 卖家 + SaaS 管理端 TypeScript
├── src/
│   ├── views/seller/
│   ├── views/platform/
│   └── api/
└── package.json
```

**结构决策**：单体 Spring Boot 利于阶段一快速交付；前后端分离；买家与卖家 API 路径前缀分离（`/api/buyer/**`、`/api/admin/**`、`/api/platform/**`）便于权限与网关规则。

## 分阶段实施路线

### 阶段 1 — 基础版全链路（章程阶段一）

| 模块 | 交付物 |
|------|--------|
| 租户与认证 | 单租户试点登录；`TenantContext` 注入；卖家账号 |
| 商品目录 | 分类、商品、多尺码 SKU、图片、倍率定价 |
| 库存 | 现货扣减、代发不扣、断码标记 |
| 意向单 | 买家提交；卖家确认转订单 |
| 订单 | 意向/手工录入；来源、运费、发货状态 |
| 毛利 | 按单毛利、日周月汇总、分来源统计、报表导出 |
| 小程序买家 | 浏览、详情、选码、意向单、个人中心 |
| 卖家 Web | 商品/SKU/库存/订单/毛利 CRUD |

### 阶段 2 — 拼单凑手（章程阶段二）

拼单活动配置、各码计数、专区展示、成手提醒、失败批量通知；与意向单/订单联动。

### 阶段 3 — 专业版与 SaaS（章程阶段三）

微信支付与回调幂等、优惠券/满减、CRM 标签与通知、退换货残次、批量导入；平台租户开通/到期/版本开关、运营视图。

## 跨切面设计要点

- **多租户**：HTTP 头 `X-Tenant-Id` + JWT `tenant_id` 双校验；MyBatis `TenantLineInnerInterceptor` 自动追加 `tenant_id` 条件。
- **版本**：`Tenant.plan` = `BASIC` | `PRO`；`Feature` 枚举 + `@RequireFeature` 切面；专业版 API 统一 403 + 明确错误码。
- **金额**：`Money` 值对象（分，`long`）；毛利在 `ProfitCalculator` 领域服务计算。
- **幂等**：库存扣减、支付回调使用业务幂等键 + 唯一约束。
- **章程 TS 条款**：适用于 `miniapp/` 与 `admin-web/`；后端 Java 遵循等价金额与行数约束。

## Complexity Tracking

> 无章程违规项，本节留空。