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
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

/** 瀹夊叏閰嶇疆楠岃瘉鍣?@Author gitee.com/LiexIoT */
@Slf4j
@Component
public class SecurityConfigValidator implements CommandLineRunner {

  @Value("${security.production.enabled:false}")
  private boolean productionSecurityEnabled;

  @Value("${security.allowed.ips:}")
  private String allowedIps;

  @Value("${spring.profiles.active:platform}")
  private String activeProfile;

  @Override
  public void run(String... args) throws Exception {
    log.info("=== 瀹夊叏閰嶇疆楠岃瘉 ===");
    log.info("褰撳墠鐜: {}", activeProfile);
    log.info("鐢熶骇鐜瀹夊叏妯″紡: {}", productionSecurityEnabled);
    log.info("鍏佽鐨処P鍦板潃: {}", allowedIps.isEmpty() ? "鎵€鏈夊唴缃慖P" : allowedIps);

    if ("prod".equals(activeProfile) && !productionSecurityEnabled) {
      log.warn("鈿狅笍  璀﹀憡锛氱敓浜х幆澧冩湭鍚敤瀹夊叏妯″紡锛?);
    }

    if (productionSecurityEnabled && allowedIps.isEmpty()) {
      log.warn("鈿狅笍  璀﹀憡锛氱敓浜х幆澧冨畨鍏ㄦā寮忓凡鍚敤锛屼絾鏈厤缃厑璁哥殑IP鍦板潃锛?);
    }

    log.info("=== 瀹夊叏閰嶇疆楠岃瘉瀹屾垚 ===");
  }
}

