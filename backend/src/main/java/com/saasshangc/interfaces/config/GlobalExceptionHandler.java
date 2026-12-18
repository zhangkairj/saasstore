package com.saasshangc.interfaces.config;

import com.saasshangc.infrastructure.feature.FeatureNotAvailableException;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {

  @ExceptionHandler(FeatureNotAvailableException.class)
  public ResponseEntity<Map<String, String>> featureNotAvailable(FeatureNotAvailableException ex) {
    return ResponseEntity.status(HttpStatus.FORBIDDEN)
        .body(Map.of("code", "FEATURE_NOT_AVAILABLE", "message", ex.getMessage()));
  }

  @ExceptionHandler(IllegalArgumentException.class)
  public ResponseEntity<Map<String, String>> badRequest(IllegalArgumentException ex) {
    return ResponseEntity.badRequest()
        .body(Map.of("code", "BAD_REQUEST", "message", ex.getMessage()));
  }
}