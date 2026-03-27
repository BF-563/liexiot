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

import cn.hutool.core.util.StrUtil;
import cn.universal.admin.system.service.IoTDeviceSubscribeService;
import cn.universal.common.annotation.Log;
import cn.universal.common.domain.R;
import cn.universal.common.enums.BusinessType;
import cn.universal.common.exception.IoTException;
import cn.universal.persistence.entity.IoTDeviceSubscribe;
import cn.universal.persistence.page.TableDataInfo;
import cn.universal.persistence.query.AjaxResult;
import cn.universal.security.BaseController;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 璁惧鍒嗙粍Controller
 *
 * @since 2025-12-30
 */
@RestController
@Tag(name = "缃戠粶缁勪欢", description = "mqtt,http..")
@RequestMapping("/admin/v1/subscribe")
public class IoTDeviceSubscribeController extends BaseController {

  @Autowired private IoTDeviceSubscribeService devSubscribeService;

  /** 鏌ヨ璁㈤槄鍒楄〃 */
  @GetMapping(value = "/list")
  public TableDataInfo list(IoTDeviceSubscribe sub) {
    startPage();
    if (StrUtil.isBlank(sub.getProductKey()) || StrUtil.isBlank(sub.getIotId())) {
      throw new IoTException("缂哄皯蹇呰鍙傛暟");
    }
    List<IoTDeviceSubscribe> list = devSubscribeService.selectDevSubscribeList(sub);
    return getDataTable(list);
  }

  /** 鏌ョ湅璁㈤槄璇︽儏 */
  @GetMapping(value = "/{id}")
  public AjaxResult info(@PathVariable("id") String id) {
    return AjaxResult.success(devSubscribeService.selectDevInstanceById(id));
  }

  /** 淇敼璁㈤槄鐘舵€?*/
  @PostMapping(value = "/update")
  @Log(title = "淇敼璁㈤槄鐘舵€?, businessType = BusinessType.OTHER)
  public R updateSubscribe(@RequestBody IoTDeviceSubscribe sub) {
    return devSubscribeService.updateDevSubscribe(sub);
  }

  /** 鏂板璁㈤槄 */
  @PostMapping(value = "/add")
  @Log(title = "璁惧鏂板璁㈤槄", businessType = BusinessType.OTHER)
  public R bindSubscribe(@RequestBody IoTDeviceSubscribe sub) {
    return devSubscribeService.insertDevSubscribe(sub);
  }

  @PostMapping(value = "/delete/{productKey}/{iotId}")
  @Log(title = "璁惧鍒犻櫎璁㈤槄", businessType = BusinessType.OTHER)
  public R unBindSubscribe(
      @PathVariable("productKey") String productKey,
      @PathVariable("iotId") String iotId,
      @RequestBody Long[] ids) {
    return devSubscribeService.deleteDevSubscribe(productKey, iotId, ids);
  }
}

