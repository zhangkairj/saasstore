package com.saasshangc.infrastructure.persistence.mybatis.refund;

import java.util.List;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface RefundMapper {

  void insert(
      @Param("tenantId") long tenantId,
      @Param("orderId") long orderId,
      @Param("amountFen") long amountFen,
      @Param("reason") String reason,
      @Param("row") RefundInsertRow row);

  void insertDefect(
      @Param("tenantId") long tenantId,
      @Param("orderId") long orderId,
      @Param("skuId") long skuId,
      @Param("note") String note);

  List<RefundRow> list(@Param("tenantId") long tenantId);

  record RefundRow(long id, long orderId, long amountFen, String reason, String status) {}
}