CREATE TABLE group_buy_campaign (
    id                   BIGINT AUTO_INCREMENT PRIMARY KEY,
    tenant_id            BIGINT NOT NULL,
    product_id           BIGINT NOT NULL,
    status               ENUM('OPEN','FULFILLED','FAILED','CLOSED') NOT NULL DEFAULT 'OPEN',
    target_per_size_json JSON NOT NULL,
    eta_desc             VARCHAR(255) NULL,
    fail_notify_sent     TINYINT(1) NOT NULL DEFAULT 0,
    created_at           DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at           DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    KEY idx_tenant_product (tenant_id, product_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE group_buy_participation (
    id           BIGINT AUTO_INCREMENT PRIMARY KEY,
    tenant_id    BIGINT NOT NULL,
    campaign_id  BIGINT NOT NULL,
    sku_id       BIGINT NOT NULL,
    buyer_id     BIGINT NOT NULL,
    intent_id    BIGINT NULL,
    qty          INT NOT NULL DEFAULT 1,
    created_at   DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    KEY idx_campaign_sku (tenant_id, campaign_id, sku_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;