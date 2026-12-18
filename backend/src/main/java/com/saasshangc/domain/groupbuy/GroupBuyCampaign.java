package com.saasshangc.domain.groupbuy;

public class GroupBuyCampaign {

  private Long id;
  private long productId;
  private String status;
  private String targetPerSizeJson;
  private String etaDesc;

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

  public String getStatus() {
    return status;
  }

  public void setStatus(String status) {
    this.status = status;
  }

  public String getTargetPerSizeJson() {
    return targetPerSizeJson;
  }

  public void setTargetPerSizeJson(String targetPerSizeJson) {
    this.targetPerSizeJson = targetPerSizeJson;
  }

  public String getEtaDesc() {
    return etaDesc;
  }

  public void setEtaDesc(String etaDesc) {
    this.etaDesc = etaDesc;
  }
}