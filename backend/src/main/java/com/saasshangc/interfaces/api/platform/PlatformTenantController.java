package com.saasshangc.interfaces.api.platform;

import com.saasshangc.application.platform.TenantAdminService;
import com.saasshangc.infrastructure.persistence.mybatis.platform.PlatformTenantDetail;
import jakarta.validation.constraints.NotBlank;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/platform/v1/tenants")
public class PlatformTenantController {

  private final TenantAdminService tenantAdminService;

  public PlatformTenantController(TenantAdminService tenantAdminService) {
    this.tenantAdminService = tenantAdminService;
  }

  @GetMapping
  public List<PlatformTenantDetail> list() {
    return tenantAdminService.listTenants();
  }

  @PostMapping
  public void create(@RequestBody CreateTenantRequest request) {
    tenantAdminService.createTenant(request.name(), request.planType());
  }

  @PatchMapping("/{id}/status")
  public void status(@PathVariable("id") long id, @RequestBody StatusRequest request) {
    tenantAdminService.setStatus(id, request.status());
  }

  @PatchMapping("/{id}/plan")
  public void plan(@PathVariable("id") long id, @RequestBody PlanRequest request) {
    tenantAdminService.setPlan(id, request.planType());
  }

  @PatchMapping("/{id}/expires")
  public void expires(@PathVariable("id") long id, @RequestBody ExpiresRequest request) {
    tenantAdminService.setExpires(id, request.expiresAt());
  }

  public record CreateTenantRequest(@NotBlank String name, @NotBlank String planType) {}

  public record StatusRequest(@NotBlank String status) {}

  public record PlanRequest(@NotBlank String planType) {}

  public record ExpiresRequest(LocalDateTime expiresAt) {}
}