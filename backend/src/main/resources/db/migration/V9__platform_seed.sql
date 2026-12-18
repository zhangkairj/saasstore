INSERT INTO platform_tenant (id, name, plan_type, status)
VALUES (2, '租户二', 'BASIC', 'ACTIVE')
ON DUPLICATE KEY UPDATE name = name;

INSERT INTO admin_user (tenant_id, username, password_hash, role)
SELECT 2, 'seller2', password_hash, 'SELLER' FROM admin_user WHERE tenant_id = 1 AND username = 'seller'
ON DUPLICATE KEY UPDATE username = username;

INSERT INTO admin_user (tenant_id, username, password_hash, role)
VALUES (1, 'platform', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'PLATFORM')
ON DUPLICATE KEY UPDATE role = 'PLATFORM';