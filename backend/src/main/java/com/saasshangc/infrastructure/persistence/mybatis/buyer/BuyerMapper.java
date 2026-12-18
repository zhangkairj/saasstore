package com.saasshangc.infrastructure.persistence.mybatis.buyer;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface BuyerMapper {

  Long findIdByOpenid(@Param("tenantId") long tenantId, @Param("openid") String openid);

  void insert(@Param("tenantId") long tenantId, @Param("openid") String openid, @Param("nickname") String nickname);

  default long upsertBuyer(long tenantId, String openid, String nickname) {
    Long existing = findIdByOpenid(tenantId, openid);
    if (existing != null) {
      return existing;
    }
    insert(tenantId, openid, nickname);
    Long id = findIdByOpenid(tenantId, openid);
    if (id == null) {
      throw new IllegalStateException("buyer upsert failed");
    }
    return id;
  }
}