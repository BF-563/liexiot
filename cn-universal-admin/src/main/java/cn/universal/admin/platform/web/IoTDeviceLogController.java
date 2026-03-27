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

package cn.universal.admin.platform.web;

import cn.universal.dm.device.service.log.IIoTDeviceDataService;
import cn.universal.persistence.entity.IoTDeviceEvents;
import cn.universal.persistence.entity.vo.IoTDeviceLogMetadataVO;
import cn.universal.persistence.entity.vo.IoTDeviceLogVO;
import cn.universal.persistence.page.TableDataInfo;
import cn.universal.persistence.query.LogQuery;
import cn.universal.persistence.query.PageBean;
import cn.universal.security.BaseController;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** */
@RestController
@RequestMapping("/admin/v2/device/log")
public class IoTDeviceLogController extends BaseController {

  @Autowired private IIoTDeviceDataService iIoTDeviceDataService;

  /** 鏌ヨ璁惧鏃ュ織鍒楄〃 */
  @GetMapping("/list/inner")
  public PageBean<IoTDeviceLogVO> listInner(@Validated LogQuery logQuery) {
    PageBean<IoTDeviceLogVO> devLogVoPageBean = iIoTDeviceDataService.pageList(logQuery);
    return devLogVoPageBean;
  }

  /** 灞炴€ф秷鎭?*/
  @GetMapping("/meta/list")
  public PageBean<IoTDeviceLogMetadataVO> logMeta(LogQuery logQuery) {
    PageBean<IoTDeviceLogMetadataVO> devLogMetaVoPageBean =
        iIoTDeviceDataService.queryLogMeta(logQuery);
    return devLogMetaVoPageBean;
  }

  /**
   * 鑾峰彇璁惧浜嬩欢鐨勭粺璁′俊鎭?   *
   * @param productKey 浜у搧key
   * @param iotId 璁惧id
   */
  @GetMapping("/event/total/{productKey}/{iotId}")
  public TableDataInfo<IoTDeviceEvents> getEventTotal(
      @PathVariable("productKey") String productKey, @PathVariable("iotId") String iotId) {
    PageBean<IoTDeviceEvents> devEventsPageBean =
        iIoTDeviceDataService.queryEventTotal(productKey, iotId);
    return getDataTable(
        devEventsPageBean.getList(), Integer.parseInt(devEventsPageBean.getTotalCount() + ""));
  }

  /** 鏌ヨ璁惧鏃ュ織鍒楄〃 */
  @GetMapping("/list")
  public TableDataInfo<IoTDeviceLogVO> list(@Validated LogQuery logQuery) {
    PageBean<IoTDeviceLogVO> devLogVoPageBean = iIoTDeviceDataService.pageList(logQuery);
    return getDataTable(
        devLogVoPageBean.getList(), Integer.parseInt(devLogVoPageBean.getTotalCount() + ""));
  }
}

