package com.saasshangc.infrastructure.security;

import com.saasshangc.domain.shared.TenantId;
import com.saasshangc.infrastructure.buyer.BuyerContextHolder;
import com.saasshangc.infrastructure.feature.PlanType;
import com.saasshangc.infrastructure.persistence.mybatis.buyer.BuyerMapper;
import com.saasshangc.infrastructure.persistence.mybatis.platform.AdminAuthMapper;
import com.saasshangc.infrastructure.tenant.TenantContextHolder;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;
import org.springframework.http.HttpHeaders;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

@Component
public class BuyerAuthenticationFilter extends OncePerRequestFilter {

  public static final String TENANT_HEADER = "X-Tenant-Id";
  public static final String OPENID_HEADER = "X-Buyer-Openid";

  private final AdminAuthMapper adminAuthMapper;
  private final BuyerMapper buyerMapper;

  public BuyerAuthenticationFilter(AdminAuthMapper adminAuthMapper, BuyerMapper buyerMapper) {
    this.adminAuthMapper = adminAuthMapper;
    this.buyerMapper = buyerMapper;
  }

  @Override
  protected boolean shouldNotFilter(HttpServletRequest request) {
    return !request.getRequestURI().startsWith("/api/buyer/");
  }

  @Override
  protected void doFilterInternal(
      HttpServletRequest request, HttpServletResponse response, FilterChain chain)
      throws ServletException, IOException {
    String auth = request.getHeader(HttpHeaders.AUTHORIZATION);
    if (auth != null && auth.startsWith("Bearer ")) {
      chain.doFilter(request, response);
      return;
    }
    try {
      String tenantHeader = request.getHeader(TENANT_HEADER);
      String openid = request.getHeader(OPENID_HEADER);
      if (tenantHeader == null || openid == null) {
        response.sendError(HttpServletResponse.SC_UNAUTHORIZED, "missing buyer headers");
        return;
      }
      long tenantId = Long.parseLong(tenantHeader);
      var tenant = adminAuthMapper.findTenant(tenantId)
          .orElseThrow(() -> new IllegalArgumentException("tenant not found"));
      TenantContextHolder.set(new TenantId(tenantId), PlanType.fromDb(tenant.planType()));
      long buyerId = buyerMapper.upsertBuyer(tenantId, openid, "买家");
      BuyerContextHolder.setBuyerId(buyerId);
      var authentication = new UsernamePasswordAuthenticationToken(
          String.valueOf(buyerId), null, List.of(new SimpleGrantedAuthority("ROLE_BUYER")));
      SecurityContextHolder.getContext().setAuthentication(authentication);
      chain.doFilter(request, response);
    } catch (IllegalArgumentException ex) {
      response.sendError(HttpServletResponse.SC_BAD_REQUEST, ex.getMessage());
    } finally {
      TenantContextHolder.clear();
      BuyerContextHolder.clear();
      SecurityContextHolder.clearContext();
    }
  }
}