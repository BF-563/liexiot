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

package cn.universal.dm.device.service.ota.api;

import cn.universal.core.service.IOta;
import java.util.List;
import java.util.Map;

/**
 * OTA鏈嶅姟閫氱敤鎺ュ彛
 *
 * <p>瀹氫箟璁惧鍥轰欢鍗囩骇鐨勯€氱敤鏈嶅姟鎺ュ彛锛屾敮鎸佸绉嶅崗璁疄鐜帮細 - MQTT鍗忚瀹炵幇 - HTTP鍗忚瀹炵幇 - TCP鍗忚瀹炵幇 - 鍏朵粬鑷畾涔夊崗璁疄鐜? *
 * @author gitee.com/LiexIoT
 * @version 1.0
 * @since 2025/1/20
 */
public interface OtaService extends IOta {

  /**
   * 鑾峰彇OTA鏈嶅姟绫诲瀷
   *
   * @return OTA鏈嶅姟绫诲瀷锛堝锛歁QTT銆丠TTP銆乀CP绛夛級
   */
  String getServiceType();

  /**
   * 鑾峰彇OTA鏈嶅姟鎻忚堪
   *
   * @return 鏈嶅姟鎻忚堪淇℃伅
   */
  String getServiceDescription();

  /**
   * 妫€鏌ユ湇鍔℃槸鍚︽敮鎸佹寚瀹氫骇鍝?   *
   * @param productKey 浜у搧Key
   * @return true-鏀寔锛宖alse-涓嶆敮鎸?   */
  boolean supportsProduct(String productKey);

  /**
   * 妫€鏌ユ湇鍔℃槸鍚﹀彲鐢?   *
   * @return true-鍙敤锛宖alse-涓嶅彲鐢?   */
  boolean isServiceAvailable();

  // ==================== 璁惧绔笂鎶ユ帴鍙?====================

  /**
   * 澶勭悊璁惧涓婃姤鐨勫浐浠朵俊鎭?   *
   * @param reportData 鍥轰欢涓婃姤鏁版嵁
   * @return 澶勭悊缁撴灉
   */
  OtaServiceResult handleFirmwareReport(Map<String, Object> reportData);

  /**
   * 澶勭悊璁惧涓婃姤鐨勫崌绾ц繘搴?   *
   * @param progressData 杩涘害涓婃姤鏁版嵁
   * @return 澶勭悊缁撴灉
   */
  OtaServiceResult handleUpgradeProgress(Map<String, Object> progressData);

  /**
   * 澶勭悊璁惧涓婃姤鐨勫崌绾х粨鏋?   *
   * @param resultData 缁撴灉涓婃姤鏁版嵁
   * @return 澶勭悊缁撴灉
   */
  OtaServiceResult handleUpgradeResult(Map<String, Object> resultData);

  // ==================== 骞冲彴绔笅鍙戞帴鍙?====================

  /**
   * 涓嬪彂鍥轰欢鍗囩骇鎸囦护
   *
   * @param updateData 鍗囩骇鏁版嵁
   * @return 涓嬪彂缁撴灉
   */
  OtaServiceResult sendUpgradeCommand(Map<String, Object> updateData);

  /**
   * 鍙栨秷鍥轰欢鍗囩骇
   *
   * @param productKey 浜у搧Key
   * @param deviceId 璁惧ID
   * @param taskId 鍗囩骇浠诲姟ID
   * @return 鍙栨秷缁撴灉
   */
  OtaServiceResult cancelUpgrade(String productKey, String deviceId, String taskId);

  /**
   * 鏌ヨ鍗囩骇鐘舵€?   *
   * @param productKey 浜у搧Key
   * @param deviceId 璁惧ID
   * @param taskId 鍗囩骇浠诲姟ID
   * @return 鍗囩骇鐘舵€佹暟鎹?   */
  Map<String, Object> queryUpgradeStatus(String productKey, String deviceId, String taskId);

  // ==================== 鍥轰欢鍖呯鐞嗘帴鍙?====================

  /**
   * 鑾峰彇鍙敤鐨勫浐浠跺寘鍒楄〃
   *
   * @param productKey 浜у搧Key
   * @return 鍥轰欢鍖呭垪琛?   */
  List<Map<String, Object>> getAvailablePackages(String productKey);

  /**
   * 鑾峰彇鎸囧畾鐗堟湰鐨勫浐浠跺寘淇℃伅
   *
   * @param productKey 浜у搧Key
   * @param packageVersion 鍥轰欢鍖呯増鏈?   * @return 鍥轰欢鍖呬俊鎭?   */
  Map<String, Object> getPackageInfo(String productKey, String packageVersion);

  /**
   * 楠岃瘉鍥轰欢鍖?   *
   * @param packageInfo 鍥轰欢鍖呬俊鎭?   * @return 楠岃瘉缁撴灉
   */
  boolean validatePackage(Map<String, Object> packageInfo);

  // ==================== 缁熻鍜岀洃鎺ф帴鍙?====================

  /**
   * 鑾峰彇OTA缁熻淇℃伅
   *
   * @param productKey 浜у搧Key锛堝彲閫夛紝涓簄ull鏃惰繑鍥炲叏灞€缁熻锛?   * @return 缁熻淇℃伅
   */
  OtaStatistics getStatistics(String productKey);

  /**
   * 鑾峰彇娲昏穬鍗囩骇浠诲姟鏁伴噺
   *
   * @param productKey 浜у搧Key锛堝彲閫夛級
   * @return 娲昏穬浠诲姟鏁伴噺
   */
  int getActiveUpgradeCount(String productKey);

  /**
   * 鑾峰彇鍗囩骇鎴愬姛鐜?   *
   * @param productKey 浜у搧Key锛堝彲閫夛級
   * @return 鎴愬姛鐜囷紙0.0-1.0锛?   */
  double getUpgradeSuccessRate(String productKey);

  // ==================== 鍐呴儴鏋氫妇鍜岀被 ====================

  /** OTA鏈嶅姟缁撴灉 */
  enum OtaServiceResult {
    SUCCESS("鎴愬姛"),
    FAILED("澶辫触"),
    DEVICE_OFFLINE("璁惧绂荤嚎"),
    PACKAGE_NOT_FOUND("鍥轰欢鍖呬笉瀛樺湪"),
    VERSION_CONFLICT("鐗堟湰鍐茬獊"),
    INSUFFICIENT_SPACE("瀛樺偍绌洪棿涓嶈冻"),
    NETWORK_ERROR("缃戠粶閿欒"),
    PROTOCOL_ERROR("鍗忚閿欒"),
    UNSUPPORTED_OPERATION("涓嶆敮鎸佺殑鎿嶄綔");

    private final String description;

    OtaServiceResult(String description) {
      this.description = description;
    }

    public String getDescription() {
      return description;
    }
  }

  /** OTA缁熻淇℃伅 */
  class OtaStatistics {

    private long totalUpgrades; // 鎬诲崌绾ф鏁?    private long successfulUpgrades; // 鎴愬姛鍗囩骇娆℃暟
    private long failedUpgrades; // 澶辫触鍗囩骇娆℃暟
    private long activeUpgrades; // 娲昏穬鍗囩骇鏁?    private double averageUpgradeTime; // 骞冲潎鍗囩骇鏃堕棿锛堝垎閽燂級
    private String lastUpgradeTime; // 鏈€鍚庡崌绾ф椂闂?
    // Constructors
    public OtaStatistics() {}

    public OtaStatistics(
        long totalUpgrades,
        long successfulUpgrades,
        long failedUpgrades,
        long activeUpgrades,
        double averageUpgradeTime,
        String lastUpgradeTime) {
      this.totalUpgrades = totalUpgrades;
      this.successfulUpgrades = successfulUpgrades;
      this.failedUpgrades = failedUpgrades;
      this.activeUpgrades = activeUpgrades;
      this.averageUpgradeTime = averageUpgradeTime;
      this.lastUpgradeTime = lastUpgradeTime;
    }

    // Getters and Setters
    public long getTotalUpgrades() {
      return totalUpgrades;
    }

    public void setTotalUpgrades(long totalUpgrades) {
      this.totalUpgrades = totalUpgrades;
    }

    public long getSuccessfulUpgrades() {
      return successfulUpgrades;
    }

    public void setSuccessfulUpgrades(long successfulUpgrades) {
      this.successfulUpgrades = successfulUpgrades;
    }

    public long getFailedUpgrades() {
      return failedUpgrades;
    }

    public void setFailedUpgrades(long failedUpgrades) {
      this.failedUpgrades = failedUpgrades;
    }

    public long getActiveUpgrades() {
      return activeUpgrades;
    }

    public void setActiveUpgrades(long activeUpgrades) {
      this.activeUpgrades = activeUpgrades;
    }

    public double getAverageUpgradeTime() {
      return averageUpgradeTime;
    }

    public void setAverageUpgradeTime(double averageUpgradeTime) {
      this.averageUpgradeTime = averageUpgradeTime;
    }

    public String getLastUpgradeTime() {
      return lastUpgradeTime;
    }

    public void setLastUpgradeTime(String lastUpgradeTime) {
      this.lastUpgradeTime = lastUpgradeTime;
    }

    public double getSuccessRate() {
      return totalUpgrades > 0 ? (double) successfulUpgrades / totalUpgrades : 0.0;
    }

    @Override
    public String toString() {
      return String.format(
          "OtaStatistics{total=%d, success=%d, failed=%d, active=%d, avgTime=%.2fmin, successRate=%.2f%%}",
          totalUpgrades,
          successfulUpgrades,
          failedUpgrades,
          activeUpgrades,
          averageUpgradeTime,
          getSuccessRate() * 100);
    }
  }
}

