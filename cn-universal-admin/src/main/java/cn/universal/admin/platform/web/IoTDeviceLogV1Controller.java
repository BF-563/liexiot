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

import cn.universal.admin.platform.service.IIoTDevLogService;
import cn.universal.persistence.entity.IoTDeviceEvents;
import cn.universal.persistence.entity.bo.IoTDeviceLogBO;
import cn.universal.persistence.entity.vo.IoTDeviceLogVO;
import cn.universal.persistence.page.TableDataInfo;
import cn.universal.security.BaseController;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 璁惧鏃ュ織Controller @Author ruoyi
 *
 * @since 2025-09-08
 */
// @Tag(name = "璁惧鏃ュ織鎺у埗鍣?, description = "璁惧鏃ュ織绠＄悊")
@RestController
@RequestMapping("/admin/v1/device/log")
public class IoTDeviceLogV1Controller extends BaseController {

  @Autowired private IIoTDevLogService devLogService;

  /** 鏌ヨ璁惧鏃ュ織鍒楄〃 */
  // @Operation(summary = "鏌ヨ璁惧鏃ュ織鍒楄〃")
  @GetMapping("/list")
  public TableDataInfo<IoTDeviceLogVO> list(@Validated IoTDeviceLogBO bo) {
    startPage();
    List<IoTDeviceLogVO> ioTDeviceLogVOS = devLogService.queryPageList(bo);
    return getDataTable(ioTDeviceLogVOS);
  }

  /** 鑾峰彇璁惧鏃ュ織璇︾粏淇℃伅 */
  // @Operation(summary = "鑾峰彇璁惧鏃ュ織璇︾粏淇℃伅")
  //  @GetMapping("/id")
  //  public AjaxResult<IoTDeviceLogVO> getInfo(@NotNull(message = "涓婚敭涓嶈兘涓虹┖") Long id) {
  //    return AjaxResult.success(devLogService.queryById(id));
  //  }

  /**
   * 鑾峰彇璁惧浜嬩欢鐨勭粺璁′俊鎭?   *
   * @param productId 浜у搧Id
   * @param iotId 璁惧id
   */
  // @Operation(summary = "鑾峰彇璁惧浜嬩欢鐨勭粺璁′俊鎭?)
  @GetMapping("/event/total/{productId}/{iotId}")
  public TableDataInfo<IoTDeviceEvents> getEventTotal(
      @PathVariable("productId") String productId, @PathVariable("iotId") String iotId) {
    List<IoTDeviceEvents> devLogVos = devLogService.queryEventTotal(productId, iotId);
    return getDataTable(devLogVos);
  }
}

