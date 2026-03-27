/*
 *
 * Copyright (c) 2025, LiexIoT. All Rights Reserved.
 *
 * @Description: 鏈枃浠剁敱 gitee.com/LiexIoT 寮€鍙戝苟鎷ユ湁鐗堟潈,鏈粡鎺堟潈涓ョ鎿呰嚜鍟嗙敤銆佸鍒舵垨浼犳挱銆? * @Author: gitee.com/LiexIoT
 * @Email: wo8335224@gmail.com
 * @Wechat: outlookFil
 *
 *
 */

package cn.wvp.protocol.converter;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONUtil;
import cn.universal.common.constant.IoTConstant.DownCmd;
import cn.universal.core.downlink.DownlinkContext;
import cn.universal.core.downlink.converter.DownRequestConverter;
import cn.universal.core.message.UnifiedDownlinkCommand;
import cn.universal.dm.device.service.AbstratIoTService;
import cn.universal.dm.video.VideoPlatformInstanceAdapter;
import cn.universal.persistence.dto.IoTDeviceDTO;
import cn.universal.persistence.entity.IoTProduct;
import cn.universal.persistence.entity.VideoPlatformInstance;
import cn.universal.persistence.query.IoTDeviceQuery;
import cn.wvp.protocol.config.WvpModuleInfo;
import cn.wvp.protocol.entity.WvpDownRequest;
import jakarta.annotation.Resource;
import java.util.HashMap;
import java.util.Map;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;

/**
 * WVP鍗忚杞崲鍣?灏哢nifiedDownlinkCommand杞崲涓篧vpDownRequest
 *
 * @version 1.0
 * @since 2025/11/09
 */
@Slf4j
@Component("wvpConverter")
public class WvpDownRequestConverter extends AbstratIoTService
    implements DownRequestConverter<WvpDownRequest> {

  @Autowired
  @Qualifier("wvpPlatformAdapter")
  private VideoPlatformInstanceAdapter videoPlatformInstanceAdapter;

  @Resource private WvpModuleInfo wvpModuleInfo;

  @Override
  public WvpDownRequest convert(UnifiedDownlinkCommand command, DownlinkContext<?> context) {
    try {
      // 1. 鍔犺浇浜у搧淇℃伅
      IoTProduct ioTProduct = getProduct(command.getProductKey());
      if (ioTProduct == null) {
        throw new IllegalArgumentException("浜у搧涓嶅瓨鍦? " + command.getProductKey());
      }

      // 2. 鍒涘缓WVP涓嬭璇锋眰
      WvpDownRequest request = new WvpDownRequest();
      BeanUtil.copyProperties(command, request, "extensions", "metadata");

      // 3. 璁剧疆浜у搧淇℃伅
      request.setIoTProduct(ioTProduct);

      // 4. 鍔犺浇璁惧淇℃伅锛堝浜嶥EV_ADD鍛戒护锛岃澶囧彲鑳戒笉瀛樺湪锛?      IoTDeviceDTO ioTDeviceDTO = null;
      if (command.getCmd() != DownCmd.DEV_ADD && command.getCmd() != DownCmd.DEV_ADDS) {
        ioTDeviceDTO =
            getIoTDeviceDTO(
                IoTDeviceQuery.builder()
                    .productKey(command.getProductKey())
                    .deviceId(command.getDeviceId())
                    .iotId(command.getIotId())
                    .build());

        if (ioTDeviceDTO == null) {
          throw new IllegalArgumentException(
              "璁惧涓嶅瓨鍦? productKey="
                  + command.getProductKey()
                  + ", deviceId="
                  + command.getDeviceId());
        }
      }
      request.setIoTDeviceDTO(ioTDeviceDTO);

      VideoPlatformInstance videoPlatformInstance =
          videoPlatformInstanceAdapter.getVideoPlatformInstance(command.getProductKey());
      if (videoPlatformInstance == null) {
        throw new IllegalArgumentException("瑙嗛瀹炰緥涓嶅瓨鍦? " + command.getProductKey());
      }
      buildEndpointAuth(request, videoPlatformInstance);
      // 5. 澶勭悊鎵╁睍瀛楁
      if (command.getExtensions() != null && !command.getExtensions().isEmpty()) {
        Map<String, Object> wvpRequestData = request.getWvpRequestData();
        wvpRequestData.putAll(command.getExtensions());
        request.setWvpRequestData(wvpRequestData);
      }

      // 6. 璁剧疆娑堟伅ID
      if (StrUtil.isBlank(request.getMsgId())) {
        request.setMsgId(generateMsgId());
      }
      if (command.getFunction() != null && !command.getFunction().isEmpty()) {
        request.setFunction(command.getFunction());
        if (command.getFunction().containsKey("data")) {
          request.setData(JSONUtil.parseObj(command.getFunction().get("data")));
        }
      }
      log.debug(
          "[WVP杞崲鍣╙ 杞崲瀹屾垚: productKey={}, deviceId={}, cmd={}",
          request.getProductKey(),
          request.getDeviceId(),
          request.getCmd() != null ? request.getCmd().getValue() : null);

      return request;

    } catch (IllegalArgumentException e) {
      log.error("[WVP杞崲鍣╙ 鍙傛暟楠岃瘉澶辫触: {}", e.getMessage());
      throw e;
    } catch (Exception e) {
      log.error("[WVP杞崲鍣╙ 杞崲澶辫触", e);
      throw new IllegalStateException("WVP璇锋眰杞崲澶辫触: " + e.getMessage(), e);
    }
  }

  /** 鐢熸垚娑堟伅ID */
  private String generateMsgId() {
    return String.valueOf(System.currentTimeMillis());
  }

  @Override
  public String supportedProtocol() {
    return wvpModuleInfo.getCode();
  }

  @Override
  public int getPriority() {
    return 10;
  }

  @Override
  public boolean supports(UnifiedDownlinkCommand command) {
    return command.getCmd() != null;
  }

  @Override
  public void preConvert(UnifiedDownlinkCommand command, DownlinkContext<?> context) {
    if (StrUtil.isBlank(command.getProductKey())) {
      throw new IllegalArgumentException("productKey涓嶈兘涓虹┖");
    }

    log.debug(
        "[WVP杞崲鍣╙ 寮€濮嬭浆鎹? productKey={}, deviceId={}, cmd={}",
        command.getProductKey(),
        command.getDeviceId(),
        command.getCmd());
  }

  @Override
  public void postConvert(
      UnifiedDownlinkCommand command, WvpDownRequest request, DownlinkContext<?> context) {
    context.setAttribute("convertTime", System.currentTimeMillis());
    context.setAttribute("protocolType", "WVP");

    if (request.getIoTDeviceDTO() != null) {
      context.setAttribute("deviceName", request.getIoTDeviceDTO().getDeviceName());
      context.setAttribute("deviceStatus", request.getIoTDeviceDTO().getState());
    }

    log.debug("[WVP杞崲鍣╙ 杞崲鍚庡鐞嗗畬鎴? msgId={}", request.getMsgId());
  }

  private void buildEndpointAuth(WvpDownRequest request, VideoPlatformInstance instance) {
    Map<String, Object> wvpRequestData = request.getWvpRequestData();
    if (wvpRequestData == null) {
      wvpRequestData = new HashMap<>();
    }
    String auth = instance.getAuth();
    if (JSONUtil.isTypeJSON(auth)) {
      wvpRequestData.putAll(JSONUtil.toBean(auth, Map.class));
    }
    String endpoint = instance.getEndpoint();
    if (StrUtil.isNotBlank(endpoint)) {
      wvpRequestData.put("endpoint", endpoint);
    }
    request.setWvpRequestData(wvpRequestData);
  }
}

