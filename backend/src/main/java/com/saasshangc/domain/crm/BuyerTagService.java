package com.saasshangc.domain.crm;

import com.saasshangc.infrastructure.feature.Feature;
import com.saasshangc.infrastructure.feature.RequireFeature;
import com.saasshangc.infrastructure.persistence.mybatis.crm.CrmMapper;
import com.saasshangc.infrastructure.tenant.TenantContextHolder;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class BuyerTagService {

  private final CrmMapper crmMapper;

  public BuyerTagService(CrmMapper crmMapper) {
    this.crmMapper = crmMapper;
  }

  @RequireFeature(Feature.CRM)
  public List<CrmMapper.BuyerSummaryRow> listBuyers() {
    return crmMapper.listBuyers(TenantContextHolder.requireTenantId().value());
  }

  @RequireFeature(Feature.CRM)
  public void addTag(long buyerId, String tag) {
    crmMapper.insertTag(TenantContextHolder.requireTenantId().value(), buyerId, tag);
  }

  @RequireFeature(Feature.CRM)
  public List<String> tagsForBuyer(long buyerId) {
    return crmMapper.listTags(TenantContextHolder.requireTenantId().value(), buyerId);
  }
}