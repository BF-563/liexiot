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

import cn.universal.common.enums.NetworkType;
import cn.universal.mqtt.protocol.topic.MQTTTopicManager;
import cn.universal.persistence.entity.Network;
import cn.universal.persistence.mapper.IoTProductMapper;
import cn.universal.persistence.mapper.NetworkMapper;
import java.util.List;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import tk.mybatis.mapper.entity.Example;

/**
 * MQTT閰嶇疆鏁版嵁搴撳姞杞藉櫒
 *
 * <p>鍙礋璐ｄ粠鏁版嵁搴撳姞杞絅etwork瀹炰綋锛屼笉鍋氫换浣曡В鏋愬拰涓氬姟鎷艰銆?鏀寔鎸夌被鍨嬨€佹寜productKey銆佸叏閮ㄥ惎鐢ㄧ瓑澶氱鏌ヨ鏂瑰紡銆?@Author gitee.com/LiexIoT
 *
 * @since 2025/1/20
 */
@Slf4j(topic = "mqtt")
@Service
public class ThirdMQTTConfigLoader {

  @Autowired private NetworkMapper networkMapper;
  @Autowired private IoTProductMapper ioTProductMapper;

  @Autowired private MQTTTopicManager mqttTopicManager;

  @Autowired private ThirdMQTTConfigParser configParser;

  /** 鎸夌被鍨嬪姞杞芥墍鏈塏etwork */
  public List<Network> loadByType(String type) {
    Example example = new Example(Network.class);
    example.createCriteria().andEqualTo("type", type).andEqualTo("state", Boolean.TRUE);
    return networkMapper.selectByExample(example);
  }

  /** 鍔犺浇鎵€鏈塎QTT_CLIENT绫诲瀷 */
  public List<Network> loadAllMqttClient() {
    return loadByType(NetworkType.MQTT_CLIENT.getId());
  }

  /** 鍔犺浇鎵€鏈塎QTT_SERVER绫诲瀷 */
  public List<Network> loadAllMqttServer() {
    return loadByType(NetworkType.MQTT_SERVER.getId());
  }

  /** 鑾峰彇鎵€鏈夊凡鍚敤鐨刾roductKey */
  public List<String> getAllEnabledProductKeys() {
    return ioTProductMapper.selectAllEnableNetworkProductKey();
  }
}

