package com.saasshangc.interfaces.api.buyer;

import com.saasshangc.application.order.OrderApplicationService;
import com.saasshangc.application.order.OrderViewDto;
import com.saasshangc.infrastructure.buyer.BuyerContextHolder;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/buyer/v1/orders")
public class BuyerOrderController {

  private final OrderApplicationService orderApplicationService;

  public BuyerOrderController(OrderApplicationService orderApplicationService) {
    this.orderApplicationService = orderApplicationService;
  }

  @GetMapping
  public List<OrderViewDto> list() {
    return orderApplicationService.listForBuyer(BuyerContextHolder.requireBuyerId());
  }
}