package com.saasshangc.application.auth;

import com.saasshangc.infrastructure.persistence.mybatis.platform.AdminAuthMapper;
import com.saasshangc.infrastructure.persistence.mybatis.platform.AdminUserRow;
import com.saasshangc.infrastructure.persistence.mybatis.platform.TenantRow;
import com.saasshangc.infrastructure.security.JwtService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AdminAuthService {

  private final AdminAuthMapper adminAuthMapper;
  private final PasswordEncoder passwordEncoder;
  private final JwtService jwtService;

  public AdminAuthService(
      AdminAuthMapper adminAuthMapper,
      PasswordEncoder passwordEncoder,
      JwtService jwtService) {
    this.adminAuthMapper = adminAuthMapper;
    this.passwordEncoder = passwordEncoder;
    this.jwtService = jwtService;
  }

  public LoginResult login(long tenantId, String username, String password) {
    TenantRow tenant = adminAuthMapper.findTenant(tenantId)
        .orElseThrow(() -> new IllegalArgumentException("tenant not found"));
    if (!"ACTIVE".equalsIgnoreCase(tenant.status())) {
      throw new IllegalArgumentException("tenant disabled");
    }
    AdminUserRow user = adminAuthMapper.findByTenantAndUsername(tenantId, username)
        .orElseThrow(() -> new IllegalArgumentException("invalid credentials"));
    if (!passwordEncoder.matches(password, user.passwordHash())) {
      throw new IllegalArgumentException("invalid credentials");
    }
    String token = jwtService.createToken(
        user.id(), user.tenantId(), tenant.planType(), user.role());
    return new LoginResult(token, user.tenantId(), tenant.planType(), user.role());
  }

  public record LoginResult(String accessToken, long tenantId, String planType, String role) {}
}