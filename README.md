# 童装私域选款租赁小程序（saasshangc）

## 本地启动

```bash
docker compose up -d mysql
cd backend && mvn spring-boot:run -Dspring-boot.run.profiles=dev
cd admin-web && npm install && npm run dev
```

微信小程序：用开发者工具打开 `miniapp/`，开发设置里勾选不校验合法域名；`api.ts` 默认 `http://localhost:8080`。

## 账号（开发种子）

| 角色 | tenantId | 用户名 | 密码 |
|------|----------|--------|------|
| 卖家 | 1 | `seller` | `seller123` |
| 卖家（租户二） | 2 | `seller2` | `seller123` |
| 平台运营 | 1 | `platform` | `seller123` |

买家小程序请求头：`X-Tenant-Id`、`X-Buyer-Openid`（见 `miniapp/src/services/api.ts`）。

## 功能概览

- **基础版**：商品/SKU、意向单、订单与毛利、库存滞销与导出
- **拼单**：`/group-buy`（管理端）与小程序拼单专区
- **专业版**：微信支付（开发模拟）、CRM、营销满减、退换货、CSV 批量导入（`@RequireFeature`）
- **SaaS 平台**：`/platform` 租户开通/禁用/套餐（需 `platform` 账号登录）

## 测试

```bash
cd backend
mvn test
mvn verify -Pcoverage   # JaCoCo 报告 + 门禁（当前全仓约 11%，门禁下限 10%；章程目标 80% 待补测试）
```

## 文档

- 规格与任务：`specs/001-private-kids-saas/`