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

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.util.NumberUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import cn.universal.common.constant.IoTConstant;
import cn.universal.common.constant.IoTConstant.DeviceNode;
import cn.universal.common.constant.IoTConstant.MessageType;
import cn.universal.core.message.UPRequest;
import cn.universal.core.metadata.AbstractEventMetadata;
import cn.universal.core.metadata.AbstractFunctionMetadata;
import cn.universal.core.metadata.DeviceMetadata;
import cn.universal.core.service.ICodecService;
import cn.universal.dm.device.service.action.IoTDeviceActionAfterService;
import cn.universal.dm.device.service.impl.IoTDeviceService;
import cn.universal.dm.device.service.impl.IoTDeviceShadowService;
import cn.universal.dm.device.service.impl.IoTDeviceSubscribeService;
import cn.universal.dm.device.service.impl.IoTProductDeviceService;
import cn.universal.dm.device.service.log.IIoTDeviceDataService;
import cn.universal.persistence.base.BaseUPRequest;
import cn.universal.persistence.base.IoTDownAdapter;
import cn.universal.persistence.dto.IoTDeviceDTO;
import cn.universal.persistence.entity.IoTDeviceSubscribe;
import cn.universal.persistence.entity.IoTProduct;
import cn.universal.persistence.query.IoTDeviceQuery;
import jakarta.annotation.Resource;
import java.util.List;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;

/**
 * IoT璁惧鏈嶅姟鎶借薄鍩虹被
 *
 * <p>鎻愪緵IoT骞冲彴涓澶囩鐞嗙殑閫氱敤鍔熻兘锛屽寘鎷細 - 浜у搧淇℃伅鏌ヨ鍜岀鐞?- 璁惧鐢熷懡鍛ㄦ湡绠＄悊 - 鍗忚缂栬В鐮佹敮鎸?- 璁惧鏁版嵁鏃ュ織璁板綍 - 璁惧褰卞瓙鏈嶅姟 - 娑堟伅璁㈤槄绠＄悊 - AES鍔犺В瀵嗗姛鑳? *
 * <p>瀛愮被閫氳繃缁ф壙姝ょ被鑾峰緱璁惧绠＄悊鐨勬牳蹇冭兘鍔涳紝涓撴敞浜庡疄鐜扮壒瀹氱殑涓氬姟閫昏緫
 *
 * @author gitee.com/LiexIoT
 * @version 1.0
 * @since 2025/8/9 8:56
 */
@Slf4j
public abstract class AbstratIoTService extends IoTDownAdapter {

  @Resource(name = "ioTDeviceActionAfterService")
  protected IoTDeviceActionAfterService ioTDeviceActionAfterService;

  @Autowired protected IoTProductDeviceService iotProductDeviceService;
  @Autowired private IoTDeviceService iotDeviceService;

  @Autowired protected IoTDeviceShadowService iotDeviceShadowService;

  @Resource protected IIoTDeviceDataService iIoTDeviceDataService;

  @Resource private IoTDeviceSubscribeService iotDeviceSubscribeService;

  @Resource private StringRedisTemplate stringRedisTemplate;

  @Autowired private ICodecService codecService;

  /**
   * 鏍规嵁浜у搧鍞竴缂栧彿鏌ヨ浜у搧淇℃伅
   *
   * <p>鐢ㄤ簬鑾峰彇浜у搧鐨勯厤缃俊鎭紝鍖呮嫭浜у搧鍏冩暟鎹€佸崗璁厤缃瓑
   *
   * @param productKey 浜у搧鍞竴鏍囪瘑
   * @return 浜у搧淇℃伅锛屽鏋滀笉瀛樺湪杩斿洖null
   */
  protected IoTProduct getProduct(String productKey) {
    return iotProductDeviceService.getProduct(productKey);
  }

  protected JSONObject getProductConfiguration(String productKey) {
    return iotProductDeviceService.getProductConfiguration(productKey);
  }

  /**
   * 瀹夊叏瑙ｆ瀽浜у搧閰嶇疆JSON
   *
   * <p>澶勭悊浠ヤ笅鎯呭喌锛?   *
   * <ul>
   *   <li>閰嶇疆涓簄ull
   *   <li>閰嶇疆涓虹┖瀛楃涓?   *   <li>閰嶇疆涓嶆槸鏈夋晥鐨凧SON鏍煎紡
   * </ul>
   *
   * @param product 浜у搧淇℃伅
   * @return 瑙ｆ瀽鍚庣殑JSONObject锛屽鏋滆В鏋愬け璐ヨ繑鍥炵┖鐨凧SONObject
   */
  protected JSONObject parseProductConfigurationSafely(IoTProduct product) {
    if (product == null) {
      log.warn("浜у搧淇℃伅涓虹┖锛岃繑鍥炵┖閰嶇疆");
      return new JSONObject();
    }

    String configuration = product.getConfiguration();
    if (StrUtil.isBlank(configuration)) {
      log.debug("浜у搧閰嶇疆涓虹┖锛岃繑鍥炵┖閰嶇疆: productKey={}", product.getProductKey());
      return new JSONObject();
    }

    try {
      JSONObject config = JSONUtil.parseObj(configuration);
      log.debug("浜у搧閰嶇疆瑙ｆ瀽鎴愬姛: productKey={}", product.getProductKey());
      return config;
    } catch (Exception e) {
      log.error(
          "浜у搧閰嶇疆瑙ｆ瀽澶辫触锛岃繑鍥炵┖閰嶇疆: productKey={}, configuration={}",
          product.getProductKey(),
          configuration,
          e);
      return new JSONObject();
    }
  }

  protected IoTDeviceDTO getIoTDeviceDTO(IoTDeviceQuery query) {
    IoTDeviceDTO instanceBO = iotDeviceService.lifeCycleDevInstance(query);
    if (instanceBO == null) {
      return null;
    }
    return instanceBO;
  }

  /**
   * 鏌ヨ浜у搧鐨勬秷鎭闃匲RL鍒楄〃
   *
   * <p>鏍规嵁浜у搧鏍囪瘑銆佽澶囨爣璇嗗拰娑堟伅绫诲瀷鑾峰彇瀵瑰簲鐨勮闃呭湴鍧€ 鐢ㄤ簬娑堟伅鎺ㄩ€佸拰浜嬩欢閫氱煡
   *
   * @param productKey 浜у搧鍞竴鏍囪瘑
   * @param iotId 璁惧鍞竴鏍囪瘑
   * @param messageType 娑堟伅绫诲瀷
   * @return 璁㈤槄URL鍒楄〃
   */
  protected List<IoTDeviceSubscribe> querySubscribeUrl(
      String productKey, String iotId, MessageType messageType) {
    return iotDeviceSubscribeService.selectByProductKeyAndMsgType(productKey, iotId, messageType);
  }

  /**
   * 璁惧鐢熷懡鍛ㄦ湡绠＄悊 - 璁惧瀹炰緥鏌ヨ
   *
   * <p>娉ㄦ剰锛氭鏂规硶浠呴檺绗笁鏂瑰钩鍙颁笂琛屾秷鎭殑鍏ュ彛浣跨敤锛岀敤浣滆澶囦笂绾垮垽鏂?鍏朵粬鍦版柟绂佹浣跨敤锛岄伩鍏嶉噸澶嶈Е鍙戠敓鍛藉懆鏈熶簨浠?   *
   * <p>鍔熻兘鍖呮嫭锛?- 鏌ヨ璁惧瀹炰緥淇℃伅 - 妫€娴嬭澶囩绾垮彉涓婄嚎鐘舵€?- 鑷姩瑙﹀彂璁惧涓婄嚎鐢熷懡鍛ㄦ湡浜嬩欢
   *
   * @param query 璁惧鏌ヨ鏉′欢
   * @return 璁惧瀹炰緥淇℃伅
   */
  protected IoTDeviceDTO lifeCycleDevInstance(IoTDeviceQuery query) {
    IoTDeviceDTO instanceBO = iotDeviceService.lifeCycleDevInstance(query);
    if (instanceBO == null) {
      return null;
    }

    // 妫€鏌edis涓殑绂荤嚎鏍囪
    String offlineKey = "offline:" + instanceBO.getProductKey() + instanceBO.getDeviceId();
    String onlineKey = "online:" + instanceBO.getProductKey() + instanceBO.getDeviceId();
    boolean hasOfflineFlag = stringRedisTemplate.hasKey(offlineKey);
    boolean recentlyOnline = stringRedisTemplate.hasKey(onlineKey);

    // 鍒ゆ柇鏄惁闇€瑕佷笂绾?    boolean needOnline = false;
    String reason = "";

    if (!Boolean.TRUE.equals(instanceBO.getState())) {
      // 鏁版嵁搴撶姸鎬佷负绂荤嚎
      needOnline = true;
      reason = "鏁版嵁搴撶姸鎬佷负绂荤嚎";
    } else if (hasOfflineFlag) {
      // 鏁版嵁搴撶姸鎬佷负鍦ㄧ嚎锛屼絾Redis鏈夌绾挎爣璁帮紙鐘舵€佷笉涓€鑷达級
      needOnline = true;
      reason = "Redis鏈夌绾挎爣璁?;
    }

    // 闃查噸澶嶄笂绾匡細濡傛灉鏈€杩戝凡缁忎笂绾胯繃锛屽垯涓嶉噸澶嶆墽琛?    if (needOnline && recentlyOnline) {
      log.debug("璁惧鏈€杩戝凡涓婄嚎锛岃烦杩囬噸澶嶄笂绾? deviceId={}, reason={}", instanceBO.getDeviceId(), reason);
      needOnline = false;
    }

    if (needOnline) {
      log.info("璁惧闇€瑕佷笂绾匡紝deviceId={}锛屽師鍥?{}", instanceBO.getDeviceId(), reason);
      ioTDeviceActionAfterService.online(instanceBO.getProductKey(), instanceBO.getDeviceId());
    } else {
      log.debug(
          "璁惧鐘舵€佹鏌? deviceId={}, dbState={}, hasOfflineFlag={}, recentlyOnline={}, needOnline={}",
          instanceBO.getDeviceId(),
          instanceBO.getState(),
          hasOfflineFlag,
          recentlyOnline,
          needOnline);
    }
    return instanceBO;
  }

  /**
   * 淇濆瓨璁惧涓婅鏃ュ織鍜屽奖瀛愭暟鎹?   *
   * <p>鎵归噺澶勭悊璁惧涓婅璇锋眰锛屽寘鎷細 - 淇濆瓨璁惧鏁版嵁鏃ュ織鍒版暟鎹簱 - 鏇存柊璁惧褰卞瓙鐘舵€?- 杩囨护璋冭瘯妯″紡鐨勬秷鎭?   *
   * @param upRequest 涓婅璇锋眰鍒楄〃
   * @param ioTDeviceDTO 璁惧淇℃伅
   * @param ioTProduct 浜у搧淇℃伅
   */
  protected void doLogMetadataAndShadow(
      List<? extends BaseUPRequest> upRequest, IoTDeviceDTO ioTDeviceDTO, IoTProduct ioTProduct) {
    if (CollectionUtil.isNotEmpty(upRequest)) {
      upRequest.stream()
          .filter(s -> !s.isDebug())
          .forEach(
              s -> {
                iIoTDeviceDataService.saveDeviceLog(s, ioTDeviceDTO, ioTProduct);
                iotDeviceShadowService.doShadow(s, ioTDeviceDTO);
              });
    }
  }
  protected UPRequest preDecode(String productKey, String payload,Object context) {
    return codecService.preDecode(productKey,payload,context);
  }

  protected <R> List<R> decode(
      String productKey, String payload, Object context, Class<R> elementType) {
    return codecService.decode(productKey, payload, context, elementType);
  }

  protected <R> List<R> decode(String productKey, String payload, Class<R> elementType) {
    return decode(productKey, payload, null, elementType);
  }

  protected List<UPRequest> decode(String productKey, String payload) {
    return decode(productKey, payload, null, UPRequest.class);
  }

  protected String encode(String productKey, String payload, Object context) {
    return codecService.encode(productKey, payload, context);
  }

  protected String encode(String productKey, String payload) {
    return encode(productKey, payload, null);
  }

  protected void buildCodecNotNullBean(
      JSONObject jsonObject,
      IoTDeviceDTO ioTDeviceDTO,
      UPRequest codec,
      BaseUPRequest.BaseUPRequestBuilder builder) {
    if (codec == null) {
      codec = new UPRequest();
    }
    // 缂栬В鐮佽鐩栧師濮嬫秷鎭?    messageProAndData(jsonObject, codec);
    if (MessageType.EVENT.equals(codec.getMessageType())) {
      String event = codec.getEvent();
      if (StrUtil.isBlank(event)) {
        event = jsonObject.getStr("event");
      }
      builder.event(event);
      builder.messageType(codec.getMessageType());
      if ("offline".equals(event)) {
        ioTDeviceActionAfterService.offline(
            ioTDeviceDTO.getProductKey(), ioTDeviceDTO.getDeviceId());
      }
    }
    // 璁剧疆data
    builder.data(codec.getData());
    builder.properties(codec.getProperties());
    // 璁剧疆鍘熷涓?    if (ioTDeviceDTO.getProductConfig().getBool(IoTConstant.REQUIRE_PAYLOAD, Boolean.FALSE)) {
      builder.payload(ioTDeviceDTO.getPayload());
    }
    builder.tags(codec.getTags());
    if (codec.getSubDevice() != null) {
      builder.subDevice(codec.getSubDevice());
    }
    // 璁剧疆鍥炲鍊?    if (StrUtil.isNotBlank(codec.getFunction())) {
      builder.function(codec.getFunction());
      DeviceMetadata deviceMetadata =
          iotProductDeviceService.getDeviceMetadata(ioTDeviceDTO.getProductKey());
      AbstractFunctionMetadata functionOrNull =
          deviceMetadata.getFunctionOrNull(codec.getFunction());
      builder.functionName(functionOrNull == null ? "" : functionOrNull.getName());
    }
    if(NumberUtil.isLong(codec.getTs())) {
      builder.time(Long.parseLong(codec.getTs()));
    }
  }

  private static void messageProAndData(JSONObject jsonObject, UPRequest codec) {
    if (codec.getMessageType() == null) {
      String messageType = jsonObject.getStr("messageType");
      if (StrUtil.isNotBlank(messageType)) {
        codec.setMessageType(MessageType.find(messageType));
      } else {
        codec.setMessageType(MessageType.PROPERTIES);
      }
    }
    // 浼樺厛璁惧鍘熷娑堟伅鑾峰緱灞炴€?    if (codec.getProperties() == null) {
      JSONObject properties = jsonObject.getJSONObject("properties");
      if (properties != null) {
        codec.setProperties(properties);
      }
    } else {
      JSONObject properties = jsonObject.getJSONObject("properties");
      if (properties != null) {
        codec.getProperties().putAll(jsonObject.getJSONObject("properties"));
      }
    }
    if (codec.getData() == null) {
      JSONObject data = jsonObject.getJSONObject("data");
      if (data != null) {
        codec.setData(data);
      }
    } else {
      JSONObject data = jsonObject.getJSONObject("data");
      if (data != null) {
        codec.getData().putAll(jsonObject.getJSONObject("data"));
      }
    }
  }

  /** 澶勭悊浜嬩欢鍚嶇О鍜岃闃呮秷鎭?*/
  protected void doEventNameAndSubscribe(
      List<? extends UPRequest> upRequests, IoTDeviceDTO ioTDeviceDTO) {
    if (CollectionUtil.isNotEmpty(upRequests)) {
      for (UPRequest ur : upRequests) {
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
  }

  protected BaseUPRequest.BaseUPRequestBuilder getBaseUPRequest(IoTDeviceDTO ioTDeviceDTO) {
    return BaseUPRequest.builder()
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

  protected BaseUPRequest buildCodecNullBean(
      JSONObject jsonObject, BaseUPRequest requestUPRequest) {
    final BaseUPRequest.BaseUPRequestBuilder<?, ?> builder =
        getBaseUPRequest(requestUPRequest.getIoTDeviceDTO());
    // 鍒ゆ柇鏄惁涓烘湁鏁堢殑JSON缁撴瀯锛堝寘鍚玬essageType瀛楁锛?    boolean isJsonStructure = jsonObject.containsKey("messageType");
    if (isJsonStructure) {
      // 濡傛灉鏄疛SON缁撴瀯锛屾寜鐓aseUPRequest缁撴瀯澶勭悊
      String messageType = jsonObject.getStr("messageType");
      if (MessageType.PROPERTIES.name().equalsIgnoreCase(messageType)) {
        builder.messageType(MessageType.PROPERTIES);
      } else if (MessageType.EVENT.name().equalsIgnoreCase(messageType)) {
        String event = jsonObject.getStr("event");
        builder.event(event);
        builder.messageType(MessageType.EVENT);
        if ("offline".equals(event)) {
          ioTDeviceActionAfterService.offline(
              requestUPRequest.getIoTDeviceDTO().getProductKey(),
              requestUPRequest.getIoTDeviceDTO().getDeviceId());
        }
      }
      // 澶勭悊JSON缁撴瀯涓殑鍏朵粬瀛楁
      if (ObjectUtil.isNotNull(jsonObject.getJSONObject("properties"))) {
        builder.properties(jsonObject.getJSONObject("properties"));
      }
      if (ObjectUtil.isNotNull(jsonObject.getJSONObject("data"))) {
        builder.data(jsonObject.getJSONObject("data"));
      }
      if (ObjectUtil.isNotNull(jsonObject.getJSONObject("tags"))) {
        builder.tags(jsonObject.getJSONObject("tags"));
      }
    } else {
      // 濡傛灉涓嶆槸JSON缁撴瀯锛屾寜鐓essageType.PROPERTIES绫诲瀷澶勭悊
      builder.messageType(MessageType.PROPERTIES);
      // 灏嗗師濮媝ayload浣滀负properties澶勭悊
      JSONObject properties = new JSONObject();
      properties.set("sourcePayload", requestUPRequest.getPayload());
      builder.properties(properties);
    }
    // 璁剧疆鍘熷涓?    builder.payload(requestUPRequest.getPayload());
    // 璁剧疆鍥炲鍊?    return builder.build();
  }

  protected JSONObject parseJsonPayload(String payload) {
    if (JSONUtil.isTypeJSON(payload)) {
      return JSONUtil.parseObj(payload);
    }
    return new JSONObject().set("payload", payload);
  }
}

