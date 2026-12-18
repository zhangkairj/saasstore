package com.saasshangc.domain.promotion;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import org.junit.jupiter.api.Test;

class PromotionCalculatorTest {

  @Test
  void picksBestFullReductionTier() {
    var rules = List.of(
        new PromotionCalculator.FullReductionRule(10_000, 500),
        new PromotionCalculator.FullReductionRule(20_000, 1_500));
    assertThat(PromotionCalculator.fullReductionDiscountFen(25_000, rules)).isEqualTo(1_500);
    assertThat(PromotionCalculator.fullReductionDiscountFen(15_000, rules)).isEqualTo(500);
    assertThat(PromotionCalculator.fullReductionDiscountFen(5_000, rules)).isZero();
  }
}