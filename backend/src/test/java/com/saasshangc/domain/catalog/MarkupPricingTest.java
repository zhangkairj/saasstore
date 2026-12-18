package com.saasshangc.domain.catalog;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class MarkupPricingTest {

  @Test
  void appliesIntegerMarkupRate() {
    var service = new MarkupPricingService();
    assertThat(service.suggestPriceFen(1000, 190)).isEqualTo(1900);
    assertThat(service.suggestPriceFen(1000, 170)).isEqualTo(1700);
  }
}