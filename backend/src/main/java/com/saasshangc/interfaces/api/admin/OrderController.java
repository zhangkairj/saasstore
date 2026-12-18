package com.saasshangc.interfaces.api.admin;

import com.saasshangc.application.order.OrderApplicationService;
import com.saasshangc.application.order.OrderApplicationService.ConfirmIntentCommand;
import com.saasshangc.application.order.OrderApplicationService.ManualOrderCommand;
import com.saasshangc.application.order.OrderViewDto;
import com.saasshangc.domain.order.OrderSource;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin/v1/orders")
public class OrderController {

  private final OrderApplicationService orderApplicationService;

  public OrderController(OrderApplicationService orderApplicationService) {
    this.orderApplicationService = orderApplicationService;
  }

  @GetMapping
  public List<OrderViewDto> list() {
    return orderApplicationService.listForSeller();
  }

  @PostMapping
  public CreateOrderResponse createManual(@Valid @RequestBody ManualOrderRequest request) {
    long id = orderApplicationService.createManual(new ManualOrderCommand(
        request.skuId(), request.qty(), request.paidFen(), request.freightFen(),
        request.unitPriceFen(), OrderSource.valueOf(request.source())));
    return new CreateOrderResponse(id);
  }

  @PostMapping("/from-intent")
  public CreateOrderResponse confirmIntent(@Valid @RequestBody ConfirmIntentRequest request) {
    long id = orderApplicationService.confirmIntent(new ConfirmIntentCommand(
        request.intentOrderId(), request.paidFen(), request.freightFen(),
        OrderSource.valueOf(request.source()), request.shipTrackingNo()));
    return new CreateOrderResponse(id);
  }

  public record ManualOrderRequest(
      @NotNull Long skuId,
      int qty,
      long paidFen,
      long freightFen,
      long unitPriceFen,
      @NotNull String source) {}

  public record ConfirmIntentRequest(
      @NotNull Long intentOrderId,
      long paidFen,
      long freightFen,
      @NotNull String source,
      String shipTrackingNo) {}

  public record CreateOrderResponse(long id) {}
}