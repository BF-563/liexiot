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

package cn.universal.dm.device.service;

import cn.hutool.json.JSONObject;
import cn.universal.core.service.ICodecService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * 涓嬪彂鎶借薄宸ュ叿绫? *
 * @author gitee.com/LiexIoT
 * @version 1.0
 * @since 2025/8/9 10:50
 */
@Slf4j
public abstract class AbstractDownService<T> extends AbstratIoTService {

  @Autowired protected ICodecService iCodecService;

  /**
   * 娑堟伅杞崲鍜岀紪瑙ｇ爜
   *
   * @param request
   * @return
   */
  protected abstract T convert(String request);

  protected String encodeWithShadow(String productKey, String deviceId, String payload) {
    JSONObject jsonObject = getProductConfiguration(productKey);
    JSONObject context = null;
    if (jsonObject != null) {
      // 涓婅鎶ユ枃鏄惁闇€瑕侀檮鍔犲奖瀛?      Boolean requireDownShadow = jsonObject.getBool("requireDownShadow", false);
      if (requireDownShadow) {
        context = iotDeviceShadowService.getDeviceShadowObj(productKey, deviceId);
      }
    }
    // 浣跨敤鏂扮殑缁熶竴缂栬В鐮佹湇鍔?    return iCodecService.encode(productKey, payload, context);
  }
}

