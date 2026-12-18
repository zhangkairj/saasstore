package com.saasshangc.application.refund;

import com.saasshangc.infrastructure.feature.Feature;
import com.saasshangc.infrastructure.feature.RequireFeature;
import com.saasshangc.infrastructure.persistence.mybatis.refund.RefundInsertRow;
import com.saasshangc.infrastructure.persistence.mybatis.refund.RefundMapper;
import com.saasshangc.infrastructure.tenant.TenantContextHolder;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class RefundService {

  private final RefundMapper refundMapper;

  public RefundService(RefundMapper refundMapper) {
    this.refundMapper = refundMapper;
  }

  @RequireFeature(Feature.REFUND)
  public List<RefundMapper.RefundRow> list() {
    return refundMapper.list(TenantContextHolder.requireTenantId().value());
  }

  @RequireFeature(Feature.REFUND)
  @Transactional
  public long requestRefund(long orderId, long amountFen, String reason) {
    long tenantId = TenantContextHolder.requireTenantId().value();
    var row = new RefundInsertRow();
    refundMapper.insert(tenantId, orderId, amountFen, reason, row);
    return row.getId();
  }

  @RequireFeature(Feature.REFUND)
  @Transactional
  public void recordDefect(long orderId, long skuId, String note) {
    refundMapper.insertDefect(TenantContextHolder.requireTenantId().value(), orderId, skuId, note);
  }
}