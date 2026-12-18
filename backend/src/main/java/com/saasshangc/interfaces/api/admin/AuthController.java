package com.saasshangc.interfaces.api.admin;

import com.saasshangc.application.auth.AdminAuthService;
import com.saasshangc.application.auth.AdminAuthService.LoginResult;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin/v1/auth")
public class AuthController {

  private final AdminAuthService adminAuthService;

  public AuthController(AdminAuthService adminAuthService) {
    this.adminAuthService = adminAuthService;
  }

  @PostMapping("/login")
  public LoginResponse login(@Valid @RequestBody LoginRequest request) {
    LoginResult result = adminAuthService.login(
        request.tenantId(), request.username(), request.password());
    return new LoginResponse(
        result.accessToken(), result.tenantId(), result.planType(), result.role());
  }

  public record LoginRequest(
      @NotNull Long tenantId,
      @NotBlank String username,
      @NotBlank String password) {}

  public record LoginResponse(
      String accessToken, long tenantId, String planType, String role) {}
}