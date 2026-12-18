package com.saasshangc.domain.order;

public class OrderLine {

  private long skuId;
  private int qty;
  private long unitPriceFen;
  private long unitCostFen;

  public long getSkuId() {
    return skuId;
  }

  public void setSkuId(long skuId) {
    this.skuId = skuId;
  }

  public int getQty() {
    return qty;
  }

  public void setQty(int qty) {
    this.qty = qty;
  }

  public long getUnitPriceFen() {
    return unitPriceFen;
  }

  public void setUnitPriceFen(long unitPriceFen) {
    this.unitPriceFen = unitPriceFen;
  }

  public long getUnitCostFen() {
    return unitCostFen;
  }

  public void setUnitCostFen(long unitCostFen) {
    this.unitCostFen = unitCostFen;
  }

  public long lineCostFen() {
    return Math.multiplyExact(unitCostFen, qty);
  }
}