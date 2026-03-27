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

package cn.universal.mqtt.protocol.converter;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONUtil;
import cn.universal.common.constant.IoTConstant.DeviceNode;
import cn.universal.common.constant.IoTConstant.DownCmd;
import cn.universal.core.downlink.DownlinkContext;
import cn.universal.core.downlink.converter.DownRequestConverter;
import cn.universal.core.message.DownCommonData;
import cn.universal.core.message.UnifiedDownlinkCommand;
import cn.universal.dm.device.service.AbstratIoTService;
import cn.universal.mqtt.protocol.config.MqttModuleInfo;
import cn.universal.mqtt.protocol.entity.MQTTDownRequest;
import cn.universal.persistence.dto.IoTDeviceDTO;
import cn.universal.persistence.entity.IoTProduct;
import cn.universal.persistence.query.IoTDeviceQuery;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * MQTT鍗忚杞崲鍣?灏哢nifiedDownlinkCommand杞崲涓篗QTTDownRequest
 *
 * @version 1.0
 * @since 2025/10/25
 */
@Slf4j
@Component("mqttConverter")
public class MQTTDownRequestConverter extends AbstratIoTService
    implements DownRequestConverter<MQTTDownRequest> {

  @Resource private MqttModuleInfo mqttModuleInfo;

  @Override
  public MQTTDownRequest convert(UnifiedDownlinkCommand command, DownlinkContext<?> context) {
    try {
      // 1. 鍔犺浇浜у搧淇℃伅
      IoTProduct ioTProduct = getProduct(command.getProductKey());
      if (ioTProduct == null) {
        throw new IllegalArgumentException("浜у搧涓嶅瓨鍦? " + command.getProductKey());
      }

      // 2. 妫€娴嬫槸鍚︿负缃戝叧瀛愯澶?      if (isGatewaySubDevice(ioTProduct)) {
        return convertGatewaySubDevice(command, ioTProduct, context);
      } else {
        return convertNormalDevice(command, ioTProduct, context);
      }

    } catch (IllegalArgumentException e) {
      log.error("[MQTT杞崲鍣╙ 鍙傛暟楠岃瘉澶辫触: {}", e.getMessage());
      throw e;
    } catch (Exception e) {
      log.error("[MQTT杞崲鍣╙ 杞崲澶辫触", e);
      throw new IllegalStateException("MQTT璇锋眰杞崲澶辫触: " + e.getMessage(), e);
    }
  }

  /** 杞崲缃戝叧瀛愯澶囪姹?鍏抽敭閫昏緫锛氱紪瑙ｇ爜浣跨敤瀛愯澶囬厤缃紝閫氫俊浣跨敤缃戝叧璁惧閰嶇疆 */
  private MQTTDownRequest convertGatewaySubDevice(
      UnifiedDownlinkCommand command, IoTProduct subProduct, DownlinkContext<?> context) {
    log.info(
        "[MQTT杞崲鍣╙ 妫€娴嬪埌缃戝叧瀛愯澶? productKey={}, deviceId={}, cmd={}",
        command.getProductKey(),
        command.getDeviceId(),
        command.getCmd());

    // 1. 鍒ゆ柇鏄惁闇€瑕佺綉鍏充唬鐞?    boolean needGatewayProxy = isNeedGatewayProxy(command.getCmd());
    
    if (!needGatewayProxy) {
      // 瀵逛簬涓嶉渶瑕佺綉鍏充唬鐞嗙殑鍛戒护锛堝DEV_ADD绛夎澶囩鐞嗗懡浠わ級锛岀洿鎺ヤ娇鐢ㄥ瓙璁惧淇℃伅
      log.info("[MQTT杞崲鍣╙ 鍛戒护{}涓嶉渶瑕佺綉鍏充唬鐞嗭紝鐩存帴浣跨敤瀛愯澶囦俊鎭?, command.getCmd());
      return convertSubDeviceDirectly(command, subProduct, context);
    }

    // 2. 鍔犺浇瀛愯澶囦俊鎭紙闇€瑕佺綉鍏充唬鐞嗘椂蹇呴』瀛樺湪锛?    IoTDeviceDTO subDevice =
        getIoTDeviceDTO(
            IoTDeviceQuery.builder()
                .productKey(command.getProductKey())
                .deviceId(command.getDeviceId())
                .iotId(command.getIotId())
                .build());

    if (subDevice == null) {
      throw new IllegalArgumentException(
          "瀛愯澶囦笉瀛樺湪: productKey=" + command.getProductKey() + ", deviceId=" + command.getDeviceId());
    }

    // 3. 楠岃瘉缃戝叧缁戝畾淇℃伅
    if (StrUtil.isBlank(subDevice.getGwProductKey())
        || StrUtil.isBlank(subDevice.getExtDeviceId())) {
      throw new IllegalArgumentException(
          "缃戝叧瀛愯澶囩己灏戠綉鍏崇粦瀹氫俊鎭? gwProductKey="
              + subDevice.getGwProductKey()
              + ", extDeviceId="
              + subDevice.getExtDeviceId()
              + ", 璇峰厛瀹屾垚瀛愯澶囦笌缃戝叧鐨勭粦瀹?);
    }

    // 4. 浣跨敤瀛愯澶囩殑ProductKey鎵ц缂栬В鐮?    String payload = null;
    if (DownCmd.DEV_FUNCTION.equals(command.getCmd())
        && CollectionUtil.isNotEmpty(command.getFunction())) {
      // 鍏抽敭锛氳繖閲岀敤瀛愯澶囩殑ProductKey缂栬В鐮?      String functionJson = JSONUtil.toJsonStr(command.getFunction());
      try {
        payload = encode(command.getProductKey(), functionJson, null);
        log.debug("[MQTT杞崲鍣╙ 瀛愯澶囩紪瑙ｇ爜瀹屾垚, payload={}", payload);
      } catch (Exception e) {
        log.warn("[MQTT杞崲鍣╙ 瀛愯澶囩紪瑙ｇ爜澶辫触锛岃繑鍥炲師濮嬫暟鎹? {}", e.getMessage());
        payload = functionJson;
      }
    }

    // 5. 鏌ヨ缃戝叧浜у搧淇℃伅
    IoTProduct gatewayProduct = getProduct(subDevice.getGwProductKey());
    if (gatewayProduct == null) {
      throw new IllegalArgumentException("缃戝叧浜у搧涓嶅瓨鍦? " + subDevice.getGwProductKey());
    }

    // 6. 鏌ヨ缃戝叧璁惧淇℃伅
    IoTDeviceDTO gatewayDevice =
        getIoTDeviceDTO(
            IoTDeviceQuery.builder()
                .productKey(subDevice.getGwProductKey())
                .deviceId(subDevice.getExtDeviceId())
                .build());

    if (gatewayDevice == null) {
      throw new IllegalArgumentException(
          "缃戝叧璁惧涓嶅瓨鍦? gwProductKey="
              + subDevice.getGwProductKey()
              + ", extDeviceId="
              + subDevice.getExtDeviceId());
    }

    // 7. 鏋勫缓璇锋眰瀵硅薄锛堥€氳繃缃戝叧浠ｇ悊锛?    MQTTDownRequest request = new MQTTDownRequest();
    BeanUtil.copyProperties(command, request, "extensions", "metadata");

    // 鍏抽敭锛氫娇鐢ㄧ綉鍏宠澶囩殑浜у搧鍜岃澶囦俊鎭繘琛岄€氫俊
    request.setIoTProduct(gatewayProduct);
    request.setIoTDeviceDTO(gatewayDevice);
    request.setPayload(payload);
    request.setDownResult(payload);
    // 濡傛灉鏄姛鑳借皟鐢紝蹇呴』浣跨敤缃戝叧鐨勮澶囷紝鍙兘閫氳繃瀹冩潵瀹屾垚鍔熻兘璋冪敤銆傚緢閲嶈锛侊紒锛侊紒
    if (DownCmd.DEV_FUNCTION.equals(command.getCmd())) {
      request.setProductKey(subDevice.getGwProductKey());
      request.setDeviceId(subDevice.getExtDeviceId());
    }
    // 璁板綍瀛愯澶囦俊鎭紙鐢ㄤ簬鏃ュ織杩借釜鍜屼笅鍙戞爣璇嗭級
    request.setSubDeviceId(subDevice.getDeviceId());
    request.setSubProductKey(command.getProductKey());
    request.setIsGatewayProxy(true);

    // 8. 璁剧疆缃戝叧鐨勯厤缃俊鎭?    DownCommonData downCommonData = new DownCommonData();
    downCommonData.setConfiguration(parseProductConfigurationSafely(gatewayProduct));
    request.setDownCommonData(downCommonData);

    // 9. 澶勭悊鎵╁睍瀛楁
    if (command.getExtensions() != null && !command.getExtensions().isEmpty()) {
      request.setData(JSONUtil.parseObj(command.getExtensions()));
    }

    // 10. 璁剧疆娑堟伅ID
    if (StrUtil.isBlank(request.getMsgId())) {
      request.setMsgId(generateMsgId());
    }

    log.info(
        "[MQTT杞崲鍣╙ 缃戝叧瀛愯澶囪浆鎹㈠畬鎴? 灏嗕娇鐢ㄧ綉鍏宠澶囬€氫俊: gatewayDeviceId={}, subDeviceId={}",
        gatewayDevice.getDeviceId(),
        subDevice.getDeviceId());

    return request;
  }

  /**
   * 鍒ゆ柇鍛戒护鏄惁闇€瑕佺綉鍏充唬鐞?   * @param cmd 涓嬭鍛戒护
   * @return true-闇€瑕佺綉鍏充唬鐞? false-鐩存帴浣跨敤瀛愯澶囦俊鎭?   */
  private boolean isNeedGatewayProxy(DownCmd cmd) {
    if (cmd == null) {
      return false;
    }
    
    // 璁惧绠＄悊绫诲懡浠や笉闇€瑕佺綉鍏充唬鐞嗭紝鐩存帴鎿嶄綔瀛愯澶?    return switch (cmd) {
      case DEV_ADD, DEV_ADDS,          // 璁惧鏂板
           DEV_DEL, DEVICE_DELETE,     // 璁惧鍒犻櫎  
           DEV_UPDATE, DEVICE_UPDATE   // 璁惧鏇存柊
           -> false;
      // 鍏朵粬鍛戒护锛堝姛鑳借皟鐢ㄣ€佺姸鎬佹煡璇㈢瓑锛夐渶瑕侀€氳繃缃戝叧浠ｇ悊
      default -> true;
    };
  }

  /**
   * 鐩存帴浣跨敤瀛愯澶囦俊鎭浆鎹紙涓嶉渶瑕佺綉鍏充唬鐞嗙殑鍦烘櫙锛?   * @param command 涓嬭鍛戒护
   * @param subProduct 瀛愯澶囦骇鍝佷俊鎭?   * @param context 涓嬭涓婁笅鏂?   * @return MQTT涓嬭璇锋眰
   */
  private MQTTDownRequest convertSubDeviceDirectly(
      UnifiedDownlinkCommand command, IoTProduct subProduct, DownlinkContext<?> context) {
    
    // 1. 鍒涘缓璇锋眰瀵硅薄
    MQTTDownRequest request = new MQTTDownRequest();
    BeanUtil.copyProperties(command, request, "extensions", "metadata");

    // 2. 璁剧疆瀛愯澶囦骇鍝佷俊鎭?    request.setIoTProduct(subProduct);

    // 3. 灏濊瘯鍔犺浇瀛愯澶囦俊鎭紙DEV_ADD鏃跺彲鑳戒笉瀛樺湪锛?    IoTDeviceDTO subDevice = null;
    if (command.getCmd() != DownCmd.DEV_ADD && command.getCmd() != DownCmd.DEV_ADDS) {
      subDevice = getIoTDeviceDTO(
          IoTDeviceQuery.builder()
              .productKey(command.getProductKey())
              .deviceId(command.getDeviceId())
              .iotId(command.getIotId())
              .build());
      
      if (subDevice == null) {
        throw new IllegalArgumentException(
            "瀛愯澶囦笉瀛樺湪: productKey=" + command.getProductKey() + ", deviceId=" + command.getDeviceId());
      }
    }
    request.setIoTDeviceDTO(subDevice);

    // 4. 璁剧疆瀛愯澶囩殑閰嶇疆淇℃伅
    DownCommonData downCommonData = new DownCommonData();
    downCommonData.setConfiguration(parseProductConfigurationSafely(subProduct));
    request.setDownCommonData(downCommonData);

    // 5. 澶勭悊鎵╁睍瀛楁
    if (command.getExtensions() != null && !command.getExtensions().isEmpty()) {
      request.setData(JSONUtil.parseObj(command.getExtensions()));
    }

    // 6. 璁剧疆娑堟伅ID
    if (StrUtil.isBlank(request.getMsgId())) {
      request.setMsgId(generateMsgId());
    }
    
    // 7. 鏍囪涓哄瓙璁惧锛堜絾涓嶉€氳繃缃戝叧浠ｇ悊锛?    request.setIsGatewayProxy(false);

    log.info(
        "[MQTT杞崲鍣╙ 瀛愯澶囩洿鎺ヨ浆鎹㈠畬鎴愶紙鏃犻渶缃戝叧浠ｇ悊锛? productKey={}, deviceId={}, cmd={}",
        command.getProductKey(),
        command.getDeviceId(),
        command.getCmd());

    return request;
  }

  /** 杞崲鏅€氳澶囪姹?*/
  private MQTTDownRequest convertNormalDevice(
      UnifiedDownlinkCommand command, IoTProduct ioTProduct, DownlinkContext<?> context) {
    // 1. 鍒涘缓璇锋眰瀵硅薄
    MQTTDownRequest request = new MQTTDownRequest();

    // 2. 澶嶅埗閫氱敤瀛楁
    BeanUtil.copyProperties(command, request, "extensions", "metadata");

    // 3. 璁剧疆浜у搧淇℃伅
    request.setIoTProduct(ioTProduct);

    // 4. 鍔犺浇璁惧淇℃伅
    IoTDeviceDTO ioTDeviceDTO =
        getIoTDeviceDTO(
            IoTDeviceQuery.builder()
                .productKey(command.getProductKey())
                .deviceId(command.getDeviceId())
                .iotId(command.getIotId())
                .build());

    if (ioTDeviceDTO == null && command.getCmd() != DownCmd.DEV_ADD) {
      throw new IllegalArgumentException(
          "璁惧涓嶅瓨鍦? productKey=" + command.getProductKey() + ", deviceId=" + command.getDeviceId());
    }
    request.setIoTDeviceDTO(ioTDeviceDTO);

    // 5. 璁剧疆MQTT鐗瑰畾瀛楁
    DownCommonData downCommonData = new DownCommonData();
    downCommonData.setConfiguration(parseProductConfigurationSafely(ioTProduct));
    request.setDownCommonData(downCommonData);

    // 6. 澶勭悊鍔熻兘涓嬪彂鍦烘櫙锛氱紪瑙ｇ爜
    if (DownCmd.DEV_FUNCTION.equals(command.getCmd())
        && CollectionUtil.isNotEmpty(command.getFunction())) {
      String payload = encodeFunction(command);
      request.setPayload(payload);
      request.setDownResult(payload);

      log.debug("[MQTT杞崲鍣╙ 鍔熻兘涓嬪彂缂栬В鐮佸畬鎴? deviceId={}, payload={}", command.getDeviceId(), payload);
    }

    // 7. 澶勭悊鎵╁睍瀛楁
    if (command.getExtensions() != null && !command.getExtensions().isEmpty()) {
      // 灏嗘墿灞曞瓧娈佃缃埌data瀛楁
      request.setData(JSONUtil.parseObj(command.getExtensions()));
    }

    // 8. 璁剧疆娑堟伅ID
    if (StrUtil.isBlank(request.getMsgId())) {
      request.setMsgId(generateMsgId());
    }

    log.debug(
        "[MQTT杞崲鍣╙ 杞崲瀹屾垚: productKey={}, deviceId={}, cmd={}",
        request.getProductKey(),
        request.getDeviceId(),
        request.getCmd() != null ? request.getCmd().getValue() : null);

    return request;
  }

  /** 鍒ゆ柇鏄惁涓虹綉鍏冲瓙璁惧 */
  private boolean isGatewaySubDevice(IoTProduct product) {
    return DeviceNode.GATEWAY_SUB_DEVICE.getValue().equalsIgnoreCase(product.getDeviceNode());
  }

  /**
   * 缂栬В鐮佸姛鑳藉弬鏁?   *
   * @param command 缁熶竴鍛戒护
   * @return 缂栬В鐮佸悗鐨刾ayload
   */
  private String encodeFunction(UnifiedDownlinkCommand command) {
    try {
      String functionJson = JSONUtil.toJsonStr(command.getFunction());
      // 浣跨敤鐖剁被鐨別ncode鏂规硶
      return encode(command.getProductKey(), functionJson, null);
    } catch (Exception e) {
      log.warn("[MQTT杞崲鍣╙ 缂栬В鐮佸け璐ワ紝杩斿洖鍘熷鏁版嵁: {}", e.getMessage());
      return JSONUtil.toJsonStr(command.getFunction());
    }
  }

  /**
   * 鐢熸垚娑堟伅ID
   *
   * @return 娑堟伅ID
   */
  private String generateMsgId() {
    return String.valueOf(System.currentTimeMillis());
  }

  @Override
  public String supportedProtocol() {
    return mqttModuleInfo.getCode(); // "MQTT"
  }

  @Override
  public int getPriority() {
    return 10; // 楂樹紭鍏堢骇
  }

  @Override
  public boolean supports(UnifiedDownlinkCommand command) {
    // MQTT鏀寔鎵€鏈夋寚浠ょ被鍨?    return command.getCmd() != null;
  }

  @Override
  public void preConvert(UnifiedDownlinkCommand command, DownlinkContext<?> context) {
    // 棰勫鐞嗭細楠岃瘉蹇呭～鍙傛暟
    if (StrUtil.isBlank(command.getProductKey())) {
      throw new IllegalArgumentException("productKey涓嶈兘涓虹┖");
    }

    // 鏍规嵁鎸囦护绫诲瀷楠岃瘉鍙傛暟
    DownCmd cmd = command.getCmd();
    if (cmd == DownCmd.DEV_FUNCTION && CollectionUtil.isEmpty(command.getFunction())) {
      throw new IllegalArgumentException("鍔熻兘涓嬪彂鎸囦护蹇呴』鎻愪緵function鍙傛暟");
    }
  }

  @Override
  public void postConvert(
      UnifiedDownlinkCommand command, MQTTDownRequest request, DownlinkContext<?> context) {
    // 鍚庡鐞嗭細璁板綍杞崲淇℃伅鍒颁笂涓嬫枃
    context.setAttribute("convertTime", System.currentTimeMillis());
    context.setAttribute("protocolType", "MQTT");

    // 淇濆瓨璁惧淇℃伅鍒颁笂涓嬫枃锛堜緵鍚庣画鎷︽埅鍣ㄤ娇鐢級
    if (request.getIoTDeviceDTO() != null) {
      context.setAttribute("deviceName", request.getIoTDeviceDTO().getDeviceName());
      context.setAttribute(
          "deviceStatus", request.getIoTDeviceDTO().getState()); // 浣跨敤getState()鑰岄潪getStatus()
    }
  }
}

