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

package cn.universal.rule.rulego.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

/**
 * rulego閰嶇疆绫? *
 * @author gitee.com/LiexIoT
 * @since 2025/01/15
 */
@Data
@Configuration
@ConfigurationProperties(prefix = "rulego")
public class RulegoConfig {

  /** API閰嶇疆 */
  private Api api = new Api();

  /** 鍚屾閰嶇疆 */
  private Sync sync = new Sync();

  @Data
  public static class Api {
    /** 鍩虹URL */
    private String baseUrl = "http://localhost:9090";

    private String webUrl = "http://rule.192886.xyz:81/#";

    /** 璁よ瘉token */
    private String token = "";
  }

  @Data
  public static class Sync {
    /** 鏄惁鍚敤鍚屾浠诲姟 */
    private boolean enabled = true;

    /** 鍚屾闂撮殧锛堟绉掞級 */
    private long interval = 300000;

    /** 鏄惁鍚敤鏃ュ織娓呯悊 */
    private boolean logCleanupEnabled = true;

    /** 鏃ュ織淇濈暀澶╂暟 */
    private int logRetentionDays = 30;
  }
}

