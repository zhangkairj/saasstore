package com.saasshangc.domain.groupbuy;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.saasshangc.domain.catalog.ProductRepository;
import com.saasshangc.domain.catalog.Sku;
import com.saasshangc.domain.shared.TenantId;
import com.saasshangc.infrastructure.feature.PlanType;
import com.saasshangc.infrastructure.persistence.mybatis.groupbuy.GroupBuyMapper;
import com.saasshangc.infrastructure.tenant.TenantContextHolder;
import java.util.Optional;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class GroupBuyServiceTest {

  private static final long TENANT_ID = 1L;

  private GroupBuyMapper groupBuyMapper;
  private ProductRepository productRepository;
  private GroupBuyService groupBuyService;

  @BeforeEach
  void setUp() {
    groupBuyMapper = mock(GroupBuyMapper.class);
    productRepository = mock(ProductRepository.class);
    groupBuyService = new GroupBuyService(groupBuyMapper, productRepository, new ObjectMapper());
    TenantContextHolder.set(new TenantId(TENANT_ID), PlanType.PRO);
  }

  @AfterEach
  void clearTenant() {
    TenantContextHolder.clear();
  }

  @Test
  void joinRejectsSkuFromAnotherProduct() {
    long campaignId = 10L;
    long campaignProductId = 100L;
    long wrongProductSkuId = 200L;

    GroupBuyCampaign campaign = new GroupBuyCampaign();
    campaign.setId(campaignId);
    campaign.setProductId(campaignProductId);
    campaign.setStatus("OPEN");
    campaign.setTargetPerSizeJson("{\"M\":1}");

    Sku foreignSku = new Sku();
    foreignSku.setId(wrongProductSkuId);
    foreignSku.setProductId(999L);

    when(groupBuyMapper.findCampaign(TENANT_ID, campaignId)).thenReturn(Optional.of(campaign));
    when(productRepository.findSku(TENANT_ID, wrongProductSkuId)).thenReturn(Optional.of(foreignSku));

    assertThatThrownBy(() -> groupBuyService.join(campaignId, wrongProductSkuId, 1L, 1, null))
        .isInstanceOf(IllegalArgumentException.class)
        .hasMessageContaining("does not belong");

    verify(groupBuyMapper, never())
        .insertParticipation(eq(TENANT_ID), eq(campaignId), anyLong(), anyLong(), any(), anyInt());
  }

  @Test
  void joinRejectsMissingSku() {
    long campaignId = 10L;
    GroupBuyCampaign campaign = new GroupBuyCampaign();
    campaign.setId(campaignId);
    campaign.setProductId(100L);
    campaign.setStatus("OPEN");
    campaign.setTargetPerSizeJson("{\"M\":1}");

    when(groupBuyMapper.findCampaign(TENANT_ID, campaignId)).thenReturn(Optional.of(campaign));
    when(productRepository.findSku(TENANT_ID, 55L)).thenReturn(Optional.empty());

    assertThatThrownBy(() -> groupBuyService.join(campaignId, 55L, 1L, 1, null))
        .isInstanceOf(IllegalArgumentException.class)
        .hasMessageContaining("sku not found");

    verify(groupBuyMapper, never())
        .insertParticipation(eq(TENANT_ID), eq(campaignId), anyLong(), anyLong(), any(), anyInt());
  }
}