package com.saasshangc.interfaces.config;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

/** 记录 API 耗时，用于鉴权链路 p95 观测（开发环境日志）。 */
@Component
@Order(Ordered.HIGHEST_PRECEDENCE)
public class RequestTimingFilter extends OncePerRequestFilter {

  private static final Logger log = LoggerFactory.getLogger(RequestTimingFilter.class);
  private static final long SLOW_MS = 200;

  @Override
  protected boolean shouldNotFilter(HttpServletRequest request) {
    String path = request.getRequestURI();
    return !path.startsWith("/api/");
  }

  @Override
  protected void doFilterInternal(
      HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
      throws ServletException, IOException {
    long start = System.nanoTime();
    try {
      filterChain.doFilter(request, response);
    } finally {
      long ms = (System.nanoTime() - start) / 1_000_000;
      if (ms >= SLOW_MS) {
        log.warn("slow_api method={} uri={} status={} durationMs={}",
            request.getMethod(), request.getRequestURI(), response.getStatus(), ms);
      } else if (log.isDebugEnabled()) {
        log.debug("api method={} uri={} durationMs={}", request.getMethod(), request.getRequestURI(), ms);
      }
    }
  }
}