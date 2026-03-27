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

package cn.universal.rule.wrapper;

import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import cn.universal.common.domain.R;
import cn.universal.core.message.DownRequest;
import cn.universal.persistence.base.IoTDownWrapper;
import cn.universal.persistence.entity.IoTDevice;
import cn.universal.persistence.entity.IoTProduct;
import cn.universal.rule.fence.service.FenceService;
import jakarta.annotation.Resource;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

/**
 * @author gitee.com/LiexIoT
 * @version 1.0
 * @since 2023/8/10
 */
@Service("iotDownRuleService")
public class IoTDownRuleService implements IoTDownWrapper {

  @Resource private FenceService fenceService;

  @Override
  public R beforeFunctionOrConfigDown(
      IoTProduct product, IoTDevice ioTDevice, DownRequest downRequest) {
    // 澶勭悊鐢靛瓙鍥存爮
    if (StringUtils.isNotEmpty(product.getConfiguration())) {
      JSONObject jsonObject = JSONUtil.parseObj(product.getConfiguration());
      Boolean isGps = jsonObject.getBool("isGps");
      return isGps != null && isGps
          ? fenceService.callFenceFunction(product, ioTDevice, downRequest)
          : null;
    }
    return null;
  }
}

