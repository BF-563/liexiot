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

package cn.universal.databridge.plugin;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 婧愯寖鍥存灇涓?瀹氫箟鏁版嵁妗ユ帴鐨勬簮鏁版嵁鑼冨洿
 *
 * @version 2.0 @Author gitee.com/LiexIoT
 * @since 2025/1/15
 */
@Getter
@AllArgsConstructor
public enum SourceScope {
  ALL_PRODUCTS("ALL_PRODUCTS", "鎵€鏈変骇鍝?, "閫傜敤浜庢墍鏈変骇鍝佺殑鏁版嵁妗ユ帴"),
  SPECIFIC_PRODUCTS("SPECIFIC_PRODUCTS", "鎸囧畾浜у搧", "閽堝鎸囧畾浜у搧鐨勬暟鎹ˉ鎺?),
  APPLICATION("APPLICATION", "搴旂敤绾у埆", "閽堝鐗瑰畾搴旂敤鐨勬暟鎹ˉ鎺?);

  private final String code;
  private final String name;
  private final String description;

  /** 鏍规嵁浠ｇ爜鑾峰彇婧愯寖鍥?*/
  public static SourceScope fromCode(String code) {
    for (SourceScope scope : values()) {
      if (scope.getCode().equals(code)) {
        return scope;
      }
    }
    throw new IllegalArgumentException("鏈煡鐨勬簮鑼冨洿: " + code);
  }
}

