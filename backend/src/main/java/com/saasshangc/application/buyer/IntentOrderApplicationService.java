package com.saasshangc.application.buyer;

import com.saasshangc.domain.catalog.Sku;
import com.saasshangc.domain.catalog.ProductRepository;
import com.saasshangc.infrastructure.buyer.BuyerContextHolder;
import com.saasshangc.infrastructure.persistence.mybatis.buyer.IntentOrderMapper;
import com.saasshangc.infrastructure.tenant.TenantContextHolder;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class IntentOrderApplicationService {

  private final IntentOrderMapper intentOrderMapper;
  private final ProductRepository productRepository;

  public IntentOrderApplicationService(
      IntentOrderMapper intentOrderMapper, ProductRepository productRepository) {
    this.intentOrderMapper = intentOrderMapper;
    this.productRepository = productRepository;
  }

  @Transactional
  public void createIntent(long skuId, int qty) {
    if (qty < 1) {
      throw new IllegalArgumentException("invalid qty");
    }
    long tenantId = TenantContextHolder.requireTenantId().value();
    long buyerId = BuyerContextHolder.requireBuyerId();
    Sku sku = productRepository.findSku(tenantId, skuId)
        .orElseThrow(() -> new IllegalArgumentException("sku not found"));
    if (sku.isOutOfStock() || sku.getStockQty() < qty) {
      throw new IllegalArgumentException("out of stock");
    }
    intentOrderMapper.insert(tenantId, buyerId, skuId, qty);
  }

  public List<IntentOrderViewDto> listMyIntents() {
    long tenantId = TenantContextHolder.requireTenantId().value();
    long buyerId = BuyerContextHolder.requireBuyerId();
    return intentOrderMapper.listByBuyer(tenantId, buyerId);
  }

  public List<IntentOrderViewDto> listForSeller() {
    long tenantId = TenantContextHolder.requireTenantId().value();
    return intentOrderMapper.listByTenant(tenantId);
  }
}