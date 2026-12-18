---
description: "童装私域选款租赁小程序 — 可执行任务列表"
---

# Tasks: 童装私域选款租赁小程序

**输入**: `specs/001-private-kids-saas/` 设计文档（plan.md、spec.md、data-model.md、contracts/、quickstart.md）

**前置**: plan.md、spec.md 已就绪

**测试**: 章程要求覆盖率 ≥80% 与核心业务集成测试；本列表包含对应测试任务。

**组织方式**: 按用户故事阶段组织，支持独立实现与验收。

## Format: `[ID] [P?] [Story] Description`

- **[P]**: 可并行（不同文件、无未完成依赖）
- **[Story]**: US1–US8 对应 spec.md 用户故事

## Path Conventions

- 后端: `backend/src/main/java/com/saasshangc/`
- 后端测试: `backend/src/test/java/com/saasshangc/`
- 小程序: `miniapp/src/`
- 管理端: `admin-web/src/`

---

## Phase 1: Setup（共享基础设施）

**目的**: 初始化 monorepo 与工具链

- [x] T001 按 plan.md 创建目录 `backend/`、`miniapp/`、`admin-web/`、`docker-compose.yml`
- [x] T002 初始化 `backend/pom.xml`（Spring Boot 3、MyBatis、MySQL、JWT、JaCoCo、Testcontainers）
- [x] T003 [P] 创建 `backend/src/main/java/com/saasshangc/SaasshangcApplication.java`
- [x] T004 [P] 初始化 `admin-web/package.json`（Vue 3、Vite、TypeScript strict、ESLint Airbnb）
- [x] T005 [P] 初始化 `miniapp/project.config.json` 与 `miniapp/tsconfig.json`（strict）
- [x] T006 [P] 配置 `admin-web/.eslintrc.cjs` 与 `miniapp/.eslintrc.cjs`（Airbnb 规则）
- [x] T007 添加 `backend/src/main/resources/application-dev.yml` 与环境变量模板 `.env.example`

---

## Phase 2: Foundational（阻塞性前置）

**目的**: 所有用户故事依赖的横切能力；**完成前不得开始业务故事**

- [x] T008 创建 Flyway 基线 `backend/src/main/resources/db/migration/V1__platform_tenant_admin_user.sql`（`platform_tenant.plan_type` BASIC|PRO，见 data-model.md `platform_tenant.plan_type`）
- [x] T009 创建 `backend/src/main/java/com/saasshangc/domain/shared/Money.java`（分单位 `long`，禁止浮点运算）
- [x] T010 创建 `backend/src/main/java/com/saasshangc/domain/shared/TenantId.java` 值对象
- [x] T011 实现 `backend/src/main/java/com/saasshangc/infrastructure/tenant/TenantContextHolder.java`
- [x] T012 实现 `backend/src/main/java/com/saasshangc/infrastructure/tenant/TenantSqlInterceptor.java`（业务 SQL 强制 `tenant_id`）
- [x] T013 实现 `backend/src/main/java/com/saasshangc/infrastructure/feature/Feature.java` 枚举与 `FeatureGuardAspect.java`（`@RequireFeature`）
- [x] T014 实现 `backend/src/main/java/com/saasshangc/interfaces/config/SecurityConfig.java`（JWT 含 `tenant_id`）
- [x] T015 实现 `backend/src/main/java/com/saasshangc/interfaces/api/admin/AuthController.java` 卖家登录
- [x] T016 [P] 实现 `backend/src/main/java/com/saasshangc/interfaces/config/GlobalExceptionHandler.java`
- [x] T017 [P] 编写 `backend/src/test/java/com/saasshangc/infrastructure/tenant/TenantIsolationIT.java` 脚手架（Testcontainers MySQL）
- [x] T018 编写 `backend/src/test/java/com/saasshangc/infrastructure/feature/FeatureGuardIT.java`（BASIC 拒绝 PRO 特性）

**检查点**: 可登录、租户上下文注入、功能开关与隔离测试脚手架就绪

---

## Phase 3: User Story 1 — 卖家上架多尺码商品并管库存（优先级：P1）🎯 MVP 核心

**目标**: 卖家维护分类、商品、多尺码 SKU 与库存；现货扣减、代发不扣、断码标记

**独立验收**: quickstart.md §4 卖家创建 SKU、代发订单不扣库存（quickstart §4 第 4 步）

### Tests（US1）

- [x] T019 [P] [US1] `backend/src/test/java/com/saasshangc/domain/inventory/StockServiceTest.java`（现货扣减、DROPSHIP 不扣）
- [x] T020 [P] [US1] `backend/src/test/java/com/saasshangc/domain/catalog/MarkupPricingTest.java`（`product.markup_rate` 整数倍率，data-model.md `product.markup_rate`）

### Implementation（US1）

- [x] T021 迁移 `backend/src/main/resources/db/migration/V2__catalog_inventory.sql`（`product_category`、`product`、`product_image`、`sku` 均含 `tenant_id`；`sku.cost_fen`/`price_fen`/`suggest_price_fen` BIGINT，data-model.md `sku.*_fen`）
- [x] T022 [P] [US1] 领域实体 `backend/src/main/java/com/saasshangc/domain/catalog/Product.java`、`Sku.java`
- [x] T023 [P] [US1] `backend/src/main/java/com/saasshangc/domain/catalog/ProductRepository.java` 接口
- [x] T024 [US1] `backend/src/main/java/com/saasshangc/infrastructure/persistence/mybatis/catalog/ProductMapper.java` 与 XML（查询带 `tenant_id`）
- [x] T025 [US1] `backend/src/main/java/com/saasshangc/domain/catalog/MarkupPricingService.java`（按 `product.markup_rate` 生成 `sku.suggest_price_fen`）
- [x] T026 [US1] 迁移字段 `stock_movement` 于 `V2__catalog_inventory.sql`（`idempotent_key` UNIQUE(tenant_id,idempotent_key)，data-model.md `stock_movement.idempotent_key`）
- [x] T027 [US1] `backend/src/main/java/com/saasshangc/domain/inventory/StockService.java`（`stock_movement.reason` SALE|ADJUST|RESTOCK）
- [x] T028 [US1] `backend/src/main/java/com/saasshangc/application/catalog/ProductApplicationService.java`
- [x] T029 [US1] `backend/src/main/java/com/saasshangc/interfaces/api/admin/ProductController.java`（对齐 contracts/openapi.yaml `/admin/v1/products`）
- [x] T030 [US1] `backend/src/main/java/com/saasshangc/interfaces/api/admin/SkuController.java`（`/admin/v1/products/{id}/skus/batch`、`/admin/v1/skus/{id}/stock/adjust`）
- [x] T031 [P] [US1] `admin-web/src/views/seller/ProductList.vue` 商品列表页
- [x] T032 [P] [US1] `admin-web/src/views/seller/ProductEdit.vue`（含批量尺码、`sku.stock_qty`）
- [x] T033 [US1] `admin-web/src/api/catalog.ts` 对接管理端 API

**检查点**: 卖家可上架多尺码并调库存；单测通过

---

## Phase 4: User Story 2 — 买家浏览选款并提交意向单（优先级：P1）

**目标**: 买家分类浏览、详情选码、提交意向单；基础版无支付

**独立验收**: quickstart.md §5（BASIC 无支付入口）；spec FR-004

### Tests（US2）

- [x] T034 [P] [US2] `backend/src/test/java/com/saasshangc/interfaces/api/buyer/IntentOrderControllerIT.java`（新建意向单、`intent_order.status` PENDING）

### Implementation（US2）

- [x] T035 迁移 `backend/src/main/resources/db/migration/V3__buyer_intent.sql`（`buyer`、`buyer_address`、`intent_order`；`buyer.openid` UNIQUE(tenant_id,openid)，data-model.md `buyer.openid`）
- [x] T036 [P] [US2] `backend/src/main/java/com/saasshangc/domain/buyer/Buyer.java`、`IntentOrder.java`
- [x] T037 [US2] `backend/src/main/java/com/saasshangc/application/buyer/IntentOrderApplicationService.java`
- [x] T038 [US2] `backend/src/main/java/com/saasshangc/interfaces/api/buyer/BuyerCatalogController.java`（`/buyer/v1/categories`、`/buyer/v1/products`）
- [x] T039 [US2] `backend/src/main/java/com/saasshangc/interfaces/api/buyer/IntentOrderController.java`（POST/GET `/buyer/v1/intent-orders`）
- [x] T040 [P] [US2] `miniapp/src/pages/catalog/list.ts` 与列表页 WXML
- [x] T041 [P] [US2] `miniapp/src/pages/catalog/detail.ts`（展示 `product.fabric_desc`、`safety_class_label`、SKU 有货）
- [x] T042 [US2] `miniapp/src/pages/order/intent-submit.ts`（无支付按钮）
- [x] T043 [US2] `miniapp/src/services/api.ts`（携带租户与买家 openid 头）

**检查点**: 买家意向单闭环；卖家可见意向

---

## Phase 5: User Story 3 — 卖家管订单与自动毛利统计（优先级：P1）

**目标**: 订单录入、来源区分、按单毛利与日/周/月报表

**独立验收**: quickstart.md §4 毛利对账 SC-004；`order_header.profit_fen` 与手工一致

### Tests（US3）

- [x] T044 [P] [US3] `backend/src/test/java/com/saasshangc/domain/finance/ProfitCalculatorTest.java`（`paid_fen`、成本、`freight_fen` 边界，data-model.md `order_header.paid_fen`/`freight_fen`/`profit_fen`）
- [x] T045 [P] [US3] `backend/src/test/java/com/saasshangc/application/order/OrderSourceAggregationTest.java`（`order_header.source` SPOT|GROUP_BUY|DROPSHIP）

### Implementation（US3）

- [x] T046 迁移 `backend/src/main/resources/db/migration/V4__orders_profit.sql`（`order_header`、`order_line`；`order_no` UNIQUE(tenant_id,order_no)，data-model.md `order_header.order_no`）
- [x] T047 [US3] `backend/src/main/java/com/saasshangc/domain/order/OrderHeader.java`、`OrderLine.java`
- [x] T048 [US3] `backend/src/main/java/com/saasshangc/domain/finance/ProfitCalculator.java`
- [x] T049 [US3] `backend/src/main/java/com/saasshangc/application/order/OrderApplicationService.java`（意向转单、`intent_order.status` CONFIRMED）
- [x] T050 [US3] `backend/src/main/java/com/saasshangc/interfaces/api/admin/OrderController.java`（`/admin/v1/orders`）
- [x] T051 [US3] `backend/src/main/java/com/saasshangc/interfaces/api/admin/ProfitReportController.java`（`/admin/v1/reports/profit?period=`）
- [x] T052 [US3] `backend/src/main/java/com/saasshangc/application/export/ProfitExcelExporter.java`
- [x] T053 [P] [US3] `admin-web/src/views/seller/OrderList.vue`
- [x] T054 [P] [US3] `admin-web/src/views/seller/ProfitReport.vue`
- [x] T055 [US3] `miniapp/src/pages/user/center.ts` 意向/订单列表（延续 US2 个人中心）

**检查点**: **阶段一基础版主链路**（US1+US2+US3）可演示

---

## Phase 6: User Story 6 — 库存运营、归档、滞销与导出（优先级：P2）

**目标**: 商品状态、过季归档、滞销预警、库存 Excel 导出

**独立验收**: `product.status` ARCHIVED 买家不可见；滞销提醒可触发

> 注：spec 中 US6 为 P2，排在 US4 之前实现可减少对拼单状态耦合，任务阶段仍按 P2 依赖 US1 库存。

### Tests（US6）

- [x] T056 [P] [US6] `backend/src/test/java/com/saasshangc/domain/catalog/SlowMovingAlertServiceTest.java`

### Implementation（US6）

- [x] T057 [US6] `backend/src/main/java/com/saasshangc/domain/catalog/ProductStatusService.java`（`product.status` IN_STOCK|ARCHIVED 等，data-model.md `product.status`）
- [x] T058 [US6] `backend/src/main/java/com/saasshangc/application/inventory/SlowMovingAlertJob.java`（可配置天数，plan 默认 30 天）
- [x] T059 [US6] `backend/src/main/java/com/saasshangc/application/export/InventoryExcelExporter.java`
- [x] T060 [US6] `backend/src/main/java/com/saasshangc/interfaces/api/admin/InventoryReportController.java`
- [x] T061 [P] [US6] `admin-web/src/views/seller/InventoryReport.vue`

**检查点**: 库存运营与导出可用

---

## Phase 7: User Story 4 — 拼单凑一手可视化与提醒（优先级：P2）

**目标**: 拼单配置、专区、成手提醒、失败批量通知

**独立验收**: spec 用户故事 4 验收场景；contracts `/buyer/v1/group-buy/campaigns`

### Tests（US4）

- [x] T062 [P] [US4] `backend/src/test/java/com/saasshangc/domain/groupbuy/GroupBuyFulfillmentTest.java`（`target_per_size_json` 阈值，data-model.md `group_buy_campaign.target_per_size_json`）

### Implementation（US4）

- [x] T063 迁移 `backend/src/main/resources/db/migration/V5__group_buy.sql`（`group_buy_campaign`、`group_buy_participation`）
- [x] T064 [US4] `backend/src/main/java/com/saasshangc/domain/groupbuy/GroupBuyCampaign.java`、`GroupBuyService.java`
- [x] T065 [US4] `backend/src/main/java/com/saasshangc/application/groupbuy/GroupBuyNotificationService.java`（成手提醒、失败一键通知）
- [x] T066 [US4] `backend/src/main/java/com/saasshangc/interfaces/api/admin/GroupBuyAdminController.java`
- [x] T067 [US4] `backend/src/main/java/com/saasshangc/interfaces/api/buyer/GroupBuyBuyerController.java`
- [x] T068 [P] [US4] `miniapp/src/pages/groupbuy/zone.ts` 拼单专区页
- [x] T069 [P] [US4] `admin-web/src/views/seller/GroupBuyManage.vue`（差码可视化）

**检查点**: 拼单阶段二闭环

---

## Phase 8: User Story 5 — 专业版在线支付下单（优先级：P3）

**目标**: PRO 租户微信支付；回调幂等；BASIC 403

**独立验收**: quickstart.md §8 支付回调重复仅入账一次；FeatureGuardIT 扩展

### Tests（US5）

- [x] T070 [P] [US5] `backend/src/test/java/com/saasshangc/application/payment/PaymentNotifyIdempotentTest.java`（`payment_transaction.notify_idempotent_key`，data-model.md）

### Implementation（US5）

- [x] T071 迁移 `backend/src/main/resources/db/migration/V6__payment.sql`（`payment_transaction`）
- [x] T072 [US5] `backend/src/main/java/com/saasshangc/application/payment/WechatPayService.java`（`@RequireFeature(PRO)`）
- [x] T073 [US5] `backend/src/main/java/com/saasshangc/interfaces/api/buyer/BuyerPayController.java`（`/buyer/v1/orders/{id}/pay`）
- [x] T074 [US5] `backend/src/main/java/com/saasshangc/interfaces/api/webhook/WechatPayWebhookController.java`
- [x] T075 [US5] `miniapp/src/pages/order/pay.ts`（仅 PRO 展示）

**检查点**: 专业版支付 E2E

---

## Phase 9: User Story 7 — 专业版 CRM 与营销（优先级：P3）

**目标**: 客户标签、购买历史、上新通知；满减/件数减/特价

**独立验收**: spec FR-022、FR-023；活动价 reflected in `order_line.unit_price_fen`

### Tests（US7）

- [x] T076 [P] [US7] `backend/src/test/java/com/saasshangc/domain/promotion/PromotionCalculatorTest.java`

### Implementation（US7）

- [x] T077 迁移 `backend/src/main/resources/db/migration/V7__crm_promotion.sql`（`promotion`、`promotion_rule`、`buyer_tag`）
- [x] T078 [US7] `backend/src/main/java/com/saasshangc/domain/crm/BuyerTagService.java`
- [x] T079 [US7] `backend/src/main/java/com/saasshangc/domain/promotion/PromotionService.java`
- [x] T080 [US7] `backend/src/main/java/com/saasshangc/interfaces/api/admin/CrmController.java`
- [x] T081 [US7] `backend/src/main/java/com/saasshangc/interfaces/api/admin/PromotionController.java`
- [x] T082 [P] [US7] `admin-web/src/views/seller/CrmCustomers.vue`
- [x] T083 [P] [US7] `admin-web/src/views/seller/Promotions.vue`

**检查点**: CRM 与营销仅在 PRO 可用

---

## Phase 10: User Story 8 — 系统拥有者管理多租户 SaaS（优先级：P3）

**目标**: 租户开通/禁用/到期、版本切换、运营视图

**独立验收**: quickstart.md §6 越权 + 禁用租户无法登录

### Tests（US8）

- [x] T084 [P] [US8] 扩展 `backend/src/test/java/com/saasshangc/infrastructure/tenant/TenantIsolationIT.java`（双租户商品互不可见）

### Implementation（US8）

- [x] T085 [US8] `backend/src/main/java/com/saasshangc/application/platform/TenantAdminService.java`（`platform_tenant.expires_at`、`status`，data-model.md）
- [x] T086 [US8] `backend/src/main/java/com/saasshangc/interfaces/api/platform/PlatformTenantController.java`（contracts `/platform/v1/tenants`）
- [x] T087 [US8] `backend/src/main/java/com/saasshangc/interfaces/api/platform/PlatformMetricsController.java`（租户数、到期提醒）
- [x] T088 [P] [US8] `admin-web/src/views/platform/TenantList.vue`
- [x] T089 [P] [US8] `admin-web/src/views/platform/Dashboard.vue`

**检查点**: SaaS 运营后台可用

---

## Phase 11: Polish & Cross-Cutting（横切收尾）

**目的**: 章程门禁、文档与上线准备

- [x] T090 [P] 专业版批量导入 `backend/src/main/java/com/saasshangc/interfaces/api/admin/ProductImportController.java`（`@RequireFeature(PRO)`，contracts import）
- [x] T091 [P] 迁移 `backend/src/main/resources/db/migration/V8__refund_defect.sql` 与 `RefundService`（专业版退换货残次，data-model.md `refund_record`）
- [x] T092 配置 `backend/pom.xml` JaCoCo 覆盖率门禁（`-Pcoverage` profile，章程目标 ≥80%）
- [x] T093 执行并修订 `specs/001-private-kids-saas/quickstart.md` 全链路验证记录
- [x] T094 [P] 更新 `README.md` 根目录启动说明（docker、backend、admin-web、miniapp）
- [x] T095 API 鉴权 p95 监控埋点 `backend/src/main/java/com/saasshangc/interfaces/config/RequestTimingFilter.java`（对齐 plan NFR）

---

## Dependencies & Execution Order

### Phase 依赖

- **Phase 1 Setup** → **Phase 2 Foundational** → **Phase 3–10 用户故事**（P1 优先）→ **Phase 11 Polish**
- **阶段一交付**: Phase 3 + 4 + 5（US1、US2、US3）完成后停止验收
- **阶段二**: Phase 7（US4）；可与 Phase 6（US6）在 US1 完成后并行
- **阶段三**: Phase 8、9、10（US5、US7、US8）

### 用户故事依赖

| 故事 | 依赖 |
|------|------|
| US1 | Foundational |
| US2 | US1（需商品 SKU 展示） |
| US3 | US1、US2（意向转订单） |
| US6 | US1 |
| US4 | US1、US2、US3（参与记到意向/订单） |
| US5 | US3 订单模型 |
| US7 | US3 买家订单历史 |
| US8 | Foundational（可与其它 P3 并行） |

### Parallel Examples

**US1 并行**: T019、T020、T022、T023、T031、T032  

**基础版主链路**: 完成后端 T029–T030 → 并行 T031–T033 与 T040–T043

---

## Implementation Strategy

### MVP 建议

1. Phase 1 + Phase 2  
2. **Phase 3（US1）单独验收** — 最小可演示「多尺码库存」  
3. Phase 4 + 5 → **基础版主链路**，给单租户试用  
4. 再按 plan 阶段二/三追加 US6、US4、US5、US7、US8  

### 任务统计

| 阶段 | 任务 ID | 数量 |
|------|---------|------|
| Setup | T001–T007 | 7 |
| Foundational | T008–T018 | 11 |
| US1 | T019–T033 | 15 |
| US2 | T034–T043 | 10 |
| US3 | T044–T055 | 12 |
| US6 | T056–T061 | 6 |
| US4 | T062–T069 | 8 |
| US5 | T070–T075 | 6 |
| US7 | T076–T083 | 8 |
| US8 | T084–T089 | 6 |
| Polish | T090–T095 | 6 |
| **合计** | **T001–T095** | **95** |

---

## Notes

- 所有仓储查询任务隐含 `tenant_id`（章程 II）；实现时禁止无租户条件 Mapper 方法
- 金额字段实现引用 data-model.md 对应 `*_fen` 列，使用 `Money` 值对象
- 单函数 ≤50 行；超出须拆分（章程编码标准）
- 每个检查点后可独立演示，再进入下一优先级
