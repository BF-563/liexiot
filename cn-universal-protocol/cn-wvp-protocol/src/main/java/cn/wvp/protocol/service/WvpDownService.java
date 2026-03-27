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

package cn.wvp.protocol.service;

import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import cn.universal.common.domain.R;
import cn.universal.core.service.IDown;
import cn.universal.dm.device.service.AbstractDownService;
import cn.universal.persistence.dto.IoTDeviceDTO;
import cn.universal.persistence.entity.IoTProduct;
import cn.universal.persistence.query.IoTDeviceQuery;
import cn.wvp.protocol.config.WvpModuleInfo;
import cn.wvp.protocol.entity.WvpDownRequest;
import cn.wvp.protocol.handle.WvpDownHandle;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * WVP涓嬭鏈嶅姟
 *
 * @version 2.0
 * @since 2025/1/15
 */
@Service("wvpDownService")
@Slf4j
public class WvpDownService extends AbstractDownService<WvpDownRequest> implements IDown {

  @Resource private WvpModuleInfo wvpModuleInfo;

  @Resource private WvpDownHandle wvpDownHandle;

  @Resource private cn.universal.core.downlink.DownlinkInterceptorChain downlinkInterceptorChain;

  @Override
  public cn.universal.core.downlink.DownlinkInterceptorChain getInterceptorChain() {
    return downlinkInterceptorChain;
  }

  @Override
  public String code() {
    return wvpModuleInfo.getCode();
  }

  @Override
  public String name() {
    return wvpModuleInfo.getName();
  }

  @Override
  @SuppressWarnings("unchecked")
  public R<?> doProcess(cn.universal.core.downlink.DownlinkContext<?> context) {
    try {
      WvpDownRequest downRequest;
      if (context.getDownRequest() != null) {
        downRequest = (WvpDownRequest) context.getDownRequest();
      } else if (context.getRawMessage() != null) {
        downRequest = convert(context.getRawMessage());
      } else if (context.getJsonMessage() != null) {
        downRequest = convert(context.getJsonMessage());
      } else {
        return R.error("娑堟伅涓虹┖");
      }

      if (downRequest == null) {
        return R.error("杞崲涓嬭璇锋眰澶辫触");
      }

      // 璁剧疆涓婁笅鏂囦俊鎭?      ((cn.universal.core.downlink.DownlinkContext<WvpDownRequest>) context)
          .setDownRequest(downRequest);
      context.setProductKey(downRequest.getProductKey());
      context.setDeviceId(downRequest.getDeviceId());
      context.setIotId(downRequest.getIotId());

      log.info(
          "[WVP涓嬭] deviceId={} productKey={}",
          downRequest.getDeviceId(),
          downRequest.getProductKey());

      // 鎵ц澶勭悊
      return wvpDownHandle.down(downRequest);

    } catch (Exception e) {
      log.error("[WVP涓嬭] 澶勭悊寮傚父", e);
      return R.error("澶勭悊寮傚父: " + e.getMessage());
    }
  }

  @Override
  protected WvpDownRequest convert(String request) {
    return doConvert(request);
  }

  private WvpDownRequest convert(JSONObject request) {
    return doConvert(request);
  }

  /**
   * 鎵ц杞崲鎿嶄綔
   *
   * @param request 璇锋眰瀵硅薄
   * @return 杞崲鍚庣殑涓嬭璇锋眰
   */
  private WvpDownRequest doConvert(Object request) {
    try {
      WvpDownRequest value = parseRequest(request);
      if (value == null) {
        return null;
      }
      // 鑾峰彇璁惧淇℃伅
      IoTDeviceDTO deviceDTO = getDeviceInfo(value);
      value.setIoTDeviceDTO(deviceDTO);
      // 鑾峰彇浜у搧淇℃伅
      IoTProduct product = getProduct(value.getProductKey());
      if (product == null) {
        log.warn("浜у搧涓嶅瓨鍦? productKey={}", value.getProductKey());
        return null;
      }

      // 璁剧疆鐩稿叧淇℃伅
      value.setIoTProduct(product);
      value.setIoTDeviceDTO(deviceDTO);
      value.setWvpRequestData(value.getWvpRequestData());

      return value;
    } catch (Exception e) {
      log.error("杞崲涓嬭璇锋眰澶辫触", e);
      return null;
    }
  }

  /**
   * 瑙ｆ瀽璇锋眰瀵硅薄
   *
   * @param request 璇锋眰瀵硅薄
   * @return 瑙ｆ瀽鍚庣殑涓嬭璇锋眰
   */
  private WvpDownRequest parseRequest(Object request) {
    if (request instanceof JSONObject) {
      return JSONUtil.toBean((JSONObject) request, WvpDownRequest.class);
    } else if (request instanceof String) {
      return JSONUtil.toBean((String) request, WvpDownRequest.class);
    } else {
      return JSONUtil.toBean(JSONUtil.toJsonStr(request), WvpDownRequest.class);
    }
  }

  /**
   * 鑾峰彇璁惧淇℃伅
   *
   * @param value 涓嬭璇锋眰
   * @return 璁惧淇℃伅
   */
  private IoTDeviceDTO getDeviceInfo(WvpDownRequest value) {
    IoTDeviceQuery query =
        IoTDeviceQuery.builder()
            .productKey(value.getProductKey())
            .deviceId(value.getDeviceId())
            .iotId(value.getIotId())
            .build();
    return getIoTDeviceDTO(query);
  }
}

