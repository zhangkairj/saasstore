package com.saasshangc.domain.catalog;

import java.util.List;
import java.util.Optional;

public interface ProductRepository {

  long insertProduct(long tenantId, Product product);

  void insertImage(long tenantId, long productId, String url, int sortOrder);

  long insertSku(long tenantId, Sku sku);

  Optional<Product> findById(long tenantId, long productId);

  List<Product> listByTenant(long tenantId, Long categoryId);

  List<Sku> listSkusByProduct(long tenantId, long productId);

  Optional<Sku> findSku(long tenantId, long skuId);
}