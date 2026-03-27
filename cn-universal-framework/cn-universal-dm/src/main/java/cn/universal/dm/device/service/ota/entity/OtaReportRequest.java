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

package cn.universal.dm.device.service.ota.entity;

import java.time.LocalDateTime;
import java.util.Map;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * OTA涓婃姤璇锋眰瀹炰綋
 *
 * <p>鐢ㄤ簬灏佽璁惧鍚戝钩鍙颁笂鎶ョ殑鍥轰欢淇℃伅銆佸崌绾ц繘搴︺€佸崌绾х粨鏋滅瓑鏁版嵁
 *
 * @author gitee.com/LiexIoT
 * @version 1.0
 * @since 2025/1/20
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OtaReportRequest {

  /** 浜у搧Key */
  private String productKey;

  /** 璁惧ID */
  private String deviceId;

  /** 鎶ュ憡绫诲瀷 */
  private ReportType reportType;

  /** 褰撳墠鍥轰欢鐗堟湰 */
  private String currentVersion;

  /** 纭欢鐗堟湰 */
  private String hardwareVersion;

  /** 鍥轰欢绫诲瀷 */
  private String firmwareType;

  /** 鍥轰欢鏍￠獙鍜?*/
  private String checksum;

  /** 鍥轰欢澶у皬 */
  private Long fileSize;

  /** 鍗囩骇浠诲姟ID */
  private String taskId;

  /** 鐩爣鐗堟湰锛堝崌绾ф椂锛?*/
  private String targetVersion;

  /** 鍗囩骇杩涘害锛?-100锛?*/
  private Integer progress;

  /** 鍗囩骇鐘舵€?*/
  private UpgradeStatus upgradeStatus;

  /** 閿欒浠ｇ爜锛堝け璐ユ椂锛?*/
  private String errorCode;

  /** 閿欒娑堟伅锛堝け璐ユ椂锛?*/
  private String errorMessage;

  /** 璁惧鐘舵€佷俊鎭?*/
  private DeviceStatus deviceStatus;

  /** 鎵╁睍灞炴€?*/
  private Map<String, Object> properties;

  /** 涓婃姤鏃堕棿 */
  @Builder.Default private LocalDateTime reportTime = LocalDateTime.now();

  /** 鍗忚绫诲瀷 */
  private String protocol;

  /** 鎶ュ憡绫诲瀷鏋氫妇 */
  public enum ReportType {
    /** 鍥轰欢淇℃伅涓婃姤 */
    FIRMWARE_INFO("鍥轰欢淇℃伅涓婃姤"),

    /** 鍗囩骇杩涘害涓婃姤 */
    UPGRADE_PROGRESS("鍗囩骇杩涘害涓婃姤"),

    /** 鍗囩骇缁撴灉涓婃姤 */
    UPGRADE_RESULT("鍗囩骇缁撴灉涓婃姤");

    private final String description;

    ReportType(String description) {
      this.description = description;
    }

    public String getDescription() {
      return description;
    }
  }

  /** 鍗囩骇鐘舵€佹灇涓?*/
  public enum UpgradeStatus {
    /** 绌洪棽鐘舵€?*/
    IDLE("绌洪棽"),

    /** 涓嬭浇涓?*/
    DOWNLOADING("涓嬭浇涓?),

    /** 鏍￠獙涓?*/
    VERIFYING("鏍￠獙涓?),

    /** 瀹夎涓?*/
    INSTALLING("瀹夎涓?),

    /** 閲嶅惎涓?*/
    REBOOTING("閲嶅惎涓?),

    /** 鍗囩骇鎴愬姛 */
    SUCCESS("鍗囩骇鎴愬姛"),

    /** 鍗囩骇澶辫触 */
    FAILED("鍗囩骇澶辫触");

    private final String description;

    UpgradeStatus(String description) {
      this.description = description;
    }

    public String getDescription() {
      return description;
    }
  }

  /** 璁惧鐘舵€佷俊鎭?*/
  @Data
  @Builder
  @NoArgsConstructor
  @AllArgsConstructor
  public static class DeviceStatus {

    /** 鐢垫睜鐢甸噺锛堢櫨鍒嗘瘮锛?*/
    private Integer batteryLevel;

    /** 淇″彿寮哄害 */
    private Integer signalStrength;

    /** 鍙敤瀛樺偍绌洪棿锛堝瓧鑺傦級 */
    private Long freeSpace;

    /** CPU浣跨敤鐜囷紙鐧惧垎姣旓級 */
    private Integer cpuUsage;

    /** 鍐呭瓨浣跨敤鐜囷紙鐧惧垎姣旓級 */
    private Integer memoryUsage;

    /** 璁惧娓╁害锛堟憚姘忓害锛?*/
    private Double temperature;

    /** 缃戠粶绫诲瀷 */
    private String networkType;

    /** 鏄惁鍦ㄥ厖鐢?*/
    private Boolean isCharging;
  }

  /** 鑾峰彇璁惧鍞竴鏍囪瘑 */
  public String getDeviceUniqueId() {
    return productKey + ":" + deviceId;
  }

  /** 妫€鏌ユ槸鍚︿负鍗囩骇鐩稿叧鐨勪笂鎶?*/
  public boolean isUpgradeRelated() {
    return reportType == ReportType.UPGRADE_PROGRESS || reportType == ReportType.UPGRADE_RESULT;
  }

  /** 妫€鏌ュ崌绾ф槸鍚︽垚鍔?*/
  public boolean isUpgradeSuccessful() {
    return upgradeStatus == UpgradeStatus.SUCCESS;
  }

  /** 妫€鏌ュ崌绾ф槸鍚﹀け璐?*/
  public boolean isUpgradeFailed() {
    return upgradeStatus == UpgradeStatus.FAILED;
  }

  /** 妫€鏌ュ崌绾ф槸鍚﹁繘琛屼腑 */
  public boolean isUpgradeInProgress() {
    return upgradeStatus == UpgradeStatus.DOWNLOADING
        || upgradeStatus == UpgradeStatus.VERIFYING
        || upgradeStatus == UpgradeStatus.INSTALLING
        || upgradeStatus == UpgradeStatus.REBOOTING;
  }

  /** 鑾峰彇璁惧鍋ュ悍鐘舵€佽瘎鍒嗭紙0-100锛?*/
  public int getDeviceHealthScore() {
    if (deviceStatus == null) {
      return 50; // 榛樿涓瓑鍋ュ悍鐘舵€?    }

    int score = 100;

    // 鐢垫睜鐢甸噺褰卞搷
    if (deviceStatus.getBatteryLevel() != null) {
      if (deviceStatus.getBatteryLevel() < 20) {
        score -= 30;
      } else if (deviceStatus.getBatteryLevel() < 50) {
        score -= 10;
      }
    }

    // 瀛樺偍绌洪棿褰卞搷
    if (deviceStatus.getFreeSpace() != null) {
      if (deviceStatus.getFreeSpace() < 100 * 1024 * 1024) { // 灏戜簬100MB
        score -= 20;
      }
    }

    // CPU鍜屽唴瀛樹娇鐢ㄧ巼褰卞搷
    if (deviceStatus.getCpuUsage() != null && deviceStatus.getCpuUsage() > 80) {
      score -= 10;
    }
    if (deviceStatus.getMemoryUsage() != null && deviceStatus.getMemoryUsage() > 80) {
      score -= 10;
    }

    // 娓╁害褰卞搷
    if (deviceStatus.getTemperature() != null) {
      if (deviceStatus.getTemperature() > 70) {
        score -= 15;
      } else if (deviceStatus.getTemperature() > 60) {
        score -= 5;
      }
    }

    return Math.max(0, Math.min(100, score));
  }

  @Override
  public String toString() {
    return String.format(
        "OtaReportRequest{device=%s, type=%s, version=%s, status=%s, progress=%d%%}",
        getDeviceUniqueId(),
        reportType,
        currentVersion,
        upgradeStatus,
        progress != null ? progress : 0);
  }
}

