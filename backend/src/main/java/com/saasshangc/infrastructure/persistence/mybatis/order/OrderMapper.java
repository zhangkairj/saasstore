package com.saasshangc.infrastructure.persistence.mybatis.order;

import com.saasshangc.application.order.OrderViewDto;
import com.saasshangc.domain.order.OrderHeader;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface OrderMapper {

  void insertHeader(@Param("tenantId") long tenantId, @Param("o") OrderHeader header);

  void insertLine(
      @Param("tenantId") long tenantId,
      @Param("orderId") long orderId,
      @Param("skuId") long skuId,
      @Param("qty") int qty,
      @Param("unitPriceFen") long unitPriceFen,
      @Param("unitCostFen") long unitCostFen);

  List<OrderViewDto> listOrders(@Param("tenantId") long tenantId);

  List<OrderViewDto> listByBuyer(
      @Param("tenantId") long tenantId, @Param("buyerId") long buyerId);

  List<OrderRowForReport> listBetween(
      @Param("tenantId") long tenantId,
      @Param("from") LocalDateTime from,
      @Param("to") LocalDateTime to);

  Optional<OrderHeaderRow> findById(
      @Param("tenantId") long tenantId, @Param("orderId") long orderId);

  void updateStatus(
      @Param("tenantId") long tenantId,
      @Param("orderId") long orderId,
      @Param("status") String status);
}