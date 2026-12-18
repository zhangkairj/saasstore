package com.saasshangc.interfaces.api.buyer;

import com.saasshangc.infrastructure.feature.FeaturePolicy;
import com.saasshangc.infrastructure.feature.Feature;
import com.saasshangc.infrastructure.feature.PlanType;
import com.saasshangc.infrastructure.tenant.TenantContextHolder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/buyer/v1/meta")
public class BuyerMetaController {

  @GetMapping("/plan")
  public PlanResponse plan() {
    PlanType plan = TenantContextHolder.requirePlanType();
    boolean canPay = FeaturePolicy.isEnabled(plan, Feature.WECHAT_PAY);
    return new PlanResponse(plan.name(), canPay);
  }

  public record PlanResponse(String planType, boolean wechatPayEnabled) {}
}