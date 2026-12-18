package com.saasshangc.interfaces.api.admin;

import com.saasshangc.domain.promotion.PromotionService;
import com.saasshangc.infrastructure.persistence.mybatis.promotion.PromotionMapper;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin/v1/promotions")
public class PromotionController {

  private final PromotionService promotionService;

  public PromotionController(PromotionService promotionService) {
    this.promotionService = promotionService;
  }

  @GetMapping
  public List<PromotionMapper.PromotionRow> list() {
    return promotionService.listActive();
  }

  @PostMapping("/full-reduction")
  public CreateResponse create(@RequestBody CreateRequest request) {
    long id = promotionService.createFullReduction(
        request.name(), request.minAmountFen(), request.discountFen());
    return new CreateResponse(id);
  }

  @GetMapping("/preview-discount")
  public PreviewResponse preview(@RequestParam long subtotalFen) {
    return new PreviewResponse(promotionService.discountForSubtotal(subtotalFen));
  }

  public record CreateRequest(
      @NotBlank String name,
      @Min(0) long minAmountFen,
      @Min(0) long discountFen) {}

  public record CreateResponse(long id) {}

  public record PreviewResponse(long discountFen) {}
}