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

package cn.universal.dm.device.service.push;

import cn.universal.dm.device.entity.IoTPushResult;
import cn.universal.persistence.base.BaseUPRequest;
import cn.universal.persistence.entity.bo.UPPushBO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/**
 * MQTT鎺ㄩ€佺瓥鐣ュ疄鐜? *
 * @author gitee.com/LiexIoT
 * @version 1.0
 * @since 2025/1/9
 */
@Slf4j
@Component
public class MqttPushStrategy implements PushStrategy {

  private UPPushBO.MqttPushConfig mqttConfig;

  public void setConfig(UPPushBO.MqttPushConfig mqttConfig) {
    this.mqttConfig = mqttConfig;
  }

  @Autowired
  @Qualifier("sysMQTTManager")
  private MQTTPushService mqttPushService;

  @Value("${mqtt.cfg.defined.thing:$thing}")
  private String thingPrefix;

  @Override
  public IoTPushResult execute(BaseUPRequest request, String messageJson) {
    if (mqttConfig == null) {
      log.warn("[MQTT鎺ㄩ€乚 閰嶇疆涓虹┖锛岃烦杩囨帹閫?);
      return IoTPushResult.failed(
          request.getIoTDeviceDTO().getThirdPlatform(),
          request.getProductKey(),
          request.getIotId(),
          "MQTT",
          messageJson,
          "閰嶇疆涓虹┖",
          "CONFIG_NULL");
    }
    try {
      // 鏋勫缓瀹屾暣鐨則opic,涓嶅厑璁镐慨鏀归粯璁や负
      // thingPrefix/${appid}/${productKey}/${deviceId}
      String fullTopic =
          thingPrefix
              + "/"
              + request.getIoTDeviceDTO().getAppId()
              + "/"
              + request.getProductKey()
              + "/"
              + request.getDeviceId();

      log.info("[MQTT鎺ㄩ€乚 鎺ㄩ€佸埌Topic: {}, 娑堟伅: {}", fullTopic, request.getIotId());

      mqttPushService.publishMessage(fullTopic, messageJson.getBytes(), 1, false);

      // 鏆傛椂杩斿洖鎴愬姛锛堝疄闄呭疄鐜版椂闇€瑕佹牴鎹甅QTT鎺ㄩ€佺粨鏋滆繑鍥烇級
      return IoTPushResult.success(
          request.getIoTDeviceDTO().getThirdPlatform(),
          request.getProductKey(),
          request.getIotId(),
          "MQTT",
          messageJson,
          System.currentTimeMillis());

    } catch (Exception e) {
      log.error("[MQTT鎺ㄩ€乚 鎺ㄩ€佸け璐? {}", request.getIotId(), e);
      return IoTPushResult.failed(
          request.getIoTDeviceDTO().getThirdPlatform(),
          request.getProductKey(),
          request.getIotId(),
          "MQTT",
          messageJson,
          "鎺ㄩ€佸紓甯? " + e.getMessage(),
          "PUSH_EXCEPTION");
    }
  }

  @Override
  public boolean isSupported() {
    return mqttConfig != null && mqttConfig.isSupport() && mqttConfig.isEnable();
  }
}

