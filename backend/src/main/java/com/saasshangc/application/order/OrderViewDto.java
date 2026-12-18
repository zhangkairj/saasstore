package com.saasshangc.application.order;

import java.time.LocalDateTime;

public record OrderViewDto(
    long id,
    String orderNo,
    String source,
    long paidFen,
    long freightFen,
    long profitFen,
    String status,
    LocalDateTime createdAt) {}