package com.saasshangc.domain.finance;

import static org.assertj.core.api.Assertions.assertThat;

import com.saasshangc.domain.order.OrderLine;
import java.util.List;
import org.junit.jupiter.api.Test;

class ProfitCalculatorTest {

  private final ProfitCalculator calculator = new ProfitCalculator();

  @Test
  void subtractsCostAndFreight() {
    OrderLine line = new OrderLine();
    line.setUnitCostFen(3000);
    line.setQty(2);
    assertThat(calculator.profitFen(10000, 500, List.of(line))).isEqualTo(3500);
  }

  @Test
  void zeroFreight() {
    OrderLine line = new OrderLine();
    line.setUnitCostFen(2000);
    line.setQty(1);
    assertThat(calculator.profitFen(5000, 0, List.of(line))).isEqualTo(3000);
  }
}