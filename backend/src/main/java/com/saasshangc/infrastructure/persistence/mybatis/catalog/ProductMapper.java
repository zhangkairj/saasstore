package com.saasshangc.infrastructure.persistence.mybatis.catalog;

import com.saasshangc.domain.catalog.Product;
import java.util.List;
import java.util.Optional;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface ProductMapper {

  void insert(@Param("tenantId") long tenantId, @Param("p") Product product);

  Optional<Product> findById(@Param("tenantId") long tenantId, @Param("id") long id);

  List<Product> list(
      @Param("tenantId") long tenantId, @Param("categoryId") Long categoryId);

  void updateStatus(
      @Param("tenantId") long tenantId,
      @Param("productId") long productId,
      @Param("status") String status);

  List<Long> findSlowMovingProductIds(
      @Param("tenantId") long tenantId, @Param("days") int days);

  List<InventoryRow> listInventory(@Param("tenantId") long tenantId);
}