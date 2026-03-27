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

/**
 * MQTT閰嶇疆妫€鏌ュ櫒鎺ュ彛
 *
 * <p>鐢ㄤ簬瑙ｅ喅SystemMqttManager鍜孧qttConfigService涔嬮棿鐨勫惊鐜緷璧栭棶棰?鍙毚闇插繀瑕佺殑閰嶇疆妫€鏌ユ柟娉曪紝閬垮厤鐩存帴渚濊禆鍏蜂綋瀹炵幇
 *
 * @author gitee.com/LiexIoT
 * @version 1.0
 * @since 2025/1/20
 */
public interface ThirdMQTTConfigChecker {

  /**
   * @param productKey
   * @return
   */
  boolean supportMQTTNetwork(String productKey);

  /**
   * @param productKey
   * @return
   */
  boolean supportMQTTNetwork(String productKey, String networkUnionId);
}

