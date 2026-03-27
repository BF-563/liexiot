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

package cn.universal.rocketmq;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.actuate.health.Health;
import org.springframework.boot.actuate.health.HealthIndicator;
import org.springframework.stereotype.Component;

/** RocketMQ 鍋ュ悍妫€鏌?@Author gitee.com/LiexIoT */
@Slf4j
@Component
public class RocketMQHealthIndicator implements HealthIndicator {
  @Autowired(required = false)
  private RocketMQService rocketMQService;

  @Override
  public Health health() {
    if (rocketMQService == null) {
      return Health.down().withDetail("status", "RocketMQ connection failed").build();
    }
    try {
      boolean isHealthy = rocketMQService.rocketmqNormal();
      if (isHealthy) {
        return Health.up().withDetail("status", "RocketMQ is healthy").build();
      } else {
        return Health.down().withDetail("status", "RocketMQ connection failed").build();
      }
    } catch (Exception e) {
      log.error("RocketMQ health check failed", e);
      return Health.down().withDetail("error", e.getMessage()).build();
    }
  }
}

