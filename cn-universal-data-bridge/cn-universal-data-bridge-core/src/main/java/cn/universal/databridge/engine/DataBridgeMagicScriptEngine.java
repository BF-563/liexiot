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

package cn.universal.databridge.engine;

import cn.hutool.core.util.StrUtil;
import cn.universal.core.engine.MagicScript;
import cn.universal.core.engine.MagicScriptContext;
import cn.universal.databridge.entity.DataBridgeConfig;
import cn.universal.databridge.entity.ResourceConnection;
import cn.universal.persistence.base.BaseUPRequest;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * 鏁版嵁妗ユ帴Magic鑴氭湰寮曟搸 閫傞厤ProtocolCodecMagic鍒版暟鎹ˉ鎺ュ満鏅? *
 * @version 2.0 @Author gitee.com/LiexIoT
 * @since 2025/1/15
 */
@Component
@Slf4j
public class DataBridgeMagicScriptEngine {

  /** 鑴氭湰缂撳瓨 */
  private final Map<String, MagicScript> scriptCache = new ConcurrentHashMap<>();

  /** 鎵ц鏁版嵁妗ユ帴Magic鑴氭湰 - 杈撳嚭鏂瑰悜 (IoT -> 澶栭儴绯荤粺) */
  public Object executeIotToYourScript(
      String script,
      BaseUPRequest request,
      DataBridgeConfig config,
      ResourceConnection connection) {
    try {
      // 鏋勫缓鑴氭湰涓婁笅鏂?      MagicScriptContext context = buildScriptContext(request, config, connection);

      // 鑾峰彇鎴栧垱寤鸿剼鏈?      MagicScript magicScript = getOrCreateScript(script, "iotToYour");

      // 鎵ц鑴氭湰
      Object result = magicScript.execute(context);

      log.debug(
          "Magic鑴氭湰iotToYour鎵ц鎴愬姛锛岃繑鍥炵被鍨? {}",
          result != null ? result.getClass().getSimpleName() : "null");
      return result;

    } catch (Exception e) {
      log.error("Magic鑴氭湰iotToYour鎵ц澶辫触: {}", e.getMessage(), e);
      throw new RuntimeException("Magic鑴氭湰iotToYour鎵ц澶辫触: " + e.getMessage(), e);
    }
  }

  /** 鎵ц鏁版嵁妗ユ帴Magic鑴氭湰 - 杈撳叆鏂瑰悜 (澶栭儴绯荤粺 -> IoT) */
  public Object executeYourToIotScript(
      String script, Object externalData, DataBridgeConfig config, ResourceConnection connection) {
    try {
      // 鏋勫缓鑴氭湰涓婁笅鏂?      MagicScriptContext context = buildYourToIotScriptContext(externalData, config, connection);

      // 鑾峰彇鎴栧垱寤鸿剼鏈?      MagicScript magicScript = getOrCreateScript(script, "yourToIot");

      // 鎵ц鑴氭湰
      Object result = magicScript.execute(context);

      log.debug(
          "Magic鑴氭湰yourToIot鎵ц鎴愬姛锛岃繑鍥炵被鍨? {}",
          result != null ? result.getClass().getSimpleName() : "null");
      return result;

    } catch (Exception e) {
      log.error("Magic鑴氭湰yourToIot鎵ц澶辫触: {}", e.getMessage(), e);
      throw new RuntimeException("Magic鑴氭湰yourToIot鎵ц澶辫触: " + e.getMessage(), e);
    }
  }

  /** 鎵归噺鎵ц鏁版嵁妗ユ帴Magic鑴氭湰 */
  public List<Object> executeBatchDataBridgeScript(
      String script,
      List<BaseUPRequest> requests,
      DataBridgeConfig config,
      ResourceConnection connection) {
    try {
      // 鏋勫缓鑴氭湰涓婁笅鏂?      MagicScriptContext context = buildBatchScriptContext(requests, config, connection);

      // 鑾峰彇鎴栧垱寤鸿剼鏈?      MagicScript magicScript = getOrCreateScript(script, "iotToYour");

      // 鎵ц鑴氭湰
      Object result = magicScript.execute(context);

      // 澶勭悊杩斿洖缁撴灉
      if (result instanceof List) {
        @SuppressWarnings("unchecked")
        List<Object> resultList = (List<Object>) result;
        log.debug("Magic鑴氭湰鎵归噺鎵ц鎴愬姛锛岃繑鍥炴暟閲? {}", resultList.size());
        return resultList;
      } else {
        log.warn(
            "Magic鑴氭湰鎵归噺鎵ц杩斿洖绫诲瀷涓嶆槸List: {}",
            result != null ? result.getClass().getSimpleName() : "null");
        return List.of(result);
      }

    } catch (Exception e) {
      log.error("Magic鑴氭湰鎵归噺鎵ц澶辫触: {}", e.getMessage(), e);
      throw new RuntimeException("Magic鑴氭湰鎵归噺鎵ц澶辫触: " + e.getMessage(), e);
    }
  }

  /** 楠岃瘉Magic鑴氭湰璇硶 */
  public boolean validateScript(String script) {
    try {
      if (StrUtil.isBlank(script)) {
        return false;
      }

      // 鍒涘缓鑴氭湰骞剁紪璇?      MagicScript magicScript = MagicScript.create(script, null);
      magicScript.compile();

      return true;
    } catch (Exception e) {
      log.error("Magic鑴氭湰楠岃瘉澶辫触: {}", e.getMessage(), e);
      return false;
    }
  }

  /** 鏋勫缓鑴氭湰涓婁笅鏂?*/
  private MagicScriptContext buildScriptContext(
      BaseUPRequest request, DataBridgeConfig config, ResourceConnection connection) {
    MagicScriptContext context = new MagicScriptContext();

    // 鍩虹鏁版嵁
    context.set("request", request);
    context.set("config", config);
    context.set("connection", connection);

    // 璁惧淇℃伅
    if (request.getIoTDeviceDTO() != null) {
      context.set("deviceId", request.getIoTDeviceDTO().getDeviceId());
      context.set("productKey", request.getIoTDeviceDTO().getProductKey());
    }

    // 娑堟伅淇℃伅
    context.set("messageType", request.getMessageType().name());
    context.set("timestamp", System.currentTimeMillis());
    context.set("properties", request.getProperties());

    // 閰嶇疆淇℃伅
    if (StrUtil.isNotBlank(config.getConfig())) {
      try {
        context.set("configJson", cn.hutool.json.JSONUtil.parseObj(config.getConfig()));
      } catch (Exception e) {
        log.warn("閰嶇疆JSON瑙ｆ瀽澶辫触: {}", e.getMessage());
      }
    }

    return context;
  }

  /** 鏋勫缓鎵归噺鑴氭湰涓婁笅鏂?*/
  private MagicScriptContext buildBatchScriptContext(
      List<BaseUPRequest> requests, DataBridgeConfig config, ResourceConnection connection) {
    MagicScriptContext context = new MagicScriptContext();

    // 鎵归噺鏁版嵁
    context.set("requests", requests);
    context.set("config", config);
    context.set("connection", connection);
    context.set("batchSize", requests.size());

    // 閰嶇疆淇℃伅
    if (StrUtil.isNotBlank(config.getConfig())) {
      try {
        context.set("configJson", cn.hutool.json.JSONUtil.parseObj(config.getConfig()));
      } catch (Exception e) {
        log.warn("閰嶇疆JSON瑙ｆ瀽澶辫触: {}", e.getMessage());
      }
    }

    return context;
  }

  /** 鏋勫缓yourToIot鑴氭湰涓婁笅鏂?*/
  private MagicScriptContext buildYourToIotScriptContext(
      Object externalData, DataBridgeConfig config, ResourceConnection connection) {
    MagicScriptContext context = new MagicScriptContext();

    // 澶栭儴鏁版嵁
    context.set("externalData", externalData);
    context.set("config", config);
    context.set("connection", connection);

    // 閰嶇疆淇℃伅
    if (StrUtil.isNotBlank(config.getConfig())) {
      try {
        context.set("configJson", cn.hutool.json.JSONUtil.parseObj(config.getConfig()));
      } catch (Exception e) {
        log.warn("閰嶇疆JSON瑙ｆ瀽澶辫触: {}", e.getMessage());
      }
    }

    return context;
  }

  /** 鑾峰彇鎴栧垱寤鸿剼鏈?*/
  private MagicScript getOrCreateScript(String script, String method) {
    // 浣跨敤鑴氭湰鍐呭鍜屾柟娉曠殑hash浣滀负缂撳瓨key
    String cacheKey = String.valueOf((script + method).hashCode());

    return scriptCache.computeIfAbsent(
        cacheKey,
        key -> {
          try {
            // 鍖呰鑴氭湰锛屾坊鍔犲繀瑕佺殑鍑芥暟璋冪敤
            String wrappedScript = wrapScript(script, method);

            // 鍒涘缓骞剁紪璇戣剼鏈?            MagicScript magicScript = MagicScript.create(wrappedScript, null);
            magicScript.compile();

            log.debug("鍒涘缓鏂扮殑Magic鑴氭湰锛岀紦瀛榢ey: {}, 鏂规硶: {}", cacheKey, method);
            return magicScript;

          } catch (Exception e) {
            log.error("鍒涘缓Magic鑴氭湰澶辫触: {}", e.getMessage(), e);
            throw new RuntimeException("鍒涘缓Magic鑴氭湰澶辫触: " + e.getMessage(), e);
          }
        });
  }

  /** 鍖呰鑴氭湰锛屾坊鍔犲繀瑕佺殑鍑芥暟璋冪敤 */
  private String wrapScript(String script, String method) {
    // 濡傛灉鑴氭湰宸茬粡鍖呭惈return璇彞锛岀洿鎺ヨ繑鍥?    if (script.contains("return")) {
      return script;
    }

    // 鏍规嵁鏂规硶绫诲瀷娣诲姞瀵瑰簲鐨剅eturn璇彞
    return switch (method) {
      case "iotToYour" -> script + "\nreturn iotToYour(request, config, connection);";
      case "yourToIot" -> script + "\nreturn yourToIot(externalData, config, connection);";
      default -> script + "\nreturn processData(request, config, connection);";
    };
  }

  /** 娓呴櫎鑴氭湰缂撳瓨 */
  public void clearCache() {
    scriptCache.clear();
    log.info("Magic鑴氭湰缂撳瓨宸叉竻闄?);
  }

  /** 鑾峰彇缂撳瓨澶у皬 */
  public int getCacheSize() {
    return scriptCache.size();
  }
}

