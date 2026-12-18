package com.saasshangc.infrastructure.persistence.mybatis.promotion;

import java.util.List;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface PromotionMapper {

  List<PromotionRow> listActive(@Param("tenantId") long tenantId);

  void insertPromotion(
      @Param("tenantId") long tenantId, @Param("row") PromotionInsertRow row);

  void insertRule(
      @Param("tenantId") long tenantId,
      @Param("promotionId") long promotionId,
      @Param("minAmountFen") Long minAmountFen,
      @Param("minPieces") Integer minPieces,
      @Param("discountFen") long discountFen,
      @Param("specialPriceFen") Long specialPriceFen);

  List<RuleRow> listFullReductionRules(@Param("tenantId") long tenantId);

  record PromotionRow(long id, String name, String type, boolean active) {}

  record RuleRow(long promotionId, long minAmountFen, long discountFen) {}
}