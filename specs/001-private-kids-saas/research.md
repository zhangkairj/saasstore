# 研究与技术决策

**功能**: 001-private-kids-saas  
**日期**: 2026-12-18

## 1. 后端技术栈（Spring Boot + MyBatis）

- **决策**: Java 17、Spring Boot 3.2+、MyBatis Spring Boot Starter、无 JPA。
- **理由**: 与用户指定一致；MyBatis 便于显式 SQL 与 `tenant_id` 审计；团队可精细控制库存/拼单 SQL。
- **备选**: JPA/Hibernate（租户过滤与复杂报表 SQL 更难控）；Node 后端（与章程 TS 混同但用户已指定 Java）。

## 2. 多租户行级隔离

- **决策**: 共享库共享表 + 每业务表 `tenant_id`；MyBatis-Plus 租户插件或自研 `Interceptor` 强制 `WHERE tenant_id = ?`。
- **理由**: 规格 FR-027、章程 II；SaaS 阶段三前可先单租户，但表结构一次到位。
- **备选**: 分库分租户（运维成本高，阶段一不必要）。

## 3. 金额表示

- **决策**: MySQL `BIGINT` 存分；Java 领域层 `Money(long cents)`；展示层格式化为元；禁止使用 `double`/`float`。
- **理由**: 章程 IV；与规格 FR-028 一致。
- **备选**: DECIMAL(19,4) 全链路 BigDecimal（可用于费率中间量，毛利仍以分为准）。



## 4. 前端 TypeScript 与 Airbnb

- **决策**: 小程序使用 TypeScript + ESLint Airbnb 扩展；管理端 Vue 3 + Vite + TS + Airbnb。
- **理由**: 章程编码标准；后端 Java 不承担 TS 规则。
- **备选**: Taro 跨端（增加抽象层，阶段一非必需）。



## 5. 版本与功能开关

- **决策**: 租户表 `plan_type`（BASIC/PRO）+ `tenant_feature_override` 可选；接口层 `FeatureGuard` 读取租户上下文。
- **理由**: 章程禁止代码分叉；规格 FR-030。
- **备选**: 独立专业版部署（违反章程，拒绝）。



## 6. 认证与租户上下文

- **决策**: 卖家/平台 Web 使用 JWT（含 `user_id`、`tenant_id`、`roles`）；小程序买家 openid 绑定租户内 `buyer` 身份；`TenantContextHolder` ThreadLocal。
- **理由**: 统一 API 网关校验；便于仓储层取 `tenantId`。
- **备选**: Session（不利于小程序与水平扩展）。



## 7. 微信支付（阶段三）

- **决策**: 微信商户 API v3；回调验签 + 幂等表 `payment_notify_log`；订单状态机单向流转。
- **理由**: 章程 V 要求回调幂等测试。
- **备选**: 阶段一直不做，基础版路由层拒绝支付类 API。



## 8. 测试与覆盖率

- **决策**: JaCoCo 聚合覆盖率 ≥80%；领域服务纯单测；`@SpringBootTest` + Testcontainers MySQL 做租户隔离与 API 集成测试。
- **理由**: 章程 V。
- **备选**: H2 内存库（与 MySQL 方言/租户 SQL 行为差异大，仅用于纯领域测试）。



## 9. 待澄清项处理


| 原未知项  | 结论                                      |
| ----- | --------------------------------------- |
| 管理端框架 | Vue 3 + TS（默认）                          |
| 小程序框架 | 微信原生 + TS                               |
| 部署环境  | Docker Compose（MySQL + backend）；生产可迁云托管 |
| 图片存储  | 阶段一本地/MinIO；上线换对象存储（COS/OSS）            |


