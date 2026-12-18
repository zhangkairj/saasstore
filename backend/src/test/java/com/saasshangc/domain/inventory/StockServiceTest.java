package com.saasshangc.domain.inventory;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.saasshangc.domain.catalog.Sku;
import com.saasshangc.domain.order.OrderSource;
import com.saasshangc.domain.shared.TenantId;
import com.saasshangc.infrastructure.persistence.mybatis.catalog.SkuMapper;
import com.saasshangc.infrastructure.persistence.mybatis.inventory.StockMovementMapper;
import com.saasshangc.infrastructure.tenant.TenantContextHolder;
import com.saasshangc.infrastructure.feature.PlanType;
import java.util.Optional;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class StockServiceTest {

  @Mock SkuMapper skuMapper;
  @Mock StockMovementMapper stockMovementMapper;
  @InjectMocks StockService stockService;

  @BeforeEach
  void setTenant() {
    TenantContextHolder.set(new TenantId(1L), PlanType.BASIC);
  }

  @AfterEach
  void clear() {
    TenantContextHolder.clear();
  }

  @Test
  void dropshipSkipsDeduction() {
    stockService.deductForOrder(10L, 2, OrderSource.DROPSHIP, "k1");
    verify(stockMovementMapper, never()).insert(anyLong(), anyLong(), anyInt(), anyString(),
        anyString(), anyLong(), anyString());
  }

  @Test
  void spotSaleDeductsStock() {
    when(stockMovementMapper.existsByIdempotentKey(1L, "k2")).thenReturn(false);
    Sku sku = new Sku();
    sku.setStockQty(5);
    when(skuMapper.findById(1L, 10L)).thenReturn(Optional.of(sku));
    stockService.deductForOrder(10L, 2, OrderSource.SPOT, "k2");
    verify(skuMapper).updateStock(eq(1L), eq(10L), eq(3), eq(false));
  }

  @Test
  void rejectsNegativeStock() {
    when(stockMovementMapper.existsByIdempotentKey(1L, "k3")).thenReturn(false);
    Sku sku = new Sku();
    sku.setStockQty(1);
    when(skuMapper.findById(1L, 10L)).thenReturn(Optional.of(sku));
    assertThatThrownBy(() -> stockService.adjustStock(10L, -5, StockMovementReason.SALE, "k3"))
        .isInstanceOf(IllegalArgumentException.class);
    verify(skuMapper, never()).updateStock(anyLong(), anyLong(), anyInt(), anyBoolean());
  }
}