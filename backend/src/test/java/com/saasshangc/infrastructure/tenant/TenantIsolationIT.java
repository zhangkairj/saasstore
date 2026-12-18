package com.saasshangc.infrastructure.tenant;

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

/** 多租户集成测试：登录、健康检查、商品隔离。 */
class TenantIsolationIT extends IntegrationTestBase {

  @Autowired TestRestTemplate rest;
  @Autowired ObjectMapper objectMapper;

  @Test
  void healthAndLoginForSeedTenant() throws Exception {
    ResponseEntity<String> health = rest.getForEntity("/actuator/health", String.class);
    assertThat(health.getStatusCode()).isEqualTo(HttpStatus.OK);
    assertThat(health.getBody()).contains("UP");

    String body = loginBody(1, "seller", "seller123");
    ResponseEntity<String> login = postJson("/api/admin/v1/auth/login", body);
    assertThat(login.getStatusCode()).isEqualTo(HttpStatus.OK);
    assertThat(login.getBody()).contains("accessToken");
    assertThat(login.getBody()).contains("BASIC");
  }

  @Test
  void tenantCannotSeeOtherTenantProducts() throws Exception {
    String token1 = tokenFor(1, "seller");
    String create = """
        {"categoryId":1,"title":"租户1私密款","fabricDesc":"","safetyClassLabel":"","sizeChartJson":"{}","markupRate":190,"imageUrls":[]}
        """;
    HttpHeaders h1 = authHeaders(token1);
    ResponseEntity<String> created = rest.postForEntity(
        "/api/admin/v1/products",
        new HttpEntity<>(create, h1),
        String.class);
    assertThat(created.getStatusCode()).isEqualTo(HttpStatus.OK);

    String token2 = tokenFor(2, "seller2");
    HttpHeaders h2 = authHeaders(token2);
    ResponseEntity<String> list = rest.exchange(
        "/api/admin/v1/products",
        org.springframework.http.HttpMethod.GET,
        new HttpEntity<>(h2),
        String.class);
    assertThat(list.getStatusCode()).isEqualTo(HttpStatus.OK);
    assertThat(list.getBody()).doesNotContain("租户1私密款");
  }

  @Test
  void disabledTenantCannotLogin() throws Exception {
    String platformToken = tokenFor(1, "platform");
    String patch = """
        {"status":"DISABLED"}
        """;
    HttpHeaders headers = authHeaders(platformToken);
    rest.exchange(
        "/api/platform/v1/tenants/2/status",
        org.springframework.http.HttpMethod.PATCH,
        new HttpEntity<>(patch, headers),
        String.class);

    ResponseEntity<String> login = postJson("/api/admin/v1/auth/login", loginBody(2, "seller2", "seller123"));
    assertThat(login.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);

    String reenable = """
        {"status":"ACTIVE"}
        """;
    rest.exchange(
        "/api/platform/v1/tenants/2/status",
        org.springframework.http.HttpMethod.PATCH,
        new HttpEntity<>(reenable, headers),
        String.class);
  }

  private String tokenFor(long tenantId, String username) throws Exception {
    return objectMapper.readTree(
            postJson("/api/admin/v1/auth/login", loginBody(tenantId, username, "seller123")).getBody())
        .get("accessToken")
        .asText();
  }

  private static String loginBody(long tenantId, String username, String password) {
    return """
        {"tenantId":%d,"username":"%s","password":"%s"}
        """.formatted(tenantId, username, password);
  }

  private ResponseEntity<String> postJson(String url, String body) {
    HttpHeaders headers = new HttpHeaders();
    headers.setContentType(MediaType.APPLICATION_JSON);
    return rest.postForEntity(url, new HttpEntity<>(body, headers), String.class);
  }

  private static HttpHeaders authHeaders(String token) {
    HttpHeaders headers = new HttpHeaders();
    headers.setBearerAuth(token);
    headers.setContentType(MediaType.APPLICATION_JSON);
    return headers;
  }
}