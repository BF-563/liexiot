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

package cn.universal.admin.platform.service.impl;

import cn.universal.admin.platform.service.IIoTDevLogService;
import cn.universal.admin.platform.service.IIoTProductService;
import cn.universal.persistence.entity.IoTDeviceEvents;
import cn.universal.persistence.entity.bo.IoTDeviceLogBO;
import cn.universal.persistence.entity.vo.IoTDeviceLogVO;
import cn.universal.persistence.mapper.IoTDeviceLogMapper;
import cn.universal.persistence.query.LogQuery;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * 璁惧鏃ュ織Service涓氬姟灞傚鐞? *
 * @since 2025-12-30
 */
@Service
public class IoTDevLogServiceImpl implements IIoTDevLogService {

  @Autowired private IoTDeviceLogMapper ioTDeviceLogMapper;

  @Autowired private IIoTProductService devProductService;

  /** 鍒嗛〉鏌ヨ璁惧鏃ュ織鍒楄〃 */
  @Override
  public List<IoTDeviceLogVO> queryPageList(IoTDeviceLogBO bo) {
    return ioTDeviceLogMapper.queryLogPageList(bo);
  }

  /** 鏍规嵁鏃ュ織id鏌ヨ鏃ュ織璇︽儏 */
  @Override
  public IoTDeviceLogVO queryById(LogQuery logQuery) {
    IoTDeviceLogVO ioTDeviceLogVO = ioTDeviceLogMapper.queryLogById(logQuery);
    //    IoTDeviceLogVO ioTDeviceLogVO = BeanUtil.toBean(devLog, IoTDeviceLogVO.class);
    return ioTDeviceLogVO;
  }

  /**
   * 鑾峰彇璁惧浜嬩欢鐨勭粺璁′俊鎭?   *
   * @param productId 浜у搧Id
   * @param iotId 璁惧id
   */
  @Override
  public List<IoTDeviceEvents> queryEventTotal(String productId, String iotId) {
    List<IoTDeviceEvents> list = devProductService.selectDevEvents(productId);
    for (IoTDeviceEvents devEvent : list) {
      List<String> events = ioTDeviceLogMapper.queryEventTotalByEventAndId(devEvent.getId(), iotId);
      int size = events.size();
      if (size > 0) {
        devEvent.setTime(events.get(0));
        devEvent.setQty(size >= 100 ? "99+" : String.valueOf(size));
      }
    }
    return list;
  }
}

