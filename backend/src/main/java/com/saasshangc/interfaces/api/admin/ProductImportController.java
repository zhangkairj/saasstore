package com.saasshangc.interfaces.api.admin;

import com.saasshangc.application.catalog.ProductApplicationService;
import com.saasshangc.application.catalog.ProductApplicationService.CreateProductCommand;
import com.saasshangc.application.catalog.ProductApplicationService.SkuLineCommand;
import com.saasshangc.infrastructure.feature.Feature;
import com.saasshangc.infrastructure.feature.RequireFeature;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

/**
 * CSV：title,categoryId,sizeLabel,costFen,stockQty（同一 title 多行表示多尺码）
 */
@RestController
@RequestMapping("/api/admin/v1/products/import")
public class ProductImportController {

  private final ProductApplicationService productApplicationService;

  public ProductImportController(ProductApplicationService productApplicationService) {
    this.productApplicationService = productApplicationService;
  }

  @RequireFeature(Feature.BATCH_IMPORT)
  @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
  public ImportResponse importCsv(@RequestPart("file") MultipartFile file) throws IOException {
    List<String[]> rows = parseCsv(file);
    int products = 0;
    String currentTitle = null;
    Long productId = null;
    List<SkuLineCommand> skus = new ArrayList<>();
    for (String[] row : rows) {
      if (row.length < 5) {
        continue;
      }
      String title = row[0].trim();
      if (!title.equals(currentTitle)) {
        flush(productId, skus);
        if (!title.isEmpty()) {
          long categoryId = Long.parseLong(row[1].trim());
          productId = productApplicationService.createProduct(new CreateProductCommand(
              categoryId, title, null, null, null, 190, List.of()));
          products++;
          currentTitle = title;
          skus = new ArrayList<>();
        }
      }
      if (productId != null) {
        skus.add(new SkuLineCommand(
            row[2].trim(),
            Long.parseLong(row[3].trim()),
            0L,
            Integer.parseInt(row[4].trim())));
      }
    }
    flush(productId, skus);
    return new ImportResponse(products);
  }

  private void flush(Long productId, List<SkuLineCommand> skus) {
    if (productId != null && !skus.isEmpty()) {
      productApplicationService.batchCreateSkus(productId, skus);
    }
  }

  private static List<String[]> parseCsv(MultipartFile file) throws IOException {
    List<String[]> lines = new ArrayList<>();
    try (BufferedReader reader = new BufferedReader(
        new InputStreamReader(file.getInputStream(), StandardCharsets.UTF_8))) {
      String line;
      boolean first = true;
      while ((line = reader.readLine()) != null) {
        if (first && line.toLowerCase().startsWith("title")) {
          first = false;
          continue;
        }
        first = false;
        lines.add(line.split(",", -1));
      }
    }
    return lines;
  }

  public record ImportResponse(int importedProducts) {}
}