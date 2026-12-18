CREATE TABLE product_category (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY,
    tenant_id   BIGINT NOT NULL,
    name        VARCHAR(64) NOT NULL,
    sort_order  INT NOT NULL DEFAULT 0,
    created_at  DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at  DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    KEY idx_tenant (tenant_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE product (
    id                   BIGINT AUTO_INCREMENT PRIMARY KEY,
    tenant_id            BIGINT NOT NULL,
    category_id          BIGINT NOT NULL,
    title                VARCHAR(255) NOT NULL,
    fabric_desc          VARCHAR(512) NULL,
    safety_class_label   VARCHAR(64) NULL,
    size_chart_json      JSON NULL,
    status               ENUM('IN_STOCK','GROUP_BUYING','DROPSHIP','ARCHIVED') NOT NULL DEFAULT 'IN_STOCK',
    markup_rate          INT NOT NULL DEFAULT 190,
    group_buy_enabled    TINYINT(1) NOT NULL DEFAULT 0,
    created_at           DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at           DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    KEY idx_tenant_category (tenant_id, category_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE product_image (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY,
    tenant_id   BIGINT NOT NULL,
    product_id  BIGINT NOT NULL,
    url         VARCHAR(512) NOT NULL,
    sort_order  INT NOT NULL DEFAULT 0,
    KEY idx_tenant_product (tenant_id, product_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE sku (
    id                 BIGINT AUTO_INCREMENT PRIMARY KEY,
    tenant_id          BIGINT NOT NULL,
    product_id         BIGINT NOT NULL,
    size_label         VARCHAR(16) NOT NULL,
    cost_fen           BIGINT NOT NULL DEFAULT 0,
    price_fen          BIGINT NOT NULL DEFAULT 0,
    suggest_price_fen  BIGINT NOT NULL DEFAULT 0,
    stock_qty          INT NOT NULL DEFAULT 0,
    out_of_stock       TINYINT(1) NOT NULL DEFAULT 0,
    created_at         DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at         DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    UNIQUE KEY uk_tenant_product_size (tenant_id, product_id, size_label),
    KEY idx_tenant_product (tenant_id, product_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE stock_movement (
    id              BIGINT AUTO_INCREMENT PRIMARY KEY,
    tenant_id       BIGINT NOT NULL,
    sku_id          BIGINT NOT NULL,
    delta_qty       INT NOT NULL,
    reason          ENUM('SALE','ADJUST','RESTOCK') NOT NULL,
    ref_type        VARCHAR(32) NULL,
    ref_id          BIGINT NULL,
    idempotent_key  VARCHAR(64) NOT NULL,
    created_at      DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    UNIQUE KEY uk_tenant_idempotent (tenant_id, idempotent_key),
    KEY idx_tenant_sku (tenant_id, sku_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

INSERT INTO product_category (tenant_id, name, sort_order) VALUES
(1, 'T恤', 1),
(1, '裤子', 2),
(1, '套装', 3);