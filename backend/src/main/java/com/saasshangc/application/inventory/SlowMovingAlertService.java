package com.saasshangc.application.inventory;

import com.saasshangc.infrastructure.persistence.mybatis.catalog.ProductMapper;
import java.util.List;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class SlowMovingAlertService {

  private final ProductMapper productMapper;
  private final int slowMovingDays;

  public SlowMovingAlertService(
      ProductMapper productMapper,
      @Value("${app.inventory.slow-moving-days:30}") int slowMovingDays) {
    this.productMapper = productMapper;
    this.slowMovingDays = slowMovingDays;
  }

  public List<Long> findSlowMovingProductIds(long tenantId) {
    return productMapper.findSlowMovingProductIds(tenantId, slowMovingDays);
  }

  public int slowMovingDays() {
    return slowMovingDays;
  }
}