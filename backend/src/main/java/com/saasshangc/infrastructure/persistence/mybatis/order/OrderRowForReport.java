package com.saasshangc.infrastructure.persistence.mybatis.order;

public record OrderRowForReport(
    String source, long paidFen, int qty, long profitFen) {}