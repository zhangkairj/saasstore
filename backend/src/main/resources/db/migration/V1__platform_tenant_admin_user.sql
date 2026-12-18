CREATE TABLE platform_tenant (
    id           BIGINT AUTO_INCREMENT PRIMARY KEY,
    name         VARCHAR(128) NOT NULL,
    plan_type    ENUM('BASIC', 'PRO') NOT NULL DEFAULT 'BASIC',
    expires_at   DATETIME NULL,
    status       ENUM('ACTIVE', 'DISABLED') NOT NULL DEFAULT 'ACTIVE',
    created_at   DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at   DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE admin_user (
    id            BIGINT AUTO_INCREMENT PRIMARY KEY,
    tenant_id     BIGINT NOT NULL,
    username      VARCHAR(64) NOT NULL,
    password_hash VARCHAR(255) NOT NULL,
    role          ENUM('SELLER', 'PLATFORM') NOT NULL DEFAULT 'SELLER',
    created_at    DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at    DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    UNIQUE KEY uk_tenant_username (tenant_id, username),
    CONSTRAINT fk_admin_tenant FOREIGN KEY (tenant_id) REFERENCES platform_tenant (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

INSERT INTO platform_tenant (id, name, plan_type, status)
VALUES (1, '试点店铺', 'BASIC', 'ACTIVE');

-- BCrypt for password: seller123
INSERT INTO admin_user (tenant_id, username, password_hash, role)
VALUES (1, 'seller', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'SELLER');