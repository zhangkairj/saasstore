package com.saasshangc.domain.catalog;

import org.springframework.stereotype.Service;

@Service
public class MarkupPricingService {

  /** markup_rate 190 表示 1.9 倍，整数运算避免浮点。 */
  public long suggestPriceFen(long costFen, int markupRate) {
    if (costFen < 0 || markupRate <= 0) {
      throw new IllegalArgumentException("invalid cost or markup");
    }
    return Math.multiplyExact(costFen, markupRate) / 100;
  }
}