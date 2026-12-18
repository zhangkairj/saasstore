package com.saasshangc.application.order;

import com.saasshangc.domain.catalog.Sku;
import com.saasshangc.domain.catalog.ProductRepository;
import com.saasshangc.domain.finance.ProfitCalculator;
import com.saasshangc.domain.inventory.StockService;
import com.saasshangc.domain.order.OrderHeader;
import com.saasshangc.domain.order.OrderLine;
import com.saasshangc.domain.order.OrderSource;
import com.saasshangc.infrastructure.persistence.mybatis.buyer.IntentOrderMapper;
import com.saasshangc.infrastructure.persistence.mybatis.buyer.IntentOrderRow;
import com.saasshangc.infrastructure.persistence.mybatis.order.OrderMapper;
import com.saasshangc.infrastructure.persistence.mybatis.order.OrderRowForReport;
import com.saasshangc.infrastructure.tenant.TenantContextHolder;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class OrderApplicationService {

  private final OrderMapper orderMapper;
  private final IntentOrderMapper intentOrderMapper;
  private final ProductRepository productRepository;
  private final ProfitCalculator profitCalculator;
  private final StockService stockService;

  public OrderApplicationService(
      OrderMapper orderMapper,
      IntentOrderMapper intentOrderMapper,
      ProductRepository productRepository,
      ProfitCalculator profitCalculator,
      StockService stockService) {
    this.orderMapper = orderMapper;
    this.intentOrderMapper = intentOrderMapper;
    this.productRepository = productRepository;
    this.profitCalculator = profitCalculator;
    this.stockService = stockService;
  }

  @Transactional
  public long confirmIntent(ConfirmIntentCommand cmd) {
    long tenantId = TenantContextHolder.requireTenantId().value();
    IntentOrderRow intent = intentOrderMapper.findById(tenantId, cmd.intentOrderId())
        .orElseThrow(() -> new IllegalArgumentException("intent not found"));
    if (!"PENDING".equals(intent.status())) {
      throw new IllegalArgumentException("intent status invalid");
    }
    Sku sku = productRepository.findSku(tenantId, intent.skuId())
        .orElseThrow(() -> new IllegalArgumentException("sku not found"));
    OrderLine line = buildLine(sku, intent.qty());
    long profit = profitCalculator.profitFen(cmd.paidFen(), cmd.freightFen(), List.of(line));
    OrderHeader header = buildHeader(intent, cmd, profit);
    orderMapper.insertHeader(tenantId, header);
    orderMapper.insertLine(tenantId, header.getId(), line.getSkuId(), line.getQty(),
        line.getUnitPriceFen(), line.getUnitCostFen());
    intentOrderMapper.updateStatus(tenantId, intent.id(), "CONFIRMED");
    stockService.deductForOrder(
        sku.getId(), intent.qty(), cmd.source(),
        "intent-order-" + intent.id());
    return header.getId();
  }

  @Transactional
  public long createManual(ManualOrderCommand cmd) {
    long tenantId = TenantContextHolder.requireTenantId().value();
    Sku sku = productRepository.findSku(tenantId, cmd.skuId())
        .orElseThrow(() -> new IllegalArgumentException("sku not found"));
    OrderLine line = buildLine(sku, cmd.qty());
    if (cmd.unitPriceFen() > 0) {
      line.setUnitPriceFen(cmd.unitPriceFen());
    }
    long profit = profitCalculator.profitFen(cmd.paidFen(), cmd.freightFen(), List.of(line));
    OrderHeader header = new OrderHeader();
    header.setOrderNo("M" + UUID.randomUUID().toString().replace("-", "").substring(0, 12));
    header.setType("INTENT");
    header.setSource(cmd.source());
    header.setPaidFen(cmd.paidFen());
    header.setFreightFen(cmd.freightFen());
    header.setStatus("CREATED");
    header.setProfitFen(profit);
    orderMapper.insertHeader(tenantId, header);
    orderMapper.insertLine(tenantId, header.getId(), line.getSkuId(), line.getQty(),
        line.getUnitPriceFen(), line.getUnitCostFen());
    stockService.deductForOrder(
        sku.getId(), cmd.qty(), cmd.source(),
        "manual-order-" + header.getId());
    return header.getId();
  }

  public List<OrderViewDto> listForSeller() {
    return orderMapper.listOrders(TenantContextHolder.requireTenantId().value());
  }

  public List<OrderViewDto> listForBuyer(long buyerId) {
    return orderMapper.listByBuyer(TenantContextHolder.requireTenantId().value(), buyerId);
  }

  public OrderProfitAggregation profitReport(String period) {
    long tenantId = TenantContextHolder.requireTenantId().value();
    LocalDateTime from = rangeStart(period);
    LocalDateTime to = rangeEnd(period);
    OrderProfitAggregation agg = new OrderProfitAggregation();
    for (OrderRowForReport row : orderMapper.listBetween(tenantId, from, to)) {
      agg.add(OrderSource.valueOf(row.source()), row.paidFen(), row.qty(), row.profitFen());
    }
    return agg;
  }

  private static OrderLine buildLine(Sku sku, int qty) {
    OrderLine line = new OrderLine();
    line.setSkuId(sku.getId());
    line.setQty(qty);
    line.setUnitPriceFen(sku.getPriceFen());
    line.setUnitCostFen(sku.getCostFen());
    return line;
  }

  private static OrderHeader buildHeader(IntentOrderRow intent, ConfirmIntentCommand cmd, long profit) {
    OrderHeader header = new OrderHeader();
    header.setOrderNo("I" + intent.id());
    header.setType("INTENT");
    header.setSource(cmd.source());
    header.setBuyerId(intent.buyerId());
    header.setIntentOrderId(intent.id());
    header.setPaidFen(cmd.paidFen());
    header.setFreightFen(cmd.freightFen());
    header.setStatus("CREATED");
    header.setShipTrackingNo(cmd.shipTrackingNo());
    header.setProfitFen(profit);
    return header;
  }

  private static LocalDateTime rangeStart(String period) {
    LocalDate today = LocalDate.now();
    return switch (period) {
      case "week" -> today.minusDays(7).atStartOfDay();
      case "month" -> today.withDayOfMonth(1).atStartOfDay();
      default -> today.atStartOfDay();
    };
  }

  private static LocalDateTime rangeEnd(String period) {
    LocalDate today = LocalDate.now();
    return switch (period) {
      case "week", "month" -> today.plusDays(1).atStartOfDay();
      default -> today.plusDays(1).atStartOfDay();
    };
  }

  public record ConfirmIntentCommand(
      long intentOrderId, long paidFen, long freightFen, OrderSource source, String shipTrackingNo) {}

  public record ManualOrderCommand(
      long skuId, int qty, long paidFen, long freightFen, long unitPriceFen,
      OrderSource source) {}
}