package com.saasshangc.application.catalog;

import com.saasshangc.domain.catalog.MarkupPricingService;
import com.saasshangc.domain.catalog.Product;
import com.saasshangc.domain.catalog.ProductRepository;
import com.saasshangc.domain.catalog.ProductStatus;
import com.saasshangc.domain.catalog.Sku;
import com.saasshangc.infrastructure.persistence.mybatis.catalog.CategoryMapper;
import com.saasshangc.infrastructure.persistence.mybatis.catalog.ProductImageMapper;
import com.saasshangc.infrastructure.tenant.TenantContextHolder;
import java.util.ArrayList;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ProductApplicationService {

  private final ProductRepository productRepository;
  private final CategoryMapper categoryMapper;
  private final ProductImageMapper productImageMapper;
  private final MarkupPricingService markupPricingService;

  public ProductApplicationService(
      ProductRepository productRepository,
      CategoryMapper categoryMapper,
      ProductImageMapper productImageMapper,
      MarkupPricingService markupPricingService) {
    this.productRepository = productRepository;
    this.categoryMapper = categoryMapper;
    this.productImageMapper = productImageMapper;
    this.markupPricingService = markupPricingService;
  }

  public List<CategoryDto> listCategories() {
    long tenantId = TenantContextHolder.requireTenantId().value();
    return categoryMapper.list(tenantId);
  }

  @Transactional
  public long createProduct(CreateProductCommand cmd) {
    long tenantId = TenantContextHolder.requireTenantId().value();
    Product p = new Product();
    p.setCategoryId(cmd.categoryId());
    p.setTitle(cmd.title());
    p.setFabricDesc(cmd.fabricDesc());
    p.setSafetyClassLabel(cmd.safetyClassLabel());
    p.setSizeChartJson(cmd.sizeChartJson());
    p.setStatus(ProductStatus.IN_STOCK);
    p.setMarkupRate(cmd.markupRate() > 0 ? cmd.markupRate() : 190);
    long productId = productRepository.insertProduct(tenantId, p);
    int sort = 0;
    for (String url : cmd.imageUrls()) {
      productRepository.insertImage(tenantId, productId, url, sort++);
    }
    return productId;
  }

  @Transactional
  public void batchCreateSkus(long productId, List<SkuLineCommand> lines) {
    long tenantId = TenantContextHolder.requireTenantId().value();
    Product product = productRepository.findById(tenantId, productId)
        .orElseThrow(() -> new IllegalArgumentException("product not found"));
    for (SkuLineCommand line : lines) {
      Sku sku = new Sku();
      sku.setProductId(productId);
      sku.setSizeLabel(line.sizeLabel());
      sku.setCostFen(line.costFen());
      long suggest = markupPricingService.suggestPriceFen(line.costFen(), product.getMarkupRate());
      sku.setSuggestPriceFen(suggest);
      sku.setPriceFen(line.priceFen() > 0 ? line.priceFen() : suggest);
      sku.setStockQty(line.stockQty());
      productRepository.insertSku(tenantId, sku);
    }
  }

  public List<ProductSummaryDto> listProducts(Long categoryId) {
    long tenantId = TenantContextHolder.requireTenantId().value();
    List<ProductSummaryDto> result = new ArrayList<>();
    for (Product p : productRepository.listByTenant(tenantId, categoryId)) {
      result.add(new ProductSummaryDto(
          p.getId(), p.getTitle(), p.getFabricDesc(), p.getSafetyClassLabel(), p.getStatus().name()));
    }
    return result;
  }

  public ProductDetailDto getProductDetail(long productId) {
    long tenantId = TenantContextHolder.requireTenantId().value();
    Product p = productRepository.findById(tenantId, productId)
        .orElseThrow(() -> new IllegalArgumentException("product not found"));
    List<String> images = productImageMapper.listUrls(tenantId, productId);
    List<SkuViewDto> skus = productRepository.listSkusByProduct(tenantId, productId).stream()
        .map(s -> new SkuViewDto(
            s.getId(), s.getSizeLabel(), s.getPriceFen(), !s.isOutOfStock() && s.getStockQty() > 0))
        .toList();
    return new ProductDetailDto(
        p.getId(), p.getTitle(), p.getFabricDesc(), p.getSafetyClassLabel(),
        p.getSizeChartJson(), images, skus, p.getMarkupRate());
  }

  public record CreateProductCommand(
      long categoryId, String title, String fabricDesc, String safetyClassLabel,
      String sizeChartJson, int markupRate, List<String> imageUrls) {}

  public record SkuLineCommand(String sizeLabel, long costFen, long priceFen, int stockQty) {}

  public record ProductSummaryDto(
      long id, String title, String fabricDesc, String safetyClassLabel, String status) {}

  public record SkuViewDto(long id, String sizeLabel, long priceFen, boolean inStock) {}

  public record ProductDetailDto(
      long id, String title, String fabricDesc, String safetyClassLabel,
      String sizeChartJson, List<String> imageUrls, List<SkuViewDto> skus, int markupRate) {}
}