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

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.json.JSONObject;
import cn.universal.common.constant.IoTConstant;
import cn.universal.common.constant.IoTConstant.DeviceNode;
import cn.universal.common.constant.IoTConstant.MessageType;
import cn.universal.core.message.UPRequest;
import cn.universal.core.service.ICodecService;
import cn.universal.dm.device.service.action.IoTDeviceActionAfterService;
import cn.universal.http.protocol.entity.HttpUPRequest;
import cn.universal.http.protocol.entity.HttpUPRequest.HttpUPRequestBuilder;
import cn.universal.http.protocol.processor.HttpUPMessageProcessor;
import cn.universal.http.protocol.protocol.codec.HTTPCodecAction;
import cn.universal.persistence.dto.IoTDeviceDTO;
import jakarta.annotation.Resource;
import java.util.List;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * HTTP涓婅娑堟伅瑙ｇ爜澶勭悊鍣? *
 * @author gitee.com/LiexIoT
 * @version 1.0
 * @since 2025/01/20
 */
@Slf4j
@Component
public class CodecUPProcessorUP implements HttpUPMessageProcessor {

  @Autowired private ICodecService codecService;

  @Resource(name = "ioTDeviceActionAfterService")
  private IoTDeviceActionAfterService ioTDeviceActionAfterService;

  @Resource private HTTPCodecAction httpCodecActionProcessor;

  @Override
  public String getName() {
    return "HttpCodecUPProcessor";
  }

  @Override
  public String getDescription() {
    return "HTTP涓婅娑堟伅瑙ｇ爜澶勭悊鍣?;
  }

  @Override
  public int getOrder() {
    return 100;
  }

  @Override
  public List<HttpUPRequest> process(
      JSONObject jsonObject, IoTDeviceDTO ioTDeviceDTO, List<HttpUPRequest> requests) {
    List<UPRequest> decode =
        codecService.decode(
            ioTDeviceDTO.getProductKey(), ioTDeviceDTO.getPayload(), UPRequest.class);
    if (CollUtil.isNotEmpty(decode)) {
      for (UPRequest codec : decode) {
        HttpUPRequestBuilder<?, ?> httpUPRequestBuilder = getHttpUPRequestBuilder(ioTDeviceDTO);
        buildCodecNotNullBean(jsonObject, ioTDeviceDTO, codec, httpUPRequestBuilder);
        // 璁剧疆鍘熷缂栫爜缁撴灉瀵硅薄
        requests.add(httpUPRequestBuilder.build());
      }
      return requests;
    }
    HttpUPRequest noCodec = buildCodecNullBean(jsonObject, ioTDeviceDTO);
    requests.add(noCodec);
    return requests;
  }

  private HttpUPRequest buildCodecNullBean(JSONObject jsonObject, IoTDeviceDTO ioTDeviceDTO) {
    final HttpUPRequestBuilder<?, ?> builder = getHttpUPRequestBuilder(ioTDeviceDTO);
    if (MessageType.PROPERTIES.name().equalsIgnoreCase(jsonObject.getStr("messageType"))) {
      builder.messageType(MessageType.PROPERTIES);
    }
    if (MessageType.EVENT.name().equalsIgnoreCase(jsonObject.getStr("messageType"))) {
      String event = jsonObject.getStr("event");
      builder.event(event);
      builder.messageType(MessageType.EVENT);
      if ("offline".equals(event)) {
        ioTDeviceActionAfterService.offline(
            ioTDeviceDTO.getProductKey(), ioTDeviceDTO.getDeviceId());
      }
    }
    if (ObjectUtil.isNotNull(jsonObject.getJSONObject("properties"))) {
      builder.properties(jsonObject.getJSONObject("properties"));
    }
    if (ObjectUtil.isNotNull(jsonObject.getJSONObject("data"))) {
      builder.data(jsonObject.getJSONObject("data"));
    }
    if (ObjectUtil.isNotNull(jsonObject.getJSONObject("tags"))) {
      builder.tags(jsonObject.getJSONObject("tags"));
    }
    // 璁剧疆鍘熷涓?    builder.payload(ioTDeviceDTO.getPayload());

    // 璁剧疆鍥炲鍊?    return builder.build();
  }

  private void buildCodecNotNullBean(
      JSONObject jsonObject,
      IoTDeviceDTO ioTDeviceDTO,
      UPRequest codec,
      HttpUPRequestBuilder<?, ?> builder) {
    if (MessageType.PROPERTIES.name().equalsIgnoreCase(jsonObject.getStr("messageType"))) {
      builder.messageType(MessageType.PROPERTIES);
    }
    if (MessageType.EVENT.name().equalsIgnoreCase(jsonObject.getStr("messageType"))) {
      String event = jsonObject.getStr("event");
      builder.event(event);
      builder.messageType(MessageType.EVENT);
      if ("offline".equals(event)) {
        ioTDeviceActionAfterService.offline(
            ioTDeviceDTO.getProductKey(), ioTDeviceDTO.getDeviceId());
      }
    }
    if (CollUtil.isNotEmpty(codec.getProperties())) {
      codec.getProperties().putAll(jsonObject.getJSONObject("properties"));
    } else {
      codec.setProperties(jsonObject.getJSONObject("properties"));
    }
    // 璁剧疆灞炴€у€?    builder.properties(codec.getProperties());
    if (ObjectUtil.isNotEmpty(codec.getData())) {
      codec.getData().putAll(jsonObject.getJSONObject("data"));
    } else {
      codec.setData(jsonObject.getJSONObject("data"));
    }
    // 璁剧疆data
    builder.data(codec.getProperties());
    // 璁剧疆鍘熷涓?    if (ioTDeviceDTO.getProductConfig().getBool(IoTConstant.REQUIRE_PAYLOAD, Boolean.FALSE)) {
      builder.payload(ioTDeviceDTO.getPayload());
    }
    if (codec.getSubDevice() != null) {
      builder.subDevice(codec.getSubDevice());
    }
    builder.tags(codec.getTags());
    // 璁剧疆鍥炲鍊?    builder.function(codec.getFunction());
  }

  private HttpUPRequestBuilder<?, ?> getHttpUPRequestBuilder(IoTDeviceDTO ioTDeviceDTO) {
    return HttpUPRequest.builder()
        .deviceNode(DeviceNode.DEVICE)
        .ioTDeviceDTO(ioTDeviceDTO)
        .iotId(ioTDeviceDTO.getIotId())
        .deviceName(ioTDeviceDTO.getDeviceName())
        .messageType(MessageType.PROPERTIES)
        .deviceId(ioTDeviceDTO.getDeviceId())
        .time(System.currentTimeMillis())
        .productKey(ioTDeviceDTO.getProductKey())
        .userUnionId(ioTDeviceDTO.getUserUnionId());
  }

  @Override
  public boolean supports(
      JSONObject source, IoTDeviceDTO ioTDeviceDTO, List<HttpUPRequest> requests) {
    // 妫€鏌ユ槸鍚︽湁瑙ｇ爜閰嶇疆
    //    return ioTDeviceDTO != null && ioTDeviceDTO.getIoTProductDTO() != null
    //        && ioTDeviceDTO.getIoTProductDTO().getCodecJar() != null;
    return true;
  }

  @Override
  public boolean preCheck(
      JSONObject source, IoTDeviceDTO ioTDeviceDTO, List<HttpUPRequest> requests) {
    if (requests == null || requests.isEmpty()) {
      log.debug("[HttpCodecUPProcessor] 璇锋眰鍒楄〃涓虹┖锛岃烦杩囪В鐮?);
      return false;
    }
    return true;
  }

  @Override
  public void onError(
      JSONObject source, IoTDeviceDTO ioTDeviceDTO, List<HttpUPRequest> requests, Exception e) {
    log.error("[HttpCodecUPProcessor] 澶勭悊寮傚父锛岃澶嘔D: {}, 寮傚父: ", ioTDeviceDTO.getDeviceId(), e);
  }
}

