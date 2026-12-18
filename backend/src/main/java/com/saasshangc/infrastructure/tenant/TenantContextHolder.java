package com.saasshangc.infrastructure.tenant;

import com.saasshangc.domain.shared.TenantId;
import com.saasshangc.infrastructure.feature.PlanType;

public final class TenantContextHolder {

  private static final ThreadLocal<Context> CTX = new ThreadLocal<>();

  private TenantContextHolder() {}

  public static void set(TenantId tenantId, PlanType planType) {
    CTX.set(new Context(tenantId, planType));
  }

  public static TenantId requireTenantId() {
    Context ctx = CTX.get();
    if (ctx == null) {
      throw new IllegalStateException("tenant context missing");
    }
    return ctx.tenantId();
  }

  public static PlanType requirePlanType() {
    Context ctx = CTX.get();
    if (ctx == null) {
      throw new IllegalStateException("tenant context missing");
    }
    return ctx.planType();
  }

  public static void clear() {
    CTX.remove();
  }

  public record Context(TenantId tenantId, PlanType planType) {}
}