/*
 *
 * Copyright (c) 2025, LiexIoT. All Rights Reserved.
 *
 * @Description: 鏈枃浠剁敱 gitee.com/LiexIoTXin 寮€鍙戝苟鎷ユ湁鐗堟潈锛屾湭缁忔巿鏉冧弗绂佹搮鑷晢鐢ㄣ€佸鍒舵垨浼犳挱銆? * @Author: gitee.com/LiexIoTXin
 * @Email: wo8335224@gmail.com
 * @Wechat: outlookFil
 *
 *
 */
package cn.universal.dm.device.service.push;

/**
 * mqtt娑堟伅鎺ㄩ€佹帴鍙? *
 * @author gitee.com/LiexIoT
 * @version 1.0
 * @since 2025/08/30
 */
public interface MQTTPushService {

  /**
   * 娑堟伅鎺ㄩ€?   *
   * @param topic 涓婚
   * @param payload 鏈夋晥杞借嵎
   * @param qos qos
   * @param retained 鏄惁淇濆瓨
   * @return
   */
  boolean publishMessage(String topic, byte[] payload, int qos, boolean retained);
}

