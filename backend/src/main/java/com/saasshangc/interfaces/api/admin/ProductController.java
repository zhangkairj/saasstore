package com.saasshangc.interfaces.api.admin;

import com.saasshangc.application.catalog.ProductApplicationService;
import com.saasshangc.application.catalog.ProductApplicationService.CreateProductCommand;
import com.saasshangc.application.catalog.ProductApplicationService.ProductDetailDto;
import com.saasshangc.application.catalog.ProductApplicationService.ProductSummaryDto;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin/v1/products")
public class ProductController {

  private final ProductApplicationService productApplicationService;

  public ProductController(ProductApplicationService productApplicationService) {
    this.productApplicationService = productApplicationService;
  }

  @PostMapping
  public CreateProductResponse create(@Valid @RequestBody CreateProductRequest request) {
    long id = productApplicationService.createProduct(new CreateProductCommand(
        request.categoryId(), request.title(), request.fabricDesc(),
        request.safetyClassLabel(), request.sizeChartJson(), request.markupRate(),
        request.imageUrls()));
    return new CreateProductResponse(id);
  }

  @GetMapping
  public List<ProductSummaryDto> list(@RequestParam(required = false) Long categoryId) {
    return productApplicationService.listProducts(categoryId);
  }

  @GetMapping("/{productId}")
  public ProductDetailDto detail(@PathVariable long productId) {
    return productApplicationService.getProductDetail(productId);
  }

  public record CreateProductRequest(
      @NotNull Long categoryId,
      @NotBlank String title,
      String fabricDesc,
      String safetyClassLabel,
      String sizeChartJson,
      int markupRate,
      List<String> imageUrls) {}

  public record CreateProductResponse(long id) {}
}