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

package cn.universal.http.protocol.handle;

import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONUtil;
import cn.universal.common.constant.IoTConstant;
import cn.universal.common.constant.IoTConstant.DeviceStatus;
import cn.universal.common.constant.IoTConstant.ERROR_CODE;
import cn.universal.common.domain.R;
import cn.universal.common.utils.DelayedTaskUtil;
import cn.universal.common.utils.ThreadLocalCache;
import cn.universal.core.message.DownRequest;
import cn.universal.dm.device.service.impl.IoTDeviceService;
import cn.universal.http.protocol.entity.HttpDownRequest;
import cn.universal.persistence.base.IoTDeviceLifeCycle;
import cn.universal.persistence.base.IoTDownAdapter;
import cn.universal.persistence.dto.IoTDeviceDTO;
import cn.universal.persistence.entity.IoTDevice;
import cn.universal.persistence.entity.SupportMapAreas;
import cn.universal.persistence.mapper.IoTDeviceMapper;
import cn.universal.persistence.mapper.SupportMapAreasMapper;
import jakarta.annotation.Resource;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.MDC;
import org.springframework.stereotype.Component;

/**
 * http涓嬭瀹為檯澶勭悊绫? *
 * @author gitee.com/LiexIoT
 * @version 1.0
 * @since 2023/02/24 11:19
 */
@Slf4j
@Component
public class HttpDownHandle extends IoTDownAdapter<HttpDownRequest> {

  @Resource private DelayedTaskUtil delayedTaskUtil;
  @Resource private IoTDeviceService iotDeviceService;

  @Resource private IoTDeviceMapper ioTDeviceMapper;

  @Resource private SupportMapAreasMapper supportMapAreasMapper;

  @Resource(name = "ioTDeviceActionAfterService")
  private IoTDeviceLifeCycle ioTDeviceLifeCycle;

  public R httpDown(HttpDownRequest httpDownRequest) {
    if (httpDownRequest == null || httpDownRequest.getCmd() == null) {
      log.warn("[HTTP涓嬭][鍙傛暟寮傚父] 涓嬭瀵硅薄涓虹┖,涓嶅鐞?downRequest={}", httpDownRequest);
      return R.error("http 涓嬭瀵硅薄涓虹┖");
    }
    log.info(
        "[HTTP涓嬭][鍛戒护鍒嗗彂] deviceId={} productKey={} cmd={}",
        httpDownRequest.getDeviceId(),
        httpDownRequest.getProductKey(),
        httpDownRequest.getCmd().getValue());
    R preR =
        beforeDownAction(
            httpDownRequest.getIoTProduct(), httpDownRequest.getData(), httpDownRequest);
    if (Objects.nonNull(preR)) {
      return preR;
    }
    R r = null;
    switch (httpDownRequest.getCmd()) {
      case DEV_ADD:
        r = newIoTDevice(httpDownRequest);
        break;
      case DEV_DEL:
        r = deleteIoTDevice(httpDownRequest);
        break;
      case DEV_UPDATE:
        r = updateIoTDevice(httpDownRequest);
        break;
      case DEV_FUNCTION:
        r = funIoTDevice(httpDownRequest);
        break;
      default:
        log.info(
            "[HTTP涓嬭][鏈尮閰嶅埌鏂规硶] deviceId={} productKey={} cmd={}",
            httpDownRequest.getDeviceId(),
            httpDownRequest.getProductKey(),
            httpDownRequest.getCmd() != null ? httpDownRequest.getCmd().getValue() : null);
    }
    return r;
  }

  private R newIoTDevice(HttpDownRequest downRequest) {
    /** 褰撶紪瑙ｇ爜璇锋眰缁撴灉涓虹┖ 鎴栬€?缂栬В鐮佽姹傜粨鏋滀笉涓虹┖涓旂姸鎬佺爜绛変簬0鏃讹紝娣诲姞璁惧鍒版湰鍦?*/
    if (StrUtil.isBlank(downRequest.getDownResult())
        || "0".equals(String.valueOf(JSONUtil.parseObj(downRequest.getDownResult()).get("code")))) {
      log.info(
          "娣诲姞HTTP璁惧,deviceId={},productKey={}",
          downRequest.getDeviceId(),
          downRequest.getProductKey());
      IoTDevice ioTDevice =
          IoTDevice.builder()
              .productKey(downRequest.getProductKey())
              .deviceId(downRequest.getDeviceId())
              .build();
      int size = ioTDeviceMapper.selectCount(ioTDevice);
      if (size > 0) {
        // 璁惧宸茬粡瀛樺湪
        return R.error(
            ERROR_CODE.DEV_ADD_DEVICE_ID_EXIST.getCode(),
            ERROR_CODE.DEV_ADD_DEVICE_ID_EXIST.getName());
      }
      // 鎿嶄綔鏁版嵁搴?      Map<String, Object> saveResult = saveIoTDevice(downRequest);
      return R.ok(saveResult);
    } else {
      // 娣诲姞澶辫触
      return R.error(
          ERROR_CODE.DEV_ADD_ERROR.getCode(),
          (String) JSONUtil.parseObj(downRequest.getDownResult()).get("msg"));
    }
  }

  /** */
  private R funIoTDevice(HttpDownRequest downRequest) {
    IoTDevice ioTDevice =
        IoTDevice.builder()
            .productKey(downRequest.getProductKey())
            .deviceId(downRequest.getDeviceId())
            .build();
    IoTDevice instance = ioTDeviceMapper.selectOne(ioTDevice);
    if (instance == null) {
      // 璁惧涓嶅瓨鍦?      return R.error(
          ERROR_CODE.DEV_CONFIG_DEVICE_NO_ID_EXIST.getCode(),
          ERROR_CODE.DEV_CONFIG_DEVICE_NO_ID_EXIST.getName());
    }

    R r = callGlobalFunction(downRequest.getIoTProduct(), instance, downRequest);
    if (Objects.nonNull(r)) {
      return r;
    }

    Map<String, Object> function = downRequest.getFunction();
    String requestId = MDC.get(IoTConstant.TRACE_ID);
    function.put("deviceId", downRequest.getDeviceId());
    function.put("requestId", requestId);
    function.put("productKey", downRequest.getProductKey());
    IoTDeviceDTO ioTDeviceDTO =
        iotDeviceService.selectDevInstanceBO(
            downRequest.getProductKey(), downRequest.getDeviceId());
    ioTDeviceLifeCycle.command(ioTDeviceDTO, requestId, function);
    return R.ok();
  }

  private Map<String, Object> saveIoTDevice(HttpDownRequest downRequest) {
    IoTDevice ioTDevice =
        IoTDevice.builder()
            .deviceId(downRequest.getDeviceId())
            .createTime(System.currentTimeMillis() / 1000)
            .deviceName(downRequest.getData().getStr("deviceName", downRequest.getDeviceId()))
            .state(DeviceStatus.offline.getCode())
            .iotId(downRequest.getProductKey() + downRequest.getDeviceId())
            .application(downRequest.getApplicationId())
            .creatorId(downRequest.getAppUnionId())
            .productName(downRequest.getIoTProduct().getName())
            .detail(downRequest.getDetail())
            .gwProductKey(downRequest.getGwProductKey())
            .extDeviceId(
                downRequest.getData().getStr("extDeviceId") == null
                    ? downRequest.getGwDeviceId()
                    : downRequest.getData().getStr("extDeviceId"))
            .productKey(downRequest.getProductKey())
            .build();

    if (StrUtil.isNotBlank(downRequest.getData().getStr("latitude"))
        && StrUtil.isNotBlank(downRequest.getData().getStr("longitude"))) {
      ioTDevice.setCoordinate(
          StrUtil.join(
              ",",
              downRequest.getData().getStr("longitude"),
              downRequest.getData().getStr("latitude")));

      SupportMapAreas supportMapAreas =
          supportMapAreasMapper.selectMapAreas(
              downRequest.getData().getStr("longitude"), downRequest.getData().getStr("latitude"));
      if (supportMapAreas == null) {
        log.info(
            "[HTTP涓嬭][鍖哄煙鏌ヨ] 鏌ヨ鍖哄煙id涓虹┖,lon={},lat={}",
            downRequest.getData().getStr("longitude"),
            downRequest.getData().getStr("latitude"));
      } else {
        ioTDevice.setAreasId(supportMapAreas.getId());
      }
    }
    Map<String, Object> config = new HashMap<>();
    finalDown_Add(config, downRequest.getIoTProduct(), downRequest, downRequest.getData());
    ioTDevice.setConfiguration(JSONUtil.toJsonStr(config));
    if (StrUtil.isNotBlank(ThreadLocalCache.localExtDeviceId.get())) {
      ioTDevice.setExtDeviceId(ThreadLocalCache.localExtDeviceId.get());
      ThreadLocalCache.localExtDeviceId.remove();
    }
    ioTDeviceMapper.insertUseGeneratedKeys(ioTDevice);
    // 鎺ㄩ€佽澶囧垱寤烘秷鎭?    ioTDeviceLifeCycle.create(downRequest.getProductKey(), downRequest.getDeviceId(), downRequest);

    // 缁勪欢杩斿洖瀛楁
    Map<String, Object> result = new HashMap<>();
    result.put("iotId", ioTDevice.getIotId());
    result.put("areasId", ioTDevice.getAreasId() == null ? "" : ioTDevice.getAreasId());
    if (StrUtil.isNotBlank(downRequest.getIoTProduct().getMetadata())) {
      result.put("metadata", JSONUtil.parseObj(downRequest.getIoTProduct().getMetadata()));
    }
    result.put("productKey", downRequest.getProductKey());
    result.put("deviceNode", downRequest.getIoTProduct().getDeviceNode());
    return result;
  }

  /** */
  private R deleteIoTDevice(HttpDownRequest downRequest) {
    /** 褰撶紪瑙ｇ爜璇锋眰缁撴灉涓虹┖ 鎴栬€?缂栬В鐮佽姹傜粨鏋滀笉涓虹┖涓旂姸鎬佺爜绛変簬0鏃讹紝鍒犻櫎鏈湴璁惧 */
    if (StrUtil.isBlank(downRequest.getDownResult())
        || "0".equals(String.valueOf(JSONUtil.parseObj(downRequest.getDownResult()).get("code")))) {
      IoTDevice ioTDevice =
          IoTDevice.builder()
              .productKey(downRequest.getProductKey())
              .deviceId(downRequest.getDeviceId())
              .build();
      IoTDevice instance = ioTDeviceMapper.selectOne(ioTDevice);
      if (instance == null) {
        // 璁惧涓嶅瓨鍦?        return R.error(
            ERROR_CODE.DEV_DEL_DEVICE_NO_ID_EXIST.getCode(),
            ERROR_CODE.DEV_DEL_DEVICE_NO_ID_EXIST.getName());
      }
      // 鎿嶄綔鏁版嵁搴?      deleteDevInstance(instance, downRequest);
      return R.ok("鍒犻櫎鎴愬姛");
    } else {
      // 娣诲姞澶辫触
      return R.error(
          ERROR_CODE.DEV_DEL_ERROR.getCode(),
          (String) JSONUtil.parseObj(downRequest.getDownResult()).get("msg"));
    }
  }

  /** */
  private void deleteDevInstance(IoTDevice ioTDevice, DownRequest downRequest) {
    Map<String, Object> objectMap = new HashMap<>();
    objectMap.put("iotId", ioTDevice.getIotId());
    IoTDeviceDTO ioTDeviceDTO = iotDeviceService.selectDevInstanceBO(objectMap);
    // 璁惧鐢熷懡鍛ㄦ湡-鍒犻櫎
    ioTDeviceLifeCycle.delete(ioTDeviceDTO, downRequest);
    iotDeviceService.delDevInstance(ioTDevice.getIotId());
  }

  /** */
  private R updateIoTDevice(HttpDownRequest downRequest) {
    /** 褰撶紪瑙ｇ爜璇锋眰缁撴灉涓虹┖ 鎴栬€?缂栬В鐮佽姹傜粨鏋滀笉涓虹┖涓旂姸鎬佺爜绛変簬0鏃讹紝鏇存柊鏈湴璁惧 */
    if (StrUtil.isBlank(downRequest.getDownResult())
        || "0".equals(String.valueOf(JSONUtil.parseObj(downRequest.getDownResult()).get("code")))) {
      IoTDevice ioTDevice =
          IoTDevice.builder()
              .productKey(downRequest.getProductKey())
              .deviceId(downRequest.getDeviceId())
              .build();
      int size = ioTDeviceMapper.selectCount(ioTDevice);
      if (size == 0) {
        // 璁惧涓嶅瓨鍦?        return R.error(
            ERROR_CODE.DEV_UPDATE_DEVICE_NO_ID_EXIST.getCode(),
            ERROR_CODE.DEV_UPDATE_DEVICE_NO_ID_EXIST.getName());
      }
      // 璁块棶鏁版嵁搴撹幏鍙栬澶囦俊鎭?      IoTDevice dev = ioTDeviceMapper.selectOne(ioTDevice);
      // 淇敼璁惧鍚嶇О
      dev.setDeviceName(downRequest.getData().getStr("deviceName"));
      // 鏇存柊璁惧鍚嶇О
      Map<String, Object> updateResult = updateDevInstance(dev, downRequest);
      // 璁惧鐢熷懡鍛ㄦ湡-淇敼
      ioTDeviceLifeCycle.update(dev.getProductKey(), dev.getDeviceId(), downRequest);
      return R.ok(updateResult);
    } else {
      // 娣诲姞澶辫触
      return R.error(
          ERROR_CODE.DEV_UPDATE_ERROR.getCode(),
          (String) JSONUtil.parseObj(downRequest.getDownResult()).get("msg"));
    }
  }

  /** */
  private Map<String, Object> updateDevInstance(IoTDevice ioTDevice, HttpDownRequest downRequest) {
    if (StrUtil.isNotBlank(downRequest.getData().getStr("latitude"))
        && StrUtil.isNotBlank(downRequest.getData().getStr("longitude"))) {
      ioTDevice.setCoordinate(
          StrUtil.join(
              ",",
              downRequest.getData().getStr("longitude"),
              downRequest.getData().getStr("latitude")));

      SupportMapAreas supportMapAreas =
          supportMapAreasMapper.selectMapAreas(
              downRequest.getData().getStr("longitude"), downRequest.getData().getStr("latitude"));
      if (supportMapAreas == null) {
        log.info(
            "鏌ヨ鍖哄煙id涓虹┖,lot={},lat={}",
            downRequest.getData().getStr("longitude"),
            downRequest.getData().getStr("latitude"));
      } else {
        ioTDevice.setAreasId(supportMapAreas.getId());
      }
    }

    // 缁勪欢杩斿洖瀛楁
    Map<String, Object> result = new HashMap<>();
    result.put("deviceId", ioTDevice.getDeviceId());
    result.put("areasId", ioTDevice.getAreasId() == null ? "" : ioTDevice.getAreasId());
    ioTDevice.setDetail(downRequest.getDetail());
    finalDown_Update(ioTDevice, downRequest);
    ioTDeviceMapper.updateByPrimaryKey(ioTDevice);

    return result;
  }
}

