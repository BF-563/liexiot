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

package cn.universal.admin.system.service.impl;

import cn.hutool.core.exceptions.ExceptionUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONUtil;
import cn.universal.common.exception.CodecException;
import cn.universal.core.protocol.jar.ProtocolCodecJar;
import cn.universal.core.protocol.jscrtipt.ProtocolCodecJscript;
import cn.universal.core.protocol.magic.ProtocolCodecMagic;
import cn.universal.core.protocol.support.ProtocolCodecSupport;
import cn.universal.core.protocol.support.ProtocolSupportDefinition;
import cn.universal.core.service.ICodecService;
import cn.universal.dm.device.service.impl.IoTProductDeviceService;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/** 鍦ㄧ嚎缂栬В鐮佽浆鎹㈡祴璇?*/
@Service("messageCodecService")
@Slf4j
public class IoTDeviceMessageCodecService {

  @Resource private IoTProductDeviceService iotProductDeviceService;

  @Autowired private ICodecService codecService;

  // 棰勮В鏋?  public Object preDecode(String productKey, Object payload) {
    if (productKey == null || payload == null) {
      return null;
    }
    try {
      Object result = codecService.preDecode(productKey, JSONUtil.toJsonStr(payload), null);
      log.info("浜у搧缂栧彿={} 鍘熷鎶ユ枃={} , preDecode瑙ｇ爜={}", productKey, payload, JSONUtil.toJsonStr(result));
      return result;
    } catch (Exception e) {
      log.info(
          "浜у搧缂栧彿={} 鍘熷鎶ユ枃={} , preDecode瑙ｇ爜寮傚父", productKey, payload, ExceptionUtil.getRootCause(e));
      return payload;
    }
  }

  // 涓婅瑙ｇ爜
  public Object decode(String productKey, String payload) throws CodecException {
    if (StrUtil.isBlank(payload)) {
      return null;
    }
    try {
      Object result = codecService.decode(productKey, payload);
      log.info("浜у搧缂栧彿={} 鍘熷鎶ユ枃={} , 瑙ｇ爜={}", productKey, payload, JSONUtil.toJsonStr(result));
      return result;
    } catch (Exception e) {
      log.error("浜у搧缂栧彿={} 鍘熷鎶ユ枃={} , 瑙ｇ爜寮傚父", productKey, payload, e);
      return null;
    }
  }

  // 涓嬭缂栫爜
  public String encode(String productKey, String payload) throws CodecException {
    try {
      String result = codecService.encode(productKey, payload);
      log.info("浜у搧缂栧彿={} 鍘熷鎶ユ枃={} , 缂栫爜={}", productKey, payload, JSONUtil.toJsonStr(result));
      return result;
    } catch (Exception e) {
      log.error("浜у搧缂栧彿={} 鍘熷鎶ユ枃={} , 缂栫爜寮傚父", productKey, payload, e);
      return null;
    }
  }

  /**
   * 鏌ヨ浜у搧鐨勮В鐮?   *
   * @param productKey
   * @return
   */
  protected ProtocolSupportDefinition selectDevProtocolDef(String productKey) {
    return iotProductDeviceService.selectProtocolDef(productKey);
  }

  /**
   * 鑾峰彇缂栬В鐮佹彃浠讹紝宸ョ▼妯″紡
   *
   * @param supportType
   * @return
   */
  protected ProtocolCodecSupport getProtocolCodecProvider(String supportType) {
    if (supportType == null) {
      return null;
    }
    if (supportType.equalsIgnoreCase("jar")) {
      return ProtocolCodecJar.getInstance();
    } else if (supportType.equalsIgnoreCase("jscript")) {
      return ProtocolCodecJscript.getInstance();
    } else if (supportType.equalsIgnoreCase("magic")) {
      return ProtocolCodecMagic.getInstance();
    }
    return null;
  }
}

