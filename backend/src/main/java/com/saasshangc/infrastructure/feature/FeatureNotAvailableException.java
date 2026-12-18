package com.saasshangc.infrastructure.feature;

public class FeatureNotAvailableException extends RuntimeException {

  public FeatureNotAvailableException(Feature feature) {
    super("FEATURE_NOT_AVAILABLE: " + feature.name());
  }
}