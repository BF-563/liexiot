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

package cn.universal.mqtt.protocol.config;

import cn.universal.core.protocol.ProtocolModuleRuntimeRegistry;
import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;

/**
 * MQTT 鑷姩閰嶇疆绫? *
 * <p>Spring Boot鑷姩閰嶇疆鍏ュ彛 璐熻矗鎵弿鍜屾敞鍐孧QTT妯″潡鐨勬墍鏈夌粍浠? *
 * <p>MQTT浣滀负绯荤粺鏍稿績鍗忚锛屾€绘槸鍚敤锛屼笉鏀寔绂佺敤
 *
 * @version 2.0 @Author gitee.com/LiexIoT
 * @since 2025/1/20
 */
@Slf4j(topic = "mqtt")
@Configuration
@ComponentScan(basePackages = "cn.universal.mqtt.protocol")
public class MqttProtocolAutoConfiguration {

  @Autowired private MqttModuleInfo moduleInfo;

  public MqttProtocolAutoConfiguration() {
    log.info("[CORE_MQTT] MQTT鏍稿績妯″潡鑷姩閰嶇疆宸插惎鐢?);
  }

  @PostConstruct
  public void registerProtocol() {
    if (moduleInfo != null) {
      ProtocolModuleRuntimeRegistry.registerProtocol(moduleInfo);
      log.info("[MQTT鑷姩閰嶇疆] 鏍稿績鍗忚妯″潡宸叉敞鍐屽埌杩愯鏃舵敞鍐岃〃");
    }
  }

  @PreDestroy
  public void unregisterProtocol() {
    if (moduleInfo != null) {
      ProtocolModuleRuntimeRegistry.unregisterProtocol(moduleInfo.getCode());
      log.info("[MQTT鑷姩閰嶇疆] 鏍稿績鍗忚妯″潡宸蹭粠杩愯鏃舵敞鍐岃〃娉ㄩ攢");
    }
  }
}

