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

package cn.universal.mqtt.protocol.third;

import cn.hutool.core.util.StrUtil;
import cn.universal.cache.annotation.MultiLevelCacheable;
import cn.universal.cache.strategy.CacheStrategy;
import cn.universal.common.enums.NetworkType;
import cn.universal.mqtt.protocol.entity.MQTTProductConfig;
import cn.universal.mqtt.protocol.system.SysMQTTStatusProvider;
import cn.universal.persistence.entity.Network;
import cn.universal.persistence.mapper.IoTProductMapper;
import cn.universal.persistence.mapper.NetworkMapper;
import jakarta.annotation.Resource;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import tk.mybatis.mapper.entity.Example;

/**
 * MQTT閰嶇疆鏈嶅姟
 *
 * <p>涓氬姟鑱氬悎鍏ュ彛锛岃仛鍚圠oader鍜孭arser锛岀粺涓€瀵瑰鏆撮湶鍔犺浇銆佺粺璁°€佹牎楠岀瓑鎺ュ彛銆?涓嶅寘鍚换浣曡В鏋愮粏鑺傦紝鍏ㄩ儴濮旀墭缁橫qttConfigParser銆?@Author gitee.com/LiexIoT
 *
 * @since 2025/1/20
 */
@Slf4j(topic = "mqtt")
@Service
public class ThirdMQTTConfigService implements ThirdMQTTConfigChecker {

  @Autowired private NetworkMapper networkMapper;
  @Resource private IoTProductMapper ioTProductMapper;
  @Autowired private ThirdMQTTConfigLoader thirdMQTTConfigLoader;

  @Autowired private SysMQTTStatusProvider sysMQTTStatusProvider;

  @Autowired private ThirdMQTTConfigParser thirdMQTTConfigParser;

  /** 鍔犺浇鎵€鏈塎QTT閰嶇疆锛圕LIENT+SERVER锛?*/
  public Map<String, MQTTProductConfig> loadAllConfigs() {
    Map<String, MQTTProductConfig> allConfigs = new HashMap<>();
    // 1. 鍔犺浇MQTT_CLIENT
    List<Network> clientNetworks = thirdMQTTConfigLoader.loadAllMqttClient();
    for (Network n : clientNetworks) {
      MQTTProductConfig config = thirdMQTTConfigParser.parse(n);
      if (config != null && config.isValid()) {
        allConfigs.put(config.getNetworkUnionId(), config);
      }
    }
    // 2. 鍔犺浇MQTT_SERVER
    List<Network> serverNetworks = thirdMQTTConfigLoader.loadAllMqttServer();
    for (Network n : serverNetworks) {
      MQTTProductConfig config = thirdMQTTConfigParser.parse(n);
      if (config != null && config.isValid()) {
        allConfigs.put(config.getNetworkUnionId(), config);
      }
    }
    log.info(
        "[MqttConfig] 閰嶇疆鍔犺浇瀹屾垚 CLIENT:{} SERVER:{} 鎬昏:{}",
        clientNetworks.size(),
        serverNetworks.size(),
        allConfigs.size());
    return allConfigs;
  }

  /** 鏍规嵁networkUnionId鑾峰彇鍗曚釜閰嶇疆 */
  public MQTTProductConfig getConfig(String networkUnionId) {
    if (StrUtil.isBlank(networkUnionId)) {
      return null;
    }
    try {
      List<Network> networks = networkMapper.selectByUnionId(networkUnionId);
      if (networks == null || networks.isEmpty()) {
        return null;
      }
      // 鍙栫涓€涓紙閫氬父unionId鏄敮涓€鐨勶級
      Network network = networks.get(0);
      return thirdMQTTConfigParser.parse(network, false);
    } catch (Exception e) {
      log.warn("[MqttConfig] 鑾峰彇閰嶇疆澶辫触: networkUnionId={}, error={}", networkUnionId, e.getMessage());
      return null;
    }
  }

  /** 妫€鏌ヤ骇鍝佹槸鍚︽湁涓撶敤閰嶇疆 */
  @Override
  public boolean supportMQTTNetwork(String productKey) {
    List<String> allKeys = thirdMQTTConfigLoader.getAllEnabledProductKeys();
    return allKeys.contains(productKey);
  }

  @Override
  @MultiLevelCacheable(
      cacheNames = "supportMQTTNetwork",
      key = "#productKey + ':' + #networkUnionId",
      l1Expire = 360,
      l2Expire = 720,
      strategy = CacheStrategy.WRITE_THROUGH)
  public boolean supportMQTTNetwork(String productKey, String networkUnionId) {
    String db = ioTProductMapper.selectNetworkUnionId(productKey);
    if (StrUtil.isBlank(networkUnionId)
        || StrUtil.isBlank(db)
        || !networkUnionId.equalsIgnoreCase(db)) {
      return false;
    }
    return true;
  }

  /** 鑾峰彇鎵€鏈夊凡鍚敤鐨刾roductKey */
  public List<String> getAllProductKeys() {
    return thirdMQTTConfigLoader.getAllEnabledProductKeys();
  }

  /** 鑾峰彇瀹屾暣鐨勯厤缃粺璁′俊鎭紙鍖呮嫭鎵€鏈夌被鍨嬶級 */
  public String getCompleteConfigStatistics() {
    try {
      // MQTT_CLIENT缁熻
      Example clientExample = new Example(Network.class);
      clientExample
          .createCriteria()
          .andIn("type", Stream.of(NetworkType.MQTT_CLIENT.getId()).collect(Collectors.toList()));
      int clientTotal = networkMapper.selectCountByExample(clientExample);

      clientExample
          .createCriteria()
          .andIn("type", Stream.of(NetworkType.MQTT_CLIENT.getId()).collect(Collectors.toList()))
          .andEqualTo("state", Boolean.TRUE);
      int clientEnabled = networkMapper.selectCountByExample(clientExample);

      // MQTT_SERVER缁熻
      Example serverExample = new Example(Network.class);
      serverExample.createCriteria().andIn("type", Arrays.asList(NetworkType.MQTT_SERVER.getId()));
      int serverTotal = networkMapper.selectCountByExample(serverExample);

      serverExample
          .createCriteria()
          .andIn("type", Arrays.asList(NetworkType.MQTT_SERVER.getId()))
          .andEqualTo("state", Boolean.TRUE);
      int serverEnabled = networkMapper.selectCountByExample(serverExample);

      // 绯荤粺MQTT缁熻
      int systemMqttCount = sysMQTTStatusProvider.isEnabled() ? 1 : 0;
      int systemMqttConnected = sysMQTTStatusProvider.isConnected() ? 1 : 0;

      StringBuilder stats = new StringBuilder();
      stats.append("MQTT瀹屾暣閰嶇疆缁熻:\n");
      stats.append("=== 鏁版嵁搴撻厤缃?===\n");
      stats
          .append("MQTT_CLIENT - 鎬绘暟: ")
          .append(clientTotal)
          .append(", 鍚敤: ")
          .append(clientEnabled)
          .append("\n");
      stats
          .append("MQTT_SERVER - 鎬绘暟: ")
          .append(serverTotal)
          .append(", 鍚敤: ")
          .append(serverEnabled)
          .append("\n");
      stats.append("=== 绯荤粺MQTT ===\n");
      stats
          .append("绯荤粺MQTT - 閰嶇疆: ")
          .append(systemMqttCount)
          .append(", 杩炴帴: ")
          .append(systemMqttConnected)
          .append("\n");
      stats.append("=== 鎬昏 ===\n");
      stats.append("鎬婚厤缃暟: ").append(clientTotal + serverTotal + systemMqttCount).append("\n");
      stats
          .append("鍚敤鏁? ")
          .append(clientEnabled + serverEnabled + systemMqttConnected)
          .append("\n");

      return stats.toString();

    } catch (Exception e) {
      log.error("[MqttConfig] 鑾峰彇瀹屾暣閰嶇疆缁熻澶辫触: ", e);
      return "閰嶇疆缁熻淇℃伅鑾峰彇澶辫触";
    }
  }

  /** 鑾峰彇鍚敤鐨勪骇鍝佹€绘暟锛堝寘鎷墍鏈夌被鍨嬶級 */
  public int getTotalEnabledProductCount() {
    try {
      Example example = new Example(Network.class);
      example
          .createCriteria()
          .andIn(
              "type",
              Arrays.asList(NetworkType.MQTT_CLIENT.getId(), NetworkType.MQTT_SERVER.getId()))
          .andEqualTo("state", Boolean.TRUE);

      int dbCount = networkMapper.selectCountByExample(example);
      int systemCount = sysMQTTStatusProvider.isEnabled() ? 1 : 0;

      return dbCount + systemCount;

    } catch (Exception e) {
      log.error("[MqttConfig] 鑾峰彇鍚敤浜у搧鎬绘暟澶辫触: ", e);
      return 0;
    }
  }

  /** 鑾峰彇閰嶇疆璇︾粏淇℃伅鍒楄〃 */
  public List<Map<String, Object>> getConfigDetails() {
    List<Map<String, Object>> details = Arrays.asList();

    try {
      Map<String, MQTTProductConfig> allConfigs = loadAllConfigs();

      details =
          allConfigs.entrySet().stream()
              .map(
                  entry -> {
                    MQTTProductConfig config = entry.getValue();
                    Map<String, Object> detail = new HashMap<>();
                    detail.put("unionId", config.getNetworkUnionId());
                    detail.put("networkType", config.getNetworkType());
                    detail.put("host", config.getHost());
                    detail.put("username", config.getUsername());
                    detail.put("subscribeTopics", config.getSubscribeTopics());
                    detail.put("enabled", config.isEnabled());
                    return detail;
                  })
              .collect(Collectors.toList());

      // 娣诲姞绯荤粺MQTT璇︽儏
      if (sysMQTTStatusProvider.isEnabled()) {
        Map<String, Object> systemDetail = new HashMap<>();
        systemDetail.put("productKey", "SYSTEM_MQTT_BROKER");
        systemDetail.put("networkType", "SYSTEM_MQTT");
        systemDetail.put("host", sysMQTTStatusProvider.getConfig().getHost());
        systemDetail.put("username", sysMQTTStatusProvider.getConfig().getUsername());
        systemDetail.put(
            "subscribeTopics", sysMQTTStatusProvider.getConfig().getSubscribeTopics().size());
        systemDetail.put("enabled", true);
        details.add(systemDetail);
      }

    } catch (Exception e) {
      log.error("[MqttConfig] 鑾峰彇閰嶇疆璇︽儏澶辫触: ", e);
    }

    return details;
  }
}

