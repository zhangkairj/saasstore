CREATE TABLE buyer_tag (
    id         BIGINT AUTO_INCREMENT PRIMARY KEY,
    tenant_id  BIGINT NOT NULL,
    buyer_id   BIGINT NOT NULL,
    tag        VARCHAR(64) NOT NULL,
    KEY idx_tenant_buyer (tenant_id, buyer_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE promotion (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY,
    tenant_id   BIGINT NOT NULL,
    name        VARCHAR(128) NOT NULL,
    type        ENUM('FULL_REDUCTION','PIECE_REDUCTION','SPECIAL_PRICE') NOT NULL,
    active      TINYINT(1) NOT NULL DEFAULT 1,
    created_at  DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE promotion_rule (
    id             BIGINT AUTO_INCREMENT PRIMARY KEY,
    tenant_id      BIGINT NOT NULL,
    promotion_id   BIGINT NOT NULL,
    min_amount_fen BIGINT NULL,
    min_pieces     INT NULL,
    discount_fen   BIGINT NOT NULL DEFAULT 0,
    special_price_fen BIGINT NULL,
    product_id     BIGINT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;