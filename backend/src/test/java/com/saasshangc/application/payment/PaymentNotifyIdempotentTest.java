package com.saasshangc.application.payment;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.saasshangc.infrastructure.persistence.mybatis.order.OrderMapper;
import com.saasshangc.infrastructure.persistence.mybatis.payment.PaymentMapper;
import com.saasshangc.infrastructure.persistence.mybatis.payment.PaymentMapper.PaymentRow;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class PaymentNotifyIdempotentTest {

  @Mock OrderMapper orderMapper;
  @Mock PaymentMapper paymentMapper;

  WechatPayService service;

  @BeforeEach
  void setUp() {
    service = new WechatPayService(orderMapper, paymentMapper);
  }

  @Test
  void secondNotifyWithSuccessStatusIsDuplicate() {
    when(paymentMapper.findByNotifyKey(1L, "k"))
        .thenReturn(Optional.of(new PaymentRow(1L, 99L, "SUCCESS", 1200L)));
    var result = service.handleNotify(1L, "k", "wx-1");
    assertThat(result.duplicate()).isTrue();
    assertThat(result.orderId()).isEqualTo(99L);
  }

  @Test
  void firstNotifyMarksOrderPaid() {
    when(paymentMapper.findByNotifyKey(1L, "k"))
        .thenReturn(Optional.of(new PaymentRow(2L, 7L, "PENDING", 800L)));
    when(paymentMapper.markSuccess(1L, "k", "wx-2")).thenReturn(1);
    var result = service.handleNotify(1L, "k", "wx-2");
    assertThat(result.duplicate()).isFalse();
    verify(orderMapper).updateStatus(1L, 7L, "PAID");
  }

  @Test
  void concurrentRetryWhenAlreadyMarkedSuccess() {
    when(paymentMapper.findByNotifyKey(1L, "k"))
        .thenReturn(Optional.of(new PaymentRow(3L, 5L, "PENDING", 500L)))
        .thenReturn(Optional.of(new PaymentRow(3L, 5L, "SUCCESS", 500L)));
    when(paymentMapper.markSuccess(eq(1L), eq("k"), anyString())).thenReturn(0);
    var result = service.handleNotify(1L, "k", "wx-3");
    assertThat(result.duplicate()).isTrue();
    assertThat(result.orderId()).isEqualTo(5L);
  }
}