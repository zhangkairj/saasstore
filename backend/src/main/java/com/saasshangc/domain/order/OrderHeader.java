package com.saasshangc.domain.order;

public class OrderHeader {

  private Long id;
  private String orderNo;
  private String type;
  private OrderSource source;
  private Long buyerId;
  private Long intentOrderId;
  private long paidFen;
  private long freightFen;
  private String status;
  private String shipTrackingNo;
  private long profitFen;

  public Long getId() {
    return id;
  }

  public void setId(Long id) {
    this.id = id;
  }

  public String getOrderNo() {
    return orderNo;
  }

  public void setOrderNo(String orderNo) {
    this.orderNo = orderNo;
  }

  public String getType() {
    return type;
  }

  public void setType(String type) {
    this.type = type;
  }

  public OrderSource getSource() {
    return source;
  }

  public void setSource(OrderSource source) {
    this.source = source;
  }

  public Long getBuyerId() {
    return buyerId;
  }

  public void setBuyerId(Long buyerId) {
    this.buyerId = buyerId;
  }

  public Long getIntentOrderId() {
    return intentOrderId;
  }

  public void setIntentOrderId(Long intentOrderId) {
    this.intentOrderId = intentOrderId;
  }

  public long getPaidFen() {
    return paidFen;
  }

  public void setPaidFen(long paidFen) {
    this.paidFen = paidFen;
  }

  public long getFreightFen() {
    return freightFen;
  }

  public void setFreightFen(long freightFen) {
    this.freightFen = freightFen;
  }

  public String getStatus() {
    return status;
  }

  public void setStatus(String status) {
    this.status = status;
  }

  public String getShipTrackingNo() {
    return shipTrackingNo;
  }

  public void setShipTrackingNo(String shipTrackingNo) {
    this.shipTrackingNo = shipTrackingNo;
  }

  public long getProfitFen() {
    return profitFen;
  }

  public void setProfitFen(long profitFen) {
    this.profitFen = profitFen;
  }
}