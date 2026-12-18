package com.saasshangc.interfaces.api.admin;

import com.saasshangc.application.catalog.CategoryDto;
import com.saasshangc.application.catalog.ProductApplicationService;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin/v1/categories")
public class CategoryAdminController {

  private final ProductApplicationService productApplicationService;

  public CategoryAdminController(ProductApplicationService productApplicationService) {
    this.productApplicationService = productApplicationService;
  }

  @GetMapping
  public List<CategoryDto> list() {
    return productApplicationService.listCategories();
  }
}