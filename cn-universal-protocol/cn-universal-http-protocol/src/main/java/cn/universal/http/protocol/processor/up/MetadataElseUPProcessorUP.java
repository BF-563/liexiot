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

package cn.universal.http.protocol.processor.up;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.json.JSONObject;
import cn.universal.dm.device.service.AbstratIoTService;
import cn.universal.http.protocol.entity.HttpUPRequest;
import cn.universal.http.protocol.processor.HttpUPMessageProcessor;
import cn.universal.persistence.dto.IoTDeviceDTO;
import java.util.List;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * 鍏冩暟鎹叾浠栧鐞嗗櫒
 *
 * <p>澶勭悊璁惧鍏冩暟鎹浉鍏崇殑鍏朵粬閫昏緫 璐熻矗琛ュ厖鍜屽畬鍠勮澶囦笂鎶ユ暟鎹腑鐨勫厓鏁版嵁淇℃伅
 *
 * @version 2.0 @Author gitee.com/LiexIoT
 * @since 2025/01/20
 */
@Slf4j
@Component
public class MetadataElseUPProcessorUP extends AbstratIoTService implements HttpUPMessageProcessor {

  @Override
  public String getName() {
    return "HttpMetadataElseUPProcessor";
  }

  @Override
  public String getDescription() {
    return "HTTP涓婅娑堟伅鍏冩暟鎹叾浠栧鐞嗗櫒";
  }

  @Override
  public int getOrder() {
    return 300;
  }

  @Override
  public List<HttpUPRequest> process(
      JSONObject source, IoTDeviceDTO ioTDeviceDTO, List<HttpUPRequest> requests) {
    if (CollectionUtil.isNotEmpty(requests)) {
      requests.stream()
          .filter(s -> !s.isDebug())
          .forEach(
              s -> {
                iIoTDeviceDataService.saveDeviceLog(
                    s, ioTDeviceDTO, getProduct(ioTDeviceDTO.getProductKey()));
                iotDeviceShadowService.doShadow(s, ioTDeviceDTO);
              });
    }
    return requests;
  }

  @Override
  public boolean supports(
      JSONObject source, IoTDeviceDTO ioTDeviceDTO, List<HttpUPRequest> requests) {
    // 鎵€鏈夎姹傞兘鏀寔鍏冩暟鎹鐞?    return true;
  }

  @Override
  public boolean preCheck(
      JSONObject source, IoTDeviceDTO ioTDeviceDTO, List<HttpUPRequest> requests) {
    if (requests == null || requests.isEmpty()) {
      log.debug("[HttpMetadataElseUPProcessor] 璇锋眰鍒楄〃涓虹┖锛岃烦杩囧厓鏁版嵁澶勭悊");
      return false;
    }
    return true;
  }

  @Override
  public void onError(
      JSONObject source, IoTDeviceDTO ioTDeviceDTO, List<HttpUPRequest> requests, Exception e) {
    log.error("[HttpMetadataElseUPProcessor] 澶勭悊寮傚父锛岃澶嘔D: {}, 寮傚父: ", ioTDeviceDTO.getDeviceId(), e);
  }

  /** 琛ュ厖鍏冩暟鎹俊鎭?*/
  private void enrichMetadata(HttpUPRequest request, JSONObject source, IoTDeviceDTO ioTDeviceDTO) {
    // 璁剧疆璁惧鍩虹淇℃伅
    if (request.getDeviceId() == null) {
      request.setDeviceId(ioTDeviceDTO.getDeviceId());
    }

    if (request.getProductKey() == null) {
      request.setProductKey(ioTDeviceDTO.getProductKey());
    }

    // 璁剧疆鏃堕棿鎴?    if (request.getTime() == null || request.getTime() == 0) {
      request.setTime(System.currentTimeMillis());
    }

    // 浠庡師濮嬫暟鎹腑鎻愬彇棰濆淇℃伅
    if (source.containsKey("timestamp")) {
      request.setTime(source.getLong("timestamp"));
    }

    if (source.containsKey("messageId")) {
      request.setRequestId(source.getStr("messageId"));
    }

    log.debug("[HttpMetadataElseUPProcessor] 鍏冩暟鎹ˉ鍏呭畬鎴愶紝璁惧: {}", ioTDeviceDTO.getDeviceId());
  }

  /** 楠岃瘉鍏冩暟鎹畬鏁存€?*/
  private void validateMetadata(HttpUPRequest request) {
    if (request.getDeviceId() == null) {
      log.warn("[HttpMetadataElseUPProcessor] 璁惧ID缂哄け锛岃姹侷D: {}", request.getRequestId());
    }

    if (request.getProductKey() == null) {
      log.warn("[HttpMetadataElseUPProcessor] 浜у搧Key缂哄け锛岃姹侷D: {}", request.getRequestId());
    }

    if (request.getTime() == null || request.getTime() == 0) {
      log.warn("[HttpMetadataElseUPProcessor] 鏃堕棿鎴崇己澶憋紝璇锋眰ID: {}", request.getRequestId());
    }
  }
}

