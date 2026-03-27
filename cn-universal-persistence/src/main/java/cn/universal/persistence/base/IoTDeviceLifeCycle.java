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

import cn.universal.common.constant.IoTConstant.DevLifeCycle;
import cn.universal.core.message.DownRequest;
import cn.universal.persistence.dto.IoTDeviceDTO;

/**
 * 璁惧鐢熷懡鍛ㄦ湡鎺ュ彛
 *
 * <p>1.鍒涘缓璁惧
 *
 * <p>2.璁惧涓婄嚎鍜屼笅绾? *
 * <p>3.绂佺敤鍜屽惎鐢ㄨ澶? *
 * <p>4.鍒犻櫎璁惧
 *
 * @author gitee.com/LiexIoT
 * @version 1.0
 * @since 2023/1/20
 */
public interface IoTDeviceLifeCycle extends IoTAction {

  /**
   * 璁惧鍒涘缓
   *
   * @param productKey 浜у搧鍞竴鏍囪瘑
   * @param deviceId 璁惧缂栧彿
   */
  void create(String productKey, String deviceId, DownRequest downRequest);

  void online(String productKey, String deviceId);

  /**
   * 璁惧绂荤嚎
   *
   * @param productKey 浜у搧key
   * @param deviceId 璁惧缂栧彿
   */
  void offline(String productKey, String deviceId);

  /** 璁惧淇敼 */
  void update(String productKey, String deviceId, DownRequest downRequest);

  /**
   * 璁惧鍚敤
   *
   * @param iotId
   */
  void enable(String iotId);

  /**
   * 璁惧绂佺敤
   *
   * @param iotId
   */
  void disable(String iotId);

  /**
   * 璁惧鍒犻櫎
   *
   * @param ioTDeviceDTO
   */
  void delete(IoTDeviceDTO ioTDeviceDTO, DownRequest downRequest);

  /**
   * 鍒ゆ柇鐗╂ā鍨嬫槸鍚﹀畼鏂瑰鐞?   *
   * @param ioTDeviceDTO
   * @param devLifeCycle
   * @return
   */
  default boolean thirdSupport(IoTDeviceDTO ioTDeviceDTO, DevLifeCycle devLifeCycle) {
    return false;
  }

  /**
   * 鎸囦护涓嬪彂
   *
   * <p>涓昏鐢ㄤ簬缁熶竴璁板綍鏃ュ織锛屾帹閫佹秷鎭?   *
   * @param ioTDeviceDTO 璁惧淇℃伅
   * @param functions 鍔熻兘
   */
  default void command(IoTDeviceDTO ioTDeviceDTO, String commandId, Object functions) {}

  /**
   * 鎸囦护涓嬪彂
   *
   * <p>涓昏鐢ㄤ簬缁熶竴璁板綍鏃ュ織锛屾帹閫佹秷鎭?   *
   * @param ioTDeviceDTO 璁惧淇℃伅
   * @param functions 鍔熻兘
   */
  default void commandSuccess(IoTDeviceDTO ioTDeviceDTO, String commandId, Object functions) {}

  /**
   * 鎸囦护鍥炲
   *
   * <p>涓昏鐢ㄤ簬缁熶竴璁板綍鏃ュ織锛屾帹閫佹秷鎭?   *
   * @param ioTDeviceDTO 璁惧淇℃伅
   * @param resp 鍔熻兘
   */
  default void commandResp(IoTDeviceDTO ioTDeviceDTO, String commandId, Object resp) {}
}

