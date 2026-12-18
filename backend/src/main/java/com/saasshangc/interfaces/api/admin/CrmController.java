package com.saasshangc.interfaces.api.admin;

import com.saasshangc.domain.crm.BuyerTagService;
import com.saasshangc.infrastructure.persistence.mybatis.crm.CrmMapper;
import jakarta.validation.constraints.NotBlank;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin/v1/crm")
public class CrmController {

  private final BuyerTagService buyerTagService;

  public CrmController(BuyerTagService buyerTagService) {
    this.buyerTagService = buyerTagService;
  }

  @GetMapping("/buyers")
  public List<CrmMapper.BuyerSummaryRow> buyers() {
    return buyerTagService.listBuyers();
  }

  @GetMapping("/buyers/{buyerId}/tags")
  public List<String> tags(@PathVariable long buyerId) {
    return buyerTagService.tagsForBuyer(buyerId);
  }

  @PostMapping("/buyers/{buyerId}/tags")
  public void addTag(@PathVariable long buyerId, @RequestBody TagRequest request) {
    buyerTagService.addTag(buyerId, request.tag());
  }

  public record TagRequest(@NotBlank String tag) {}
}