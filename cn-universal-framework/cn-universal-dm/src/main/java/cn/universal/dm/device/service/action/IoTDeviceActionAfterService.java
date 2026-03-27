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

package cn.universal.dm.device.service.action;

import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import cn.universal.common.constant.IoTConstant.DevLifeCycle;
import cn.universal.common.constant.IoTConstant.MessageType;
import cn.universal.core.message.DownRequest;
import cn.universal.core.metadata.AbstractEventMetadata;
import cn.universal.core.metadata.AbstractFunctionMetadata;
import cn.universal.core.metadata.DeviceMetadata;
import cn.universal.dm.device.service.IoTUPPushAdapter;
import cn.universal.dm.device.service.impl.IoTDeviceService;
import cn.universal.dm.device.service.impl.IoTProductDeviceService;
import cn.universal.dm.device.service.log.IIoTDeviceDataService;
import cn.universal.dm.device.service.processor.DevicePostProcessorManager;
import cn.universal.persistence.base.BaseUPRequest;
import cn.universal.persistence.base.IoTDeviceLifeCycle;
import cn.universal.persistence.base.IoTDevicePostProcessor;
import cn.universal.persistence.dto.IoTDeviceDTO;
import cn.universal.persistence.entity.IoTDevice;
import cn.universal.persistence.entity.IoTDeviceLog;
import cn.universal.persistence.entity.IoTProduct;
import cn.universal.persistence.mapper.IoTDeviceLogMapper;
import cn.universal.persistence.mapper.IoTDeviceLogShardMapper;
import cn.universal.persistence.mapper.IoTDeviceMapper;
import jakarta.annotation.Resource;
import java.nio.charset.Charset;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import tk.mybatis.mapper.entity.Example;

/**
 * 鐢熷懡鍛ㄦ湡鍚庣疆澶勭悊
 *
 * @author gitee.com/LiexIoT
 * @version 1.0
 * @since 2023/1/20
 */
@Service("ioTDeviceActionAfterService")
@Slf4j
public class IoTDeviceActionAfterService extends IoTUPPushAdapter<BaseUPRequest>
    implements IoTDeviceLifeCycle {

  @Resource private IoTDeviceMapper ioTDeviceMapper;

  @Resource private IIoTDeviceDataService iIoTDeviceDataService;

  @Resource private IoTProductDeviceService iotProductDeviceService;

  @Resource private StringRedisTemplate stringRedisTemplate;

  @Resource private IoTDeviceService iotDeviceService;

  @Resource private IoTDeviceLogMapper ioTDeviceLogMapper;
  @Resource private IoTDeviceLogShardMapper ioTDeviceLogShardMapper;

  @Resource private DevicePostProcessorManager devicePostProcessorManager;

  /** 鏃ュ織鍒嗚〃鏄惁寮€鍚?*/
  @Value("${shard.log.enable}")
  private Boolean enable;

  /** 鍔犺浇绗笁鏂瑰钩鍙扮殑鐢熷懡鍛ㄦ湡鏀寔鎯呭喌 */
  private Map<String, Set<String>> lifecycleSupportedConfig = new HashMap<>();

  @Autowired
  void setLifecycleConfig(
      @Value("${universal.iot.third.lifecycle.supported}") String lifecyclesupported) {
    if (StrUtil.isBlank(lifecyclesupported)) {
      return;
    }
    JSONObject obj = JSONUtil.parseObj(lifecyclesupported);
    obj.keySet().stream()
        .forEach(
            s -> {
              lifecycleSupportedConfig.put(
                  s,
                  obj.getJSONArray(s).stream().map(c -> c.toString()).collect(Collectors.toSet()));
            });
  }

  /** 鏍￠獙涓夊垎骞冲彴鏄惁鏀寔姝ょ敓鍛藉懆鏈?*/
  @Override
  public boolean thirdSupport(IoTDeviceDTO ioTDeviceDTO, DevLifeCycle devLifeCycle) {
    if (lifecycleSupportedConfig.containsKey(ioTDeviceDTO.getThirdPlatform())) {
      return lifecycleSupportedConfig
          .get(ioTDeviceDTO.getThirdPlatform())
          .contains(devLifeCycle.name());
    }
    return false;
  }

  @Override
  public void create(String productKey, String deviceId, DownRequest downRequest) {

    log.info("璁惧鍒涘缓productKey={},deviceId={}", productKey, deviceId);
    IoTDeviceDTO ioTDeviceDTO = queryDevInstance(null, productKey, deviceId);
    if (ioTDeviceDTO == null) {
      return;
    }
    BaseUPRequest upRequest = build(ioTDeviceDTO);
    upRequest.setEvent(DevLifeCycle.create.name());
    upRequest.setEventName(DevLifeCycle.create.getValue());
    // 鏆備笉鎺ㄩ€佹秷鎭紝浼氶敊璇涓鸿澶囧凡缁忎骇鐢熼€氫俊
    doUp(Stream.of(upRequest).collect(Collectors.toList()));

    // 鎵ц璁惧鍒涘缓鍚庣疆澶勭悊
    devicePostProcessorManager.executePostProcessors(
        IoTDevicePostProcessor.Operation.CREATE, ioTDeviceDTO, downRequest);
  }

  @Override
  public void online(String productKey, String deviceId) {
    boolean flag =
        stringRedisTemplate
            .opsForValue()
            .setIfAbsent("online:" + productKey + deviceId, "1", 8, TimeUnit.MINUTES);
    IoTDeviceDTO dev = queryDevInstance(null, productKey, deviceId);
    if (dev == null || !flag) {
      log.debug("璁惧涓嶅瓨鍦?{}锛屾垨鑰呭湪涓嶄箙鍒氱绾?{}", deviceId, flag);
      return;
    }
    stringRedisTemplate.delete("offline:" + productKey + deviceId);
    finalOnline(dev);
  }

  private void finalOnline(IoTDeviceDTO dev) {
    BaseUPRequest upRequest = build(dev);
    upRequest.setEvent(DevLifeCycle.online.name());
    upRequest.setEventName(DevLifeCycle.online.getValue());
    // 澶勭悊鐗╂ā鍨嬫湁涓婁笅绾跨殑浜嬩欢鎺ㄩ€?    doOnOffline(dev);
    // 閬垮厤鐭湡鏃堕棿鍐呮棤娉曚笅绾?    log.info(
        "璁惧涓婄嚎,deviceId={},璁惧鍚嶇О={},鎵€灞炵敤鎴?{},涓婃閫氫俊鏃堕棿={},",
        dev.getDeviceId(),
        dev.getDeviceName(),
        dev.getUserUnionId(),
        dev.getOnlineTime() == null
            ? 0
            : DateUtil.format(DateUtil.date(dev.getOnlineTime() * 1000L), "yyyy-MM-dd HH:mm:ss"));
    doUp(Stream.of(upRequest).collect(Collectors.toList()));

    // 鎵ц璁惧涓婄嚎鍚庣疆澶勭悊
    devicePostProcessorManager.executePostProcessors(
        IoTDevicePostProcessor.Operation.ONLINE, dev, null);
    saveLog(upRequest, dev);
  }

  /** 涓婁笅绾夸簨浠?*/
  private void doOnOffline(IoTDeviceDTO ioTDeviceDTO) {
    DeviceMetadata deviceMetadata = ioTDeviceDTO.getDeviceMetadata();
    AbstractEventMetadata onOffline = deviceMetadata.getEventOrNull("onOffline");
    if (onOffline != null) {
      BaseUPRequest upRequest = build(ioTDeviceDTO);
      upRequest.setEvent(DevLifeCycle.onOffline.name());
      upRequest.setEventName(DevLifeCycle.onOffline.getValue());
      doUp(Stream.of(upRequest).collect(Collectors.toList()));
    }
  }

  private void finalOffline(IoTDeviceDTO dev) {
    BaseUPRequest upRequest = build(dev);
    upRequest.setEvent(DevLifeCycle.offline.name());
    upRequest.setEventName(DevLifeCycle.offline.getValue());
    saveLog(upRequest, dev);
    doOnOffline(dev);
    log.info(
        "璁惧绂荤嚎,deviceId={},璁惧鍚嶇О={},鎵€灞炵敤鎴?{},涓婃閫氫俊鏃堕棿={},",
        dev.getDeviceId(),
        dev.getDeviceName(),
        dev.getUserUnionId(),
        dev.getOnlineTime() == null
            ? 0
            : DateUtil.format(DateUtil.date(dev.getOnlineTime() * 1000L), "yyyy-MM-dd HH:mm:ss"));
    doUp(Stream.of(upRequest).collect(Collectors.toList()));

    // 鎵ц璁惧绂荤嚎鍚庣疆澶勭悊
    devicePostProcessorManager.executePostProcessors(
        IoTDevicePostProcessor.Operation.OFFLINE, dev, null);
  }

  @Override
  public void offline(String productKey, String deviceId) {
    IoTDeviceDTO dev = queryDevInstance(null, productKey, deviceId);
    if (dev == null) {
      return;
    }
    stringRedisTemplate.delete("online:" + productKey + deviceId);
    int count = doDbOffline(productKey, deviceId);
    if (count > 0) {
      finalOffline(dev);
    }
  }

  @Override
  public void update(String productKey, String deviceId, DownRequest downRequest) {
    IoTDeviceDTO dev = queryDevInstance(null, productKey, deviceId);
    if (dev == null) {
      return;
    }
    BaseUPRequest upRequest = build(dev);
    upRequest.setEvent(DevLifeCycle.update.name());
    upRequest.setEventName(DevLifeCycle.update.getValue());
    doUp(Stream.of(upRequest).collect(Collectors.toList()));
    log.info(
        "璁惧淇敼,deviceId={},璁惧鍚嶇О={},鎵€灞炵敤鎴?{},涓婃閫氫俊鏃堕棿={},",
        dev.getDeviceId(),
        dev.getDeviceName(),
        dev.getUserUnionId(),
        dev.getOnlineTime() == null
            ? 0
            : DateUtil.format(DateUtil.date(dev.getOnlineTime() * 1000L), "yyyy-MM-dd HH:mm:ss"));

    // 鎵ц璁惧鏇存柊鍚庣疆澶勭悊
    devicePostProcessorManager.executePostProcessors(
        IoTDevicePostProcessor.Operation.UPDATE, dev, downRequest);
  }

  /** 鎵ц绂荤嚎鐘舵€佸彉鏇?*/
  private int doDbOffline(String productKey, String deviceId) {
    if (StrUtil.isBlank(productKey) || StrUtil.isBlank(deviceId)) {
      return 0;
    }
    Example example = new Example(IoTDevice.class);
    example.createCriteria().andEqualTo("productKey", productKey).andEqualTo("deviceId", deviceId);
    IoTDevice ioTDevice = new IoTDevice();
    // true=1 false=0
    ioTDevice.setState(Boolean.FALSE);
    // 娣诲姞鏉′欢锛氬彧鏈夊綋褰撳墠鐘舵€佷负true鏃舵墠鏇存柊涓篺alse
    example.and().andEqualTo("state", Boolean.TRUE);
    int count = ioTDeviceMapper.updateByConditionSelective(ioTDevice, example);
    log.info("鎵ц璁惧绂荤嚎鐘舵€佸彉鏇达紝deviceId={},褰卞搷鏉℃暟={}", deviceId, count);
    return count;
  }

  @Override
  public void enable(String iotId) {
    IoTDeviceDTO dev = queryDevInstance(iotId, null, null);
    if (dev == null) {
      return;
    }
    BaseUPRequest upRequest = build(dev);
    upRequest.setEvent(DevLifeCycle.enable.name());
    upRequest.setEventName(DevLifeCycle.enable.getValue());
    doUp(Stream.of(upRequest).collect(Collectors.toList()));
    log.info(
        "璁惧鍚敤,deviceId={},璁惧鍚嶇О={},鎵€灞炵敤鎴?{},涓婃閫氫俊鏃堕棿={},",
        dev.getDeviceId(),
        dev.getDeviceName(),
        dev.getUserUnionId(),
        dev.getOnlineTime() == null
            ? 0
            : DateUtil.format(DateUtil.date(dev.getOnlineTime() * 1000L), "yyyy-MM-dd HH:mm:ss"));

    // 鎵ц璁惧鍚敤鍚庣疆澶勭悊
    devicePostProcessorManager.executePostProcessors(
        IoTDevicePostProcessor.Operation.ENABLE, dev, null);
  }

  @Override
  public void disable(String iotId) {
    IoTDeviceDTO dev = queryDevInstance(iotId, null, null);
    if (dev == null) {
      return;
    }
    BaseUPRequest upRequest = build(dev);
    upRequest.setEvent(DevLifeCycle.disable.name());
    upRequest.setEventName(DevLifeCycle.disable.getValue());
    doUp(Stream.of(upRequest).collect(Collectors.toList()));
    log.info(
        "璁惧绂佺敤,deviceId={},璁惧鍚嶇О={},鎵€灞炵敤鎴?{},涓婃閫氫俊鏃堕棿={},",
        dev.getDeviceId(),
        dev.getDeviceName(),
        dev.getUserUnionId(),
        dev.getOnlineTime() == null
            ? 0
            : DateUtil.format(DateUtil.date(dev.getOnlineTime() * 1000L), "yyyy-MM-dd HH:mm:ss"));

    // 鎵ц璁惧绂佺敤鍚庣疆澶勭悊
    devicePostProcessorManager.executePostProcessors(
        IoTDevicePostProcessor.Operation.DISABLE, dev, null);
  }

  @Override
  @CacheEvict(
      cacheNames = {
        "iot_dev_instance_bo",
        "iot_dev_metadata_bo",
        "iot_dev_shadow_bo",
        "iot_dev_action",
        "selectDevCount"
      },
      allEntries = true)
  public void delete(IoTDeviceDTO ioTDeviceDTO, DownRequest downRequest) {
    if (ioTDeviceDTO == null) {
      return;
    }

    log.info(
        "璁惧鍒犻櫎,deviceId={},productKey={},unionId={}",
        ioTDeviceDTO.getDeviceId(),
        ioTDeviceDTO.getProductKey(),
        ioTDeviceDTO.getUserUnionId());
    BaseUPRequest upRequest = build(ioTDeviceDTO);
    upRequest.setEvent(DevLifeCycle.delete.name());
    upRequest.setEventName(DevLifeCycle.delete.getValue());
    doUp(Stream.of(upRequest).collect(Collectors.toList()));

    // 鎵ц璁惧鍒犻櫎鍚庣疆澶勭悊
    devicePostProcessorManager.executePostProcessors(
        IoTDevicePostProcessor.Operation.DELETE, ioTDeviceDTO, downRequest);
  }

  @Override
  public void commandSuccess(IoTDeviceDTO ioTDeviceDTO, String commandId, Object functions) {
    command(ioTDeviceDTO, commandId, functions, true);
  }

  private void command(
      IoTDeviceDTO ioTDeviceDTO, String commandId, Object functions, boolean success) {
    command(ioTDeviceDTO, commandId, functions);
  }

  @Override
  public void command(IoTDeviceDTO ioTDeviceDTO, String commandId, Object functions) {
    // 榛樿function
    String REPLY_DEFAULT_FUNCTION = "codecReply";
    String REPLY_DEFAULT_FUNCTION_NAME = "缂栬В鐮佽嚜鍔ㄥ洖澶?;

    if (ioTDeviceDTO == null) {
      return;
    }
    JSONObject jsonObject = null;
    String functionObj = StrUtil.str(functions, Charset.defaultCharset());
    if (JSONUtil.isTypeJSON(functionObj)) {
      jsonObject = JSONUtil.parseObj(functions);
    } else {
      jsonObject = new JSONObject();
      jsonObject.set("payload", functionObj);
    }

    // 鍧氬喅
    if (!jsonObject.containsKey("function")) {
      jsonObject.set("function", REPLY_DEFAULT_FUNCTION);
      jsonObject.set("functionName", REPLY_DEFAULT_FUNCTION_NAME);
    }
    log.info(
        "璁惧鍔熻兘涓嬪彂,deviceId={},productKey={},unionId={},commandId={},functions={}",
        ioTDeviceDTO.getDeviceId(),
        ioTDeviceDTO.getProductKey(),
        ioTDeviceDTO.getUserUnionId(),
        commandId,
        functionObj);
    IoTDeviceLog ioTDeviceLog = buildCommandLog(ioTDeviceDTO, commandId);
    ioTDeviceLog.setContent(JSONUtil.toJsonStr(jsonObject));
    DeviceMetadata deviceMetadata =
        iotProductDeviceService.getDeviceMetadata(ioTDeviceDTO.getProductKey());
    AbstractFunctionMetadata functionMetadata =
        deviceMetadata.getFunctionOrNull(jsonObject.getStr("function"));
    if (functionMetadata != null && StrUtil.isNotBlank(functionMetadata.getName())) {
      ioTDeviceLog.setEvent(functionMetadata.getId() + "(" + functionMetadata.getName() + ")");
    } else if (functionMetadata != null) {
      ioTDeviceLog.setEvent(functionMetadata.getId());
    }
    saveLog(ioTDeviceLog, ioTDeviceDTO);
    // 涓嶆帹閫佹棩蹇?  }

  @Override
  public void commandResp(IoTDeviceDTO ioTDeviceDTO, String commandId, Object resp) {
    if (ioTDeviceDTO == null) {
      return;
    }
    log.info(
        "璁惧鍔熻兘涓嬪彂鍥炲,deviceId={},productKey={},unionId={},commandId={},functions={}",
        ioTDeviceDTO.getDeviceId(),
        ioTDeviceDTO.getProductKey(),
        ioTDeviceDTO.getUserUnionId(),
        commandId,
        JSONUtil.toJsonStr(resp));
    // 鍙煡璇?澶╁墠鍐呯殑鎸囦护
    long twoDaysAgo = DateUtil.currentSeconds() - (2 * 24 * 60 * 60);
    //    Example example = new Example(IoTDeviceLog.class);
    //    example.createCriteria().
    //        andEqualTo("iotId", ioTDeviceDTO.getIotId()).
    //        andEqualTo("commandId", commandId).
    //        andGreaterThanOrEqualTo("createTime", twoDaysAgo).
    //        andEqualTo("commandStatus", 0);
    //    IoTDeviceLog devLog = ioTDeviceLogMapper.selectOneByExample(example);
    IoTDeviceLog devShardLog =
        ioTDeviceLogShardMapper.selectOneForCtwing(
            ioTDeviceDTO.getIotId(), commandId, twoDaysAgo, 0);
    //
    //    if (enable) {
    //      IoTDeviceLog newlog = IoTDeviceLog.builder().commandStatus(1).build();
    //      Example updateExample = new Example(IoTDeviceLog.class);
    //      updateExample.createCriteria().andEqualTo("id", devShardLog.getId());
    //      //鏃ュ織鍒嗚〃 鏆傛椂鍙屽啓鍗曡
    //      if (devShardLog != null) {
    //        ioTDeviceLogShardMapper.updateByExampleSelective(newlog, updateExample);
    //      }
    //    }
    if (devShardLog != null) {
      IoTDeviceLog newlog =
          IoTDeviceLog.builder()
              .commandStatus(1)
              .iotId(devShardLog.getIotId())
              .id(devShardLog.getId())
              .build();
      //      Example updateExample = new Example(IoTDeviceLog.class);
      //      updateExample.createCriteria().andEqualTo("id", devShardLog.getId());
      //      ioTDeviceLogShardMapper.updateByExampleSelective(newlog, updateExample);
      ioTDeviceLogShardMapper.updateLogByIdForCtwing(newlog, devShardLog.getIotId());
      /** 鎺ㄩ€佹秷鎭?*/
      BaseUPRequest upRequest = build(ioTDeviceDTO);
      upRequest.setMessageType(MessageType.REPLY);
      upRequest.setFunction(devShardLog.getEvent());
      //      upRequest.setEvent(devLog.getEvent());
      upRequest.setCommandId(commandId);
      upRequest.setCommandStatus(1);
      // 淇濆瓨鍥炲鏃ュ織
      saveLog(upRequest, ioTDeviceDTO);
      doUp(Stream.of(upRequest).collect(Collectors.toList()));
    }
  }

  private IoTDeviceLog buildCommandLog(IoTDeviceDTO instanceBO, String commandId) {
    IoTDeviceLog ioTDeviceLog =
        IoTDeviceLog.builder()
            .deviceId(instanceBO.getDeviceId())
            .deviceName(instanceBO.getDeviceName())
            .productKey(instanceBO.getProductKey())
            .messageType(MessageType.FUNCTIONS.name())
            .iotId(instanceBO.getIotId())
            .createTime(LocalDateTime.now())
            .commandStatus(0)
            // 浣跨敤姝ゅ瓧娈典綔涓烘牎楠屾爣璇?            .commandId(commandId)
            .build();
    return ioTDeviceLog;
  }

  private BaseUPRequest build(IoTDeviceDTO instanceBO) {
    BaseUPRequest request = new BaseUPRequest();
    // 鍩虹淇℃伅
    request.setIotId(instanceBO.getIotId());
    request.setDeviceName(instanceBO.getDeviceName());
    request.setDeviceId(instanceBO.getDeviceId());
    request.setTime(System.currentTimeMillis());
    request.setProductKey(instanceBO.getProductKey());
    request.setUserUnionId(instanceBO.getUserUnionId());
    request.setMessageType(MessageType.EVENT);
    request.setDeviceNode(instanceBO.getDeviceNode());
    request.setIoTDeviceDTO(instanceBO);
    return request;
  }

  private IoTDeviceDTO queryDevInstance(String iotId, String productKey, String deviceId) {
    Map<String, Object> param = new HashMap<>();
    param.put("iotId", iotId);
    param.put("deviceId", deviceId);
    param.put("productKey", productKey);
    IoTDeviceDTO ioTDeviceDTO = iotDeviceService.selectDevInstanceBONoCache(param);
    return ioTDeviceDTO;
  }

  public void saveLog(BaseUPRequest upRequest, IoTDeviceDTO ioTDeviceDTO) {
    IoTProduct product = iotProductDeviceService.getProduct(upRequest.getProductKey());
    iIoTDeviceDataService.saveDeviceLog(upRequest, ioTDeviceDTO, product);
  }

  public void saveLog(IoTDeviceLog ioTDeviceLog, IoTDeviceDTO ioTDeviceDTO) {
    IoTProduct product = iotProductDeviceService.getProduct(ioTDeviceDTO.getProductKey());
    iIoTDeviceDataService.saveDeviceLog(ioTDeviceLog, ioTDeviceDTO, product);
  }
}

