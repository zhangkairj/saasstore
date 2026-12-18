package com.saasshangc.infrastructure.persistence.mybatis.platform;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface PlatformTenantMapper {

  List<PlatformTenantDetail> listAll();

  Optional<PlatformTenantDetail> findById(@Param("tenantId") long tenantId);

  void insert(@Param("name") String name, @Param("planType") String planType);

  void updateStatus(@Param("tenantId") long tenantId, @Param("status") String status);

  void updatePlan(@Param("tenantId") long tenantId, @Param("planType") String planType);

  void updateExpires(@Param("tenantId") long tenantId, @Param("expiresAt") LocalDateTime expiresAt);

  int countActive();

  int countExpiringBefore(@Param("before") LocalDateTime before);
}