package com.saasshangc.interfaces.api.admin;

import com.saasshangc.application.buyer.IntentOrderApplicationService;
import com.saasshangc.application.buyer.IntentOrderViewDto;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin/v1/intent-orders")
public class AdminIntentOrderController {

  private final IntentOrderApplicationService intentOrderApplicationService;

  public AdminIntentOrderController(IntentOrderApplicationService intentOrderApplicationService) {
    this.intentOrderApplicationService = intentOrderApplicationService;
  }

  @GetMapping
  public List<IntentOrderViewDto> list() {
    return intentOrderApplicationService.listForSeller();
  }
}