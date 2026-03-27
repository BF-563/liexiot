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

package cn.universal.persistence.base;

import java.util.List;

/**
 * @author gitee.com/LiexIoT
 * @version 1.0
 * @since 2023/8/10
 */
public interface IoTUPWrapper<T> {

  /**
   * 鎺ㄩ€佸墠缃鐞嗭紝瑙勫垯寮曟搸锛屽満鏅仈鍔?   *
   * @param downRequests 娑堟伅鍘熸枃
   */
  default void beforePush(List<T> downRequests) {}

  /**
   * mqtt 鎺ㄩ€?   *
   * @param topic 涓婚
   * @param message 娑堟伅
   */
  default void mqttPush(String topic, String message) {}

  default void tcpPush(String applicationId, String productKey, String message) {}
}

