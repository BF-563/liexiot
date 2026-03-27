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

package cn.universal.dm.device.service;

import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import cn.universal.persistence.entity.IoTUserApplication;
import cn.universal.persistence.entity.bo.UPPushBO;
import cn.universal.persistence.mapper.IoTUserApplicationMapper;
import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;
import jakarta.annotation.Resource;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

/**
 * 涓婅鎺ㄩ€侀厤缃湇鍔? *
 * @author gitee.com/LiexIoT
 * @version 1.0
 * @since 2025/1/9
 */
@Slf4j
@Service
public class UPPushConfigService {

  @Resource private IoTUserApplicationMapper ioTUserApplicationMapper;

  // 鏈湴缂撳瓨锛氬簲鐢↖D -> 鎺ㄩ€侀厤缃?  private final Cache<String, UPPushBO> pushConfigCache =
      Caffeine.newBuilder()
          .maximumSize(5000) // 鏈€澶х紦瀛?000涓簲鐢?          .expireAfterWrite(10, TimeUnit.MINUTES) // 10鍒嗛挓杩囨湡
          .build();

  /**
   * 鑾峰彇鎺ㄩ€侀厤缃紙甯︾紦瀛橈級
   *
   * @param applicationId 搴旂敤ID
   * @return 鎺ㄩ€侀厤缃?   */
  @Cacheable(cacheNames = "getPushConfig", key = "#applicationId", unless = "#result == null")
  public UPPushBO getPushConfig(String applicationId) {
    if (StrUtil.isBlank(applicationId)) {
      log.warn("[鎺ㄩ€侀厤缃甝 搴旂敤ID涓虹┖锛岃繑鍥為粯璁ら厤缃?);
      return getDefaultPushConfig();
    }

    // 鍏堜粠缂撳瓨鑾峰彇
    UPPushBO cachedConfig = pushConfigCache.getIfPresent(applicationId);
    if (cachedConfig != null) {
      log.debug("[鎺ㄩ€侀厤缃甝 缂撳瓨鍛戒腑锛屽簲鐢↖D: {}", applicationId);
      return cachedConfig;
    }

    // 缂撳瓨鏈懡涓紝浠庢暟鎹簱鏌ヨ
    log.debug("[鎺ㄩ€侀厤缃甝 缂撳瓨鏈懡涓紝浠庢暟鎹簱鏌ヨ锛屽簲鐢↖D: {}", applicationId);
    UPPushBO config = loadPushConfigFromDB(applicationId);

    // 缂撳瓨閰嶇疆
    if (config != null) {
      pushConfigCache.put(applicationId, config);
      log.debug("[鎺ㄩ€侀厤缃甝 閰嶇疆宸茬紦瀛橈紝搴旂敤ID: {}", applicationId);
    }

    return config != null ? config : getDefaultPushConfig();
  }

  /**
   * 鎵归噺鑾峰彇鎺ㄩ€侀厤缃?   *
   * @param applicationIds 搴旂敤ID鍒楄〃
   * @return 鎺ㄩ€侀厤缃槧灏?   */
  public Map<String, UPPushBO> getPushConfigs(List<String> applicationIds) {
    return applicationIds.stream()
        .collect(java.util.stream.Collectors.toMap(appId -> appId, this::getPushConfig));
  }

  /**
   * 鍒锋柊缂撳瓨
   *
   * @param applicationId 搴旂敤ID
   */
  public void refreshCache(String applicationId) {
    if (StrUtil.isNotBlank(applicationId)) {
      pushConfigCache.invalidate(applicationId);
      log.info("[鎺ㄩ€侀厤缃甝 缂撳瓨宸插埛鏂帮紝搴旂敤ID: {}", applicationId);
    }
  }

  /** 娓呯┖鎵€鏈夌紦瀛?*/
  public void clearCache() {
    pushConfigCache.invalidateAll();
    log.info("[鎺ㄩ€侀厤缃甝 鎵€鏈夌紦瀛樺凡娓呯┖");
  }

  /**
   * 浠庢暟鎹簱鍔犺浇鎺ㄩ€侀厤缃?   *
   * @param applicationId 搴旂敤ID
   * @return 鎺ㄩ€侀厤缃?   */
  private UPPushBO loadPushConfigFromDB(String applicationId) {
    try {
      IoTUserApplication application =
          ioTUserApplicationMapper.selectIotUserApplicationById(applicationId);
      if (application == null) {
        log.warn("[鎺ㄩ€侀厤缃甝 搴旂敤涓嶅瓨鍦紝搴旂敤ID: {}", applicationId);
        return null;
      }

      // 瑙ｆ瀽鎺ㄩ€侀厤缃甁SON
      String pushConfigJson = application.getCfg();
      if (StrUtil.isBlank(pushConfigJson)) {
        log.warn("[鎺ㄩ€侀厤缃甝 鎺ㄩ€侀厤缃负绌猴紝搴旂敤ID: {}", applicationId);
        return getDefaultPushConfig();
      }

      return parsePushConfig(pushConfigJson);
    } catch (Exception e) {
      log.error("[鎺ㄩ€侀厤缃甝 鍔犺浇閰嶇疆寮傚父锛屽簲鐢↖D: {}", applicationId, e);
      return getDefaultPushConfig();
    }
  }

  /**
   * 瑙ｆ瀽鎺ㄩ€侀厤缃甁SON
   *
   * @param pushConfigJson 鎺ㄩ€侀厤缃甁SON瀛楃涓?   * @return 鎺ㄩ€侀厤缃璞?   */
  private UPPushBO parsePushConfig(String pushConfigJson) {
    try {
      JSONObject config = JSONUtil.parseObj(pushConfigJson);

      return UPPushBO.builder()
          .http(parseHttpConfig(config.getJSONObject("http")))
          .mqtt(parseMqttConfig(config.getJSONObject("mqtt")))
          .kafka(parseKafkaConfig(config.getJSONObject("kafka")))
          .rocketMQ(parseRocketMQConfig(config.getJSONObject("rocketMQ")))
          .build();
    } catch (Exception e) {
      log.error("[鎺ㄩ€侀厤缃甝 瑙ｆ瀽閰嶇疆JSON寮傚父: {}", pushConfigJson, e);
      return getDefaultPushConfig();
    }
  }

  /** 瑙ｆ瀽HTTP閰嶇疆 */
  private UPPushBO.HttpPushConfig parseHttpConfig(JSONObject httpConfig) {
    if (httpConfig == null) {
      return UPPushBO.HttpPushConfig.builder().enable(false).support(false).build();
    }

    return UPPushBO.HttpPushConfig.builder()
        .url(httpConfig.getStr("url"))
        .enable(httpConfig.getBool("enable", false))
        .header(httpConfig.getStr("header"))
        .secret(httpConfig.getStr("secret"))
        .support(httpConfig.getBool("support", false))
        .build();
  }

  /** 瑙ｆ瀽MQTT閰嶇疆 */
  private UPPushBO.MqttPushConfig parseMqttConfig(JSONObject mqttConfig) {
    if (mqttConfig == null) {
      return UPPushBO.MqttPushConfig.builder().enable(false).support(false).build();
    }

    return UPPushBO.MqttPushConfig.builder()
        .url(mqttConfig.getStr("url"))
        .topic(mqttConfig.getStr("topic"))
        .enable(mqttConfig.getBool("enable", false))
        .support(mqttConfig.getBool("support", false))
        .password(mqttConfig.getStr("password"))
        .username(mqttConfig.getStr("username"))
        .build();
  }

  /** 瑙ｆ瀽Kafka閰嶇疆 */
  private UPPushBO.KafkaPushConfig parseKafkaConfig(JSONObject kafkaConfig) {
    if (kafkaConfig == null) {
      return UPPushBO.KafkaPushConfig.builder().enable(false).support(false).build();
    }

    return UPPushBO.KafkaPushConfig.builder()
        .enable(kafkaConfig.getBool("enable", false))
        .support(kafkaConfig.getBool("support", false))
        .build();
  }

  /** 瑙ｆ瀽RocketMQ閰嶇疆 */
  private UPPushBO.RocketMQPushConfig parseRocketMQConfig(JSONObject rocketMQConfig) {
    if (rocketMQConfig == null) {
      return UPPushBO.RocketMQPushConfig.builder().enable(false).support(false).build();
    }

    return UPPushBO.RocketMQPushConfig.builder()
        .enable(rocketMQConfig.getBool("enable", false))
        .support(rocketMQConfig.getBool("support", false))
        .build();
  }

  /**
   * 鑾峰彇榛樿鎺ㄩ€侀厤缃?   *
   * @return 榛樿閰嶇疆
   */
  private UPPushBO getDefaultPushConfig() {
    return UPPushBO.builder()
        .http(UPPushBO.HttpPushConfig.builder().enable(false).support(false).build())
        .mqtt(UPPushBO.MqttPushConfig.builder().enable(false).support(false).build())
        .kafka(UPPushBO.KafkaPushConfig.builder().enable(false).support(false).build())
        .rocketMQ(UPPushBO.RocketMQPushConfig.builder().enable(false).support(false).build())
        .build();
  }
}

