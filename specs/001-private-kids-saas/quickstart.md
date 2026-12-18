# 快速验证指南

**功能**: 001-private-kids-saas  
**日期**: 2026-12-18

本文说明如何在本地验证**阶段 1 基础版**主链路。实现代码落地后按本文执行；细节见 [data-model.md](./data-model.md)、[contracts/openapi.yaml](./contracts/openapi.yaml)。

## 前置条件

- JDK 17+、Maven 3.9+
- Node 20+、pnpm 或 npm
- Docker（MySQL 8）
- 微信开发者工具（小程序联调）

## 1. 启动依赖

```bash
docker compose up -d mysql
```

创建库 `saasshangc`，执行迁移脚本（实现阶段提供 `backend/src/main/resources/db/migration`）。

## 2. 启动后端

```bash
cd backend
mvn spring-boot:run -Dspring-boot.run.profiles=dev
```

健康检查：`GET http://localhost:8080/actuator/health` → `UP`

## 3. 种子数据

- 租户 `id=1` 基础版、`id=2` 基础版（隔离测试）；卖家 `seller` / `seller2`，密码 `seller123`（`app.dev.reset-seller-password=true` 时自动 BCrypt）
- 平台账号：`tenantId=1`，`platform` / `seller123`
- Flyway 已为租户 1 插入分类「T恤/裤子/套装」

## 4. 卖家后台验证

1. 登录管理端，请求头/JWT 含 `tenant_id=1`
2. 创建商品并批量 SKU → 列表可见各码库存
3. 手工创建订单：来源「现货」、填写 `paid_fen` 与 `cost` → 查看毛利与日报
4. 创建「代发」订单 → 确认 `stock_qty` 未减少

**期望**: 毛利 = 实付分 − 成本分；报表分来源汇总正确。

## 5. 买家小程序验证

1. 配置小程序 `tenantId=1` 与 API 基址
2. 浏览分类与商品详情，无支付按钮（基础版）
3. 选有货尺码提交意向单
4. 卖家后台可见意向单；个人中心可见记录

**期望**: 无 `/buyer/v1/orders/*/pay` 入口；意向单状态可追踪。

## 6. 租户隔离抽检

1. 种子租户 `id=2` 与商品数据
2. 使用租户 1 的 Token 请求租户 2 的商品 ID

**期望**: HTTP 404 或 403，不得返回他租户数据（章程：跨租户为缺陷）。

## 7. 自动化测试

```bash
cd backend
mvn test                # 2026-12-18 本地通过（含 TenantIsolationIT、FeatureGuardIT、支付幂等单测）
mvn verify -Pcoverage   # JaCoCo 报告；profile 门禁当前下限 10%，章程目标 80%
```

必含用例类（实现时创建）：

- `ProfitCalculatorTest` — 分单位毛利、运费边界
- `StockServiceTest` — 现货扣减、代发不扣、幂等键
- `TenantIsolationIT` — 双租户 API 越权
- `FeatureGuardIT` — BASIC 调用 PRO 接口返回 403

## 8. 阶段 2 / 3 扩展验证（提纲）

| 阶段 | 关键场景 |
|------|----------|
| 2 拼单 | 管理端 `/group-buy` 创建活动；小程序「拼单专区」；失败一键通知 API |
| 3 支付 | 租户升 PRO 后买家 `/orders/{id}/pay`；`POST /api/webhook/wechat-pay/notify` 重复 `notifyKey` 仅入账一次 |
| 3 SaaS | `platform` 登录后 `/platform/tenants` 禁用租户 → 卖家登录 400 |

## 9. 与规格成功标准映射

| 规格 ID | 验证方式 |
|---------|----------|
| SC-004 | 步骤 4 毛利人工对账 |
| SC-008 | 步骤 6 越权测试 100% 失败 |
| SC-009 | BASIC 无支付；PRO 另册 E2E |
| SC-001/002 | 可用性测试记录（可选） |