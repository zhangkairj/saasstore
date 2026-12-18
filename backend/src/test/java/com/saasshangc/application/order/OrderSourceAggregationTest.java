package com.saasshangc.application.order;

import static org.assertj.core.api.Assertions.assertThat;

import com.saasshangc.domain.order.OrderSource;
import org.junit.jupiter.api.Test;

class OrderSourceAggregationTest {

  @Test
  void aggregatesBySource() {
    OrderProfitAggregation agg = new OrderProfitAggregation();
    agg.add(OrderSource.SPOT, 10000, 2, 3000);
    agg.add(OrderSource.DROPSHIP, 5000, 1, 2000);
    assertThat(agg.salesFen()).isEqualTo(15000);
    assertThat(agg.qty()).isEqualTo(3);
    assertThat(agg.profitFen()).isEqualTo(5000);
    assertThat(agg.bySource().get(OrderSource.SPOT).salesFen()).isEqualTo(10000);
    assertThat(agg.bySource().get(OrderSource.DROPSHIP).profitFen()).isEqualTo(2000);
  }
}