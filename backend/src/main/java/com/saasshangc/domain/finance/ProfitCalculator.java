package com.saasshangc.domain.finance;

import com.saasshangc.domain.order.OrderLine;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class ProfitCalculator {

  /**
   * 毛利 = 实付金额 - 进货成本合计 - 运费（卖家承担时从利润扣除）。
   */
  public long profitFen(long paidFen, long freightFen, List<OrderLine> lines) {
    long cost = lines.stream().mapToLong(OrderLine::lineCostFen).sum();
    return Math.subtractExact(Math.subtractExact(paidFen, cost), freightFen);
  }
}