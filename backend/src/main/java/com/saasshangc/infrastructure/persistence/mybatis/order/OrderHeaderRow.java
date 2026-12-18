package com.saasshangc.infrastructure.persistence.mybatis.order;

public record OrderHeaderRow(
    long id, long buyerId, long paidFen, String status, String type) {}