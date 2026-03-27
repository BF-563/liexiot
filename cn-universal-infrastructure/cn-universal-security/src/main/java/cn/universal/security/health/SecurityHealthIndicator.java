/*
 *
 * Copyright (c) 2025, LiexIoT. All Rights Reserved.
 *
 * @Description: 鏈枃浠剁敱 gitee.com/LiexIoT 寮€鍙戝苟鎷ユ湁鐗堟潈锛屾湭缁忔巿鏉冧弗绂佹搮鑷晢鐢ㄣ€佸鍒舵垨浼犳挱銆? * @Author: gitee.com/LiexIoT
 * @Email: wo8335224@gmail.com
 * @Wechat: outlookFil
 *
 *
 */

package cn.universal.security.health;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.actuate.health.Health;
import org.springframework.boot.actuate.health.HealthIndicator;
import org.springframework.stereotype.Component;

/** 瀹夊叏鍋ュ悍妫€鏌?@Author gitee.com/LiexIoT */
@Slf4j
@Component
public class SecurityHealthIndicator implements HealthIndicator {

  @Value("${security.production.enabled:false}")
  private boolean productionSecurityEnabled;

  @Value("${security.allowed.ips:}")
  private String allowedIps;

  @Value("${security.actuator.enabled:false}")
  private boolean actuatorEnabled;

  @Override
  public Health health() {
    try {
      if (productionSecurityEnabled) {
        return Health.up()
            .withDetail("security_mode", "production")
            .withDetail("allowed_ips", allowedIps)
            .withDetail("actuator_enabled", actuatorEnabled)
            .withDetail("status", "Production security mode enabled")
            .build();
      } else {
        return Health.up()
            .withDetail("security_mode", "development")
            .withDetail("allowed_ips", "all")
            .withDetail("actuator_enabled", true)
            .withDetail("status", "Development mode - relaxed security")
            .build();
      }
    } catch (Exception e) {
      log.error("Security health check failed", e);
      return Health.down().withDetail("error", e.getMessage()).build();
    }
  }
}

