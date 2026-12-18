package com.saasshangc.support;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

/** 校验 BCrypt 与 seller123 可匹配（与 DevAdminPasswordInitializer 一致）。 */
class SeedPasswordHashTest {

  @Test
  void bcryptMatchesSeller123() {
    var encoder = new BCryptPasswordEncoder();
    String hash = encoder.encode("seller123");
    assertThat(encoder.matches("seller123", hash)).isTrue();
  }
}