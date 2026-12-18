package com.saasshangc.domain.promotion;

import com.saasshangc.infrastructure.feature.Feature;
import com.saasshangc.infrastructure.feature.RequireFeature;
import com.saasshangc.infrastructure.persistence.mybatis.promotion.PromotionInsertRow;
import com.saasshangc.infrastructure.persistence.mybatis.promotion.PromotionMapper;
import com.saasshangc.infrastructure.tenant.TenantContextHolder;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PromotionService {

  private final PromotionMapper promotionMapper;

  public PromotionService(PromotionMapper promotionMapper) {
    this.promotionMapper = promotionMapper;
  }

  @RequireFeature(Feature.PROMOTION)
  public List<PromotionMapper.PromotionRow> listActive() {
    return promotionMapper.listActive(TenantContextHolder.requireTenantId().value());
  }

  @RequireFeature(Feature.PROMOTION)
  @Transactional
  public long createFullReduction(String name, long minAmountFen, long discountFen) {
    long tenantId = TenantContextHolder.requireTenantId().value();
    var row = new PromotionInsertRow(name, "FULL_REDUCTION");
    promotionMapper.insertPromotion(tenantId, row);
    long id = row.getId();
    promotionMapper.insertRule(tenantId, id, minAmountFen, null, discountFen, null);
    return id;
  }

  @RequireFeature(Feature.PROMOTION)
  public long discountForSubtotal(long subtotalFen) {
    long tenantId = TenantContextHolder.requireTenantId().value();
    List<PromotionMapper.RuleRow> rules = promotionMapper.listFullReductionRules(tenantId);
    List<PromotionCalculator.FullReductionRule> calc = rules.stream()
        .map(r -> new PromotionCalculator.FullReductionRule(r.minAmountFen(), r.discountFen()))
        .toList();
    return PromotionCalculator.fullReductionDiscountFen(subtotalFen, calc);
  }
}