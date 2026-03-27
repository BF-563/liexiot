package cn.universal.mqtt.protocol.processor.down;

import cn.hutool.core.util.RandomUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import cn.universal.common.constant.IoTConstant.DownCmd;
import cn.universal.common.constant.IoTConstant.ERROR_CODE;
import cn.universal.common.domain.R;
import cn.universal.common.utils.PayloadCodecUtils;
import cn.universal.dm.device.service.impl.IoTProductDeviceService;
import cn.universal.mqtt.protocol.config.MqttConstant;
import cn.universal.mqtt.protocol.entity.MQTTDownRequest;
import cn.universal.mqtt.protocol.processor.MQTTDownMessageProcessor;
import cn.universal.mqtt.protocol.system.SysMQTTManager;
import cn.universal.mqtt.protocol.third.ThirdMQTTConfigService;
import cn.universal.mqtt.protocol.third.ThirdMQTTServerManager;
import cn.universal.mqtt.protocol.topic.MQTTTopicManager;
import cn.universal.mqtt.protocol.topic.MQTTTopicType;
import cn.universal.persistence.base.DeviceCommandSender;
import cn.universal.persistence.base.IoTDeviceLifeCycle;
import cn.universal.persistence.base.IoTDownAdapter;
import cn.universal.persistence.dto.IoTDeviceDTO;
import cn.universal.persistence.entity.IoTDevice;
import cn.universal.persistence.entity.IoTProduct;
import cn.universal.persistence.mapper.IoTDeviceMapper;
import cn.universal.persistence.mapper.IoTProductMapper;
import jakarta.annotation.Resource;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * tcp 璁惧澧炲姞
 *
 * @author gitee.com/LiexIoT
 * @version 1.0
 * @since 2025/7/10 10:40
 */
@Component
@Slf4j(topic = "mqtt")
public class MQTTDownFunction extends IoTDownAdapter<MQTTDownRequest>
    implements MQTTDownMessageProcessor, DeviceCommandSender {

  @Autowired private ThirdMQTTConfigService mqttConfigService;

  @Autowired private SysMQTTManager sysMQTTManager;
  @Autowired private ThirdMQTTServerManager thirdMqttServerManager;

  @Autowired private IoTProductDeviceService ioTProductDeviceService;

  @Resource private IoTDeviceMapper ioTDeviceMapper;

  @Resource private MQTTTopicManager mqttTopicManager;

  @Resource private IoTProductMapper ioTProductMapper;

  @Resource(name = "ioTDeviceActionAfterService")
  private IoTDeviceLifeCycle ioTDeviceLifeCycle;

  private String CUSTOM_FIELD = "customField";

  // ==================== DeviceCommandSender Implementation ====================

  @Override
  public String getSupportedProtocol() {
    return "MQTT";
  }

  @Override
  public R<?> sendCommand(String productKey, String deviceId, String payload) {
    log.info(
        "[MQTTDownFunction] Gateway polling command: productKey={}, deviceId={}, payload={}",
        productKey,
        deviceId,
        payload);

    try {
      // 鏋勫缓涓嬪彂璇锋眰
      MQTTDownRequest request = new MQTTDownRequest();
      request.setProductKey(productKey);
      request.setDeviceId(deviceId);
      request.setCmd(DownCmd.DEV_FUNCTION);
      request.setPayload(payload);

      // 璁剧疆鍔熻兘鏍囪瘑
      Map<String, Object> function = new HashMap<>();
      function.put("function", "gateway_polling");
      request.setFunction(function);

      // 鏌ヨ浜у搧淇℃伅
      IoTProduct product =
          ioTProductMapper.selectOne(IoTProduct.builder().productKey(productKey).build());
      if (product != null) {
        request.setIoTProduct(product);
      }

      // 鏌ヨ璁惧淇℃伅
      IoTDevice device =
          ioTDeviceMapper.selectOne(
              IoTDevice.builder().productKey(productKey).deviceId(deviceId).build());
      if (device != null) {
        IoTDeviceDTO deviceDTO = new IoTDeviceDTO();
        BeanUtils.copyProperties(device, deviceDTO);
        request.setIoTDeviceDTO(deviceDTO);
      }

      // 璋冪敤鐜版湁澶勭悊閫昏緫
      return this.process(request);

    } catch (Exception e) {
      log.error(
          "[MQTTDownFunction] Gateway polling command failed: productKey={}, deviceId={}",
          productKey,
          deviceId,
          e);
      return R.error("鍙戦€佹寚浠ゅけ璐? " + e.getMessage());
    }
  }

  // ==================== Original Process Method ====================

  @Override
  public R<?> process(MQTTDownRequest downRequest) {
    Map<String, Object> rs = new HashMap<>();
    boolean isSuccess = false;
    IoTDevice ioTDevice =
        IoTDevice.builder()
            .productKey(downRequest.getProductKey())
            .deviceId(downRequest.getDeviceId())
            .build();
    IoTDevice instance = ioTDeviceMapper.selectOne(ioTDevice);
    if (instance == null) {
      // 璁惧涓嶅瓨鍦?      return R.error(
          ERROR_CODE.DEV_DEL_DEVICE_NO_ID_EXIST.getCode(),
          ERROR_CODE.DEV_DEL_DEVICE_NO_ID_EXIST.getName());
    }

    R r = callGlobalFunction(downRequest.getIoTProduct(), instance, downRequest);
    if (Objects.nonNull(r)) {
      return r;
    }
    String networkUnionId =
        ioTProductDeviceService.selectNetworkUnionId(downRequest.getProductKey());
    if (StrUtil.isBlank(networkUnionId)) {
      log.info("network union id is empty,use system network");
      //      return R.error("娌℃湁缁戝畾缃戠粶");
    }
    IoTProduct ioTProduct = downRequest.getIoTProduct();
    if (ioTProduct == null) {
      // 鏌ヨ浜у搧淇℃伅
      ioTProduct =
          ioTProductMapper.selectOne(
              IoTProduct.builder().productKey(downRequest.getProductKey()).build());
      downRequest.setIoTProduct(ioTProduct);
    }
    // 璁剧疆topic
    if (ioTProduct != null && StrUtil.isNotBlank(ioTProduct.getConfiguration())) {
      JSONObject jsonObject = JSONUtil.parseObj(ioTProduct.getConfiguration());
      downRequest.setDownTopic(jsonObject.getStr("downTopic", null));
    }
    String downTopic = buildDownTopic(downRequest);
    if (StrUtil.isBlank(downTopic)) {
      return R.error(
          ERROR_CODE.DEV_DOWN_NO_MQTT_TOPIC.getCode(), ERROR_CODE.DEV_DOWN_NO_MQTT_TOPIC.getName());
    }
    Map<String, String> replace = new HashMap<>();
    replace.put("productKey", downRequest.getProductKey());
    replace.put("deviceId", downRequest.getDeviceId());
    replace.put("imei", downRequest.getDeviceId());
    replace.put("unionId", downRequest.getAppUnionId());
    // 鍗犱綅绗︽浛鎹?    downTopic = StrUtil.format(downTopic, replace);
    if (StrUtil.isNotBlank(downTopic)) {
      Map<String, Object> function = downRequest.getFunction();
      String commandId = RandomUtil.randomString(6);
      function.put("commandId", commandId);
      String payload = downRequest.getPayload();
      // 濡傛灉缂栬В鐮佷负绌?      if (StrUtil.isBlank(payload)) {
        payload = JSONUtil.toJsonStr(downRequest.getFunction());
      }

      // 鏍规嵁浜у搧閰嶇疆鐨?encoderType 缂栫爜 payload
      String productKey = downRequest.getProductKey();
      String encoderType = ioTProductDeviceService.getProductEncoderType(productKey);
      byte[] payloadBytes = PayloadCodecUtils.encode(encoderType, payload);

      boolean success = pushMessage(downRequest, downTopic, payloadBytes);
      if (success) {
        // 缁欏墠绔繑鍥炴牸寮忓寲
        if (JSONUtil.isTypeJSON(payload)) {
          rs.putAll(JSONUtil.parseObj(payload));
        } else {
          rs.put("payload", payload);
        }
        rs.put("success", success);
        // 淇濆瓨鎸囦护涓嬪彂鏃ュ織---寮€濮?        JSONObject commandBody = new JSONObject();
        commandBody.set("commandId", commandId);
        commandBody.set("function", downRequest.getFunction().getOrDefault("function", ""));
        commandBody.set("payload", payload);
        ioTDeviceLifeCycle.commandSuccess(downRequest.getIoTDeviceDTO(), commandId, commandBody);
      } else {
        success = false;
        ioTDeviceLifeCycle.offline(ioTDevice.getProductKey(), ioTDevice.getDeviceId());
        rs.put("msg", "璁惧鍙兘涓嶅湪绾?);
      }
      return R.ok(rs);
    }
    return R.error(
        ERROR_CODE.DEV_DOWN_NO_MQTT_TOPIC.getCode(), ERROR_CODE.DEV_DOWN_NO_MQTT_TOPIC.getName());
  }

  private String buildDownTopic(MQTTDownRequest downRequest) {
    // 鏋勫缓鎺ㄩ€佷富棰?    String downTopic = downRequest.getDownTopic();
    if (StrUtil.isBlank(downTopic)) {
      downTopic = buildReplyTopic(downRequest);
    } else {
      // 瀵瑰凡鏈夌殑涓嬪彂涓婚鍋氬崰浣嶇濉厖锛屼互鏀寔妯℃澘涓庨€氶厤绗?      downTopic =
          mqttTopicManager.fillTopicPattern(
              downTopic, downRequest.getProductKey(), downRequest.getDeviceId());
    }
    return downTopic;
  }

  private boolean pushMessage(MQTTDownRequest downRequest, String downTopic, byte[] payloadBytes) {
    if (sysMQTTManager.isEnabled()
        && sysMQTTManager.isProductCovered(downRequest.getProductKey())) {
      return sysMQTTManager.publishMessage(
          downTopic, payloadBytes, sysMQTTManager.getConfig().getDefaultQos(), false);
    } else {
      // 鍙杗etworkUnionId锛岄€氬父绛変簬productKey锛屾垨鏍规嵁瀹為檯涓氬姟鑾峰彇
      return thirdMqttServerManager.publishMessage(
          downRequest.getIoTProduct().getNetworkUnionId(), downTopic, new String(payloadBytes));
    }
  }

  /** 鏋勫缓鍥炲topic */
  protected String buildReplyTopic(MQTTDownRequest request) {
    String productKey = request.getProductKey();
    String deviceId = request.getDeviceId();
    String networkUnionId = request.getIoTProduct().getNetworkUnionId();
    // 鏈粦瀹氱涓夋柟鐨凪QTT閫氶亾锛屼娇鐢ㄥ唴缃甅QTT鏈嶅姟锛屽垯鐩存帴鎸夌収鍐呯疆鐨勪富棰樿鍒?    if (StrUtil.isBlank(networkUnionId)) {
      return MQTTTopicType.THING_DOWN.buildTopic(productKey, deviceId);
    }
    // 1. 浼樺厛鏌ョ涓夋柟MQTT鑷畾涔変笅鍙憈opic
    String thirdPartyDownPattern =
        mqttTopicManager.getThirdPartyDownTopicPattern(networkUnionId, MqttConstant.TYPE_DOWN);
    if (thirdPartyDownPattern != null) {
      return mqttTopicManager.fillTopicPattern(thirdPartyDownPattern, productKey, deviceId);
    }
    return MQTTTopicType.THING_DOWN.buildTopic(productKey, deviceId);
  }

  @Override
  public boolean supports(MQTTDownRequest request) {
    if (!DownCmd.DEV_FUNCTION.equals(request.getCmd())) {
      return false;
    }
    if (request.getIoTDeviceDTO() == null) {}
    return true;
  }

  @Override
  public String getName() {
    return "";
  }

  @Override
  public int getOrder() {
    return 0;
  }
}

