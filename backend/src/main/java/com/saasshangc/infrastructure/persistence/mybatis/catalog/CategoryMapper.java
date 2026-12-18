package com.saasshangc.infrastructure.persistence.mybatis.catalog;

import com.saasshangc.application.catalog.CategoryDto;
import java.util.List;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface CategoryMapper {

  List<CategoryDto> list(@Param("tenantId") long tenantId);
}