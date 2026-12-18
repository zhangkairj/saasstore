package com.saasshangc.domain.groupbuy;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.saasshangc.domain.catalog.ProductRepository;
import com.saasshangc.domain.catalog.Sku;
import com.saasshangc.infrastructure.persistence.mybatis.groupbuy.GroupBuyMapper;
import com.saasshangc.infrastructure.tenant.TenantContextHolder;
import com.saasshangc.infrastructure.persistence.mybatis.groupbuy.SizeQtyRow;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class GroupBuyService {

  private final GroupBuyMapper groupBuyMapper;
  private final ProductRepository productRepository;
  private final ObjectMapper objectMapper;

  public GroupBuyService(
      GroupBuyMapper groupBuyMapper,
      ProductRepository productRepository,
      ObjectMapper objectMapper) {
    this.groupBuyMapper = groupBuyMapper;
    this.productRepository = productRepository;
    this.objectMapper = objectMapper;
  }

  @Transactional
  public long createCampaign(long productId, String targetPerSizeJson, String etaDesc) {
    long tenantId = TenantContextHolder.requireTenantId().value();
    GroupBuyCampaign c = new GroupBuyCampaign();
    c.setProductId(productId);
    c.setStatus("OPEN");
    c.setTargetPerSizeJson(targetPerSizeJson);
    c.setEtaDesc(etaDesc);
    groupBuyMapper.insertCampaign(tenantId, c);
    return c.getId();
  }

  @Transactional
  public void join(long campaignId, long skuId, long buyerId, int qty, Long intentId) {
    long tenantId = TenantContextHolder.requireTenantId().value();
    GroupBuyCampaign campaign = groupBuyMapper.findCampaign(tenantId, campaignId)
        .orElseThrow(() -> new IllegalArgumentException("campaign not found"));
    if (!"OPEN".equals(campaign.getStatus())) {
      throw new IllegalArgumentException("campaign not open");
    }
    Sku sku = productRepository.findSku(tenantId, skuId)
        .orElseThrow(() -> new IllegalArgumentException("sku not found"));
    if (sku.getProductId() != campaign.getProductId()) {
      throw new IllegalArgumentException("sku does not belong to campaign product");
    }
    groupBuyMapper.insertParticipation(tenantId, campaignId, skuId, buyerId, intentId, qty);
    refreshFulfillment(tenantId, campaign);
  }

  public List<GroupBuyMapper.CampaignProgressRow> listOpenWithProgress() {
    long tenantId = TenantContextHolder.requireTenantId().value();
    return groupBuyMapper.listOpenWithProgress(tenantId);
  }

  @Transactional
  public void markFailed(long campaignId) {
    long tenantId = TenantContextHolder.requireTenantId().value();
    groupBuyMapper.updateStatus(tenantId, campaignId, "FAILED");
  }

  @Transactional
  public void close(long campaignId) {
    long tenantId = TenantContextHolder.requireTenantId().value();
    groupBuyMapper.updateStatus(tenantId, campaignId, "CLOSED");
  }

  private void refreshFulfillment(long tenantId, GroupBuyCampaign campaign) throws IllegalArgumentException {
    try {
      Map<String, Integer> targets = objectMapper.readValue(
          campaign.getTargetPerSizeJson(), new TypeReference<>() {});
      Map<String, Integer> actual = toSizeMap(groupBuyMapper.sumQtyBySizeForCampaign(tenantId, campaign.getId()));
      if (GroupBuyFulfillment.isFulfilled(targets, actual)) {
        groupBuyMapper.updateStatus(tenantId, campaign.getId(), "FULFILLED");
      }
    } catch (Exception ex) {
      throw new IllegalArgumentException("invalid target json", ex);
    }
  }

  public Map<String, Integer> parseTargets(String json) {
    try {
      return objectMapper.readValue(json, new TypeReference<>() {});
    } catch (Exception ex) {
      throw new IllegalArgumentException("invalid target json", ex);
    }
  }

  public Map<String, Integer> progressForCampaign(long campaignId) {
    long tenantId = TenantContextHolder.requireTenantId().value();
    return toSizeMap(groupBuyMapper.sumQtyBySizeForCampaign(tenantId, campaignId));
  }

  private static Map<String, Integer> toSizeMap(List<SizeQtyRow> rows) {
    Map<String, Integer> map = new HashMap<>();
    for (SizeQtyRow row : rows) {
      map.put(row.sizeLabel(), row.qty());
    }
    return map;
  }
}