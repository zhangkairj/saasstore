package com.saasshangc.application.groupbuy;

import com.saasshangc.infrastructure.persistence.mybatis.groupbuy.GroupBuyMapper;
import com.saasshangc.infrastructure.tenant.TenantContextHolder;
import java.util.ArrayList;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class GroupBuyNotificationService {

  private static final Logger log = LoggerFactory.getLogger(GroupBuyNotificationService.class);

  private final GroupBuyMapper groupBuyMapper;

  public GroupBuyNotificationService(GroupBuyMapper groupBuyMapper) {
    this.groupBuyMapper = groupBuyMapper;
  }

  public void notifyFulfilled(long campaignId) {
    log.info("group-buy fulfilled tenant={} campaign={}",
        TenantContextHolder.requireTenantId().value(), campaignId);
  }

  @Transactional
  public List<Long> notifyFailure(long campaignId) {
    long tenantId = TenantContextHolder.requireTenantId().value();
    List<Long> buyerIds = groupBuyMapper.listBuyerIdsForCampaign(tenantId, campaignId);
    groupBuyMapper.markFailNotifySent(tenantId, campaignId);
  for (Long buyerId : buyerIds) {
      log.info("group-buy failed notify tenant={} campaign={} buyer={}", tenantId, campaignId, buyerId);
    }
    return new ArrayList<>(buyerIds);
  }
}