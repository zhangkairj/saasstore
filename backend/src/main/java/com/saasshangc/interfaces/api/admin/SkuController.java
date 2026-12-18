package com.saasshangc.interfaces.api.admin;

import com.saasshangc.application.catalog.ProductApplicationService;
import com.saasshangc.application.catalog.ProductApplicationService.SkuLineCommand;
import com.saasshangc.domain.inventory.StockMovementReason;
import com.saasshangc.domain.inventory.StockService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import java.util.List;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin/v1")
public class SkuController {

  private final ProductApplicationService productApplicationService;
  private final StockService stockService;

  public SkuController(
      ProductApplicationService productApplicationService, StockService stockService) {
    this.productApplicationService = productApplicationService;
    this.stockService = stockService;
  }

  @PostMapping("/products/{productId}/skus/batch")
  public void batchSkus(
      @PathVariable long productId, @Valid @RequestBody BatchSkuRequest request) {
    List<SkuLineCommand> lines = request.lines().stream()
        .map(l -> new SkuLineCommand(l.sizeLabel(), l.costFen(), l.priceFen(), l.stockQty()))
        .toList();
    productApplicationService.batchCreateSkus(productId, lines);
  }

  @PostMapping("/skus/{skuId}/stock/adjust")
  public void adjustStock(
      @PathVariable long skuId,
      @RequestHeader("Idempotency-Key") @NotBlank String idempotencyKey,
      @Valid @RequestBody StockAdjustRequest request) {
    stockService.adjustStock(
        skuId, request.deltaQty(), StockMovementReason.ADJUST, idempotencyKey);
  }

  public record BatchSkuRequest(@NotEmpty List<SkuLineRequest> lines) {}

  public record SkuLineRequest(
      @NotBlank String sizeLabel,
      @NotNull Long costFen,
      long priceFen,
      int stockQty) {}

  public record StockAdjustRequest(int deltaQty) {}
}