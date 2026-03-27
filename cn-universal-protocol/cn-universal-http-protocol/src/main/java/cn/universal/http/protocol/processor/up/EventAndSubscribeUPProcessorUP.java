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
import cn.hutool.json.JSONObject;
import cn.universal.common.constant.IoTConstant.MessageType;
import cn.universal.core.metadata.AbstractEventMetadata;
import cn.universal.core.metadata.DeviceMetadata;
import cn.universal.dm.device.service.AbstratIoTService;
import cn.universal.dm.device.service.action.IoTDeviceActionAfterService;
import cn.universal.http.protocol.entity.HttpUPRequest;
import cn.universal.http.protocol.processor.HttpUPMessageProcessor;
import cn.universal.persistence.dto.IoTDeviceDTO;
import cn.universal.persistence.entity.IoTDeviceSubscribe;
import jakarta.annotation.Resource;
import java.util.List;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * 浜嬩欢鍜岃闃呭鐞嗗櫒
 *
 * <p>璐熻矗澶勭悊璁惧浜嬩欢涓婃姤鍜岃闃呮秷鎭殑閫昏緫 鍖呮嫭浜嬩欢鍒嗗彂銆佽闃呯鐞嗗拰娑堟伅鎺ㄩ€佺瓑鍔熻兘
 *
 * @version 2.0 @Author gitee.com/LiexIoT
 * @since 2025/01/20
 */
@Slf4j
@Component
public class EventAndSubscribeUPProcessorUP extends AbstratIoTService
    implements HttpUPMessageProcessor {

  @Override
  public String getName() {
    return "HttpEventAndSubscribeUPProcessor";
  }

  @Override
  public String getDescription() {
    return "HTTP涓婅娑堟伅浜嬩欢鍜岃闃呭鐞嗗櫒";
  }

  @Override
  public int getOrder() {
    return 400;
  }

  @Resource(name = "ioTDeviceActionAfterService")
  private IoTDeviceActionAfterService ioTDeviceActionAfterService;

  @Override
  public List<HttpUPRequest> process(
      JSONObject jsonObject, IoTDeviceDTO ioTDeviceDTO, List<HttpUPRequest> requests) {
    if (CollUtil.isNotEmpty(requests)) {
      for (HttpUPRequest ur : requests) {
        // 濡傛灉鏄簨浠讹紝鍒欏畬鍠勪簨浠跺悕绉?        if (MessageType.EVENT.equals(ur.getMessageType())) {
          DeviceMetadata deviceMetadata =
              iotProductDeviceService.getDeviceMetadata(ur.getProductKey());
          AbstractEventMetadata metadata = deviceMetadata.getEventOrNull(ur.getEvent());
          if (metadata != null) {
            ur.setEventName(metadata.getName());
          }
        }
        // 濡傛灉鏄闃呮秷鎭紝鍒欏～鍏卻ubscribeUrl
        List<IoTDeviceSubscribe> ioTDeviceSubscribe =
            querySubscribeUrl(ur.getProductKey(), ur.getIotId(), ur.getMessageType());
        if (ioTDeviceSubscribe != null) {
          ur.setDevSubscribe(ioTDeviceSubscribe);
        }
      }
    }
    return requests;
  }

  @Override
  public boolean supports(
      JSONObject source, IoTDeviceDTO ioTDeviceDTO, List<HttpUPRequest> requests) {
    // 妫€鏌ユ槸鍚﹀寘鍚簨浠舵垨璁㈤槄鐩稿叧瀛楁
    return source.containsKey("event")
        || source.containsKey("subscribe")
        || source.containsKey("messageType")
        || hasEventData(source);
  }

  @Override
  public boolean preCheck(
      JSONObject source, IoTDeviceDTO ioTDeviceDTO, List<HttpUPRequest> requests) {
    if (requests == null || requests.isEmpty()) {
      log.debug("[HttpEventAndSubscribeUPProcessor] 璇锋眰鍒楄〃涓虹┖锛岃烦杩囦簨浠跺鐞?);
      return false;
    }
    return true;
  }

  @Override
  public void onError(
      JSONObject source, IoTDeviceDTO ioTDeviceDTO, List<HttpUPRequest> requests, Exception e) {
    log.error(
        "[HttpEventAndSubscribeUPProcessor] 澶勭悊寮傚父锛岃澶嘔D: {}, 寮傚父: ", ioTDeviceDTO.getDeviceId(), e);
  }

  /** 妫€鏌ユ槸鍚︿负浜嬩欢娑堟伅 */
  private boolean isEventMessage(HttpUPRequest request, JSONObject source) {
    return source.containsKey("event") || "EVENT".equalsIgnoreCase(source.getStr("messageType"));
  }

  /** 妫€鏌ユ槸鍚︿负璁㈤槄娑堟伅 */
  private boolean isSubscribeMessage(HttpUPRequest request, JSONObject source) {
    return source.containsKey("subscribe") || source.containsKey("subscription");
  }

  /** 妫€鏌ユ槸鍚﹀寘鍚簨浠舵暟鎹?*/
  private boolean hasEventData(JSONObject source) {
    return source.containsKey("eventData")
        || source.containsKey("events")
        || (source.containsKey("data") && source.getJSONObject("data").containsKey("event"));
  }

  /** 澶勭悊浜嬩欢娑堟伅 */
  private void handleEventMessage(
      HttpUPRequest request, JSONObject source, IoTDeviceDTO ioTDeviceDTO) {
    String eventType = source.getStr("event", source.getStr("eventType"));
    log.info(
        "[HttpEventAndSubscribeUPProcessor] 澶勭悊浜嬩欢娑堟伅锛屼簨浠剁被鍨? {}, 璁惧: {}",
        eventType,
        ioTDeviceDTO.getDeviceId());
    try {
      // 璁剧疆浜嬩欢淇℃伅
      request.setEvent(eventType);
      request.setData(source.getJSONObject("eventData"));

      // 鏍规嵁浜嬩欢绫诲瀷杩涜鐗规畩澶勭悊
      switch (eventType) {
        case "online":
          handleOnlineEvent(request, ioTDeviceDTO);
          break;
        case "offline":
          handleOfflineEvent(request, ioTDeviceDTO);
          break;
        case "alarm":
          handleAlarmEvent(request, source, ioTDeviceDTO);
          break;
        default:
          handleCustomEvent(request, source, ioTDeviceDTO, eventType);
          break;
      }

      log.debug("[HttpEventAndSubscribeUPProcessor] 浜嬩欢娑堟伅澶勭悊瀹屾垚锛屼簨浠? {}", eventType);
    } catch (Exception e) {
      log.error("[HttpEventAndSubscribeUPProcessor] 浜嬩欢娑堟伅澶勭悊澶辫触锛屼簨浠? {}, 寮傚父: ", eventType, e);
      throw e;
    }
  }

  /** 澶勭悊璁㈤槄娑堟伅 */
  private void handleSubscribeMessage(
      HttpUPRequest request, JSONObject source, IoTDeviceDTO ioTDeviceDTO) {
    log.info("[HttpEventAndSubscribeUPProcessor] 澶勭悊璁㈤槄娑堟伅锛岃澶? {}", ioTDeviceDTO.getDeviceId());

    try {
      // 澶勭悊璁㈤槄閫昏緫
      JSONObject subscribeData = source.getJSONObject("subscribe");
      if (subscribeData != null) {
        //        request.setSubscribeData(subscribeData);

        // 杩欓噷搴旇璋冪敤璁㈤槄鏈嶅姟
        // subscriptionService.handleSubscription(ioTDeviceDTO, subscribeData);
      }

      log.debug("[HttpEventAndSubscribeUPProcessor] 璁㈤槄娑堟伅澶勭悊瀹屾垚");
    } catch (Exception e) {
      log.error("[HttpEventAndSubscribeUPProcessor] 璁㈤槄娑堟伅澶勭悊澶辫触: ", e);
      throw e;
    }
  }

  /** 澶勭悊娑堟伅鎺ㄩ€?*/
  private void handleMessagePush(
      HttpUPRequest request, JSONObject source, IoTDeviceDTO ioTDeviceDTO) {
    try {
      // 杩欓噷搴旇璋冪敤娑堟伅鎺ㄩ€佹湇鍔?      // messagePushService.push(request, ioTDeviceDTO);

      log.debug("[HttpEventAndSubscribeUPProcessor] 娑堟伅鎺ㄩ€佸畬鎴?);
    } catch (Exception e) {
      log.error("[HttpEventAndSubscribeUPProcessor] 娑堟伅鎺ㄩ€佸け璐? ", e);
      // 鎺ㄩ€佸け璐ヤ笉褰卞搷涓绘祦绋?    }
  }

  /** 澶勭悊璁惧涓婄嚎浜嬩欢 */
  private void handleOnlineEvent(HttpUPRequest request, IoTDeviceDTO ioTDeviceDTO) {
    log.info("[HttpEventAndSubscribeUPProcessor] 璁惧涓婄嚎浜嬩欢锛岃澶? {}", ioTDeviceDTO.getDeviceId());
    // 杩欓噷搴旇璋冪敤璁惧鐢熷懡鍛ㄦ湡鏈嶅姟
    // deviceLifecycleService.online(ioTDeviceDTO);
  }

  /** 澶勭悊璁惧涓嬬嚎浜嬩欢 */
  private void handleOfflineEvent(HttpUPRequest request, IoTDeviceDTO ioTDeviceDTO) {
    log.info("[HttpEventAndSubscribeUPProcessor] 璁惧涓嬬嚎浜嬩欢锛岃澶? {}", ioTDeviceDTO.getDeviceId());
    // 杩欓噷搴旇璋冪敤璁惧鐢熷懡鍛ㄦ湡鏈嶅姟
    // deviceLifecycleService.offline(ioTDeviceDTO);
  }

  /** 澶勭悊鍛婅浜嬩欢 */
  private void handleAlarmEvent(
      HttpUPRequest request, JSONObject source, IoTDeviceDTO ioTDeviceDTO) {
    log.info("[HttpEventAndSubscribeUPProcessor] 鍛婅浜嬩欢锛岃澶? {}", ioTDeviceDTO.getDeviceId());
    // 杩欓噷搴旇璋冪敤鍛婅鏈嶅姟
    // alarmService.handleAlarm(ioTDeviceDTO, source);
  }

  /** 澶勭悊鑷畾涔変簨浠?*/
  private void handleCustomEvent(
      HttpUPRequest request, JSONObject source, IoTDeviceDTO ioTDeviceDTO, String eventType) {
    log.info(
        "[HttpEventAndSubscribeUPProcessor] 鑷畾涔変簨浠讹紝绫诲瀷: {}, 璁惧: {}",
        eventType,
        ioTDeviceDTO.getDeviceId());
    // 杩欓噷搴旇璋冪敤鑷畾涔変簨浠跺鐞嗘湇鍔?    // customEventService.handle(eventType, ioTDeviceDTO, source);
  }
}

