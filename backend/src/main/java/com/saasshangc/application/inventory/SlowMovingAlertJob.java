package com.saasshangc.application.inventory;

import com.saasshangc.infrastructure.persistence.mybatis.platform.AdminAuthMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class SlowMovingAlertJob {

  private static final Logger log = LoggerFactory.getLogger(SlowMovingAlertJob.class);

  private final SlowMovingAlertService slowMovingAlertService;

  public SlowMovingAlertJob(SlowMovingAlertService slowMovingAlertService) {
    this.slowMovingAlertService = slowMovingAlertService;
  }

  @Scheduled(cron = "0 0 8 * * ?")
  public void runDaily() {
    long tenantId = 1L;
    var ids = slowMovingAlertService.findSlowMovingProductIds(tenantId);
    if (!ids.isEmpty()) {
      log.warn("Slow-moving products tenant={} count={} ids={}", tenantId, ids.size(), ids);
    }
  }
}