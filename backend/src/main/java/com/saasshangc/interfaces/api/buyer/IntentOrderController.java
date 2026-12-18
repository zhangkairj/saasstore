package com.saasshangc.interfaces.api.buyer;

import com.saasshangc.application.buyer.IntentOrderApplicationService;
import com.saasshangc.application.buyer.IntentOrderViewDto;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import java.util.List;
import java.util.Map;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/buyer/v1/intent-orders")
public class IntentOrderController {

  private final IntentOrderApplicationService intentOrderApplicationService;

  public IntentOrderController(IntentOrderApplicationService intentOrderApplicationService) {
    this.intentOrderApplicationService = intentOrderApplicationService;
  }

  @PostMapping
  public Map<String, String> create(@RequestBody CreateIntentRequest request) {
    intentOrderApplicationService.createIntent(request.skuId(), request.qty());
    return Map.of("status", "PENDING");
  }

  @GetMapping
  public List<IntentOrderViewDto> list() {
    return intentOrderApplicationService.listMyIntents();
  }

  public record CreateIntentRequest(@NotNull Long skuId, @Min(1) int qty) {}
}