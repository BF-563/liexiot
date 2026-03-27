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

package cn.universal.mqtt.protocol.system;

import cn.universal.mqtt.protocol.entity.MQTTProductConfig;

/**
 * 绯荤粺MQTT鐘舵€佹彁渚涜€呮帴鍙? *
 * <p>鐢ㄤ簬瑙ｅ喅SystemMqttManager鍜孧qttConfigService涔嬮棿鐨勫惊鐜緷璧栭棶棰?鍙毚闇插繀瑕佺殑鐘舵€佹煡璇㈡柟娉曪紝閬垮厤鐩存帴渚濊禆鍏蜂綋瀹炵幇
 *
 * @author gitee.com/LiexIoT
 * @version 1.0
 * @since 2025/1/20
 */
public interface SysMQTTStatusProvider {

  /**
   * 绯荤粺MQTT鏄惁鍚敤
   *
   * @return true-鍚敤, false-鏈惎鐢?   */
  boolean isEnabled();

  /**
   * 绯荤粺MQTT鏄惁宸茶繛鎺?   *
   * @return true-宸茶繛鎺? false-鏈繛鎺?   */
  boolean isConnected();

  /**
   * 鑾峰彇绯荤粺MQTT閰嶇疆淇℃伅
   *
   * @return 绯荤粺MQTT閰嶇疆锛屽鏋滄湭鍚敤鍒欒繑鍥瀗ull
   */
  MQTTProductConfig getConfig();

  /**
   * 浜у搧鏄惁浣跨敤绯荤粺鍐呯疆MQTT
   *
   * @param productKey
   * @return
   */
  boolean isUseSysMQTT(String productKey);
}

