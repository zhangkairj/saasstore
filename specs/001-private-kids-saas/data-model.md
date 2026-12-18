# 数据模型

**功能**: 001-private-kids-saas  
**日期**: 2026-12-18

## 约定

- 所有业务表包含：`id`（PK）、`tenant_id`（NOT NULL, indexed）、`created_at`、`updated_at`。
- 金额字段后缀 `_fen`，类型 `BIGINT`，单位分。
- 软删除可选 `deleted_at`；本文标注「可删」的表使用软删。

## 平台与租户（阶段 1 简版 / 阶段 3 完整）

### `platform_tenant`（租户）

| 字段 | 类型 | 说明 |
|------|------|------|
| id | BIGINT | 主键 |
| tenant_id | — | 自引用时与 id 相同或专用 UUID；**平台级表可无 tenant_id，改用 id 作租户键** |
| name | VARCHAR | 店铺/租户名 |
| plan_type | ENUM | `BASIC` \| `PRO` |
| expires_at | DATETIME | 订阅到期 |
| status | ENUM | `ACTIVE` \| `DISABLED` |

> 说明：租户主数据为**平台表**，不含 `tenant_id` 列；其 `id` 即下游 `tenant_id` 外键。其余均为业务表。

### `admin_user`（卖家/平台账号）

| 字段 | 类型 | 说明 |
|------|------|------|
| tenant_id | BIGINT | 所属租户 |
| username | VARCHAR | 登录名 |
| password_hash | VARCHAR | |
| role | ENUM | `SELLER` \| `PLATFORM` |

## 商品目录（阶段 1）

### `product_category`

| 字段 | 说明 |
|------|------|
| name | 分类名 |
| sort_order | 排序 |

### `product`

| 字段 | 说明 |
|------|------|
| category_id | FK |
| title | 名称 |
| fabric_desc | 面料 |
| safety_class_label | A 类等标识 |
| size_chart_json | 尺码表 JSON |
| status | `IN_STOCK` \| `GROUP_BUYING` \| `DROPSHIP` \| `ARCHIVED` |
| markup_rate | 倍率配置（如 190 表示 1.9，存整数避免浮点） |
| group_buy_enabled | 是否拼单款（阶段 2） |

### `product_image`

| product_id | url | sort_order |

### `sku`

| 字段 | 说明 |
|------|------|
| product_id | FK |
| size_label | 如 90、100 |
| cost_fen | 进货价分 |
| price_fen | 售卖价分 |
| suggest_price_fen | 建议售价分 |
| stock_qty | 现货库存 |
| out_of_stock | 断码标记（可由库存推导） |

## 库存（阶段 1）

### `stock_movement`

| 字段 | 说明 |
|------|------|
| sku_id | FK |
| delta_qty | 变动数量 |
| reason | `SALE` \| `ADJUST` \| `RESTOCK` |
| ref_type / ref_id | 关联订单等 |
| idempotent_key | 幂等键 UNIQUE(tenant_id, idempotent_key) |

**规则**: `DROPSHIP` 订单不产生 `SALE` 扣减。

## 订单（阶段 1）

### `intent_order`（意向单）

| 字段 | 说明 |
|------|------|
| buyer_id | FK |
| sku_id | |
| qty | |
| status | `PENDING` \| `CONFIRMED` \| `CANCELLED` |

### `order_header`

| 字段 | 说明 |
|------|------|
| order_no | 业务单号 UNIQUE(tenant_id, order_no) |
| type | `INTENT` \| `WECHAT_PAY`（专业版） |
| source | `SPOT` \| `GROUP_BUY` \| `DROPSHIP` |
| buyer_id | |
| paid_fen | 实付 |
| freight_fen | 运费 |
| status | `CREATED` \| `PAID` \| `SHIPPED` \| `COMPLETED` \| `REFUNDING` |
| ship_tracking_no | |
| profit_fen | 快照毛利 |

### `order_line`

| order_id | sku_id | qty | unit_price_fen | unit_cost_fen |

## 买家（阶段 1）

### `buyer`

| 字段 | 说明 |
|------|------|
| openid | 微信 openid UNIQUE(tenant_id, openid) |
| nickname | |
| phone | 可选 |

### `buyer_address`

| buyer_id | receiver | phone | region | detail | is_default |

## 拼单（阶段 2）

### `group_buy_campaign`

| product_id | status | target_per_size_json | eta_desc | fail_notify_sent |

### `group_buy_participation`

| campaign_id | sku_id | buyer_id | order_id/intent_id | qty |

**状态**: `OPEN` → `FULFILLED`（各码达阈值）→ `PROCUREMENT` / `FAILED`。

## 财务汇总（阶段 1）

### `profit_daily_agg`（可选物化表）

| stat_date | source | sales_fen | cost_fen | profit_fen | qty |

可由领域服务实时聚合，表为报表加速。

## 专业版（阶段 3）

### `payment_transaction`

| order_id | wx_transaction_id | amount_fen | status | notify_idempotent_key |

### `promotion` / `promotion_rule`

满减、件数减、特价。

### `customer_tag` / `buyer_tag`

CRM 标签。

### `refund_record` / `defect_record`

退换货、残次。

## 实体关系（简图）

```text
Tenant 1—* Product 1—* Sku 1—* StockMovement
Tenant 1—* Buyer 1—* IntentOrder *—1 Sku
OrderHeader 1—* OrderLine *—1 Sku
Product 1—0..1 GroupBuyCampaign 1—* GroupBuyParticipation
```

## 状态机摘要

- **意向单**: PENDING → CONFIRMED（转 order）/ CANCELLED
- **订单**: CREATED → PAID（专业版）→ SHIPPED → COMPLETED；可进入 REFUNDING
- **拼单活动**: OPEN → FULFILLED | FAILED