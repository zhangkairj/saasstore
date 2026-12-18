package com.saasshangc.infrastructure.persistence.mybatis.inventory;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface StockMovementMapper {

  boolean existsByIdempotentKey(
      @Param("tenantId") long tenantId, @Param("idempotentKey") String idempotentKey);

  void insert(
      @Param("tenantId") long tenantId,
      @Param("skuId") long skuId,
      @Param("deltaQty") int deltaQty,
      @Param("reason") String reason,
      @Param("refType") String refType,
      @Param("refId") Long refId,
      @Param("idempotentKey") String idempotentKey);
}