package com.saasshangc.interfaces.api.admin;

import com.saasshangc.infrastructure.feature.Feature;
import com.saasshangc.infrastructure.feature.RequireFeature;
import java.util.Map;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin/v1/features")
public class FeatureProbeController {

  @GetMapping("/pro-only")
  @RequireFeature(Feature.WECHAT_PAY)
  public Map<String, String> proOnly() {
    return Map.of("status", "ok");
  }
}