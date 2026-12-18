package com.saasshangc.infrastructure.persistence.mybatis.catalog;

import com.saasshangc.domain.catalog.Product;
import com.saasshangc.domain.catalog.ProductRepository;
import com.saasshangc.domain.catalog.Sku;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Repository;

@Repository
public class MyBatisProductRepository implements ProductRepository {

  private final ProductMapper productMapper;
  private final ProductImageMapper productImageMapper;
  private final SkuMapper skuMapper;

  public MyBatisProductRepository(
      ProductMapper productMapper,
      ProductImageMapper productImageMapper,
      SkuMapper skuMapper) {
    this.productMapper = productMapper;
    this.productImageMapper = productImageMapper;
    this.skuMapper = skuMapper;
  }

  @Override
  public long insertProduct(long tenantId, Product product) {
    productMapper.insert(tenantId, product);
    return product.getId();
  }

  @Override
  public void insertImage(long tenantId, long productId, String url, int sortOrder) {
    productImageMapper.insert(tenantId, productId, url, sortOrder);
  }

  @Override
  public long insertSku(long tenantId, Sku sku) {
    skuMapper.insert(tenantId, sku);
    return sku.getId();
  }

  @Override
  public Optional<Product> findById(long tenantId, long productId) {
    return productMapper.findById(tenantId, productId);
  }

  @Override
  public List<Product> listByTenant(long tenantId, Long categoryId) {
    return productMapper.list(tenantId, categoryId);
  }

  @Override
  public List<Sku> listSkusByProduct(long tenantId, long productId) {
    return skuMapper.listByProduct(tenantId, productId);
  }

  @Override
  public Optional<Sku> findSku(long tenantId, long skuId) {
    return skuMapper.findById(tenantId, skuId);
  }
}