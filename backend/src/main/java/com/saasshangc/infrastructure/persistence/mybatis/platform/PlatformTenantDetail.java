package com.saasshangc.infrastructure.persistence.mybatis.platform;

import java.time.LocalDateTime;

public record PlatformTenantDetail(
    long id, String name, String planType, String status, LocalDateTime expiresAt) {}