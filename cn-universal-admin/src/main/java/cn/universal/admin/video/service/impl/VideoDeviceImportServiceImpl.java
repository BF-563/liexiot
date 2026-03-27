/*
 *
 * Copyright (c) 2025, LiexIoT. All Rights Reserved.
 *
 * @Description: 瑙嗛璁惧瀵煎叆鏈嶅姟瀹炵幇
 * @Author: gitee.com/LiexIoT
 *
 */
package cn.universal.admin.video.service.impl;

import cn.hutool.core.util.IdUtil;
import cn.hutool.core.util.StrUtil;
import cn.universal.admin.video.service.VideoDeviceImportService;
import cn.universal.admin.video.service.VideoPlatformProductService;
import cn.universal.common.constant.IoTConstant;
import cn.universal.common.exception.BaseException;
import cn.universal.common.utils.StringUtils;
import cn.universal.persistence.entity.IoTDevice;
import cn.universal.persistence.entity.IoTProduct;
import cn.universal.persistence.entity.VideoPlatformInstance;
import cn.universal.persistence.mapper.IoTDeviceMapper;
import cn.universal.persistence.mapper.IoTProductMapper;
import cn.universal.persistence.mapper.VideoPlatformInstanceMapper;
import cn.universal.security.utils.SecurityUtils;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tk.mybatis.mapper.entity.Example;

/**
 * 瑙嗛璁惧瀵煎叆鏈嶅姟
 * 璐熻矗灏嗕笁鏂瑰钩鍙拌澶囪惤搴撳埌IoTDevice
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class VideoDeviceImportServiceImpl implements VideoDeviceImportService {

  private final VideoPlatformInstanceMapper instanceMapper;
  private final VideoPlatformProductService productService;
  private final IoTDeviceMapper deviceMapper;
  private final IoTProductMapper productMapper;
  private final ObjectMapper objectMapper;

  @Override
  @Transactional
  public Map<String, Integer> importDevices(
      String instanceKey, List<Map<String, Object>> devices, String productKey) {
    Map<String, Integer> result = new HashMap<>();
    int success = 0, failed = 0, exists = 0;

    for (Map<String, Object> device : devices) {
      try {
        String deviceId = importDevice(instanceKey, device, productKey);
        if (deviceId != null) {
          if (deviceId.startsWith("EXISTS:")) {
            exists++;
          } else {
            success++;
          }
        } else {
          failed++;
        }
      } catch (Exception e) {
        log.error("瀵煎叆璁惧澶辫触锛歿}", e.getMessage(), e);
        failed++;
      }
    }

    result.put("success", success);
    result.put("failed", failed);
    result.put("exists", exists);
    return result;
  }

  @Override
  @Transactional
  public String importDevice(String instanceKey, Map<String, Object> device, String productKey) {
    // 1. 鑾峰彇骞冲彴瀹炰緥
    Example example = new Example(VideoPlatformInstance.class);
    example.createCriteria().andEqualTo("instanceKey", instanceKey);
    VideoPlatformInstance instance =
        instanceMapper.selectByExample(example).stream().findFirst().orElse(null);
    if (instance == null) {
      throw new BaseException("骞冲彴瀹炰緥涓嶅瓨鍦細" + instanceKey);
    }

    // 2. 鑾峰彇鎴栧垱寤哄钩鍙颁骇鍝?    String deviceId = (String) device.get("deviceId");
    if (StringUtils.isEmpty(deviceId)) {
      throw new BaseException("璁惧DeviceId涓嶈兘涓虹┖");
    }

    // 鍒ゆ柇璁惧鑺傜偣绫诲瀷锛堜紭鍏堜粠璁惧鏁版嵁鑾峰彇锛屽惁鍒欓粯璁IDEO_DEVICE锛?    String deviceNode = (String) device.getOrDefault("deviceNode", "VIDEO_DEVICE");

    IoTProduct product;
    if (StringUtils.isEmpty(productKey)) {
      // 鑷姩鍒涘缓/閫夋嫨骞冲彴浜у搧
      product = productService.ensurePlatformProduct(instance, deviceNode);
    } else {
      // 浣跨敤鎸囧畾浜у搧
      product = productMapper.getProductByProductKey(productKey);
      if (product == null) {
        throw new BaseException("鎸囧畾浜у搧涓嶅瓨鍦細" + productKey);
      }
    }
    String deviceName = (String) device.getOrDefault("deviceName", "");
    String deviceIp = (String) device.getOrDefault("deviceIp", "");

    // 3. 妫€鏌ヨ澶囨槸鍚﹀凡瀛樺湪锛堝箓绛夋€ф牎楠岋細productKey + deviceId锛?    Example deviceExample = new Example(IoTDevice.class);
    deviceExample
        .createCriteria()
        .andEqualTo("productKey", product.getProductKey())
        .andEqualTo("deviceId", deviceId);
    IoTDevice existingDevice = deviceMapper.selectByExample(deviceExample).stream().findFirst().orElse(null);
    if (existingDevice != null) {
      log.info("璁惧宸插瓨鍦紝璺宠繃瀵煎叆锛歿}/{}", product.getProductKey(), deviceId);
      return "EXISTS:" + existingDevice.getIotId();
    }

    // 4. 鍒涘缓IoTDevice
    IoTDevice iotDevice = new IoTDevice();
    iotDevice.setIotId(product.getProductKey()+deviceId);
    iotDevice.setProductKey(product.getProductKey());
    iotDevice.setDeviceId(deviceId);
    iotDevice.setDeviceName(StrUtil.isBlank(deviceName)?deviceIp:deviceName);
    iotDevice.setProductName(product.getName());
    iotDevice.setState(parseDeviceStatus(device));
    iotDevice.setCreatorId(SecurityUtils.getUnionId());
    iotDevice.setCreateTime(System.currentTimeMillis() / 1000);

    // 濉厖缃戝叧浜у搧Key锛堝钩鍙板疄渚嬩綔涓虹綉鍏筹級
    iotDevice.setGwProductKey(product.getProductKey());

    // 濉厖閰嶇疆瀛楁锛堝寘鍚€氶亾鍒楄〃绛夛級
    iotDevice.setConfiguration(buildConfiguration(device));

    // 濉厖娲剧敓鍏冩暟鎹紙濯掍綋鑳藉姏銆侀€氶亾淇℃伅绛夛級
    iotDevice.setDeriveMetadata(buildDeriveMetadata(device));

    // 濉厖浜嬩欢鍏冩暟鎹埌ext1锛堥伒寰鑼冿級
    iotDevice.setExt1(buildEventMetadata(device));

    deviceMapper.insertSelective(iotDevice);
    log.info(
        "璁惧瀵煎叆鎴愬姛锛歿}/{} -> {}", product.getProductKey(), deviceId, iotDevice.getIotId());
    return iotDevice.getIotId();
  }
  /**
   * 瑙ｆ瀽璁惧鐘舵€?   */
  private Boolean parseDeviceStatus(Map<String, Object> device) {
    Object status = device.get("status");
    if (status == null) return false;
    if (status instanceof Boolean) return (Boolean) status;
    String statusStr = status.toString().toLowerCase();
    return "online".equals(statusStr) || "1".equals(statusStr) || "true".equals(statusStr);
  }

  /**
   * 鏋勫缓閰嶇疆瀛楁锛堜繚瀛樿交閲忛厤缃紝濡傞€氶亾鍒楄〃锛?   */
  private String buildConfiguration(Map<String, Object> device) {
    try {
      Map<String, Object> config = new HashMap<>();
      // 淇濆瓨鍘傚晢銆佸瀷鍙风瓑鍩虹淇℃伅
      if (device.containsKey("manufacturer")) {
        config.put("manufacturer", device.get("manufacturer"));
      }
      if (device.containsKey("model")) {
        config.put("model", device.get("model"));
      }
      // 淇濆瓨閫氶亾鍒楄〃锛堝鏋滄湁锛?      if (device.containsKey("channels")) {
        config.put("channelList", device.get("channels"));
      }
      if (device.containsKey("channelCount")) {
        config.put("channelCount", device.get("channelCount"));
      }
      return objectMapper.writeValueAsString(config);
    } catch (Exception e) {
      log.warn("鏋勫缓閰嶇疆澶辫触锛歿}", e.getMessage());
      return "{}";
    }
  }

  /**
   * 鏋勫缓娲剧敓鍏冩暟鎹紙濯掍綋鑳藉姏銆佺紪瑙ｇ爜绛夛級
   */
  private String buildDeriveMetadata(Map<String, Object> device) {
    try {
      Map<String, Object> metadata = new HashMap<>();
      // 濯掍綋鑳藉姏锛堥瑙圲RL銆佸洖鏀捐兘鍔涚瓑锛?      if (device.containsKey("capabilities")) {
        metadata.put("capabilities", device.get("capabilities"));
      }
      // PTZ鑳藉姏
      if (device.containsKey("ptzSupport")) {
        metadata.put("ptzSupport", device.get("ptzSupport"));
      }
      // 缂栬В鐮佷俊鎭?      if (device.containsKey("videoCodec")) {
        metadata.put("videoCodec", device.get("videoCodec"));
      }
      if (device.containsKey("audioCodec")) {
        metadata.put("audioCodec", device.get("audioCodec"));
      }
      return objectMapper.writeValueAsString(metadata);
    } catch (Exception e) {
      log.warn("鏋勫缓娲剧敓鍏冩暟鎹け璐ワ細{}", e.getMessage());
      return "{}";
    }
  }

  /**
   * 鏋勫缓浜嬩欢鍏冩暟鎹紙浠呯敤ext1锛岄伒寰鑼冿級
   */
  private String buildEventMetadata(Map<String, Object> device) {
    try {
      Map<String, Object> eventMeta = new HashMap<>();
      // 淇濆瓨鍘熷涓夋柟璁惧ID
      eventMeta.put("thirdPartyDeviceId", device.get("extDeviceId"));
      // 璁惧绫诲瀷锛圛PC/NVR绛夛級
      if (device.containsKey("deviceType")) {
        eventMeta.put("deviceType", device.get("deviceType"));
      }
      return objectMapper.writeValueAsString(eventMeta);
    } catch (Exception e) {
      log.warn("鏋勫缓浜嬩欢鍏冩暟鎹け璐ワ細{}", e.getMessage());
      return "{}";
    }
  }
}

