package com.saasshangc.domain.groupbuy;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Map;
import org.junit.jupiter.api.Test;

class GroupBuyFulfillmentTest {

  @Test
  void fulfilledWhenAllSizesMeetTarget() {
    var target = Map.of("90", 2, "100", 2);
    var actual = Map.of("90", 2, "100", 3);
    assertThat(GroupBuyFulfillment.isFulfilled(target, actual)).isTrue();
    assertThat(GroupBuyFulfillment.gapPerSize(target, actual)).isEmpty();
  }

  @Test
  void gapWhenSizeBelowTarget() {
    var target = Map.of("90", 2, "100", 2);
    var actual = Map.of("90", 1);
    assertThat(GroupBuyFulfillment.isFulfilled(target, actual)).isFalse();
    assertThat(GroupBuyFulfillment.gapPerSize(target, actual))
        .containsEntry("90", 1)
        .containsEntry("100", 2);
  }
}