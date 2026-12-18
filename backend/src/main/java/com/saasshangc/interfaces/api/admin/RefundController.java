package com.saasshangc.interfaces.api.admin;

import com.saasshangc.application.refund.RefundService;
import com.saasshangc.infrastructure.persistence.mybatis.refund.RefundMapper;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin/v1/refunds")
public class RefundController {

  private final RefundService refundService;

  public RefundController(RefundService refundService) {
    this.refundService = refundService;
  }

  @GetMapping
  public List<RefundMapper.RefundRow> list() {
    return refundService.list();
  }

  @PostMapping
  public CreateResponse create(@RequestBody CreateRequest request) {
    long id = refundService.requestRefund(request.orderId(), request.amountFen(), request.reason());
    return new CreateResponse(id);
  }

  @PostMapping("/defects")
  public void defect(@RequestBody DefectRequest request) {
    refundService.recordDefect(request.orderId(), request.skuId(), request.note());
  }

  public record CreateRequest(@NotNull Long orderId, @Min(1) long amountFen, String reason) {}

  public record CreateResponse(long id) {}

  public record DefectRequest(@NotNull Long orderId, @NotNull Long skuId, String note) {}
}