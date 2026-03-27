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

package cn.universal.databridge.logger;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * 鏁版嵁妗ユ帴鏃ュ織璁板綍鍣?杞婚噺绾у疄鐜帮紝浠呮墦鍗版棩蹇楋紝涓嶅瓨鍌ㄦ暟鎹簱
 *
 * @author gitee.com/LiexIoT
 * @version 1.0
 * @since 2025/1/15
 */
@Component
@Slf4j
public class DataBridgeLogger {

  /** 璁板綍鎵ц鏃ュ織锛堜粎鎵撳嵃锛屼笉瀛樺偍鏁版嵁搴擄級 */
  public void logExecution(
      String configName,
      String status,
      int processedCount,
      int failedCount,
      String errorMessage,
      long executionTime) {

    if ("SUCCESS".equals(status)) {
      log.info(
          "[鏁版嵁妗ユ帴] 閰嶇疆: {}, 鐘舵€? {}, 澶勭悊鏁伴噺: {}, 鑰楁椂: {}ms",
          configName,
          status,
          processedCount,
          executionTime);
    } else if ("FAILED".equals(status)) {
      log.error(
          "[鏁版嵁妗ユ帴] 閰嶇疆: {}, 鐘舵€? {}, 澶勭悊鏁伴噺: {}, 澶辫触鏁伴噺: {}, 閿欒: {}, 鑰楁椂: {}ms",
          configName,
          status,
          processedCount,
          failedCount,
          errorMessage,
          executionTime);
    } else {
      log.warn(
          "[鏁版嵁妗ユ帴] 閰嶇疆: {}, 鐘舵€? {}, 澶勭悊鏁伴噺: {}, 澶辫触鏁伴噺: {}, 閿欒: {}, 鑰楁椂: {}ms",
          configName,
          status,
          processedCount,
          failedCount,
          errorMessage,
          executionTime);
    }
  }

  /** 璁板綍鎻掍欢鐘舵€?*/
  public void logPluginStatus(String pluginName, String status, String message) {
    log.info("[鏁版嵁妗ユ帴鎻掍欢] 鎻掍欢: {}, 鐘舵€? {}, 淇℃伅: {}", pluginName, status, message);
  }

  /** 璁板綍杩炴帴娴嬭瘯缁撴灉 */
  public void logConnectionTest(
      String resourceName, String resourceType, boolean success, String message) {
    if (success) {
      log.info("[鏁版嵁妗ユ帴] 璧勬簮杩炴帴娴嬭瘯鎴愬姛 - 鍚嶇О: {}, 绫诲瀷: {}", resourceName, resourceType);
    } else {
      log.error("[鏁版嵁妗ユ帴] 璧勬簮杩炴帴娴嬭瘯澶辫触 - 鍚嶇О: {}, 绫诲瀷: {}, 閿欒: {}", resourceName, resourceType, message);
    }
  }

  /** 璁板綍閰嶇疆楠岃瘉缁撴灉 */
  public void logConfigValidation(String configName, boolean success, String message) {
    if (success) {
      log.info("[鏁版嵁妗ユ帴] 閰嶇疆楠岃瘉鎴愬姛 - 閰嶇疆: {}", configName);
    } else {
      log.error("[鏁版嵁妗ユ帴] 閰嶇疆楠岃瘉澶辫触 - 閰嶇疆: {}, 閿欒: {}", configName, message);
    }
  }
}

