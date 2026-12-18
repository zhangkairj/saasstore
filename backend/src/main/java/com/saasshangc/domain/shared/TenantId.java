package com.saasshangc.domain.shared;

public record TenantId(long value) {

  public TenantId {
    if (value <= 0) {
      throw new IllegalArgumentException("tenantId must be positive");
    }
  }
}