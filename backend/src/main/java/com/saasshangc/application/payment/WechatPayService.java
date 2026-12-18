package com.saasshangc.application.payment;

import com.saasshangc.infrastructure.feature.Feature;
import com.saasshangc.infrastructure.feature.RequireFeature;
import com.saasshangc.infrastructure.persistence.mybatis.order.OrderHeaderRow;
import com.saasshangc.infrastructure.persistence.mybatis.order.OrderMapper;
import com.saasshangc.infrastructure.persistence.mybatis.payment.PaymentMapper;
import com.saasshangc.infrastructure.tenant.TenantContextHolder;
import java.util.UUID;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class WechatPayService {

  private final OrderMapper orderMapper;
  private final PaymentMapper paymentMapper;

  public WechatPayService(OrderMapper orderMapper, PaymentMapper paymentMapper) {
    this.orderMapper = orderMapper;
    this.paymentMapper = paymentMapper;
  }

  @RequireFeature(Feature.WECHAT_PAY)
  @Transactional
  public PaySession createPaySession(long orderId, long buyerId) {
    long tenantId = TenantContextHolder.requireTenantId().value();
    OrderHeaderRow order = orderMapper.findById(tenantId, orderId)
        .orElseThrow(() -> new IllegalArgumentException("order not found"));
    if (order.buyerId() != buyerId) {
      throw new IllegalArgumentException("order not owned by buyer");
    }
    if (!"CREATED".equals(order.status())) {
      throw new IllegalArgumentException("order not payable");
    }
    String notifyKey = "prepay-" + orderId + "-" + UUID.randomUUID();
    try {
      paymentMapper.insertPending(tenantId, orderId, order.paidFen(), notifyKey);
    } catch (DuplicateKeyException ex) {
      throw new IllegalStateException("payment already pending");
    }
    return new PaySession(orderId, notifyKey, order.paidFen(), "DEV_MOCK_PREPAY");
  }

  @Transactional
  public NotifyResult handleNotify(long tenantId, String notifyKey, String wxTransactionId) {
    var existing = paymentMapper.findByNotifyKey(tenantId, notifyKey);
    if (existing.isPresent() && "SUCCESS".equals(existing.get().status())) {
      return NotifyResult.alreadyProcessed(existing.get().orderId());
    }
    if (existing.isEmpty()) {
      throw new IllegalArgumentException("unknown notify key");
    }
    int updated = paymentMapper.markSuccess(tenantId, notifyKey, wxTransactionId);
    if (updated == 0 && paymentMapper.findByNotifyKey(tenantId, notifyKey)
        .filter(p -> "SUCCESS".equals(p.status())).isPresent()) {
      return NotifyResult.alreadyProcessed(existing.get().orderId());
    }
    long orderId = existing.get().orderId();
    orderMapper.updateStatus(tenantId, orderId, "PAID");
    return NotifyResult.processed(orderId);
  }

  public record PaySession(long orderId, String notifyKey, long amountFen, String prepayToken) {}

  public record NotifyResult(boolean duplicate, long orderId) {
    public static NotifyResult processed(long orderId) {
      return new NotifyResult(false, orderId);
    }

    public static NotifyResult alreadyProcessed(long orderId) {
      return new NotifyResult(true, orderId);
    }
  }
}