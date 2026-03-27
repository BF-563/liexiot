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
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

/** RocketMQ 鐩戞帶鏈嶅姟 @Author gitee.com/LiexIoT */
@Slf4j
@Service
public class RocketMQMonitorService {

  private final RocketMQService rocketMQService;
  private int consecutiveFailures = 0;
  private static final int FAILURE_THRESHOLD = 5;

  public RocketMQMonitorService(RocketMQService rocketMQService) {
    this.rocketMQService = rocketMQService;
  }

  /** 鐩戞帶 RocketMQ 杩炴帴鐘舵€?*/
  @Scheduled(fixedRate = 300000) // 姣?0绉掓鏌ヤ竴娆?  public void monitorConnection() {
    boolean isHealthy = rocketMQService.rocketmqNormal();

    if (!isHealthy) {
      consecutiveFailures++;
      log.warn("RocketMQ connection unhealthy, consecutive failures: {}", consecutiveFailures);

      if (consecutiveFailures >= FAILURE_THRESHOLD) {
        log.error("RocketMQ connection failed {} times, triggering alert", FAILURE_THRESHOLD);
        // 杩欓噷鍙互娣诲姞鍛婅閫昏緫
        sendAlert();
      }
    } else {
      if (consecutiveFailures > 0) {
        log.info("RocketMQ connection recovered after {} failures", consecutiveFailures);
      }
      consecutiveFailures = 0;
    }
  }

  private void sendAlert() {
    // 瀹炵幇鍛婅閫昏緫锛屾瘮濡傚彂閫侀拤閽夈€侀偖浠剁瓑
    log.error("RocketMQ connection alert: Server may be down or network issues");
  }
}

