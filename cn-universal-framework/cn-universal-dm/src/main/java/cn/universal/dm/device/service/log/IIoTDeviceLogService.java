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

package cn.universal.dm.device.service.log;

import cn.hutool.json.JSONObject;
import cn.universal.persistence.base.BaseUPRequest;
import cn.universal.persistence.dto.IoTDeviceDTO;
import cn.universal.persistence.entity.IoTDeviceEvents;
import cn.universal.persistence.entity.IoTDeviceLog;
import cn.universal.persistence.entity.IoTProduct;
import cn.universal.persistence.entity.vo.IoTDeviceLogMetadataVO;
import cn.universal.persistence.entity.vo.IoTDeviceLogVO;
import cn.universal.persistence.query.LogQuery;
import cn.universal.persistence.query.PageBean;

/**
 * @author gitee.com/LiexIoT
 * @version 1.0
 * @since 2025/9/23
 */
public interface IIoTDeviceLogService {

  /**
   * @return 瀛樺偍绛栫暐
   */
  String getPolicy();

  /**
   * 淇濆瓨鏃ュ織娑堟伅
   *
   * @param upRequest 涓婅娑堟伅
   * @param ioTDeviceDTO 璁惧淇℃伅
   * @param ioTProduct 浜у搧淇℃伅
   */
  void saveDeviceLog(BaseUPRequest upRequest, IoTDeviceDTO ioTDeviceDTO, IoTProduct ioTProduct);

  /**
   * 淇濆瓨鏃ュ織娑堟伅
   *
   * @param ioTDeviceLog 鏃ュ織娑堟伅
   * @param ioTDeviceDTO 璁惧淇℃伅
   * @param ioTProduct 浜у搧淇℃伅
   */
  default void saveDeviceLog(
      IoTDeviceLog ioTDeviceLog, IoTDeviceDTO ioTDeviceDTO, IoTProduct ioTProduct) {}

  /**
   * 鏌ヨ璁惧鏃ュ織
   *
   * @param logQuery 鏌ヨ鏉′欢
   * @return list
   */
  PageBean<IoTDeviceLogVO> pageList(LogQuery logQuery);

  /** 鏃ュ織璇︽儏 */
  IoTDeviceLogVO queryById(LogQuery logQuery);

  /**
   * 浜嬩欢璇︽儏
   *
   * @param productKey 浜у搧鏍囧織
   */
  PageBean<IoTDeviceEvents> queryEventTotal(String productKey, String iotId);

  /** 鏌ヨ鍗曞睘鎬ф垨浜嬩欢鏃ュ織 */
  PageBean<IoTDeviceLogMetadataVO> queryLogMeta(LogQuery logQuery);

  /**
   * @return 瀛樺偍閰嶇疆淇℃伅
   */
  JSONObject configMetadata();
}

