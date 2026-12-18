package com.saasshangc.infrastructure.buyer;

public final class BuyerContextHolder {

  private static final ThreadLocal<Long> BUYER_ID = new ThreadLocal<>();

  private BuyerContextHolder() {}

  public static void setBuyerId(long buyerId) {
    BUYER_ID.set(buyerId);
  }

  public static long requireBuyerId() {
    Long id = BUYER_ID.get();
    if (id == null) {
      throw new IllegalStateException("buyer context missing");
    }
    return id;
  }

  public static void clear() {
    BUYER_ID.remove();
  }
}