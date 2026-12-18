package com.saasshangc.infrastructure.feature;

public final class FeaturePolicy {

  private FeaturePolicy() {}

  public static boolean isEnabled(PlanType plan, Feature feature) {
    if (plan == PlanType.PRO) {
      return true;
    }
    return switch (feature) {
      case WECHAT_PAY, BATCH_IMPORT, CRM, PROMOTION, REFUND -> false;
    };
  }
}