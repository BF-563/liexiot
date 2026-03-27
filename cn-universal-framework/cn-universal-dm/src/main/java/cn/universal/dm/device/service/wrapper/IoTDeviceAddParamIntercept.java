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

package cn.universal.dm.device.service.wrapper;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONArray;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import cn.universal.common.constant.IoTConstant.DownCmd;
import cn.universal.common.domain.R;
import cn.universal.common.exception.IoTErrorCode;
import cn.universal.common.exception.IoTException;
import cn.universal.core.message.DownRequest;
import cn.universal.dm.device.service.impl.IoTProductDeviceService;
import cn.universal.persistence.base.IoTDownWrapper;
import cn.universal.persistence.entity.IoTProduct;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * 璁惧娣诲姞鐨勯澶勭悊锛屽弬鏁版牎楠岋紝璁惧缂栧彿鍜屼骇鍝佹牎楠? *
 * @author gitee.com/LiexIoT
 * @version 1.0
 * @since 2023/1/20
 */
@Service("ioTDeviceAddParamIntercept")
@Slf4j
public class IoTDeviceAddParamIntercept implements IoTDownWrapper {

  private String CUSTOM_FIELD = "customField";

  private String STOCK_DEVICE_CHECK = "stockDeviceCheck";
  private String RELATED_PRODUCT_KEY = "canNotRelateProductKey";

  @Resource private IoTProductDeviceService iotProductDeviceService;

  @Override
  public R beforeDownAction(IoTProduct product, Object data, DownRequest downRequest) {
    // 鍙傛暟鎷︽埅
    paramIntercept(product, data, downRequest);

    return null;
  }

  /**
   * 鎷︽埅鑷畾涔夊弬鏁版槸鍚﹁鑼?   *
   * @param product
   * @param data
   * @param downRequest
   */
  private void paramIntercept(IoTProduct product, Object data, DownRequest downRequest) {
    if (downRequest.isAllowInsert()) {
      return;
    }
    if (product != null
        && StrUtil.isNotBlank(product.getThirdConfiguration())
        && DownCmd.DEV_ADD.equals(downRequest.getCmd())) {
      boolean flag = false;
      String result = null;
      try {
        JSONObject jsonObject = JSONUtil.parseObj(product.getThirdConfiguration());
        JSONArray customFields = jsonObject.getJSONArray(CUSTOM_FIELD);
        if (jsonObject == null || customFields == null || customFields.size() <= 0) {
          return;
        }
        StringBuilder builder = new StringBuilder("浜у搧[" + product.getName() + "]data涓殑蹇呭～鍙傛暟涓嶈兘涓虹┖,");
        for (Object obj : customFields) {
          JSONObject object = (JSONObject) obj;
          Object fieldValue = BeanUtil.getFieldValue(data, object.getStr("id"));
          if (fieldValue == null) {
            builder
                .append(object.getStr("id"))
                .append("(")
                .append(object.getStr("name"))
                .append(")")
                .append(",");
            flag = true;
          }
        }
        result = builder.substring(0, builder.length() - 1);
      } catch (Exception e) {
        log.warn("鏍￠獙CUSTOM_FIELD瀛楁鍑洪敊={}", e);
      }
      if (flag) {
        throw new IoTException(result, IoTErrorCode.DEV_ADD_ERROR.getCode());
      }
    }
  }
}

