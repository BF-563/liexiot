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
 * 鍗忚闆嗙兢鏈嶅姟鎺ュ彛
 *
 * <p>鐢ㄤ簬绠＄悊鍗忚鏈嶅姟鍣ㄧ殑闆嗙兢鎿嶄綔锛屽寘鎷惎鍔ㄣ€佸仠姝€侀噸鍚瓑闆嗙兢鍖栨搷浣? *
 * @author gitee.com/LiexIoT
 * @version 1.0
 * @since 2025/1/9
 */
public interface ProtocolClusterService {

  /**
   * 闆嗙兢鍚姩锛堟湰鍦板惎鍔?+ 骞挎挱锛?   *
   * @param productKey 浜у搧Key
   * @return 鏄惁鍚姩鎴愬姛
   */
  boolean start(String productKey);

  /**
   * 闆嗙兢鍋滄锛堟湰鍦板仠姝?+ 骞挎挱锛?   *
   * @param productKey 浜у搧Key
   * @return 鏄惁鍋滄鎴愬姛
   */
  boolean stop(String productKey);

  /**
   * 闆嗙兢閲嶅惎锛堟湰鍦伴噸鍚?+ 骞挎挱锛?   *
   * @param productKey 浜у搧Key
   * @return 鏄惁閲嶅惎鎴愬姛
   */
  boolean restart(String productKey);

  /**
   * 鏈湴鍚姩锛堜笉骞挎挱锛?   *
   * @param productKey 浜у搧Key
   * @return 鏄惁鍚姩鎴愬姛
   */
  boolean startLocal(String productKey);

  /**
   * 鏈湴鍋滄锛堜笉骞挎挱锛?   *
   * @param productKey 浜у搧Key
   * @return 鏄惁鍋滄鎴愬姛
   */
  boolean stopLocal(String productKey);

  /**
   * 鏈湴閲嶅惎锛堜笉骞挎挱锛?   *
   * @param productKey 浜у搧Key
   * @return 鏄惁閲嶅惎鎴愬姛
   */
  boolean restartLocal(String productKey);

  /**
   * 妫€鏌ヤ骇鍝佹湇鍔″櫒鏄惁瀛樻椿
   *
   * @param productKey 浜у搧Key
   * @return 鏄惁瀛樻椿
   */
  default boolean isProductServerAlive(String productKey) {
    return false;
  }
}

