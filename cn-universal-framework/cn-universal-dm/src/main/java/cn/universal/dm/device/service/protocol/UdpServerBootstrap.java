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

package cn.universal.dm.device.service.protocol;

/**
 * UDP鏈嶅姟鍣ㄥ惎鍔ㄥ櫒鎺ュ彛
 *
 * <p>鐢ㄤ簬绠＄悊UDP鏈嶅姟鍣ㄧ殑鍚姩銆佸仠姝€侀噸鍚瓑鎿嶄綔
 *
 * @author gitee.com/LiexIoT
 * @version 1.0
 * @since 2025/1/9
 */
public interface UdpServerBootstrap {

  /**
   * 鍚姩浜у搧UDP鏈嶅姟鍣?   *
   * @param productKey 浜у搧Key
   * @return 鏄惁鍚姩鎴愬姛
   */
  boolean startProductUdpServer(String productKey);

  /**
   * 鍋滄浜у搧UDP鏈嶅姟鍣?   *
   * @param productKey 浜у搧Key
   * @return 鏄惁鍋滄鎴愬姛
   */
  boolean stopProductUdpServer(String productKey);

  /**
   * 閲嶅惎浜у搧UDP鏈嶅姟鍣?   *
   * @param productKey 浜у搧Key
   * @return 鏄惁閲嶅惎鎴愬姛
   */
  boolean restartProductUdpServer(String productKey);

  /**
   * 妫€鏌ヤ骇鍝乁DP鏈嶅姟鍣ㄦ槸鍚﹀瓨娲?   *
   * @param productKey 浜у搧Key
   * @return 鏄惁瀛樻椿
   */
  boolean isProductUdpServerAlive(String productKey);
}

