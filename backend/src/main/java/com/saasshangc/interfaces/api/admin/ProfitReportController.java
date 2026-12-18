package com.saasshangc.interfaces.api.admin;

import com.saasshangc.application.export.ProfitExcelExporter;
import com.saasshangc.application.order.OrderApplicationService;
import com.saasshangc.application.order.OrderProfitAggregation;
import com.saasshangc.domain.order.OrderSource;
import java.io.IOException;
import java.util.LinkedHashMap;
import java.util.Map;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin/v1/reports")
public class ProfitReportController {

  private final OrderApplicationService orderApplicationService;
  private final ProfitExcelExporter profitExcelExporter;

  public ProfitReportController(
      OrderApplicationService orderApplicationService,
      ProfitExcelExporter profitExcelExporter) {
    this.orderApplicationService = orderApplicationService;
    this.profitExcelExporter = profitExcelExporter;
  }

  @GetMapping("/profit")
  public Map<String, Object> profit(@RequestParam(defaultValue = "day") String period) {
    OrderProfitAggregation agg = orderApplicationService.profitReport(period);
    Map<String, Object> body = new LinkedHashMap<>();
    body.put("period", period);
    body.put("salesFen", agg.salesFen());
    body.put("qty", agg.qty());
    body.put("profitFen", agg.profitFen());
    Map<String, Object> bySource = new LinkedHashMap<>();
    for (OrderSource source : OrderSource.values()) {
      var bucket = agg.bySource().get(source);
      bySource.put(source.name(), Map.of(
          "salesFen", bucket.salesFen(),
          "qty", bucket.qty(),
          "profitFen", bucket.profitFen()));
    }
    body.put("bySource", bySource);
    return body;
  }

  @GetMapping(value = "/profit/export", produces = "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet")
  public ResponseEntity<byte[]> export(@RequestParam(defaultValue = "month") String period)
      throws IOException {
    OrderProfitAggregation agg = orderApplicationService.profitReport(period);
    byte[] bytes = profitExcelExporter.export(period, agg);
    return ResponseEntity.ok()
        .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=profit-" + period + ".xlsx")
        .contentType(MediaType.parseMediaType(
            "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"))
        .body(bytes);
  }
}