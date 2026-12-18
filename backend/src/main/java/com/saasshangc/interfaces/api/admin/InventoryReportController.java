package com.saasshangc.interfaces.api.admin;

import com.saasshangc.application.export.InventoryExcelExporter;
import com.saasshangc.application.inventory.SlowMovingAlertService;
import com.saasshangc.domain.catalog.ProductStatus;
import com.saasshangc.domain.catalog.ProductStatusService;
import com.saasshangc.infrastructure.persistence.mybatis.catalog.ProductMapper;
import com.saasshangc.infrastructure.tenant.TenantContextHolder;
import java.io.IOException;
import java.util.List;
import java.util.Map;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin/v1/inventory")
public class InventoryReportController {

  private final ProductMapper productMapper;
  private final ProductStatusService productStatusService;
  private final SlowMovingAlertService slowMovingAlertService;
  private final InventoryExcelExporter inventoryExcelExporter;

  public InventoryReportController(
      ProductMapper productMapper,
      ProductStatusService productStatusService,
      SlowMovingAlertService slowMovingAlertService,
      InventoryExcelExporter inventoryExcelExporter) {
    this.productMapper = productMapper;
    this.productStatusService = productStatusService;
    this.slowMovingAlertService = slowMovingAlertService;
    this.inventoryExcelExporter = inventoryExcelExporter;
  }

  @GetMapping("/slow-moving")
  public Map<String, Object> slowMoving() {
    long tenantId = TenantContextHolder.requireTenantId().value();
    List<Long> ids = slowMovingAlertService.findSlowMovingProductIds(tenantId);
    return Map.of(
        "days", slowMovingAlertService.slowMovingDays(),
        "productIds", ids);
  }

  @PatchMapping("/products/{productId}/status")
  public void updateStatus(
      @PathVariable long productId, @RequestBody StatusRequest request) {
    productStatusService.updateStatus(productId, ProductStatus.valueOf(request.status()));
  }

  @GetMapping(value = "/export", produces = "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet")
  public ResponseEntity<byte[]> export() throws IOException {
    long tenantId = TenantContextHolder.requireTenantId().value();
    byte[] bytes = inventoryExcelExporter.export(productMapper.listInventory(tenantId));
    return ResponseEntity.ok()
        .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=inventory.xlsx")
        .contentType(MediaType.parseMediaType(
            "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"))
        .body(bytes);
  }

  public record StatusRequest(String status) {}
}