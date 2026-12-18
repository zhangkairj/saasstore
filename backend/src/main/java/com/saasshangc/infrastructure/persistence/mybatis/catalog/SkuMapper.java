package com.saasshangc.infrastructure.persistence.mybatis.catalog;

import com.saasshangc.domain.catalog.Sku;
import java.util.List;
import java.util.Optional;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface SkuMapper {

  void insert(@Param("tenantId") long tenantId, @Param("sku") Sku sku);

  Optional<Sku> findById(@Param("tenantId") long tenantId, @Param("id") long id);

  List<Sku> listByProduct(@Param("tenantId") long tenantId, @Param("productId") long productId);

  void updateStock(
      @Param("tenantId") long tenantId,
      @Param("id") long id,
      @Param("stockQty") int stockQty,
      @Param("outOfStock") boolean outOfStock);
}