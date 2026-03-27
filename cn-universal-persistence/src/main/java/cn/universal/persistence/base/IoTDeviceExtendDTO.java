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

import cn.universal.core.message.DownRequest;

/** 鏍规嵁浜у搧鑷畾涔夋墿灞曞疄鐜?*/
public interface IoTDeviceExtendDTO {

  String productKey();

  /**
   * 涓嬭鎵╁睍
   *
   * @param downRequest
   */
  default void downExt(DownRequest downRequest) {}

  /**
   * 涓婅鎵╁睍
   *
   * @param downRequest
   */
  default void upExt(BaseUPRequest downRequest) {}
}

