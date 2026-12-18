package com.saasshangc.infrastructure.persistence.mybatis.catalog;

public record InventoryRow(
    long productId,
    String productTitle,
    String productStatus,
    String sizeLabel,
    int stockQty) {}