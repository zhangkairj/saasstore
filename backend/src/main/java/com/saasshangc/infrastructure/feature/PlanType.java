package com.saasshangc.infrastructure.feature;

public enum PlanType {
  BASIC,
  PRO;

  public static PlanType fromDb(String value) {
    return PlanType.valueOf(value.toUpperCase());
  }
}