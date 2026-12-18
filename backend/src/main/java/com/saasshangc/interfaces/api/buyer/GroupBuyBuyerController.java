package com.saasshangc.interfaces.api.buyer;

import com.saasshangc.domain.groupbuy.GroupBuyFulfillment;
import com.saasshangc.domain.groupbuy.GroupBuyService;
import com.saasshangc.infrastructure.buyer.BuyerContextHolder;
import com.saasshangc.infrastructure.persistence.mybatis.groupbuy.GroupBuyMapper;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import java.util.List;
import java.util.Map;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/buyer/v1/group-buy")
public class GroupBuyBuyerController {

  private final GroupBuyService groupBuyService;
  private final GroupBuyMapper groupBuyMapper;

  public GroupBuyBuyerController(GroupBuyService groupBuyService, GroupBuyMapper groupBuyMapper) {
    this.groupBuyService = groupBuyService;
    this.groupBuyMapper = groupBuyMapper;
  }

  @GetMapping("/campaigns")
  public List<CampaignView> campaigns() {
    return groupBuyService.listOpenWithProgress().stream().map(this::toView).toList();
  }

  @PostMapping("/campaigns/{id}/join")
  public void join(@PathVariable("id") long id, @RequestBody JoinRequest request) {
    groupBuyService.join(
        id, request.skuId(), BuyerContextHolder.requireBuyerId(), request.qty(), request.intentId());
  }

  private CampaignView toView(GroupBuyMapper.CampaignProgressRow row) {
    Map<String, Integer> targets = groupBuyService.parseTargets(row.targetPerSizeJson());
    Map<String, Integer> progress = groupBuyService.progressForCampaign(row.id());
    return new CampaignView(
        row.id(), row.productId(), row.status(), row.etaDesc(), targets, progress,
        GroupBuyFulfillment.gapPerSize(targets, progress),
        GroupBuyFulfillment.isFulfilled(targets, progress));
  }

  public record JoinRequest(
      @NotNull Long skuId,
      @Min(1) int qty,
      Long intentId) {}

  public record CampaignView(
      long id,
      long productId,
      String status,
      String etaDesc,
      Map<String, Integer> targetBySize,
      Map<String, Integer> progressBySize,
      Map<String, Integer> gapBySize,
      boolean fulfilled) {}
}