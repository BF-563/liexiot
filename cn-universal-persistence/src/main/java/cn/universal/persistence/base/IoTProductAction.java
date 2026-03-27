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

import cn.universal.persistence.entity.IoTProduct;

/** 浜у搧锛堣澶囷級鍏ˋction鐢熷懡鍛ㄦ湡鎺ュ彛 */
public interface IoTProductAction extends IoTAction {

  /**
   * 浜у搧鍒涘缓
   *
   * @param productKey 浜у搧鍞竴鏍囪瘑
   * @param unionId 鍒涘缓鐢ㄦ埛
   */
  void create(String productKey, String unionId);

  /**
   * 璁惧涓婄嚎
   *
   * @param product 浜у搧瀵硅薄
   */
  void update(IoTProduct product);

  /**
   * 浜у搧鍒犻櫎
   *
   * @param productKey
   */
  void delete(String productKey);

  /**
   * 浜у搧鍚敤
   *
   * @param productKey
   */
  void enable(String productKey);

  /**
   * 浜у搧绂佺敤
   *
   * @param productKey
   */
  void disable(String productKey);

  /**
   * 浜у搧璁剧疆涓哄叕鍏变骇鍝?   *
   * @param productKey
   */
  void publish(String productKey);

  /**
   * 鐗╂ā鍨嬪垱寤?   *
   * @param productKey
   */
  default void metadataCreate(String productKey) {}

  /**
   * 鐗╂ā鍨嬫洿鏂?   *
   * @param productKey
   */
  default void metadataUpdate(String productKey) {}

  /**
   * 鐗╂ā鍨嬪垹闄?   *
   * @param productKey
   */
  default void metadataDelete(String productKey) {}
}

