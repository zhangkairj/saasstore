package com.saasshangc.interfaces.api.buyer;

import com.saasshangc.application.catalog.CategoryDto;
import com.saasshangc.application.catalog.ProductApplicationService;
import com.saasshangc.application.catalog.ProductApplicationService.ProductDetailDto;
import com.saasshangc.application.catalog.ProductApplicationService.ProductSummaryDto;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/buyer/v1")
public class BuyerCatalogController {

  private final ProductApplicationService productApplicationService;

  public BuyerCatalogController(ProductApplicationService productApplicationService) {
    this.productApplicationService = productApplicationService;
  }

  @GetMapping("/categories")
  public List<CategoryDto> categories() {
    return productApplicationService.listCategories();
  }

  @GetMapping("/products")
  public List<ProductSummaryDto> products(@RequestParam(required = false) Long categoryId) {
    return productApplicationService.listProducts(categoryId);
  }

  @GetMapping("/products/{productId}")
  public ProductDetailDto productDetail(@PathVariable long productId) {
    return productApplicationService.getProductDetail(productId);
  }
}