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

package cn.universal.databridge.plugin;

import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import cn.universal.common.constant.IoTConstant;
import cn.universal.databridge.engine.DataBridgeMagicScriptEngine;
import cn.universal.databridge.entity.DataBridgeConfig;
import cn.universal.databridge.entity.ResourceConnection;
import cn.universal.databridge.enums.PluginStatus;
import cn.universal.persistence.base.BaseUPRequest;
import jakarta.annotation.Resource;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import lombok.extern.slf4j.Slf4j;

/**
 * 鏁版嵁妗ユ帴鎻掍欢鎶借薄鍩虹被 鎻愪緵鍏叡鏂规硶鍜屾€ц兘浼樺寲
 *
 * @version 2.0 @Author gitee.com/LiexIoT
 * @since 2025/1/15
 */
@Slf4j
public abstract class AbstractDataBridgePlugin implements DataBridgePlugin {

  @Resource protected DataBridgeMagicScriptEngine magicScriptEngine;

  // 鎬ц兘浼樺寲锛氫娇鐢ㄧ嚎绋嬫睜杩涜寮傛澶勭悊
  private final ExecutorService executorService =
      Executors.newFixedThreadPool(Runtime.getRuntime().availableProcessors() * 2);

  protected PluginStatus status = PluginStatus.INITIALIZING;

  /** 鍒濆鍖栨彃浠?*/
  public void initialize() {
    try {
      log.info("鍒濆鍖栨暟鎹ˉ鎺ユ彃浠? {}", getPluginInfo().getName());
      status = PluginStatus.RUNNING;
    } catch (Exception e) {
      log.error("鎻掍欢鍒濆鍖栧け璐? {}", e.getMessage(), e);
      status = PluginStatus.ERROR;
    }
  }

  /** 閿€姣佹彃浠?*/
  public void destroy() {
    log.info("閿€姣佹暟鎹ˉ鎺ユ彃浠? {}", getPluginInfo().getName());
    executorService.shutdown();
    status = PluginStatus.STOPPED;
  }

  /** 鑾峰彇鎻掍欢鐘舵€?*/
  public PluginStatus getStatus() {
    return status;
  }

  /** 瑙ｆ瀽閰嶇疆JSON */
  protected JSONObject parseConfig(DataBridgeConfig config) {
    if (StrUtil.isBlank(config.getConfig())) {
      return new JSONObject();
    }
    try {
      return JSONUtil.parseObj(config.getConfig());
    } catch (Exception e) {
      log.error("閰嶇疆瑙ｆ瀽澶辫触: {}", e.getMessage(), e);
      return new JSONObject();
    }
  }

  /** 鎵цMagic鑴氭湰 - 杈撳嚭鏂瑰悜 (IoT -> 澶栭儴绯荤粺) */
  protected Object executeIotToYourScript(
      String script,
      BaseUPRequest request,
      DataBridgeConfig config,
      ResourceConnection connection) {
    try {
      return magicScriptEngine.executeIotToYourScript(script, request, config, connection);
    } catch (Exception e) {
      log.error("Magic鑴氭湰iotToYour鎵ц澶辫触: {}", e.getMessage(), e);
      throw new RuntimeException("Magic鑴氭湰iotToYour鎵ц澶辫触: " + e.getMessage(), e);
    }
  }

  /** 鎵цMagic鑴氭湰 - 杈撳叆鏂瑰悜 (澶栭儴绯荤粺 -> IoT) */
  protected Object executeYourToIotScript(
      String script, Object externalData, DataBridgeConfig config, ResourceConnection connection) {
    try {
      return magicScriptEngine.executeYourToIotScript(script, externalData, config, connection);
    } catch (Exception e) {
      log.error("Magic鑴氭湰yourToIot鎵ц澶辫触: {}", e.getMessage(), e);
      throw new RuntimeException("Magic鑴氭湰yourToIot鎵ц澶辫触: " + e.getMessage(), e);
    }
  }

  /** 楠岃瘉Magic鑴氭湰 */
  protected boolean validateMagicScript(String script) {
    try {
      return magicScriptEngine.validateScript(script);
    } catch (Exception e) {
      log.error("Magic鑴氭湰楠岃瘉澶辫触: {}", e.getMessage(), e);
      return false;
    }
  }

  /** 寮傛鎵ц浠诲姟 - 鎬ц兘浼樺寲 */
  protected CompletableFuture<Void> executeAsync(Runnable task) {
    return CompletableFuture.runAsync(task, executorService);
  }

  /** 寮傛鎵ц浠诲姟骞惰繑鍥炵粨鏋?- 鎬ц兘浼樺寲 */
  protected <T> CompletableFuture<T> executeAsync(java.util.function.Supplier<T> task) {
    return CompletableFuture.supplyAsync(task, executorService);
  }

  /** 鏋勫缓妯℃澘鍙橀噺 - 閫氱敤鏂规硶 */
  protected Map<String, Object> buildTemplateVariables(
      BaseUPRequest request, JSONObject configJson) {
    Map<String, Object> variables = new java.util.HashMap<>();

    // 鍩虹瀛楁 - 浼樺厛浠巖equest鐩存帴鑾峰彇锛屽鏋滃彇涓嶅埌鍒欎粠IoTDeviceDTO鑾峰彇
    String deviceId = request.getDeviceId();
    if (deviceId == null && request.getIoTDeviceDTO() != null) {
      deviceId = request.getIoTDeviceDTO().getDeviceId();
    }

    String productKey = request.getProductKey();
    if (productKey == null && request.getIoTDeviceDTO() != null) {
      productKey = request.getIoTDeviceDTO().getProductKey();
    }

    String deviceName = request.getDeviceName();
    if (deviceName == null && request.getIoTDeviceDTO() != null) {
      deviceName = request.getIoTDeviceDTO().getDeviceName();
    }

    String iotId = request.getIotId();
    if (iotId == null && request.getIoTDeviceDTO() != null) {
      iotId = request.getIoTDeviceDTO().getIotId();
    }

    IoTConstant.DeviceNode deviceNode = request.getDeviceNode();
    if (deviceNode == null && request.getIoTDeviceDTO() != null) {
      deviceNode = request.getIoTDeviceDTO().getDeviceNode();
    }

    variables.put("deviceId", deviceId);
    variables.put("productKey", productKey);
    variables.put("deviceName", deviceName);
    variables.put("iotId", iotId);
    variables.put("deviceNode", deviceNode.name());
    variables.put("properties", request.getProperties());
    variables.put("data", request.getData());
    variables.put("messageType", request.getMessageType().name());
    variables.put("time", request.getTime());
    // 澶勭悊瀛楁鏄犲皠
    if (configJson.containsKey("field_mapping")) {
      JSONObject fieldMapping = configJson.getJSONObject("field_mapping");
      fieldMapping.forEach(
          (key, value) -> {
            variables.put(key, value);
          });
    }

    return variables;
  }

  /** 澶勭悊妯℃澘 - 閫氱敤鏂规硶锛屾敮鎸佸祵濂楀睘鎬ц闂?*/
  protected String processTemplate(String template, Map<String, Object> variables) {
    if (template == null || template.trim().isEmpty()) {
      log.warn("妯℃澘涓虹┖锛屾棤娉曞鐞?);
      return "";
    }

    // 浣跨敤姝ｅ垯琛ㄨ揪寮忓尮閰嶆墍鏈?#{...} 鍗犱綅绗︼紝鏀寔宓屽灞炴€?    String result = template;
    java.util.regex.Pattern pattern = java.util.regex.Pattern.compile("#\\{([a-zA-Z0-9_.]+)\\}");
    java.util.regex.Matcher matcher = pattern.matcher(template);

    StringBuffer sb = new StringBuffer();
    while (matcher.find()) {
      String paramPath = matcher.group(1); // 鑾峰彇鍙橀噺璺緞锛屽 "properties.csq"
      Object value = getNestedValue(variables, paramPath);
      String replacement = value != null ? value.toString() : "";
      matcher.appendReplacement(sb, java.util.regex.Matcher.quoteReplacement(replacement));
    }
    matcher.appendTail(sb);
    result = sb.toString();

    return result;
  }

  /** 鑾峰彇宓屽灞炴€у€硷紝鏀寔濡?properties.csq 杩欐牱鐨勮矾寰?*/
  @SuppressWarnings("unchecked")
  protected Object getNestedValue(Map<String, Object> variables, String path) {
    if (path == null || path.trim().isEmpty()) {
      return null;
    }

    String[] keys = path.split("\\.");
    Object current = variables;

    for (String key : keys) {
      if (current == null) {
        return null;
      }

      if (current instanceof Map) {
        current = ((Map<String, Object>) current).get(key);
      } else {
        // 濡傛灉涓嶆槸Map绫诲瀷锛屾棤娉曠户缁闂祵濂楀睘鎬?        return null;
      }
    }

    return current;
  }

  /** 妫€鏌ユ槸鍚﹀尮閰嶈繃婊ゆ潯浠?- 閫氱敤鏂规硶 */
  protected boolean matchesFilterConditions(BaseUPRequest request, JSONObject filterConditions) {
    try {
      // 妫€鏌ユ秷鎭被鍨嬭繃婊?      if (filterConditions.containsKey("messageType")) {
        cn.hutool.json.JSONArray allowedTypes = filterConditions.getJSONArray("messageType");
        if (allowedTypes != null && !allowedTypes.contains(request.getMessageType().name())) {
          return false;
        }
      }

      // 妫€鏌ヤ骇鍝佽繃婊?      if (filterConditions.containsKey("productKey")) {
        String allowedProduct = filterConditions.getStr("productKey");
        String currentProduct =
            request.getIoTDeviceDTO() != null ? request.getIoTDeviceDTO().getProductKey() : null;
        if (!java.util.Objects.equals(allowedProduct, currentProduct)) {
          return false;
        }
      }

      return true;
    } catch (Exception e) {
      log.error("杩囨护鏉′欢妫€鏌ュけ璐? {}", e.getMessage(), e);
      return true; // 杩囨护鏉′欢閿欒鏃堕粯璁ら€氳繃
    }
  }

  /** 杩囨护璇锋眰 - 閫氱敤鏂规硶 */
  protected List<BaseUPRequest> filterRequests(
      List<BaseUPRequest> requests, JSONObject configJson) {
    if (!configJson.containsKey("filter_conditions")) {
      return requests;
    }

    JSONObject filterConditions = configJson.getJSONObject("filter_conditions");
    List<BaseUPRequest> filteredRequests = new java.util.ArrayList<>();

    for (BaseUPRequest request : requests) {
      if (matchesFilterConditions(request, filterConditions)) {
        filteredRequests.add(request);
      }
    }

    return filteredRequests;
  }
}

