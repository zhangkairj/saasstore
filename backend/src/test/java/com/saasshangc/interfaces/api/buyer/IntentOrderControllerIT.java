package com.saasshangc.interfaces.api.buyer;

import static org.assertj.core.api.Assertions.assertThat;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.saasshangc.support.IntegrationTestBase;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;

class IntentOrderControllerIT extends IntegrationTestBase {

  @Autowired TestRestTemplate rest;
  @Autowired ObjectMapper objectMapper;

  @Test
  void createIntentOrderReturnsPending() throws Exception {
    String sellerToken = loginSeller();
    long productId = createProductWithSku(sellerToken);
    long skuId = fetchFirstSkuId(sellerToken, productId);

    HttpHeaders buyerHeaders = buyerHeaders("test-openid-phase4");
    String body = "{\"skuId\":" + skuId + ",\"qty\":1}";
    ResponseEntity<String> response = rest.postForEntity(
        "/api/buyer/v1/intent-orders",
        new HttpEntity<>(body, buyerHeaders),
        String.class);
    assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
    assertThat(response.getBody()).contains("PENDING");
  }

  private HttpHeaders buyerHeaders(String openid) {
    HttpHeaders headers = new HttpHeaders();
    headers.setContentType(MediaType.APPLICATION_JSON);
    headers.set("X-Tenant-Id", "1");
    headers.set("X-Buyer-Openid", openid);
    return headers;
  }

  private String loginSeller() throws Exception {
    String loginBody = "{\"tenantId\":1,\"username\":\"seller\",\"password\":\"seller123\"}";
    HttpHeaders headers = new HttpHeaders();
    headers.setContentType(MediaType.APPLICATION_JSON);
    ResponseEntity<String> login = rest.postForEntity(
        "/api/admin/v1/auth/login", new HttpEntity<>(loginBody, headers), String.class);
    return objectMapper.readTree(login.getBody()).get("accessToken").asText();
  }

  private long createProductWithSku(String token) throws Exception {
    String productJson = """
        {"categoryId":1,"title":"测试款","fabricDesc":"棉","safetyClassLabel":"A类",
        "sizeChartJson":"{}","markupRate":190,"imageUrls":["https://example.com/1.jpg"]}
        """;
    HttpHeaders h = authJson(token);
    ResponseEntity<String> created = rest.postForEntity(
        "/api/admin/v1/products", new HttpEntity<>(productJson, h), String.class);
    long productId = objectMapper.readTree(created.getBody()).get("id").asLong();
    String skuJson = """
        {"lines":[{"sizeLabel":"90","costFen":5000,"priceFen":9500,"stockQty":10}]}
        """;
    rest.postForEntity(
        "/api/admin/v1/products/" + productId + "/skus/batch",
        new HttpEntity<>(skuJson, h),
        Void.class);
    return productId;
  }

  private long fetchFirstSkuId(String token, long productId) throws Exception {
    HttpHeaders h = authJson(token);
    ResponseEntity<String> detail = rest.exchange(
        "/api/admin/v1/products/" + productId,
        org.springframework.http.HttpMethod.GET,
        new HttpEntity<>(h),
        String.class);
    return objectMapper.readTree(detail.getBody()).get("skus").get(0).get("id").asLong();
  }

  private HttpHeaders authJson(String token) {
    HttpHeaders headers = new HttpHeaders();
    headers.setContentType(MediaType.APPLICATION_JSON);
    headers.setBearerAuth(token);
    return headers;
  }
}