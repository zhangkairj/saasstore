package com.saasshangc.application.platform;

import com.saasshangc.infrastructure.persistence.mybatis.platform.PlatformTenantDetail;
import com.saasshangc.infrastructure.persistence.mybatis.platform.PlatformTenantMapper;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class TenantAdminService {

  private final PlatformTenantMapper platformTenantMapper;

  public TenantAdminService(PlatformTenantMapper platformTenantMapper) {
    this.platformTenantMapper = platformTenantMapper;
  }

  public List<PlatformTenantDetail> listTenants() {
    return platformTenantMapper.listAll();
  }

  @Transactional
  public void createTenant(String name, String planType) {
    platformTenantMapper.insert(name, planType);
  }

  @Transactional
  public void setStatus(long tenantId, String status) {
    platformTenantMapper.findById(tenantId)
        .orElseThrow(() -> new IllegalArgumentException("tenant not found"));
    platformTenantMapper.updateStatus(tenantId, status);
  }

  @Transactional
  public void setPlan(long tenantId, String planType) {
    platformTenantMapper.findById(tenantId)
        .orElseThrow(() -> new IllegalArgumentException("tenant not found"));
    platformTenantMapper.updatePlan(tenantId, planType);
  }

  @Transactional
  public void setExpires(long tenantId, LocalDateTime expiresAt) {
    platformTenantMapper.findById(tenantId)
        .orElseThrow(() -> new IllegalArgumentException("tenant not found"));
    platformTenantMapper.updateExpires(tenantId, expiresAt);
  }

  public PlatformMetrics metrics() {
    LocalDateTime soon = LocalDateTime.now().plusDays(7);
    return new PlatformMetrics(
        platformTenantMapper.countActive(),
        platformTenantMapper.countExpiringBefore(soon));
  }

  public record PlatformMetrics(int activeTenants, int expiringWithin7Days) {}
}