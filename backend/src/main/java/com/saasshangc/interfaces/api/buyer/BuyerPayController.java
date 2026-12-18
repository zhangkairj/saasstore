package com.saasshangc.interfaces.api.buyer;

import com.saasshangc.application.payment.WechatPayService;
import com.saasshangc.infrastructure.buyer.BuyerContextHolder;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/buyer/v1/orders")
public class BuyerPayController {

  private final WechatPayService wechatPayService;

  public BuyerPayController(WechatPayService wechatPayService) {
    this.wechatPayService = wechatPayService;
  }

  @PostMapping("/{id}/pay")
  public PayResponse pay(@PathVariable("id") long id) {
    var session = wechatPayService.createPaySession(id, BuyerContextHolder.requireBuyerId());
    return new PayResponse(session.orderId(), session.notifyKey(), session.amountFen(), session.prepayToken());
  }

  public record PayResponse(long orderId, String notifyKey, long amountFen, String prepayToken) {}
}