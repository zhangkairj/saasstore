package com.saasshangc.domain.catalog;

public class Sku {

  private Long id;
  private long productId;
  private String sizeLabel;
  private long costFen;
  private long priceFen;
  private long suggestPriceFen;
  private int stockQty;
  private boolean outOfStock;

  public Long getId() {
    return id;
  }

  public void setId(Long id) {
    this.id = id;
  }

  public long getProductId() {
    return productId;
  }

  public void setProductId(long productId) {
    this.productId = productId;
  }

  public String getSizeLabel() {
    return sizeLabel;
  }

  public void setSizeLabel(String sizeLabel) {
    this.sizeLabel = sizeLabel;
  }

  public long getCostFen() {
    return costFen;
  }

  public void setCostFen(long costFen) {
    this.costFen = costFen;
  }

  public long getPriceFen() {
    return priceFen;
  }

  public void setPriceFen(long priceFen) {
    this.priceFen = priceFen;
  }

  public long getSuggestPriceFen() {
    return suggestPriceFen;
  }

  public void setSuggestPriceFen(long suggestPriceFen) {
    this.suggestPriceFen = suggestPriceFen;
  }

  public int getStockQty() {
    return stockQty;
  }

  public void setStockQty(int stockQty) {
    this.stockQty = stockQty;
    this.outOfStock = stockQty <= 0;
  }

  public boolean isOutOfStock() {
    return outOfStock;
  }

  public void setOutOfStock(boolean outOfStock) {
    this.outOfStock = outOfStock;
  }
}