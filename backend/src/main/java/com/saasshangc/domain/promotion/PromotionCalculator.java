package com.saasshangc.domain.promotion;

import java.util.Comparator;
import java.util.List;

public final class PromotionCalculator {

  private PromotionCalculator() {}

  /** 满减：取符合条件的最大档位减额（分）。 */
  public static long fullReductionDiscountFen(long subtotalFen, List<FullReductionRule> rules) {
    return rules.stream()
        .filter(r -> subtotalFen >= r.minAmountFen())
        .max(Comparator.comparingLong(FullReductionRule::minAmountFen))
        .map(FullReductionRule::discountFen)
        .orElse(0L);
  }

  public record FullReductionRule(long minAmountFen, long discountFen) {}
}