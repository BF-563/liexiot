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

package cn.universal.databridge.manager;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import cn.universal.databridge.engine.TemplateEngine;
import cn.universal.databridge.entity.DataBridgeConfig;
import cn.universal.databridge.entity.PluginInfo;
import cn.universal.databridge.entity.ResourceConnection;
import cn.universal.databridge.enums.PluginStatus;
import cn.universal.databridge.logger.DataBridgeLogger;
import cn.universal.databridge.plugin.DataBridgePlugin;
import cn.universal.databridge.plugin.DataOutputPlugin;
import cn.universal.databridge.service.DataBridgeConfigService;
import cn.universal.databridge.service.ResourceConnectionService;
import cn.universal.persistence.base.BaseUPRequest;
import jakarta.annotation.Resource;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

/**
 * 鏁版嵁妗ユ帴绠＄悊鍣? *
 * @author gitee.com/LiexIoT
 * @version 1.0
 * @since 2025/1/15
 */
@Component
@Slf4j
public class DataBridgeManager {

  @Autowired(required = false)
  private Map<String, DataBridgePlugin> bridgePlugins;

  @Resource private ResourceConnectionService resourceConnectionService;

  @Resource private DataBridgeConfigService dataBridgeConfigService;

  @Resource private DataBridgeLogger dataBridgeLogger;

  @Resource private TemplateEngine templateEngine;

  /** 澶勭悊璁惧鏁版嵁 */
  @Async("taskExecutor")
  public void processDeviceData(List<BaseUPRequest> requests) {
    if (CollectionUtil.isEmpty(requests)) {
      return;
    }

    try {
      // 鎸変骇鍝佸垎缁勫鐞?      Map<String, List<BaseUPRequest>> productGroups =
          requests.stream().collect(Collectors.groupingBy(BaseUPRequest::getProductKey));

      productGroups.forEach(this::processProductData);

    } catch (Exception e) {
      log.error("鏁版嵁妗ユ帴澶勭悊寮傚父: {}", e.getMessage(), e);
    }
  }

  /** 澶勭悊鍗曚釜浜у搧鐨勬暟鎹?*/
  private void processProductData(String productKey, List<BaseUPRequest> requests) {
    try {
      // 1. 鑾峰彇浜у搧鐨勬ˉ鎺ラ厤缃?      List<DataBridgeConfig> configs =
          dataBridgeConfigService.getActiveConfigsByProductKey(productKey);

      if (CollectionUtil.isEmpty(configs)) {
        return;
      }

      // 2. 骞惰澶勭悊鎵€鏈夋ˉ鎺ラ厤缃?      configs.parallelStream()
          .forEach(
              config -> {
                try {
                  processWithConfig(requests, config);
                } catch (Exception e) {
                  dataBridgeLogger.logExecution(
                      config.getName(),
                      "FAILED",
                      requests.size(),
                      requests.size(),
                      e.getMessage(),
                      0);
                }
              });

    } catch (Exception e) {
      log.error("浜у搧鏁版嵁妗ユ帴澶勭悊寮傚父锛屼骇鍝? {}, 閿欒: {}", productKey, e.getMessage(), e);
    }
  }

  /** 浣跨敤鎸囧畾閰嶇疆澶勭悊鏁版嵁 */
  private void processWithConfig(List<BaseUPRequest> requests, DataBridgeConfig config) {
    long startTime = System.currentTimeMillis();
    int processedCount = 0;
    int failedCount = 0;
    String errorMessage = null;

    try {
      // 1. 鑾峰彇鐩爣璧勬簮杩炴帴
      ResourceConnection connection =
          resourceConnectionService.getResouceForRunning(config.getTargetResourceId());
      if (connection == null || connection.getStatus() != 1) {
        throw new RuntimeException("璧勬簮杩炴帴涓嶅瓨鍦ㄦ垨宸茬鐢?);
      }

      // 2. 鑾峰彇瀵瑰簲鐨勬彃浠?      // 浼樺厛浣跨敤璧勬簮杩炴帴鐨勬彃浠剁被鍨嬶紝濡傛灉娌℃湁鍒欎娇鐢ㄩ厤缃殑妗ユ帴绫诲瀷
      String pluginType = connection.getPluginType();
      if (pluginType == null || pluginType.trim().isEmpty()) {
        pluginType = config.getBridgeType().name();
      }

      DataBridgePlugin plugin = bridgePlugins.get(pluginType);
      if (plugin == null) {
        throw new RuntimeException("鏈壘鍒板搴旂殑妗ユ帴鎻掍欢: " + pluginType);
      }

      // 3. 杩囨护鏁版嵁
      List<BaseUPRequest> filteredRequests = filterRequests(requests, config);
      if (CollectionUtil.isEmpty(filteredRequests)) {
        return;
      }

      // 4. 鎵ц鏁版嵁澶勭悊
      // TODO: 闇€瑕侀噸鏂拌璁℃暟鎹鐞嗛€昏緫锛屽洜涓簆rocessData鍜宐atchProcessData鏂规硶宸茶绉婚櫎
      // 鐜板湪搴旇浣跨敤DataOutputPlugin鐨刡atchProcessOutput鏂规硶
      if (plugin instanceof DataOutputPlugin) {
        ((DataOutputPlugin) plugin).batchProcessOutput(filteredRequests, config, connection);
      } else {
        log.warn("鎻掍欢涓嶆敮鎸佽緭鍑哄鐞? {}", config.getBridgeType());
      }

      processedCount = filteredRequests.size();

    } catch (Exception e) {
      failedCount = requests.size();
      errorMessage = e.getMessage();
      throw e;
    } finally {
      long executionTime = System.currentTimeMillis() - startTime;
      String status = failedCount > 0 ? "FAILED" : "SUCCESS";
      dataBridgeLogger.logExecution(
          config.getName(), status, processedCount, failedCount, errorMessage, executionTime);
    }
  }

  /** 杩囨护璇锋眰 */
  private List<BaseUPRequest> filterRequests(
      List<BaseUPRequest> requests, DataBridgeConfig config) {
    // TODO: 闇€瑕佷粠缁熶竴閰嶇疆config JSON涓В鏋愯繃婊ゆ潯浠讹紝鍥犱负getFilterConditions()鏂规硶宸茶绉婚櫎
    if (StrUtil.isBlank(config.getConfig())) {
      return requests;
    }

    try {
      JSONObject configJson = JSONUtil.parseObj(config.getConfig());
      if (!configJson.containsKey("filter_conditions")) {
        return requests;
      }

      JSONObject conditions = configJson.getJSONObject("filter_conditions");
      return requests.stream()
          .filter(request -> evaluateConditions(request, conditions))
          .collect(Collectors.toList());
    } catch (Exception e) {
      log.error("杩囨护鏉′欢璇勪及澶辫触: {}", e.getMessage(), e);
      return requests;
    }
  }

  /** 璇勪及杩囨护鏉′欢 */
  private boolean evaluateConditions(BaseUPRequest request, JSONObject conditions) {
    try {
      // 娑堟伅绫诲瀷杩囨护
      if (conditions.containsKey("messageType")) {
        List<String> allowedTypes = conditions.getBeanList("messageType", String.class);
        if (!allowedTypes.contains(request.getMessageType().name())) {
          return false;
        }
      }

      // 灞炴€у€艰繃婊?      if (conditions.containsKey("properties") && request.getProperties() != null) {
        JSONObject propertyConditions = conditions.getJSONObject("properties");
        for (String key : propertyConditions.keySet()) {
          Object expectedValue = propertyConditions.get(key);
          Object actualValue = request.getProperties().get(key);

          if (!isValueMatch(actualValue, expectedValue)) {
            return false;
          }
        }
      }

      return true;
    } catch (Exception e) {
      log.error("杩囨护鏉′欢璇勪及寮傚父: {}", e.getMessage(), e);
      return true; // 璇勪及澶辫触鏃朵笉杩囨护
    }
  }

  /** 鍒ゆ柇鍊兼槸鍚﹀尮閰?*/
  private boolean isValueMatch(Object actualValue, Object expectedValue) {
    if (actualValue == null && expectedValue == null) {
      return true;
    }
    if (actualValue == null || expectedValue == null) {
      return false;
    }

    String expectedStr = expectedValue.toString();

    // 鏀寔姣旇緝鎿嶄綔绗?    if (expectedStr.startsWith(">")) {
      return compareValues(actualValue, expectedStr.substring(1), ">");
    } else if (expectedStr.startsWith("<")) {
      return compareValues(actualValue, expectedStr.substring(1), "<");
    } else if (expectedStr.startsWith(">=")) {
      return compareValues(actualValue, expectedStr.substring(2), ">=");
    } else if (expectedStr.startsWith("<=")) {
      return compareValues(actualValue, expectedStr.substring(2), "<=");
    } else if (expectedStr.startsWith("!=")) {
      return !actualValue.toString().equals(expectedStr.substring(2));
    } else {
      return actualValue.toString().equals(expectedStr);
    }
  }

  /** 姣旇緝鏁板€?*/
  private boolean compareValues(Object actualValue, String expectedStr, String operator) {
    try {
      double actual = Double.parseDouble(actualValue.toString());
      double expected = Double.parseDouble(expectedStr);

      switch (operator) {
        case ">":
          return actual > expected;
        case "<":
          return actual < expected;
        case ">=":
          return actual >= expected;
        case "<=":
          return actual <= expected;
        default:
          return false;
      }
    } catch (NumberFormatException e) {
      return false;
    }
  }

  /** 鑾峰彇鎻掍欢鐘舵€?*/
  public Map<String, PluginStatus> getPluginStatuses() {
    Map<String, PluginStatus> statuses = new HashMap<>();
    if (bridgePlugins != null) {
      bridgePlugins.forEach(
          (name, plugin) -> {
            try {
              // TODO: 闇€瑕侀噸鏂拌璁℃彃浠剁姸鎬佽幏鍙栭€昏緫锛屽洜涓篻etStatus()鏂规硶宸茶绉婚櫎
              statuses.put(name, PluginStatus.RUNNING); // 涓存椂浣跨敤榛樿鐘舵€?            } catch (Exception e) {
              log.error("鑾峰彇鎻掍欢鐘舵€佸け璐? {}", e.getMessage(), e);
              statuses.put(name, PluginStatus.ERROR);
            }
          });
    }
    return statuses;
  }

  /** 鑾峰彇鎻掍欢淇℃伅锛堢洿鎺ヤ粠鎻掍欢瀹炵幇鑾峰彇锛?*/
  public Map<String, PluginInfo> getPluginInfos() {
    Map<String, PluginInfo> allPluginInfos = new HashMap<>();

    // 鐩存帴浠庢彃浠跺疄鐜拌幏鍙?PluginInfo
    if (bridgePlugins != null) {
      bridgePlugins.forEach(
          (type, plugin) -> {
            try {
              PluginInfo pluginInfo = plugin.getPluginInfo();
              if (pluginInfo != null) {
                allPluginInfos.put(pluginInfo.getPluginType(), pluginInfo);
              }
            } catch (Exception e) {
              log.error("鑾峰彇鎻掍欢淇℃伅澶辫触: {}, 閿欒: {}", type, e.getMessage(), e);
            }
          });
    }

    return allPluginInfos;
  }

  /** 娴嬭瘯璧勬簮杩炴帴 */
  public Boolean testResourceConnection(Long resourceId) {
    try {
      ResourceConnection connection = resourceConnectionService.getById(resourceId);
      if (connection == null) {
        return false;
      }

      DataBridgePlugin plugin = bridgePlugins.get(connection.getType().name().toLowerCase());
      if (plugin == null) {
        return false;
      }

      Boolean result = plugin.testConnection(connection);
      dataBridgeLogger.logConnectionTest(
          connection.getName(), connection.getType().name(), result, result ? "杩炴帴鎴愬姛" : "杩炴帴澶辫触");

      return result;
    } catch (Exception e) {
      log.error("娴嬭瘯璧勬簮杩炴帴澶辫触: {}", e.getMessage(), e);
      return false;
    }
  }

  /** 楠岃瘉妗ユ帴閰嶇疆 */
  public Boolean validateBridgeConfig(DataBridgeConfig config) {
    try {
      DataBridgePlugin plugin = bridgePlugins.get(config.getBridgeType().name().toUpperCase());
      if (plugin == null) {
        return false;
      }

      Boolean result = plugin.validateConfig(config);
      dataBridgeLogger.logConfigValidation(config.getName(), result, result ? "楠岃瘉鎴愬姛" : "楠岃瘉澶辫触");

      return result;
    } catch (Exception e) {
      log.error("楠岃瘉妗ユ帴閰嶇疆澶辫触: {}", e.getMessage(), e);
      return false;
    }
  }

  /** 鑾峰彇鏀寔鍙屽悜鐨勬彃浠剁被鍨?*/
  public List<String> getBidirectionalPluginTypes() {
    return getPluginInfos().values().stream()
        .filter(info -> info.getDataDirection() == PluginInfo.DataDirection.BIDIRECTIONAL)
        .map(PluginInfo::getPluginType)
        .collect(Collectors.toList());
  }

  /** 鑾峰彇浠呮敮鎸佽緭鍑虹殑鎻掍欢绫诲瀷 */
  public List<String> getOutputOnlyPluginTypes() {
    return getPluginInfos().values().stream()
        .filter(info -> info.getDataDirection() == PluginInfo.DataDirection.OUTPUT)
        .map(PluginInfo::getPluginType)
        .collect(Collectors.toList());
  }

  /** 鑾峰彇浠呮敮鎸佽緭鍏ョ殑鎻掍欢绫诲瀷 */
  public List<String> getInputOnlyPluginTypes() {
    return getPluginInfos().values().stream()
        .filter(info -> info.getDataDirection() == PluginInfo.DataDirection.INPUT)
        .map(PluginInfo::getPluginType)
        .collect(Collectors.toList());
  }
}

