package com.saasshangc.infrastructure.persistence.mybatis.catalog;

import java.util.List;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface ProductImageMapper {

  void insert(
      @Param("tenantId") long tenantId,
      @Param("productId") long productId,
      @Param("url") String url,
      @Param("sortOrder") int sortOrder);

  List<String> listUrls(@Param("tenantId") long tenantId, @Param("productId") long productId);
}