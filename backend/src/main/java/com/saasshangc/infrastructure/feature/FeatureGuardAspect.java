package com.saasshangc.infrastructure.feature;

import com.saasshangc.infrastructure.tenant.TenantContextHolder;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.stereotype.Component;

@Aspect
@Component
public class FeatureGuardAspect {

  @Around("@annotation(requireFeature)")
  public Object guard(ProceedingJoinPoint pjp, RequireFeature requireFeature) throws Throwable {
    if (!FeaturePolicy.isEnabled(TenantContextHolder.requirePlanType(), requireFeature.value())) {
      throw new FeatureNotAvailableException(requireFeature.value());
    }
    return pjp.proceed();
  }
}