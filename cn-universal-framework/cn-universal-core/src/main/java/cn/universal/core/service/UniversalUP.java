/*
 *
 * Copyright (c) 2025, cn-universal. All Rights Reserved.
 *
 * @Description: 鏈枃浠剁敱 gitee.com/LiexIoT 寮€鍙戝苟鎷ユ湁鐗堟潈锛屾湭缁忔巿鏉冧弗绂佹搮鑷晢鐢ㄣ€佸鍒舵垨浼犳挱銆? * @Author: gitee.com/LiexIoT
 * @Email: wo8335224@gmail.com
 * @Wechat: outlookFil
 *
 *
 */
package cn.universal.core.service;

public interface UniversalUP {

  /** 閫氱敤娑堟伅缁勪欢 */
  String name();

  /**
   * 涓婅娑堟伅鍏ュ彛绫?   *
   * @param msg 娑堟伅鍐呭
   */
  void up(String msg);

  /**
   * 閲嶆柊鍙戦€佷簯绔寚浠?   *
   * @param productKey 浜у搧key
   * @param deviceId 璁惧搴忓垪鍙?   */
  default void resendStoreCommand(String productKey, String deviceId) {}
}

