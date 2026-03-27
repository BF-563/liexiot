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

package cn.universal.core.service;

import cn.universal.core.message.UPRequest;
import java.util.List;

/** 涓婅锛岃繘琛屼笟鍔″鐞嗗拰杞彂 */
public interface IUP {

  /** 杩斿洖鏈嶅姟鍚嶇О */
  String name();

  default void asyncUP(String request) {}

  default void asyncUP(UPRequest request) {}

  /** 涓婅澶勭悊 */
  default Object debugUP(String upMsg) {
    return null;
  }

  /** 涓婅澶勭悊 */
  default Object up(String upMsg) {
    return null;
  }

  /** */
  default List up(UPRequest request) {
    return null;
  }

  /** 妯℃嫙涓婅寮傛 */
  default void debugAsyncUP(String debugMsg) {}

  /**
   * 閲嶆柊鍙戦€佷簯绔寚浠?   *
   * @param productKey 浜у搧key
   * @param deviceId 璁惧搴忓垪鍙?   */
  default void resendStoreCommand(String productKey, String deviceId) {}
}

