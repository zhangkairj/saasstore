package com.saasshangc.domain.catalog;

public class Product {

  private Long id;
  private long categoryId;
  private String title;
  private String fabricDesc;
  private String safetyClassLabel;
  private String sizeChartJson;
  private ProductStatus status = ProductStatus.IN_STOCK;
  private int markupRate = 190;

  public Long getId() {
    return id;
  }

  public void setId(Long id) {
    this.id = id;
  }

  public long getCategoryId() {
    return categoryId;
  }

  public void setCategoryId(long categoryId) {
    this.categoryId = categoryId;
  }

  public String getTitle() {
    return title;
  }

  public void setTitle(String title) {
    this.title = title;
  }

  public String getFabricDesc() {
    return fabricDesc;
  }

  public void setFabricDesc(String fabricDesc) {
    this.fabricDesc = fabricDesc;
  }

  public String getSafetyClassLabel() {
    return safetyClassLabel;
  }

  public void setSafetyClassLabel(String safetyClassLabel) {
    this.safetyClassLabel = safetyClassLabel;
  }

  public String getSizeChartJson() {
    return sizeChartJson;
  }

  public void setSizeChartJson(String sizeChartJson) {
    this.sizeChartJson = sizeChartJson;
  }

  public ProductStatus getStatus() {
    return status;
  }

  public void setStatus(ProductStatus status) {
    this.status = status;
  }

  public int getMarkupRate() {
    return markupRate;
  }

  public void setMarkupRate(int markupRate) {
    this.markupRate = markupRate;
  }
}