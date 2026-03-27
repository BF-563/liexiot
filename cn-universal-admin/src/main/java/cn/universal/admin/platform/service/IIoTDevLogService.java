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

package cn.universal.admin.platform.service;

import cn.universal.persistence.entity.IoTDeviceEvents;
import cn.universal.persistence.entity.bo.IoTDeviceLogBO;
import cn.universal.persistence.entity.vo.IoTDeviceLogVO;
import cn.universal.persistence.query.LogQuery;
import java.util.List;

/**
 * 璁惧鏃ュ織Service鎺ュ彛
 *
 * @since 2025-12-30
 */
public interface IIoTDevLogService {

  /** 鍒嗛〉鏌ヨ璁惧鏃ュ織鍒楄〃 */
  List<IoTDeviceLogVO> queryPageList(IoTDeviceLogBO bo);

  /** 鏍规嵁鏃ュ織id鏌ヨ鏃ュ織璇︽儏 */
  IoTDeviceLogVO queryById(LogQuery logQuery);

  /**
   * 鑾峰彇璁惧浜嬩欢鐨勭粺璁′俊鎭?   *
   * @param productId 浜у搧Id
   * @param iotId 璁惧id
   */
  List<IoTDeviceEvents> queryEventTotal(String productId, String iotId);
}

