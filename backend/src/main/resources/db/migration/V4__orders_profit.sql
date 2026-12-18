CREATE TABLE order_header (
    id               BIGINT AUTO_INCREMENT PRIMARY KEY,
    tenant_id        BIGINT NOT NULL,
    order_no         VARCHAR(32) NOT NULL,
    type             ENUM('INTENT','WECHAT_PAY') NOT NULL DEFAULT 'INTENT',
    source           ENUM('SPOT','GROUP_BUY','DROPSHIP') NOT NULL DEFAULT 'SPOT',
    buyer_id         BIGINT NULL,
    intent_order_id  BIGINT NULL,
    paid_fen         BIGINT NOT NULL DEFAULT 0,
    freight_fen      BIGINT NOT NULL DEFAULT 0,
    status           ENUM('CREATED','PAID','SHIPPED','COMPLETED','REFUNDING') NOT NULL DEFAULT 'CREATED',
    ship_tracking_no VARCHAR(64) NULL,
    profit_fen       BIGINT NOT NULL DEFAULT 0,
    created_at       DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at       DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    UNIQUE KEY uk_tenant_order_no (tenant_id, order_no),
    KEY idx_tenant_created (tenant_id, created_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE order_line (
    id              BIGINT AUTO_INCREMENT PRIMARY KEY,
    tenant_id       BIGINT NOT NULL,
    order_id        BIGINT NOT NULL,
    sku_id          BIGINT NOT NULL,
    qty             INT NOT NULL,
    unit_price_fen  BIGINT NOT NULL,
    unit_cost_fen   BIGINT NOT NULL,
    KEY idx_tenant_order (tenant_id, order_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;