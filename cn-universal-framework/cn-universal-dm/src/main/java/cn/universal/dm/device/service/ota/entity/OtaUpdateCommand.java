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
 * OTA鍗囩骇鍛戒护瀹炰綋
 *
 * <p>鐢ㄤ簬灏佽骞冲彴鍚戣澶囦笅鍙戠殑鍥轰欢鍗囩骇鍛戒护
 *
 * @author gitee.com/LiexIoT
 * @version 1.0
 * @since 2025/1/20
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OtaUpdateCommand {

  /** 浜у搧Key */
  private String productKey;

  /** 璁惧ID */
  private String deviceId;

  /** 鍗囩骇浠诲姟ID */
  private String taskId;

  /** 鍛戒护绫诲瀷 */
  private CommandType commandType;

  /** 鍥轰欢淇℃伅 */
  private FirmwareInfo firmwareInfo;

  /** 鍗囩骇閰嶇疆 */
  private UpgradeConfig upgradeConfig;

  /** 閲嶈瘯绛栫暐 */
  private RetryStrategy retryStrategy;

  /** 楠岃瘉閰嶇疆 */
  private VerificationConfig verificationConfig;

  /** 鎵╁睍鍙傛暟 */
  private Map<String, Object> extraParams;

  /** 鍛戒护鍙戦€佹椂闂?*/
  @Builder.Default private LocalDateTime commandTime = LocalDateTime.now();

  /** 鍛戒护浼樺厛绾э紙1-10锛屾暟瀛楄秺澶т紭鍏堢骇瓒婇珮锛?*/
  @Builder.Default private Integer priority = 5;

  /** 鍗忚绫诲瀷 */
  private String protocol;

  /** 鍛戒护绫诲瀷鏋氫妇 */
  public enum CommandType {
    /** 寮€濮嬪崌绾?*/
    START_UPGRADE("寮€濮嬪崌绾?),

    /** 鏆傚仠鍗囩骇 */
    PAUSE_UPGRADE("鏆傚仠鍗囩骇"),

    /** 鎭㈠鍗囩骇 */
    RESUME_UPGRADE("鎭㈠鍗囩骇"),

    /** 鍙栨秷鍗囩骇 */
    CANCEL_UPGRADE("鍙栨秷鍗囩骇"),

    /** 閲嶆柊寮€濮嬪崌绾?*/
    RESTART_UPGRADE("閲嶆柊寮€濮嬪崌绾?),

    /** 鏌ヨ鍗囩骇鐘舵€?*/
    QUERY_STATUS("鏌ヨ鍗囩骇鐘舵€?);

    private final String description;

    CommandType(String description) {
      this.description = description;
    }

    public String getDescription() {
      return description;
    }
  }

  /** 鍥轰欢淇℃伅 */
  @Data
  @Builder
  @NoArgsConstructor
  @AllArgsConstructor
  public static class FirmwareInfo {

    /** 鍥轰欢鍚嶇О */
    private String firmwareName;

    /** 鍥轰欢鐗堟湰 */
    private String firmwareVersion;

    /** 鍥轰欢绫诲瀷 */
    private String firmwareType;

    /** 鍥轰欢涓嬭浇URL */
    private String downloadUrl;

    /** 鍥轰欢澶у皬锛堝瓧鑺傦級 */
    private Long fileSize;

    /** 鏂囦欢鏍￠獙鍜岋紙MD5/SHA256绛夛級 */
    private String checksum;

    /** 鏍￠獙鍜岀畻娉?*/
    private String checksumAlgorithm;

    /** 鍥轰欢鎻忚堪 */
    private String description;

    /** 鏈€浣庣‖浠剁増鏈姹?*/
    private String minHardwareVersion;

    /** 鏈€楂樼‖浠剁増鏈姹?*/
    private String maxHardwareVersion;

    /** 鍙戝竷鏃堕棿 */
    private LocalDateTime releaseTime;

    /** 鏇存柊鍐呭 */
    private String changeLog;

    /** 鏄惁寮哄埗鍗囩骇 */
    @Builder.Default private Boolean forcedUpgrade = false;

    /** 鍥轰欢鏍囩 */
    private Map<String, String> tags;
  }

  /** 鍗囩骇閰嶇疆 */
  @Data
  @Builder
  @NoArgsConstructor
  @AllArgsConstructor
  public static class UpgradeConfig {

    /** 鍗囩骇妯″紡 */
    @Builder.Default private UpgradeMode upgradeMode = UpgradeMode.NORMAL;

    /** 瓒呮椂鏃堕棿锛堢锛?*/
    @Builder.Default private Integer timeoutSeconds = 3600;

    /** 鍗囩骇绐楀彛寮€濮嬫椂闂达紙24灏忔椂鍒讹紝濡傦細20:00锛?*/
    private String upgradeWindowStart;

    /** 鍗囩骇绐楀彛缁撴潫鏃堕棿锛?4灏忔椂鍒讹紝濡傦細06:00锛?*/
    private String upgradeWindowEnd;

    /** 鏄惁鍦ㄤ綆鐢甸噺鏃跺崌绾?*/
    @Builder.Default private Boolean allowLowBattery = false;

    /** 鏈€浣庣數閲忚姹傦紙鐧惧垎姣旓級 */
    @Builder.Default private Integer minBatteryLevel = 20;

    /** 鏄惁闇€瑕乄iFi */
    @Builder.Default private Boolean requireWifi = false;

    /** 鏄惁鍦ㄥ厖鐢垫椂鍗囩骇 */
    @Builder.Default private Boolean requireCharging = false;

    /** 涓嬭浇鍒嗗潡澶у皬锛堝瓧鑺傦級 */
    @Builder.Default private Integer chunkSize = 4096;

    /** 涓嬭浇骞跺彂鏁?*/
    @Builder.Default private Integer maxConcurrent = 1;

    /** 鏄惁鑷姩閲嶅惎 */
    @Builder.Default private Boolean autoReboot = true;

    /** 閲嶅惎寤惰繜锛堢锛?*/
    @Builder.Default private Integer rebootDelaySeconds = 10;

    /** 澶囦唤褰撳墠鍥轰欢 */
    @Builder.Default private Boolean backupCurrent = true;
  }

  /** 鍗囩骇妯″紡鏋氫妇 */
  public enum UpgradeMode {
    /** 鏅€氭ā寮忥紙涓嬭浇瀹屾垚鍚庡崌绾э級 */
    NORMAL("鏅€氭ā寮?),

    /** 澧為噺妯″紡锛堝樊鍒嗗崌绾э級 */
    INCREMENTAL("澧為噺妯″紡"),

    /** 娴佸紡妯″紡锛堣竟涓嬭浇杈瑰崌绾э級 */
    STREAMING("娴佸紡妯″紡");

    private final String description;

    UpgradeMode(String description) {
      this.description = description;
    }

    public String getDescription() {
      return description;
    }
  }

  /** 閲嶈瘯绛栫暐 */
  @Data
  @Builder
  @NoArgsConstructor
  @AllArgsConstructor
  public static class RetryStrategy {

    /** 鏈€澶ч噸璇曟鏁?*/
    @Builder.Default private Integer maxRetries = 3;

    /** 閲嶈瘯闂撮殧锛堢锛?*/
    @Builder.Default private Integer retryIntervalSeconds = 60;

    /** 閲嶈瘯闂撮殧澧為暱鍥犲瓙 */
    @Builder.Default private Double backoffMultiplier = 2.0;

    /** 鏈€澶ч噸璇曢棿闅旓紙绉掞級 */
    @Builder.Default private Integer maxRetryIntervalSeconds = 3600;

    /** 澶辫触绫诲瀷閲嶈瘯绛栫暐 */
    private Map<String, Integer> failureTypeRetries;

    /** 鏄惁鍦ㄧ綉缁滈敊璇椂閲嶈瘯 */
    @Builder.Default private Boolean retryOnNetworkError = true;

    /** 鏄惁鍦ㄦ牎楠屽け璐ユ椂閲嶈瘯 */
    @Builder.Default private Boolean retryOnVerificationError = false;

    /** 鏄惁鍦ㄥ瓨鍌ㄧ┖闂翠笉瓒虫椂閲嶈瘯 */
    @Builder.Default private Boolean retryOnStorageError = false;
  }

  /** 楠岃瘉閰嶇疆 */
  @Data
  @Builder
  @NoArgsConstructor
  @AllArgsConstructor
  public static class VerificationConfig {

    /** 鏄惁楠岃瘉鏁板瓧绛惧悕 */
    @Builder.Default private Boolean verifySignature = true;

    /** 鍏挜淇℃伅 */
    private String publicKey;

    /** 绛惧悕绠楁硶 */
    @Builder.Default private String signatureAlgorithm = "SHA256withRSA";

    /** 鏄惁楠岃瘉璇佷功閾?*/
    @Builder.Default private Boolean verifyCertificateChain = false;

    /** 璇佷功棰佸彂鏈烘瀯 */
    private String certificateAuthority;

    /** 楠岃瘉瓒呮椂鏃堕棿锛堢锛?*/
    @Builder.Default private Integer verificationTimeoutSeconds = 300;

    /** 涓ユ牸妯″紡锛堥獙璇佸け璐ユ椂鍋滄鍗囩骇锛?*/
    @Builder.Default private Boolean strictMode = true;
  }

  /** 鑾峰彇璁惧鍞竴鏍囪瘑 */
  public String getDeviceUniqueId() {
    return productKey + ":" + deviceId;
  }

  /** 鏄惁涓哄紑濮嬪崌绾у懡浠?*/
  public boolean isStartUpgradeCommand() {
    return commandType == CommandType.START_UPGRADE || commandType == CommandType.RESTART_UPGRADE;
  }

  /** 鏄惁涓烘帶鍒剁被鍛戒护锛堟殏鍋溿€佹仮澶嶃€佸彇娑堬級 */
  public boolean isControlCommand() {
    return commandType == CommandType.PAUSE_UPGRADE
        || commandType == CommandType.RESUME_UPGRADE
        || commandType == CommandType.CANCEL_UPGRADE;
  }

  /** 鏄惁涓烘煡璇㈠懡浠?*/
  public boolean isQueryCommand() {
    return commandType == CommandType.QUERY_STATUS;
  }

  /** 鑾峰彇鍗囩骇瓒呮椂鏃堕棿鎴?*/
  public LocalDateTime getUpgradeTimeoutTime() {
    if (upgradeConfig == null || upgradeConfig.getTimeoutSeconds() == null) {
      return commandTime.plusHours(1); // 榛樿1灏忔椂瓒呮椂
    }
    return commandTime.plusSeconds(upgradeConfig.getTimeoutSeconds());
  }

  /** 妫€鏌ユ槸鍚﹀湪鍗囩骇绐楀彛鍐?*/
  public boolean isInUpgradeWindow() {
    if (upgradeConfig == null
        || upgradeConfig.getUpgradeWindowStart() == null
        || upgradeConfig.getUpgradeWindowEnd() == null) {
      return true; // 鏃犳椂闂寸獥鍙ｉ檺鍒?    }

    // 绠€鍖栧疄鐜帮紝瀹為檯搴旇鏍规嵁鏃跺尯鍜屽叿浣撴椂闂村垽鏂?    return true;
  }

  /** 璁＄畻涓嬩竴娆￠噸璇曟椂闂?*/
  public LocalDateTime getNextRetryTime(int currentRetryCount) {
    if (retryStrategy == null) {
      return commandTime.plusMinutes(1);
    }

    int intervalSeconds = retryStrategy.getRetryIntervalSeconds();
    for (int i = 0; i < currentRetryCount; i++) {
      intervalSeconds = (int) (intervalSeconds * retryStrategy.getBackoffMultiplier());
      if (intervalSeconds > retryStrategy.getMaxRetryIntervalSeconds()) {
        intervalSeconds = retryStrategy.getMaxRetryIntervalSeconds();
        break;
      }
    }

    return LocalDateTime.now().plusSeconds(intervalSeconds);
  }

  @Override
  public String toString() {
    return String.format(
        "OtaUpdateCommand{device=%s, task=%s, type=%s, version=%s, priority=%d}",
        getDeviceUniqueId(),
        taskId,
        commandType,
        firmwareInfo != null ? firmwareInfo.getFirmwareVersion() : "unknown",
        priority);
  }
}

