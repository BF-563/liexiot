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

package cn.universal.mqtt.protocol.ota;

import cn.universal.dm.device.service.ota.api.OtaService;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * MQTT鍗忚OTA鏈嶅姟瀹炵幇
 *
 * <p>鍩轰簬MQTT鍗忚瀹炵幇鐨凮TA锛圤ver-The-Air锛夊崌绾ф湇鍔? *
 * @author gitee.com/LiexIoT
 * @version 1.0
 * @since 2025/1/20
 */
@Slf4j(topic = "mqtt")
@Service("mqttOtaService")
@RequiredArgsConstructor
public class MqttOtaServiceImpl implements OtaService {

  /** 瀛樺偍璁惧OTA鐘舵€?*/
  private final Map<String, Map<String, Object>> deviceOtaStatus = new ConcurrentHashMap<>();

  /** 瀛樺偍鍥轰欢鍖呬俊鎭?*/
  private final Map<String, Map<String, Object>> firmwareRepository = new ConcurrentHashMap<>();

  /** 浠诲姟ID鐢熸垚鍣?*/
  private final AtomicLong taskIdGenerator = new AtomicLong(System.currentTimeMillis());

  /** 缁熻淇℃伅 */
  private final Map<String, OtaStatistics> statisticsMap = new ConcurrentHashMap<>();

  @Override
  public String getServiceType() {
    return "MQTT";
  }

  @Override
  public String getServiceDescription() {
    return "鍩轰簬MQTT鍗忚鐨凮TA鍗囩骇鏈嶅姟锛屾敮鎸佽澶囧浐浠惰繙绋嬪崌绾?;
  }

  @Override
  public boolean supportsProduct(String productKey) {
    // MQTT OTA鏈嶅姟鏀寔鎵€鏈変骇鍝?    return productKey != null && !productKey.trim().isEmpty();
  }

  @Override
  public boolean isServiceAvailable() {
    // 绠€鍖栧疄鐜帮紝瀹為檯搴旇妫€鏌QTT鏈嶅姟鐘舵€?    return true;
  }

  @Override
  public OtaServiceResult handleFirmwareReport(Map<String, Object> reportData) {
    try {
      log.info("澶勭悊璁惧鍥轰欢淇℃伅涓婃姤: {}", reportData);

      String productKey = (String) reportData.get("productKey");
      String deviceId = (String) reportData.get("deviceId");
      String currentVersion = (String) reportData.get("currentVersion");

      if (productKey == null || deviceId == null) {
        log.warn("璁惧淇℃伅涓嶅畬鏁? productKey={}, deviceId={}", productKey, deviceId);
        return OtaServiceResult.PROTOCOL_ERROR;
      }

      // 鏇存柊璁惧鐘舵€?      String deviceKey = productKey + ":" + deviceId;
      Map<String, Object> status =
          deviceOtaStatus.computeIfAbsent(deviceKey, k -> new ConcurrentHashMap<>());
      status.put("productKey", productKey);
      status.put("deviceId", deviceId);
      status.put("currentVersion", currentVersion);
      status.put("lastReportTime", LocalDateTime.now());
      status.put("reportType", "FIRMWARE_INFO");

      // 鏇存柊缁熻淇℃伅
      updateStatistics(productKey, "firmwareReports", 1);

      return OtaServiceResult.SUCCESS;
    } catch (Exception e) {
      log.error("澶勭悊鍥轰欢淇℃伅涓婃姤澶辫触", e);
      return OtaServiceResult.PROTOCOL_ERROR;
    }
  }

  @Override
  public OtaServiceResult handleUpgradeProgress(Map<String, Object> progressData) {
    try {
      log.info("澶勭悊璁惧鍗囩骇杩涘害涓婃姤: {}", progressData);

      String productKey = (String) progressData.get("productKey");
      String deviceId = (String) progressData.get("deviceId");
      String taskId = (String) progressData.get("taskId");
      Integer progress = (Integer) progressData.get("progress");

      if (productKey == null || deviceId == null || taskId == null) {
        log.warn("杩涘害涓婃姤淇℃伅涓嶅畬鏁?);
        return OtaServiceResult.PROTOCOL_ERROR;
      }

      // 鏇存柊璁惧鐘舵€?      String deviceKey = productKey + ":" + deviceId;
      Map<String, Object> status =
          deviceOtaStatus.computeIfAbsent(deviceKey, k -> new ConcurrentHashMap<>());
      status.put("currentTaskId", taskId);
      status.put("progress", progress);
      status.put("lastProgressTime", LocalDateTime.now());
      status.put("upgradeStatus", "IN_PROGRESS");

      // 鏇存柊缁熻淇℃伅
      updateStatistics(productKey, "progressReports", 1);

      return OtaServiceResult.SUCCESS;
    } catch (Exception e) {
      log.error("澶勭悊鍗囩骇杩涘害涓婃姤澶辫触", e);
      return OtaServiceResult.PROTOCOL_ERROR;
    }
  }

  @Override
  public OtaServiceResult handleUpgradeResult(Map<String, Object> resultData) {
    try {
      log.info("澶勭悊璁惧鍗囩骇缁撴灉涓婃姤: {}", resultData);

      String productKey = (String) resultData.get("productKey");
      String deviceId = (String) resultData.get("deviceId");
      String taskId = (String) resultData.get("taskId");
      String upgradeStatus = (String) resultData.get("upgradeStatus");
      String targetVersion = (String) resultData.get("targetVersion");

      if (productKey == null || deviceId == null || taskId == null || upgradeStatus == null) {
        log.warn("鍗囩骇缁撴灉淇℃伅涓嶅畬鏁?);
        return OtaServiceResult.PROTOCOL_ERROR;
      }

      // 鏇存柊璁惧鐘舵€?      String deviceKey = productKey + ":" + deviceId;
      Map<String, Object> status =
          deviceOtaStatus.computeIfAbsent(deviceKey, k -> new ConcurrentHashMap<>());
      status.put("currentTaskId", taskId);
      status.put("upgradeStatus", upgradeStatus);
      status.put("lastResultTime", LocalDateTime.now());

      if ("SUCCESS".equals(upgradeStatus) && targetVersion != null) {
        status.put("currentVersion", targetVersion);
        status.put("lastSuccessfulUpgrade", LocalDateTime.now());
        updateStatistics(productKey, "successfulUpgrades", 1);
      } else if ("FAILED".equals(upgradeStatus)) {
        status.put("lastFailedUpgrade", LocalDateTime.now());
        status.put("lastErrorCode", resultData.get("errorCode"));
        status.put("lastErrorMessage", resultData.get("errorMessage"));
        updateStatistics(productKey, "failedUpgrades", 1);
      }

      // 鏇存柊缁熻淇℃伅
      updateStatistics(productKey, "resultReports", 1);

      return OtaServiceResult.SUCCESS;
    } catch (Exception e) {
      log.error("澶勭悊鍗囩骇缁撴灉涓婃姤澶辫触", e);
      return OtaServiceResult.PROTOCOL_ERROR;
    }
  }

  @Override
  public OtaServiceResult sendUpgradeCommand(Map<String, Object> updateData) {
    try {
      log.info("鍙戦€丱TA鍗囩骇鍛戒护: {}", updateData);

      String productKey = (String) updateData.get("productKey");
      String deviceId = (String) updateData.get("deviceId");
      String targetVersion = (String) updateData.get("targetVersion");

      if (productKey == null || deviceId == null || targetVersion == null) {
        log.warn("鍗囩骇鍛戒护淇℃伅涓嶅畬鏁?);
        return OtaServiceResult.PROTOCOL_ERROR;
      }

      // 鐢熸垚浠诲姟ID
      String taskId = generateTaskId();
      updateData.put("taskId", taskId);
      updateData.put("commandTime", LocalDateTime.now());

      // 妫€鏌ヨ澶囨槸鍚﹀湪绾匡紙绠€鍖栧疄鐜帮級
      String deviceKey = productKey + ":" + deviceId;
      Map<String, Object> status = deviceOtaStatus.get(deviceKey);
      if (status == null) {
        log.warn("璁惧鐘舵€佹湭鐭ワ紝鍙兘绂荤嚎: {}", deviceKey);
        return OtaServiceResult.DEVICE_OFFLINE;
      }

      // 鏋勫缓MQTT涓婚锛堢畝鍖栧疄鐜帮級
      String topic = String.format("$ota/update/%s/%s", productKey, deviceId);

      // 妯℃嫙MQTT娑堟伅鍙戦€侊紙瀹為檯搴旇璋冪敤MQTT瀹㈡埛绔級
      log.info("鍙戦€丮QTT鍗囩骇鍛戒护鍒颁富棰? {}, 娑堟伅: {}", topic, updateData);

      // 鏇存柊璁惧鐘舵€?      status.put("currentTaskId", taskId);
      status.put("targetVersion", targetVersion);
      status.put("upgradeStatus", "COMMAND_SENT");
      status.put("lastCommandTime", LocalDateTime.now());

      // 鏇存柊缁熻淇℃伅
      updateStatistics(productKey, "commandsSent", 1);
      updateStatistics(productKey, "activeUpgrades", 1);

      return OtaServiceResult.SUCCESS;
    } catch (Exception e) {
      log.error("鍙戦€佸崌绾у懡浠ゅけ璐?, e);
      return OtaServiceResult.NETWORK_ERROR;
    }
  }

  @Override
  public OtaServiceResult cancelUpgrade(String productKey, String deviceId, String taskId) {
    try {
      log.info("鍙栨秷OTA鍗囩骇: productKey={}, deviceId={}, taskId={}", productKey, deviceId, taskId);

      String deviceKey = productKey + ":" + deviceId;
      Map<String, Object> status = deviceOtaStatus.get(deviceKey);

      if (status == null) {
        return OtaServiceResult.DEVICE_OFFLINE;
      }

      String currentTaskId = (String) status.get("currentTaskId");
      if (!taskId.equals(currentTaskId)) {
        log.warn("浠诲姟ID涓嶅尮閰? 褰撳墠浠诲姟={}, 瑕佸彇娑堢殑浠诲姟={}", currentTaskId, taskId);
        return OtaServiceResult.VERSION_CONFLICT;
      }

      // 鏋勫缓鍙栨秷鍛戒护
      Map<String, Object> cancelCommand = new HashMap<>();
      cancelCommand.put("taskId", taskId);
      cancelCommand.put("commandType", "CANCEL_UPGRADE");
      cancelCommand.put("timestamp", System.currentTimeMillis());

      // 鏋勫缓MQTT涓婚
      String topic = String.format("$ota/update/%s/%s", productKey, deviceId);

      // 妯℃嫙鍙戦€佸彇娑堝懡浠?      log.info("鍙戦€丮QTT鍙栨秷鍛戒护鍒颁富棰? {}, 娑堟伅: {}", topic, cancelCommand);

      // 鏇存柊璁惧鐘舵€?      status.put("upgradeStatus", "CANCELLED");
      status.put("lastCancelTime", LocalDateTime.now());

      // 鏇存柊缁熻淇℃伅
      updateStatistics(productKey, "cancelledUpgrades", 1);
      updateStatistics(productKey, "activeUpgrades", -1);

      return OtaServiceResult.SUCCESS;
    } catch (Exception e) {
      log.error("鍙栨秷鍗囩骇澶辫触", e);
      return OtaServiceResult.NETWORK_ERROR;
    }
  }

  @Override
  public Map<String, Object> queryUpgradeStatus(String productKey, String deviceId, String taskId) {
    Map<String, Object> result = new HashMap<>();

    try {
      String deviceKey = productKey + ":" + deviceId;
      Map<String, Object> status = deviceOtaStatus.get(deviceKey);

      if (status == null) {
        result.put("success", false);
        result.put("message", "璁惧鐘舵€佷笉瀛樺湪");
        return result;
      }

      String currentTaskId = (String) status.get("currentTaskId");
      if (taskId != null && !taskId.equals(currentTaskId)) {
        result.put("success", false);
        result.put("message", "浠诲姟ID涓嶅尮閰?);
        return result;
      }

      result.put("success", true);
      result.put("taskId", currentTaskId);
      result.put("upgradeStatus", status.get("upgradeStatus"));
      result.put("progress", status.get("progress"));
      result.put("currentVersion", status.get("currentVersion"));
      result.put("targetVersion", status.get("targetVersion"));
      result.put("lastReportTime", status.get("lastReportTime"));

      return result;
    } catch (Exception e) {
      log.error("鏌ヨ鍗囩骇鐘舵€佸け璐?, e);
      result.put("success", false);
      result.put("message", "鏌ヨ澶辫触: " + e.getMessage());
      return result;
    }
  }

  @Override
  public List<Map<String, Object>> getAvailablePackages(String productKey) {
    List<Map<String, Object>> packages = new ArrayList<>();

    for (Map<String, Object> firmware : firmwareRepository.values()) {
      String fwProductKey = (String) firmware.get("productKey");
      if (productKey == null || productKey.equals(fwProductKey)) {
        packages.add(new HashMap<>(firmware));
      }
    }

    // 鎸夌増鏈帓搴忥紙绠€鍖栧疄鐜帮級
    packages.sort(
        (a, b) -> {
          String versionA = (String) a.get("firmwareVersion");
          String versionB = (String) b.get("firmwareVersion");
          return versionB.compareTo(versionA); // 闄嶅簭
        });

    return packages;
  }

  @Override
  public Map<String, Object> getPackageInfo(String productKey, String packageVersion) {
    for (Map<String, Object> firmware : firmwareRepository.values()) {
      String fwProductKey = (String) firmware.get("productKey");
      String fwVersion = (String) firmware.get("firmwareVersion");

      if ((productKey == null || productKey.equals(fwProductKey))
          && packageVersion.equals(fwVersion)) {
        return new HashMap<>(firmware);
      }
    }

    return null;
  }

  @Override
  public boolean validatePackage(Map<String, Object> packageInfo) {
    // 鍩烘湰楠岃瘉
    return packageInfo != null
        && packageInfo.containsKey("firmwareName")
        && packageInfo.containsKey("firmwareVersion")
        && packageInfo.containsKey("downloadUrl")
        && packageInfo.containsKey("fileSize")
        && packageInfo.containsKey("checksum");
  }

  @Override
  public OtaStatistics getStatistics(String productKey) {
    return statisticsMap.computeIfAbsent(
        productKey != null ? productKey : "GLOBAL", k -> new OtaStatistics());
  }

  @Override
  public int getActiveUpgradeCount(String productKey) {
    if (productKey == null) {
      return (int)
          deviceOtaStatus.values().stream()
              .filter(
                  status ->
                      "IN_PROGRESS".equals(status.get("upgradeStatus"))
                          || "COMMAND_SENT".equals(status.get("upgradeStatus")))
              .count();
    } else {
      return (int)
          deviceOtaStatus.values().stream()
              .filter(
                  status ->
                      productKey.equals(status.get("productKey"))
                          && ("IN_PROGRESS".equals(status.get("upgradeStatus"))
                              || "COMMAND_SENT".equals(status.get("upgradeStatus"))))
              .count();
    }
  }

  @Override
  public double getUpgradeSuccessRate(String productKey) {
    OtaStatistics stats = getStatistics(productKey);
    return stats.getSuccessRate();
  }

  /** 鐢熸垚浠诲姟ID */
  private String generateTaskId() {
    return "MQTT_OTA_" + taskIdGenerator.incrementAndGet();
  }

  /** 鏇存柊缁熻淇℃伅 */
  private void updateStatistics(String productKey, String metric, long value) {
    String statsKey = productKey != null ? productKey : "GLOBAL";
    OtaStatistics stats = statisticsMap.computeIfAbsent(statsKey, k -> new OtaStatistics());

    switch (metric) {
      case "firmwareReports":
      case "progressReports":
      case "resultReports":
      case "commandsSent":
        stats.setTotalUpgrades(stats.getTotalUpgrades() + value);
        break;
      case "successfulUpgrades":
        stats.setSuccessfulUpgrades(stats.getSuccessfulUpgrades() + value);
        break;
      case "failedUpgrades":
        stats.setFailedUpgrades(stats.getFailedUpgrades() + value);
        break;
      case "activeUpgrades":
        stats.setActiveUpgrades(Math.max(0, stats.getActiveUpgrades() + value));
        break;
      case "cancelledUpgrades":
        // 鍙栨秷鐨勫崌绾т笉褰卞搷鎴愬姛/澶辫触缁熻
        break;
    }

    stats.setLastUpgradeTime(LocalDateTime.now().toString());
  }
}

