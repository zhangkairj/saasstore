package com.saasshangc.interfaces.api.platform;

import com.saasshangc.application.platform.TenantAdminService;
import com.saasshangc.application.platform.TenantAdminService.PlatformMetrics;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/platform/v1/metrics")
public class PlatformMetricsController {

  private final TenantAdminService tenantAdminService;

  public PlatformMetricsController(TenantAdminService tenantAdminService) {
    this.tenantAdminService = tenantAdminService;
  }

  @GetMapping
  public PlatformMetrics metrics() {
    return tenantAdminService.metrics();
  }
}