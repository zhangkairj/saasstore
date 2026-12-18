package com.saasshangc.domain.inventory;

import com.saasshangc.domain.catalog.Sku;
import com.saasshangc.domain.order.OrderSource;
import com.saasshangc.infrastructure.persistence.mybatis.catalog.SkuMapper;
import com.saasshangc.infrastructure.persistence.mybatis.inventory.StockMovementMapper;
import com.saasshangc.infrastructure.tenant.TenantContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class StockService {

  private final SkuMapper skuMapper;
  private final StockMovementMapper stockMovementMapper;

  public StockService(SkuMapper skuMapper, StockMovementMapper stockMovementMapper) {
    this.skuMapper = skuMapper;
    this.stockMovementMapper = stockMovementMapper;
  }

  @Transactional
  public void adjustStock(
      long skuId, int deltaQty, StockMovementReason reason, String idempotentKey) {
    long tenantId = TenantContextHolder.requireTenantId().value();
    if (stockMovementMapper.existsByIdempotentKey(tenantId, idempotentKey)) {
      return;
    }
    Sku sku = skuMapper.findById(tenantId, skuId)
        .orElseThrow(() -> new IllegalArgumentException("sku not found"));
    int newQty = sku.getStockQty() + deltaQty;
    if (newQty < 0) {
      throw new IllegalArgumentException("insufficient stock");
    }
    skuMapper.updateStock(tenantId, skuId, newQty, newQty <= 0);
    stockMovementMapper.insert(
        tenantId, skuId, deltaQty, reason.name(), "ADJUST", null, idempotentKey);
  }

  @Transactional
  public void deductForOrder(
      long skuId, int qty, OrderSource source, String idempotentKey) {
    if (source == OrderSource.DROPSHIP) {
      return;
    }
    adjustStock(skuId, -qty, StockMovementReason.SALE, idempotentKey);
  }
}