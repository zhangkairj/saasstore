package com.saasshangc.application.buyer;

import java.time.LocalDateTime;

public record IntentOrderViewDto(
    long id,
    long skuId,
    int qty,
    String status,
    LocalDateTime createdAt,
    String sizeLabel,
    String productTitle) {}