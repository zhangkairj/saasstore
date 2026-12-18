package com.saasshangc.infrastructure.persistence.mybatis.platform;

import java.util.Optional;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface AdminAuthMapper {

  Optional<AdminUserRow> findByTenantAndUsername(
      @Param("tenantId") long tenantId, @Param("username") String username);

  Optional<TenantRow> findTenant(@Param("tenantId") long tenantId);

  void updatePasswordHash(
      @Param("tenantId") long tenantId,
      @Param("username") String username,
      @Param("passwordHash") String passwordHash);
}