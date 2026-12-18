package com.saasshangc.application.order;

import com.saasshangc.domain.order.OrderSource;
import java.util.EnumMap;
import java.util.Map;

public final class OrderProfitAggregation {

  private long salesFen;
  private int qty;
  private long profitFen;
  private final Map<OrderSource, SourceBucket> bySource = new EnumMap<>(OrderSource.class);

  public OrderProfitAggregation() {
    for (OrderSource source : OrderSource.values()) {
      bySource.put(source, new SourceBucket());
    }
  }

  public void add(OrderSource source, long paidFen, int lineQty, long profitFen) {
    salesFen = Math.addExact(salesFen, paidFen);
    qty += lineQty;
    this.profitFen = Math.addExact(this.profitFen, profitFen);
    SourceBucket bucket = bySource.get(source);
    bucket.salesFen = Math.addExact(bucket.salesFen, paidFen);
    bucket.qty += lineQty;
    bucket.profitFen = Math.addExact(bucket.profitFen, profitFen);
  }

  public long salesFen() {
    return salesFen;
  }

  public int qty() {
    return qty;
  }

  public long profitFen() {
    return profitFen;
  }

  public Map<OrderSource, SourceBucket> bySource() {
    return bySource;
  }

  public static class SourceBucket {
    private long salesFen;
    private int qty;
    private long profitFen;

    public long salesFen() {
      return salesFen;
    }

    public int qty() {
      return qty;
    }

    public long profitFen() {
      return profitFen;
    }
  }
}