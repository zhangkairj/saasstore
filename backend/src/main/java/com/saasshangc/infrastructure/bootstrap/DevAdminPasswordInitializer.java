package com.saasshangc.infrastructure.bootstrap;

import com.saasshangc.infrastructure.persistence.mybatis.platform.AdminAuthMapper;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

/** 开发环境确保种子卖家密码为 seller123（BCrypt）。 */
@Component
@ConditionalOnProperty(name = "app.dev.reset-seller-password", havingValue = "true", matchIfMissing = false)
public class DevAdminPasswordInitializer {

  private final AdminAuthMapper adminAuthMapper;
  private final PasswordEncoder passwordEncoder;

  public DevAdminPasswordInitializer(
      AdminAuthMapper adminAuthMapper, PasswordEncoder passwordEncoder) {
    this.adminAuthMapper = adminAuthMapper;
    this.passwordEncoder = passwordEncoder;
  }

  @EventListener(ApplicationReadyEvent.class)
  public void onReady() {
    String hash = passwordEncoder.encode("seller123");
    adminAuthMapper.updatePasswordHash(1L, "seller", hash);
    adminAuthMapper.updatePasswordHash(1L, "platform", hash);
    adminAuthMapper.updatePasswordHash(2L, "seller2", hash);
  }
}