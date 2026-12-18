package com.saasshangc.infrastructure.feature;

import static org.assertj.core.api.Assertions.assertThat;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.saasshangc.support.IntegrationTestBase;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;

class FeatureGuardIT extends IntegrationTestBase {

  @Autowired TestRestTemplate rest;
  @Autowired ObjectMapper objectMapper;

  @Test
  void basicTenantCannotAccessProFeature() throws Exception {
    String token = loginBasicSeller();
    HttpHeaders headers = new HttpHeaders();
    headers.setBearerAuth(token);
    ResponseEntity<String> response = rest.exchange(
        "/api/admin/v1/features/pro-only",
        HttpMethod.GET,
        new HttpEntity<>(headers),
        String.class);
    assertThat(response.getStatusCode()).isEqualTo(HttpStatus.FORBIDDEN);
    assertThat(response.getBody()).contains("FEATURE_NOT_AVAILABLE");
  }

  private String loginBasicSeller() throws Exception {
    String body = """
        {"tenantId":1,"username":"seller","password":"seller123"}
        """;
    HttpHeaders headers = new HttpHeaders();
    headers.setContentType(MediaType.APPLICATION_JSON);
    ResponseEntity<String> login = rest.postForEntity(
        "/api/admin/v1/auth/login",
        new HttpEntity<>(body, headers),
        String.class);
    JsonNode json = objectMapper.readTree(login.getBody());
    return json.get("accessToken").asText();
  }
}