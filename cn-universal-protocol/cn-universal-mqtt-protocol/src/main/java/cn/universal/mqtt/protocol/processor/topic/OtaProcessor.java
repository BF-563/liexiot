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

package cn.universal.mqtt.protocol.processor.topic;

import cn.universal.dm.device.service.ota.api.OtaService;
import cn.universal.mqtt.protocol.config.MqttConstant;
import cn.universal.mqtt.protocol.entity.MQTTUPRequest;
import cn.universal.mqtt.protocol.processor.MqttMessageProcessor;
import cn.universal.mqtt.protocol.topic.MQTTTopicManager;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.HashMap;
import java.util.Map;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;

/**
 * OTA澶勭悊鍣? *
 * <p>涓撻棬澶勭悊绯荤粺绾TA鐩稿叧鐨凪QTT娑堟伅锛?- 鍥轰欢涓婃姤 ($ota/report/${productKey}/${deviceId}) - 鍥轰欢鏇存柊
 * ($ota/update/${productKey}/${deviceId})
 *
 * <p>閫氳繃閫氱敤OTA鎺ュ彛澶勭悊涓嶅悓鍗忚鐨凮TA閫昏緫
 *
 * @author gitee.com/LiexIoT
 * @version 1.0
 * @since 2025/1/20
 */
@Slf4j(topic = "mqtt")
@Component
public class OtaProcessor implements MqttMessageProcessor {

  @Autowired private MQTTTopicManager topicManager;

  @Autowired
  @Qualifier("mqttOtaService")
  private OtaService otaService;

  @Autowired private ObjectMapper objectMapper;

  @Override
  public String getName() {
    return "OTA澶勭悊鍣?;
  }

  @Override
  public String getDescription() {
    return "澶勭悊璁惧鍥轰欢涓婃姤鍜屽浐浠舵洿鏂版秷鎭?;
  }

  @Override
  public int getOrder() {
    return 200; // OTA澶勭悊浼樺厛绾т腑绛?  }

  @Override
  public boolean supports(MQTTUPRequest request) {
    if (request.getUpTopic() == null || request.getPayload() == null) {
      return false;
    }
    return MqttConstant.TopicCategory.SYSTEM_LEVEL.equals(
        MQTTTopicManager.matchCategory(request.getUpTopic()));
  }

  @Override
  public ProcessorResult process(MQTTUPRequest request) {
    try {
      MQTTTopicManager.TopicInfo topicInfo = topicManager.extractTopicInfo(request.getUpTopic());

      log.debug(
          "[{}] 寮€濮嬪鐞哋TA娑堟伅 - 绫诲瀷: {}, 璁惧: {}",
          getName(),
          topicInfo.getTopicType(),
          topicInfo.getDeviceUniqueId());

      // 鏍规嵁OTA娑堟伅绫诲瀷鍒嗗彂澶勭悊
      switch (topicInfo.getTopicType()) {
        case OTA_REPORT:
          return processFirmwareReport(request, topicInfo);

        case OTA_UPDATE:
          return processFirmwareUpdate(request, topicInfo);

        default:
          log.warn("[{}] 涓嶆敮鎸佺殑OTA绫诲瀷: {}", getName(), topicInfo.getTopicType());
          return ProcessorResult.CONTINUE;
      }

    } catch (Exception e) {
      log.error("[{}] OTA娑堟伅澶勭悊寮傚父: ", getName(), e);
      return ProcessorResult.ERROR;
    }
  }

  /** 澶勭悊鍥轰欢涓婃姤 */
  private ProcessorResult processFirmwareReport(
      MQTTUPRequest request, MQTTTopicManager.TopicInfo topicInfo) {
    try {
      String payload = request.getPayload();
      JsonNode reportData = objectMapper.readTree(payload);

      log.info(
          "[{}] 澶勭悊鍥轰欢涓婃姤 - 璁惧: {}, 鍥轰欢鐗堟湰: {}",
          getName(),
          topicInfo.getDeviceUniqueId(),
          reportData.path("version").asText("unknown"));

      // 璁剧疆涓婁笅鏂囦俊鎭?
      // 鏋勫缓OTA鎶ュ憡鏁版嵁
      Map<String, Object> otaReportData = buildOtaReportData(reportData, topicInfo);

      // 楠岃瘉涓婃姤鏁版嵁
      if (validateReportData(otaReportData)) {
        // 璋冪敤閫氱敤OTA鏈嶅姟澶勭悊
        OtaService.OtaServiceResult result = otaService.handleFirmwareReport(otaReportData);

        // 鏍规嵁OTA澶勭悊缁撴灉璁剧疆涓婁笅鏂?        handleOtaServiceResult(request, result, "鍥轰欢涓婃姤");

        // 璁板綍澶勭悊缁熻
        incrementReportCounter(topicInfo.getProductKey(), otaReportData);

        log.debug(
            "[{}] 鍥轰欢涓婃姤澶勭悊瀹屾垚 - 璁惧: {}, 缁撴灉: {}", getName(), topicInfo.getDeviceUniqueId(), result);
        return ProcessorResult.CONTINUE;
      } else {
        log.warn("[{}] 鍥轰欢涓婃姤鏁版嵁楠岃瘉澶辫触 - 璁惧: {}", getName(), topicInfo.getDeviceUniqueId());
        request.setContextValue("validationError", "鍥轰欢涓婃姤鏁版嵁鏍煎紡涓嶆纭?);
        return ProcessorResult.CONTINUE;
      }

    } catch (Exception e) {
      log.error("[{}] 鍥轰欢涓婃姤澶勭悊寮傚父 - 璁惧: {}, 寮傚父: ", getName(), topicInfo.getDeviceUniqueId(), e);
      return ProcessorResult.ERROR;
    }
  }

  /** 澶勭悊鍥轰欢鏇存柊 */
  private ProcessorResult processFirmwareUpdate(
      MQTTUPRequest request, MQTTTopicManager.TopicInfo topicInfo) {
    try {
      String payload = request.getPayload();
      JsonNode updateData = objectMapper.readTree(payload);

      log.info(
          "[{}] 澶勭悊鍥轰欢鏇存柊 - 璁惧: {}, 鐩爣鐗堟湰: {}",
          getName(),
          topicInfo.getDeviceUniqueId(),
          updateData.path("targetVersion").asText("unknown"));

      // 璁剧疆涓婁笅鏂囦俊鎭?      request.setContextValue("messageType", "FIRMWARE_UPDATE");
      request.setContextValue("topicType", "OTA_UPDATE");

      // 鏋勫缓OTA鏇存柊鏁版嵁
      Map<String, Object> otaUpdateData = buildOtaUpdateData(updateData, topicInfo);

      // 楠岃瘉鏇存柊鏁版嵁
      if (validateUpdateData(otaUpdateData)) {
        // 璋冪敤閫氱敤OTA鏈嶅姟澶勭悊
        OtaService.OtaServiceResult result = otaService.sendUpgradeCommand(otaUpdateData);

        // 鏍规嵁OTA澶勭悊缁撴灉璁剧疆涓婁笅鏂?        handleOtaServiceResult(request, result, "鍥轰欢鏇存柊");

        // 璁板綍澶勭悊缁熻
        incrementUpdateCounter(topicInfo.getProductKey(), otaUpdateData);

        // 鍥轰欢鏇存柊鍙兘闇€瑕佸洖澶嶇‘璁?        if (result == OtaService.OtaServiceResult.SUCCESS) {
          request.setContextValue("needReply", true);
          request.setContextValue("replyTopic", buildUpdateReplyTopic(topicInfo));
        }

        log.debug(
            "[{}] 鍥轰欢鏇存柊澶勭悊瀹屾垚 - 璁惧: {}, 缁撴灉: {}", getName(), topicInfo.getDeviceUniqueId(), result);
        return ProcessorResult.CONTINUE;
      } else {
        log.warn("[{}] 鍥轰欢鏇存柊鏁版嵁楠岃瘉澶辫触 - 璁惧: {}", getName(), topicInfo.getDeviceUniqueId());
        request.setContextValue("validationError", "鍥轰欢鏇存柊鏁版嵁鏍煎紡涓嶆纭?);
        return ProcessorResult.CONTINUE;
      }

    } catch (Exception e) {
      log.error("[{}] 鍥轰欢鏇存柊澶勭悊寮傚父 - 璁惧: {}, 寮傚父: ", getName(), topicInfo.getDeviceUniqueId(), e);
      return ProcessorResult.ERROR;
    }
  }

  /** 鏋勫缓OTA鎶ュ憡鏁版嵁 */
  private Map<String, Object> buildOtaReportData(
      JsonNode reportData, MQTTTopicManager.TopicInfo topicInfo) {
    Map<String, Object> otaData = new HashMap<>();

    // 鍩烘湰璁惧淇℃伅
    otaData.put("productKey", topicInfo.getProductKey());
    otaData.put("deviceId", topicInfo.getDeviceId());
    otaData.put("protocol", "MQTT");
    otaData.put("timestamp", System.currentTimeMillis());

    // 鍥轰欢淇℃伅
    otaData.put("currentVersion", reportData.path("version").asText());
    otaData.put("hardwareVersion", reportData.path("hardwareVersion").asText());
    otaData.put("firmwareType", reportData.path("type").asText("APPLICATION"));
    otaData.put("checksum", reportData.path("checksum").asText());
    otaData.put("fileSize", reportData.path("size").asLong(0));

    // 璁惧鐘舵€佷俊鎭?    otaData.put("batteryLevel", reportData.path("battery").asInt(-1));
    otaData.put("signalStrength", reportData.path("signal").asInt(-1));
    otaData.put("freeSpace", reportData.path("freeSpace").asLong(-1));

    // 鎵╁睍灞炴€?    if (reportData.has("properties")) {
      Map<String, Object> properties =
          objectMapper.convertValue(reportData.get("properties"), Map.class);
      otaData.put("properties", properties);
    }

    return otaData;
  }

  /** 鏋勫缓OTA鏇存柊鏁版嵁 */
  private Map<String, Object> buildOtaUpdateData(
      JsonNode updateData, MQTTTopicManager.TopicInfo topicInfo) {
    Map<String, Object> otaData = new HashMap<>();

    // 鍩烘湰璁惧淇℃伅
    otaData.put("productKey", topicInfo.getProductKey());
    otaData.put("deviceId", topicInfo.getDeviceId());
    otaData.put("protocol", "MQTT");
    otaData.put("timestamp", System.currentTimeMillis());

    // 鍗囩骇淇℃伅
    otaData.put("taskId", updateData.path("taskId").asText());
    otaData.put("targetVersion", updateData.path("targetVersion").asText());
    otaData.put("packageUrl", updateData.path("url").asText());
    otaData.put("packageSize", updateData.path("size").asLong(0));
    otaData.put("packageChecksum", updateData.path("checksum").asText());
    otaData.put("upgradeType", updateData.path("type").asText("FULL"));

    // 鍗囩骇绛栫暐
    otaData.put("forceUpgrade", updateData.path("force").asBoolean(false));
    otaData.put("retryCount", updateData.path("retryCount").asInt(3));
    otaData.put("timeout", updateData.path("timeout").asInt(3600)); // 榛樿1灏忔椂

    return otaData;
  }

  /** 楠岃瘉涓婃姤鏁版嵁 */
  private boolean validateReportData(Map<String, Object> reportData) {
    // 鍩烘湰瀛楁楠岃瘉
    if (!reportData.containsKey("productKey") || !reportData.containsKey("deviceId")) {
      return false;
    }

    String version = (String) reportData.get("currentVersion");
    return version != null && !version.trim().isEmpty();
  }

  /** 楠岃瘉鏇存柊鏁版嵁 */
  private boolean validateUpdateData(Map<String, Object> updateData) {
    // 鍩烘湰瀛楁楠岃瘉
    if (!updateData.containsKey("productKey") || !updateData.containsKey("deviceId")) {
      return false;
    }

    String targetVersion = (String) updateData.get("targetVersion");
    String packageUrl = (String) updateData.get("packageUrl");

    return targetVersion != null
        && !targetVersion.trim().isEmpty()
        && packageUrl != null
        && !packageUrl.trim().isEmpty();
  }

  /** 澶勭悊OTA鏈嶅姟缁撴灉 */
  private void handleOtaServiceResult(
      MQTTUPRequest request, OtaService.OtaServiceResult result, String operation) {
    request.setContextValue("otaResult", result);
    request.setContextValue("otaOperation", operation);

    if (result == OtaService.OtaServiceResult.SUCCESS) {
      request.setContextValue("otaSuccess", true);
    } else {
      request.setContextValue("otaSuccess", false);
      request.setContextValue("otaErrorMessage", result.getDescription());

      // 鐗规畩閿欒澶勭悊
      if (result == OtaService.OtaServiceResult.DEVICE_OFFLINE) {
        request.setContextValue("deviceStatus", "OFFLINE");
      } else if (result == OtaService.OtaServiceResult.PACKAGE_NOT_FOUND) {
        request.setContextValue("needPackageCheck", true);
      }
    }
  }

  /** 鏋勫缓鏇存柊鍥炲涓婚 */
  private String buildUpdateReplyTopic(MQTTTopicManager.TopicInfo topicInfo) {
    // 鍥轰欢鏇存柊鍥炲涓婚锛?ota/reply/${productKey}/${deviceId}
    return "$ota/reply/" + topicInfo.getProductKey() + "/" + topicInfo.getDeviceId();
  }

  /** 澧炲姞涓婃姤璁℃暟鍣?*/
  private void incrementReportCounter(String productKey, Map<String, Object> reportData) {
    // TODO: 瀹炵幇鍥轰欢涓婃姤缁熻閫昏緫
    String version = (String) reportData.get("currentVersion");
    log.debug("[{}] 鍥轰欢涓婃姤璁℃暟鍣ㄥ鍔?- 浜у搧: {}, 鐗堟湰: {}", getName(), productKey, version);
  }

  /** 澧炲姞鏇存柊璁℃暟鍣?*/
  private void incrementUpdateCounter(String productKey, Map<String, Object> updateData) {
    // TODO: 瀹炵幇鍥轰欢鏇存柊缁熻閫昏緫
    String targetVersion = (String) updateData.get("targetVersion");
    log.debug("[{}] 鍥轰欢鏇存柊璁℃暟鍣ㄥ鍔?- 浜у搧: {}, 鐩爣鐗堟湰: {}", getName(), productKey, targetVersion);
  }

  @Override
  public boolean preCheck(MQTTUPRequest request) {
    // 妫€鏌TA鏈嶅姟鏄惁鍙敤
    if (!otaService.isServiceAvailable()) {
      log.warn("[{}] OTA鏈嶅姟涓嶅彲鐢?, getName());
      return false;
    }

    return supports(request);
  }

  @Override
  public void postProcess(MQTTUPRequest request, ProcessorResult result) {
    if (result == ProcessorResult.CONTINUE) {
      log.debug("[{}] OTA澶勭悊瀹屾垚 - 璁惧: {}", getName(), request.getDeviceUniqueId());
    } else {
      log.warn("[{}] OTA澶勭悊寮傚父 - 璁惧: {}, 缁撴灉: {}", getName(), request.getDeviceUniqueId(), result);
    }
  }

  @Override
  public void onError(MQTTUPRequest request, Exception e) {
    log.error("[{}] OTA澶勭悊鍣ㄥ紓甯?- 璁惧: {}, 寮傚父: ", getName(), request.getDeviceUniqueId(), e);
    request.setError("OTA澶勭悊澶辫触: " + e.getMessage());
  }

  @Override
  public int getPriority() {
    // OTA澶勭悊浼樺厛绾т腑绛?    return 8;
  }
}

