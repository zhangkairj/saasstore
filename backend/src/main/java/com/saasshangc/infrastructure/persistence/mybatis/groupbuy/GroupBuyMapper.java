package com.saasshangc.infrastructure.persistence.mybatis.groupbuy;

import com.saasshangc.domain.groupbuy.GroupBuyCampaign;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface GroupBuyMapper {

  void insertCampaign(@Param("tenantId") long tenantId, @Param("c") GroupBuyCampaign campaign);

  Optional<GroupBuyCampaign> findCampaign(
      @Param("tenantId") long tenantId, @Param("campaignId") long campaignId);

  void insertParticipation(
      @Param("tenantId") long tenantId,
      @Param("campaignId") long campaignId,
      @Param("skuId") long skuId,
      @Param("buyerId") long buyerId,
      @Param("intentId") Long intentId,
      @Param("qty") int qty);

  List<SizeQtyRow> sumQtyBySizeForCampaign(
      @Param("tenantId") long tenantId, @Param("campaignId") long campaignId);

  void updateStatus(
      @Param("tenantId") long tenantId,
      @Param("campaignId") long campaignId,
      @Param("status") String status);

  List<CampaignProgressRow> listOpenWithProgress(@Param("tenantId") long tenantId);

  void markFailNotifySent(@Param("tenantId") long tenantId, @Param("campaignId") long campaignId);

  List<Long> listBuyerIdsForCampaign(
      @Param("tenantId") long tenantId, @Param("campaignId") long campaignId);

  record CampaignProgressRow(
      long id, long productId, String status, String targetPerSizeJson, String etaDesc) {}
}