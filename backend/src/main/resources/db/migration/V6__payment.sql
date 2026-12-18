CREATE TABLE payment_transaction (
    id                     BIGINT AUTO_INCREMENT PRIMARY KEY,
    tenant_id              BIGINT NOT NULL,
    order_id               BIGINT NOT NULL,
    wx_transaction_id      VARCHAR(64) NULL,
    amount_fen             BIGINT NOT NULL,
    status                 ENUM('PENDING','SUCCESS','FAILED') NOT NULL DEFAULT 'PENDING',
    notify_idempotent_key  VARCHAR(128) NOT NULL,
    created_at             DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    UNIQUE KEY uk_tenant_notify (tenant_id, notify_idempotent_key),
    KEY idx_tenant_order (tenant_id, order_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;