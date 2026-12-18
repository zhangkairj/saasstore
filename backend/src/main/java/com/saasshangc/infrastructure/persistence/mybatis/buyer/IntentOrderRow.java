package com.saasshangc.infrastructure.persistence.mybatis.buyer;

public record IntentOrderRow(long id, long buyerId, long skuId, int qty, String status) {}