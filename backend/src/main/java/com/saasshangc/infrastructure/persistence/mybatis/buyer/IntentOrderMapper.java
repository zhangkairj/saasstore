package com.saasshangc.infrastructure.persistence.mybatis.buyer;

import com.saasshangc.application.buyer.IntentOrderViewDto;
import java.util.List;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface IntentOrderMapper {

  void insert(
      @Param("tenantId") long tenantId,
      @Param("buyerId") long buyerId,
      @Param("skuId") long skuId,
      @Param("qty") int qty);

  List<IntentOrderViewDto> listByBuyer(@Param("tenantId") long tenantId, @Param("buyerId") long buyerId);

  List<IntentOrderViewDto> listByTenant(@Param("tenantId") long tenantId);

  java.util.Optional<IntentOrderRow> findById(
      @Param("tenantId") long tenantId, @Param("id") long id);

  void updateStatus(
      @Param("tenantId") long tenantId,
      @Param("id") long id,
      @Param("status") String status);
}