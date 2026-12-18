package com.saasshangc.infrastructure.persistence.mybatis.payment;

import java.util.Optional;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface PaymentMapper {

  int insertPending(
      @Param("tenantId") long tenantId,
      @Param("orderId") long orderId,
      @Param("amountFen") long amountFen,
      @Param("notifyKey") String notifyKey);

  int markSuccess(
      @Param("tenantId") long tenantId,
      @Param("notifyKey") String notifyKey,
      @Param("wxTransactionId") String wxTransactionId);

  Optional<PaymentRow> findByNotifyKey(
      @Param("tenantId") long tenantId, @Param("notifyKey") String notifyKey);

  record PaymentRow(long id, long orderId, String status, long amountFen) {}
}