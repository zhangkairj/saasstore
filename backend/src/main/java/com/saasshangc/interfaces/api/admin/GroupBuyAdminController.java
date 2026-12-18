package com.saasshangc.interfaces.api.admin;

import com.saasshangc.application.groupbuy.GroupBuyNotificationService;
import com.saasshangc.domain.groupbuy.GroupBuyFulfillment;
import com.saasshangc.domain.groupbuy.GroupBuyService;
import com.saasshangc.infrastructure.persistence.mybatis.groupbuy.GroupBuyMapper;
import jakarta.validation.constraints.NotBlank;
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
@RequestMapping("/api/admin/v1/group-buy")
public class GroupBuyAdminController {

  private final GroupBuyService groupBuyService;
  private final GroupBuyNotificationService notificationService;
  private final GroupBuyMapper groupBuyMapper;

  public GroupBuyAdminController(
      GroupBuyService groupBuyService,
      GroupBuyNotificationService notificationService,
      GroupBuyMapper groupBuyMapper) {
    this.groupBuyService = groupBuyService;
    this.notificationService = notificationService;
    this.groupBuyMapper = groupBuyMapper;
  }

  @PostMapping("/campaigns")
  public CreateResponse create(@RequestBody CreateRequest request) {
    long id = groupBuyService.createCampaign(
        request.productId(), request.targetPerSizeJson(), request.etaDesc());
    return new CreateResponse(id);
  }

  @GetMapping("/campaigns")
  public List<CampaignView> list() {
    return groupBuyService.listOpenWithProgress().stream().map(this::toView).toList();
  }

  @PostMapping("/campaigns/{id}/fail-notify")
  public FailNotifyResponse failNotify(@PathVariable("id") long id) {
    groupBuyService.markFailed(id);
    return new FailNotifyResponse(notificationService.notifyFailure(id));
  }

  private CampaignView toView(GroupBuyMapper.CampaignProgressRow row) {
    Map<String, Integer> targets = groupBuyService.parseTargets(row.targetPerSizeJson());
    Map<String, Integer> progress = groupBuyService.progressForCampaign(row.id());
    Map<String, Integer> gap = GroupBuyFulfillment.gapPerSize(targets, progress);
    return new CampaignView(
        row.id(), row.productId(), row.status(), row.targetPerSizeJson(), row.etaDesc(),
        progress, gap);
  }

  public record CreateRequest(
      @NotNull Long productId,
      @NotBlank String targetPerSizeJson,
      String etaDesc) {}

  public record CreateResponse(long id) {}

  public record CampaignView(
      long id,
      long productId,
      String status,
      String targetPerSizeJson,
      String etaDesc,
      Map<String, Integer> progressBySize,
      Map<String, Integer> gapBySize) {}

  public record FailNotifyResponse(List<Long> notifiedBuyerIds) {}
}