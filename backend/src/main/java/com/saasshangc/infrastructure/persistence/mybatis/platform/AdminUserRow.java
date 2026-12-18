package com.saasshangc.infrastructure.persistence.mybatis.platform;

public record AdminUserRow(
    long id, long tenantId, String username, String passwordHash, String role) {}