package com.saasshangc.interfaces.api.webhook;

import com.saasshangc.application.payment.WechatPayService;
import com.saasshangc.application.payment.WechatPayService.NotifyResult;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/webhook/wechat-pay")
public class WechatPayWebhookController {

  private final WechatPayService wechatPayService;

  public WechatPayWebhookController(WechatPayService wechatPayService) {
    this.wechatPayService = wechatPayService;
  }

  @PostMapping("/notify")
  public NotifyResponse notify(@RequestBody NotifyRequest request) {
    NotifyResult result = wechatPayService.handleNotify(
        request.tenantId(), request.notifyKey(), request.wxTransactionId());
    return new NotifyResponse(result.duplicate(), result.orderId());
  }

  public record NotifyRequest(
      @NotNull Long tenantId,
      @NotBlank String notifyKey,
      String wxTransactionId) {}

  public record NotifyResponse(boolean duplicate, long orderId) {}
}