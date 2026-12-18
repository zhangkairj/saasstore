package com.saasshangc.domain.catalog;

import com.saasshangc.infrastructure.persistence.mybatis.catalog.ProductMapper;
import com.saasshangc.infrastructure.tenant.TenantContextHolder;
import org.springframework.stereotype.Service;

@Service
public class ProductStatusService {

  private final ProductMapper productMapper;

  public ProductStatusService(ProductMapper productMapper) {
    this.productMapper = productMapper;
  }

  public void updateStatus(long productId, ProductStatus status) {
    long tenantId = TenantContextHolder.requireTenantId().value();
    productMapper.updateStatus(tenantId, productId, status.name());
  }
}