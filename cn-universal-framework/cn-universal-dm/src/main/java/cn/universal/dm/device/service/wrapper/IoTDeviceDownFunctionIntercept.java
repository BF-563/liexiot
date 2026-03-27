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

package cn.universal.dm.device.service.wrapper;

import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import cn.universal.common.constant.IoTConstant;
import cn.universal.common.domain.R;
import cn.universal.core.metadata.AbstractPropertyMetadata;
import cn.universal.core.metadata.DeviceMetadata;
import cn.universal.core.metadata.PropertyMode;
import cn.universal.core.message.DownRequest;
import cn.universal.dm.device.service.impl.IoTCacheRemoveService;
import cn.universal.dm.device.service.impl.IoTDeviceShadowService;
import cn.universal.dm.device.service.impl.IoTProductDeviceService;
import cn.universal.persistence.base.IoTDownWrapper;
import cn.universal.persistence.entity.IoTDevice;
import cn.universal.persistence.entity.IoTDeviceShadow;
import cn.universal.persistence.entity.IoTProduct;
import cn.universal.persistence.mapper.IoTDeviceShadowMapper;
import cn.universal.persistence.shadow.Shadow;
import cn.universal.persistence.shadow.State;
import jakarta.annotation.Resource;
import java.util.Date;
import java.util.concurrent.TimeUnit;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

@Service("ioTDeviceDownFunctionIntercept")
@Slf4j
public class IoTDeviceDownFunctionIntercept implements IoTDownWrapper {

  @Resource private IoTCacheRemoveService iotCacheRemoveService;

  @Autowired private IoTDeviceShadowService ioTDeviceShadowService;

  @Resource private StringRedisTemplate stringRedisTemplate;

  @Autowired private IoTDeviceShadowMapper ioTDeviceShadowMapper;

  @Autowired private IoTProductDeviceService ioTProductDeviceService;

  // 淇濆瓨鍔熻兘鏈熸湜鍊?  @Override
  public R beforeFunctionOrConfigDown(
      IoTProduct product, IoTDevice ioTDevice, DownRequest downRequest) {
    if (downRequest.getFunction() == null) {
      return null;
    }
    String function = downRequest.getFunction().get("function").toString();
    JSONObject data = JSONUtil.parseObj(downRequest.getFunction().get("data"));
    // 褰撴柟娉曟槸set寮€澶翠笖data閲屼笉涓虹┖ 淇濆瓨data鍐呯殑鏁版嵁鍒板奖瀛愭湡鏈涘€?    if (IoTConstant.SET_DEVICE_DESIRED_PROPERTIES.equalsIgnoreCase(function)
        && ObjectUtil.isNotEmpty(data)) {
      // 杩囨护鎺夊彧璇诲睘鎬э紝鍙繚鐣欏彲璇诲啓锛坮w锛夌殑灞炴€?      JSONObject filteredData = filterReadWriteProperties(product, data);
      if (ObjectUtil.isNotEmpty(filteredData)) {
        doShadow(ioTDevice, filteredData);
      }
    }
    return null;
  }

  private void doShadow(IoTDevice ioTDevice, JSONObject data) {
    try {
      JSONObject deviceShadowObj =
          ioTDeviceShadowService.getDeviceShadowObj(
              ioTDevice.getProductKey(), ioTDevice.getDeviceId());
      // 褰卞瓙涓嶅瓨鍦ㄦ椂鍒涘缓
      Boolean flag =
          stringRedisTemplate
              .opsForValue()
              .setIfAbsent("doCreateShadow:" + ioTDevice.getIotId(), "1", 10, TimeUnit.MINUTES);
      if (ObjectUtil.isNull(deviceShadowObj) && flag) {
        IoTDeviceShadow ioTDeviceShadow =
            IoTDeviceShadow.builder()
                .iotId(ioTDevice.getIotId())
                .productKey(ioTDevice.getProductKey())
                .extDeviceId(ioTDevice.getExtDeviceId())
                .deviceId(ioTDevice.getDeviceId())
                .activeTime(new Date())
                .onlineTime(new Date())
                .updateDate(new Date())
                .lastTime(new Date())
                .build();
        State state = State.builder().desired(new JSONObject()).reported(new JSONObject()).build();
        State metadata =
            State.builder().desired(new JSONObject()).reported(new JSONObject()).build();
        Shadow shadow =
            Shadow.builder()
                .state(state)
                .metadata(metadata)
                .timestamp(DateUtil.currentSeconds())
                .version(1L)
                .build();
        ioTDeviceShadow.setMetadata(JSONUtil.toJsonStr(shadow));
        ioTDeviceShadowMapper.insert(ioTDeviceShadow);
        // 浠ｇ悊璋冪敤鍐呴儴鏂规硶锛屾竻闄ょ紦瀛?        iotCacheRemoveService.removeDevInstanceBOCache();
      }
      Shadow shadow = JSONUtil.toBean(deviceShadowObj, Shadow.class);
      doDesired(shadow, ioTDevice, data);
    } catch (Exception e) {
      log.error("SET_DEVICE_DESIRED_PROPERTIES 鍑虹幇寮傚父", e);
    }
  }

  private void doDesired(Shadow shadow, IoTDevice ioTDevice, JSONObject data) {
    // 璁剧疆鏈熸湜鍊?    shadow.getState().getDesired().putAll(data);
    // 璁剧疆鏈熸湜鍊兼椂闂?    JSONObject metaTime = new JSONObject();
    Timestamp timestamp = new Timestamp(DateUtil.currentSeconds());

    for (String key : data.keySet()) {
      metaTime.set(key, timestamp);
    }
    shadow.getMetadata().getDesired().putAll(metaTime);
    // 澶勭悊鏃堕棿鍜岀増鏈?    shadow.setTimestamp(DateUtil.currentSeconds());
    shadow.setVersion(
        (shadow.getVersion() == null || shadow.getVersion() <= 0) ? 1L : (shadow.getVersion() + 1));
    if (ioTDevice != null) {
      ioTDeviceShadowService.writeShadowToCache(
          ioTDevice.getIotId() == null
              ? (ioTDevice.getProductKey() + ioTDevice.getDeviceId())
              : ioTDevice.getIotId(),
          shadow);
    }
  }

  /**
   * 杩囨护鎺夊彧璇诲睘鎬э紝鍙繚鐣欏彲璇诲啓锛坮w锛夌殑灞炴€?   * 
   * @param product 浜у搧淇℃伅
   * @param data 鍘熷鏁版嵁
   * @return 杩囨护鍚庣殑鏁版嵁锛屽彧鍖呭惈鍙鍐欏睘鎬?   */
  private JSONObject filterReadWriteProperties(IoTProduct product, JSONObject data) {
    if (product == null || data == null || data.isEmpty()) {
      return data;
    }

    try {
      // 鑾峰彇浜у搧鐨勭墿妯″瀷鍏冩暟鎹?      DeviceMetadata metadata = ioTProductDeviceService.getDeviceMetadata(product.getProductKey());
      if (metadata == null) {
        log.warn("鏃犳硶鑾峰彇浜у搧鐗╂ā鍨嬪厓鏁版嵁锛宲roductKey: {}", product.getProductKey());
        return data;
      }

      // 鍒涘缓杩囨护鍚庣殑鏁版嵁瀵硅薄
      JSONObject filteredData = new JSONObject();
      
      // 閬嶅巻鍘熷鏁版嵁锛屽彧淇濈暀鍙鍐欏睘鎬?      for (String propertyId : data.keySet()) {
        AbstractPropertyMetadata property = metadata.getPropertyOrNull(propertyId);
        if (property != null) {
          String mode = property.getMode();
          // 鍙繚鐣?mode 涓?rw锛堣鍐欙級鐨勫睘鎬?          if (PropertyMode.rw.name().equals(mode)) {
            filteredData.set(propertyId, data.get(propertyId));
          } else {
            log.debug("杩囨护鎺夊彧璇诲睘鎬? {}, mode: {}", propertyId, mode);
          }
        } else {
          // 濡傛灉鐗╂ā鍨嬩腑鎵句笉鍒拌灞炴€э紝榛樿淇濈暀锛堝悜鍚庡吋瀹癸級
          log.warn("鐗╂ā鍨嬩腑鏈壘鍒板睘鎬? {}, 榛樿淇濈暀", propertyId);
          filteredData.set(propertyId, data.get(propertyId));
        }
      }

      return filteredData;
    } catch (Exception e) {
      log.error("杩囨护鍙鍐欏睘鎬ф椂鍙戠敓寮傚父锛宲roductKey: {}", product.getProductKey(), e);
      // 鍙戠敓寮傚父鏃惰繑鍥炲師濮嬫暟鎹紝閬垮厤褰卞搷鍔熻兘
      return data;
    }
  }

  @AllArgsConstructor
  @Getter
  private class Timestamp {

    private Long timestamp;
  }
}

