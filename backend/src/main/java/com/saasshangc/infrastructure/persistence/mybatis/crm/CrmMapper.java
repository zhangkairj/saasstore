package com.saasshangc.infrastructure.persistence.mybatis.crm;

import java.util.List;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface CrmMapper {

  List<BuyerSummaryRow> listBuyers(@Param("tenantId") long tenantId);

  void insertTag(@Param("tenantId") long tenantId, @Param("buyerId") long buyerId, @Param("tag") String tag);

  List<String> listTags(@Param("tenantId") long tenantId, @Param("buyerId") long buyerId);

  record BuyerSummaryRow(long buyerId, String nickname, int orderCount, long paidTotalFen) {}
}