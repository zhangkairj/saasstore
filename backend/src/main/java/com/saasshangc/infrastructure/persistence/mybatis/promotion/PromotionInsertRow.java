package com.saasshangc.infrastructure.persistence.mybatis.promotion;

public class PromotionInsertRow {

  private Long id;
  private String name;
  private String type;

  public PromotionInsertRow(String name, String type) {
    this.name = name;
    this.type = type;
  }

  public Long getId() {
    return id;
  }

  public void setId(Long id) {
    this.id = id;
  }

  public String getName() {
    return name;
  }

  public String getType() {
    return type;
  }
}