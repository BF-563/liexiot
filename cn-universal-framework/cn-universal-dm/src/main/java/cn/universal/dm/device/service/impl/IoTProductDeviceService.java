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

package cn.universal.dm.device.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import cn.universal.common.constant.IoTConstant;
import cn.universal.common.exception.IoTException;
import cn.universal.core.metadata.AbstractEventMetadata;
import cn.universal.core.metadata.AbstractFunctionMetadata;
import cn.universal.core.metadata.DeviceMetadata;
import cn.universal.core.protocol.support.ProtocolSupportDefinition;
import cn.universal.persistence.dto.IoTDeviceLogMaxStorageTime;
import cn.universal.persistence.dto.IoTDeviceOfflineThesholdBO;
import cn.universal.persistence.dto.LogStorePolicyDTO;
import cn.universal.persistence.dto.LogStorePolicyDTO.StorePolicy;
import cn.universal.persistence.entity.IoTDeviceProtocol;
import cn.universal.persistence.entity.IoTProduct;
import cn.universal.persistence.entity.bo.IoTProductBO;
import cn.universal.persistence.entity.vo.IoTProductVO;
import cn.universal.persistence.mapper.IoTDeviceProtocolMapper;
import cn.universal.persistence.mapper.IoTProductMapper;
import cn.universal.persistence.query.IoTAPIQuery;
import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;
import jakarta.annotation.Resource;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import lombok.extern.slf4j.Slf4j;
import org.springframework.aop.framework.AopContext;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Component;

/**
 * 璁惧鍜屼骇鍝侀壌鏉? *
 * @author gitee.com/LiexIoT
 * @version 1.0
 * @since 2025/8/12 16:10
 */
@Component
@Slf4j
public class IoTProductDeviceService {

  @Resource private IoTProductMapper ioTProductMapper;
  @Resource private IoTDeviceProtocolMapper ioTDeviceProtocolMapper;

  public Page<IoTProductVO> apiProductList(IoTAPIQuery iotAPIQuery) {
    Page<IoTProductVO> page = PageHelper.startPage(iotAPIQuery.getPage(), iotAPIQuery.getSize());
    List<IoTProductVO> devProducts = ioTProductMapper.openAPIProductList(iotAPIQuery);
    return page;
  }

  public Page<IoTProductVO> apiProductListV2(IoTAPIQuery iotAPIQuery) {
    Page<IoTProductVO> page = PageHelper.startPage(iotAPIQuery.getPage(), iotAPIQuery.getSize());
    List<IoTProductVO> devProducts = ioTProductMapper.openAPIProductList(iotAPIQuery);
    List<IoTProductVO> results =
        ioTProductMapper.countDevNumberByProductKey(iotAPIQuery.getIotUnionId());
    if (CollUtil.isNotEmpty(results)) {
      final Map<String, Integer> collect =
          results.stream()
              .collect(Collectors.toMap(IoTProductVO::getProductKey, IoTProductVO::getDevNum));
      for (IoTProductVO devProduct : devProducts) {
        devProduct.setDevNum(collect.getOrDefault(devProduct.getProductKey(), 0));
      }
    }

    return page;
  }

  public IoTProductVO apiProductDetail(String productKey) {
    IoTProductVO productVO = ioTProductMapper.apiProductDetail(productKey);
    return productVO;
  }

  @Cacheable(cacheNames = "iot_product_device", key = "''+#productKey", unless = "#result == null")
  public IoTProduct getProduct(String productKey) {
    if (StrUtil.isBlank(productKey)) {
      throw new IoTException("product [" + productKey + "] can not be null");
    }
    // status-0 姝ｅ父
    IoTProduct ioTProduct =
        IoTProduct.builder().productKey(productKey).state(IoTConstant.NORMAL.byteValue()).build();
    ioTProduct = ioTProductMapper.selectOne(ioTProduct);
    if (ioTProduct == null) {
      throw new IoTException("product [" + productKey + "] not exist");
    }
    return ioTProduct;
  }

  @Cacheable(cacheNames = "getDeviceMetadata", key = "''+#productKey", unless = "#result == null")
  public DeviceMetadata getDeviceMetadata(String productKey) {
    // status-0 姝ｅ父
    IoTProduct product =
        IoTProduct.builder().productKey(productKey).state(IoTConstant.NORMAL.byteValue()).build();
    product = ioTProductMapper.selectOne(product);
    if (product == null || StrUtil.isBlank(product.getMetadata())) {
      return new DeviceMetadata(new JSONObject());
    }
    return new DeviceMetadata(new JSONObject(product.getMetadata()));
  }

  @Cacheable(
      cacheNames = "getEventOrFunctionName",
      key = "''+#productKey+#event",
      unless = "#result == null")
  public String getEventOrFunctionName(String productKey, String event) {
    if (StrUtil.isBlank(productKey)) {
      return null;
    }
    // status-0 姝ｅ父
    IoTProduct product =
        IoTProduct.builder().productKey(productKey).state(IoTConstant.NORMAL.byteValue()).build();
    product = ioTProductMapper.selectOne(product);
    if (product == null || StrUtil.isBlank(product.getMetadata())) {
      return null;
    }
    DeviceMetadata deviceMetadata = new DeviceMetadata(new JSONObject(product.getMetadata()));
    if (deviceMetadata != null && StrUtil.isNotBlank(event)) {
      AbstractEventMetadata eventOrNull = deviceMetadata.getEventOrNull(event);
      if (eventOrNull != null) {
        return eventOrNull == null ? null : eventOrNull.getName();
      }
      AbstractFunctionMetadata functionOrNull = deviceMetadata.getFunctionOrNull(event);
      if (functionOrNull != null) {
        return functionOrNull == null ? null : functionOrNull.getName();
      }
    }
    return null;
  }

  @Cacheable(
      cacheNames = "iot_product_offline_threshold",
      key = "''+#productKey",
      unless = "#result == null")
  public boolean offlineThreshold(String productKey) {
    // status-0 姝ｅ父
    IoTProduct ioTProduct =
        IoTProduct.builder().productKey(productKey).state(IoTConstant.NORMAL.byteValue()).build();
    ioTProduct = ioTProductMapper.selectOne(ioTProduct);
    if (ioTProduct == null || StrUtil.isBlank(ioTProduct.getConfiguration())) {
      return false;
    }
    JSONObject cfg = JSONUtil.parseObj(ioTProduct.getConfiguration());
    if (!cfg.containsKey(IoTConstant.DEFAULT_OFFLINE_THRESHOLD)) {
      return false;
    }
    return true;
  }

  @Cacheable(
      cacheNames = "iot_product_log_store_policy",
      key = "''+#productKey",
      unless = "#result == null")
  public LogStorePolicyDTO getProductLogStorePolicy(String productKey) {
    IoTProduct product =
        ((IoTProductDeviceService) AopContext.currentProxy()).getProduct(productKey);
    String storePolicy = product.getStorePolicyConfiguration();
    Map<String, StorePolicy> propertiesMap = new HashMap<>();
    // 澶勭悊灞炴€?    Map<String, StorePolicy> eventMap = new HashMap<>();
    if (StrUtil.isBlank(storePolicy)) {
      return LogStorePolicyDTO.builder().properties(propertiesMap).event(eventMap).build();
    }
    JSONObject storePolicyObj = JSONUtil.parseObj(storePolicy);
    storePolicyObj.getJSONArray("event").stream()
        .forEach(
            s -> {
              JSONObject ev = (JSONObject) s;
              eventMap.put(
                  ev.getStr("id"),
                  new StorePolicy(
                      ev.getStr("id"), ev.getInt("maxStorage", IoTConstant.maxStorage)));
            });
    storePolicyObj.getJSONArray("properties").stream()
        .forEach(
            s -> {
              JSONObject ev = (JSONObject) s;
              propertiesMap.put(
                  ev.getStr("id"),
                  new StorePolicy(
                      ev.getStr("id"), ev.getInt("maxStorage", IoTConstant.maxStorage)));
            });
    return LogStorePolicyDTO.builder().properties(propertiesMap).event(eventMap).build();
  }

  /** 鍔犺浇浜у搧瑙ｆ瀽鍗忚 */
  @Cacheable(cacheNames = "iot_protocol_def", key = "''+#productKey", unless = "#result == null")
  public ProtocolSupportDefinition selectProtocolDef(String productKey) {
    if (StrUtil.isBlank(productKey)) {
      throw new IoTException("product [" + productKey + "] can not be null");
    }
    IoTDeviceProtocol ioTDeviceProtocol =
        ioTDeviceProtocolMapper.selectDevProtocolByProductKey(productKey);
    if (ioTDeviceProtocol != null) {
      return ioTDeviceProtocol.toDefinition();
    }
    return null;
  }

  /** 鍔犺浇浜у搧瑙ｆ瀽鍗忚 */
  @Cacheable(
      cacheNames = "selectProtocolDefNoScript",
      key = "''+#productKey",
      unless = "#result == null")
  public ProtocolSupportDefinition selectProtocolDefNoScript(String productKey) {
    if (StrUtil.isBlank(productKey)) {
      throw new IoTException("product [" + productKey + "] can not be null");
    }
    IoTDeviceProtocol ioTDeviceProtocol =
        ioTDeviceProtocolMapper.selectDevProtocolByProductKey(productKey);
    if (ioTDeviceProtocol != null) {
      return ioTDeviceProtocol.toDefinitionNoScript();
    }
    return null;
  }

  /**
   * 鏍规嵁浜у搧缂栧彿鍜屽綊灞炰汉鏌ヨ鎬绘暟
   *
   * @param productKey 浜у搧key
   * @param unionId 鐢ㄦ埛鍞竴鏍囪瘑
   * @return int 鎬绘暟
   */
  @Cacheable(
      cacheNames = "iot_product_count",
      key = "''+#unionId+':'+#productKey",
      unless = "#result == null")
  public int selectProductCount(String productKey, String unionId) {
    if (StrUtil.isBlank(productKey) || StrUtil.isBlank(unionId)) {
      return 0;
    }
    return ioTProductMapper.selectCount(
        IoTProduct.builder().productKey(productKey).creatorId(unionId).build());
  }

  /** 鑾峰彇浜у搧閰嶇疆鐨勭绾块槇鍊硷紝缂虹渷鍊?4灏忔椂 */
  @Cacheable(
      cacheNames = "iot_product_offline_threshold",
      key = "''+#productKey",
      unless = "#result == null")
  public int getProductOfflineThreshold(String productKey) {
    IoTProduct product = getProduct(productKey);
    if (StrUtil.isBlank(productKey) || product == null) {
      return IoTConstant.DEFAULT_OFFLINE_THRESHOLD_VALUE;
    }
    JSONObject config = JSONUtil.parseObj(product.getConfiguration());
    return config.getInt(
        IoTConstant.DEFAULT_OFFLINE_THRESHOLD, IoTConstant.DEFAULT_OFFLINE_THRESHOLD_VALUE);
  }

  /** 鑾峰彇浜у搧閰嶇疆鍒楄〃鐨勭绾块槇鍊硷紝缂虹渷鍊?4灏忔椂 */
  @Cacheable(
      cacheNames = "iot_product_offline_threshold",
      key = "''+#productKey",
      unless = "#result == null")
  public List<IoTDeviceOfflineThesholdBO> getProductOfflineThresholds() {
    // status-0 姝ｅ父
    IoTProduct ioTProduct = IoTProduct.builder().state(IoTConstant.NORMAL.byteValue()).build();
    List<IoTProduct> select = ioTProductMapper.select(ioTProduct);
    List<IoTDeviceOfflineThesholdBO> productsMap = new ArrayList<>();
    if (!CollectionUtil.isEmpty(select)) {
      for (IoTProduct s : select) {
        int offlineThreshold = IoTConstant.DEFAULT_OFFLINE_THRESHOLD_VALUE;
        IoTDeviceOfflineThesholdBO ioTDeviceOfflineThesholdBO =
            IoTDeviceOfflineThesholdBO.builder()
                .productKey(s.getProductKey())
                .platform(s.getThirdPlatform())
                .build();
        // 濡傛灉娌℃湁閰嶇疆浣跨敤榛樿鐨?        if (StrUtil.isBlank(s.getConfiguration())) {
          ioTDeviceOfflineThesholdBO.setOfflineThreshold(offlineThreshold);
        } else {
          try {
            JSONObject config = JSONUtil.parseObj(s.getConfiguration());
            offlineThreshold =
                config.getInt(
                    IoTConstant.DEFAULT_OFFLINE_THRESHOLD,
                    IoTConstant.DEFAULT_OFFLINE_THRESHOLD_VALUE);
            ioTDeviceOfflineThesholdBO.setOfflineThreshold(offlineThreshold);
          } catch (Exception e) {
            log.error("鎵ц浠诲姟鎶ラ敊,productKey={} msg={}", s.getProductKey(), e.getMessage());
            e.printStackTrace();
          }
        }
        productsMap.add(ioTDeviceOfflineThesholdBO);
      }
    }
    return productsMap;
  }

  /** 鑾峰彇浜у搧閰嶇疆鍒楄〃鐨勬棩蹇楀瓨鍌ㄦ椂闀?*/
  @Cacheable(
      cacheNames = "iot_product_logMaxStorageTime",
      key = "''+#productKey",
      unless = "#result == null")
  public List<IoTDeviceLogMaxStorageTime> getProductLogMaxStorage() {
    // status-0 姝ｅ父
    IoTProduct ioTProduct = IoTProduct.builder().state(IoTConstant.NORMAL.byteValue()).build();
    List<IoTProduct> select = ioTProductMapper.select(ioTProduct);
    List<IoTDeviceLogMaxStorageTime> productsMap = new ArrayList<>();
    if (!CollectionUtil.isEmpty(select)) {
      for (IoTProduct s : select) {
        int maxStorageTime = IoTConstant.DEFAULT_LOG_MAX_STORAGE_TIME;
        IoTDeviceLogMaxStorageTime logMaxStorage =
            IoTDeviceLogMaxStorageTime.builder()
                .productKey(s.getProductKey())
                .platform(s.getThirdPlatform())
                .build();
        // 濡傛灉娌℃湁閰嶇疆浣跨敤榛樿鐨?        if (StrUtil.isBlank(s.getConfiguration())) {
          logMaxStorage.setDays(maxStorageTime);
        } else {
          try {
            JSONObject config = JSONUtil.parseObj(s.getConfiguration());
            maxStorageTime =
                config.getInt(
                    IoTConstant.DEFAULT_LOG_MAX_STORAGE, IoTConstant.DEFAULT_LOG_MAX_STORAGE_TIME);
            logMaxStorage.setDays(maxStorageTime);
          } catch (Exception e) {
            log.error(
                "鑾峰彇浜у搧閰嶇疆鍒楄〃鐨勬棩蹇楀瓨鍌ㄦ椂闀夸换鍔℃姤閿?productKey={} msg={}", s.getProductKey(), e.getMessage());
            e.printStackTrace();
          }
        }
        productsMap.add(logMaxStorage);
      }
    }
    return productsMap;
  }

  /** 鏌ヨ缃戠粶绫诲瀷 */
  @Cacheable(cacheNames = "selectNetworkUnionId", key = "#productKey", unless = "#result == null")
  public String selectNetworkUnionId(String productKey) {
    if (StrUtil.isBlank(productKey)) {
      return null;
    }
    return ioTProductMapper.selectNetworkUnionId(productKey);
  }

  /** 鏌ヨ閫氫俊浼犺緭鍗忚 */
  @Cacheable(
      cacheNames = "selectTransportProtocol",
      key = "#productKey",
      unless = "#result == null")
  public String selectTransportProtocol(String productKey) {
    if (StrUtil.isBlank(productKey)) {
      return null;
    }
    IoTProductBO ioTProductBO = ioTProductMapper.selectTransportProtocol(productKey);
    return ioTProductBO == null ? null : ioTProductBO.getTransportProtocol();
  }

  /** 鏌ヨ浜у搧閰嶇疆淇℃伅 */
  @Cacheable(
      cacheNames = "getProductConfiguration",
      key = "#productKey",
      unless = "#result == null")
  public JSONObject getProductConfiguration(String productKey) {
    // status-0 姝ｅ父
    IoTProduct product =
        IoTProduct.builder().productKey(productKey).state(IoTConstant.NORMAL.byteValue()).build();
    product = ioTProductMapper.selectOne(product);
    if (product == null || StrUtil.isBlank(product.getConfiguration())) {
      return null;
    }
    return JSONUtil.parseObj(product.getConfiguration());
  }

  /**
   * 鑾峰彇浜у搧鐨勮В鐮佺被鍨嬶紙浠庝骇鍝侀厤缃殑 configuration 瀛楁锛?   *
   * @param productKey 浜у搧Key
   * @return 瑙ｇ爜绫诲瀷锛圚EX/STRING锛夛紝榛樿 STRING
   */
  @Cacheable(
      cacheNames = "getProductDecoderType",
      key = "#productKey",
      unless = "#result == null")
  public String getProductDecoderType(String productKey) {
    if (StrUtil.isBlank(productKey)) {
      return "STRING";
    }
    try {
      JSONObject config = getProductConfiguration(productKey);
      if (config != null) {
        return config.getStr("decoderType", "STRING");
      }
    } catch (Exception e) {
      log.warn("鑾峰彇浜у搧decoderType澶辫触: productKey={}", productKey, e);
    }
    return "STRING";
  }

  /**
   * 鑾峰彇浜у搧鐨勭紪鐮佺被鍨嬶紙浠庝骇鍝侀厤缃殑 configuration 瀛楁锛?   *
   * @param productKey 浜у搧Key
   * @return 缂栫爜绫诲瀷锛圚EX/STRING锛夛紝榛樿 STRING
   */
  @Cacheable(
      cacheNames = "getProductEncoderType",
      key = "#productKey",
      unless = "#result == null")
  public String getProductEncoderType(String productKey) {
    if (StrUtil.isBlank(productKey)) {
      return "STRING";
    }
    try {
      JSONObject config = getProductConfiguration(productKey);
      if (config != null) {
        return config.getStr("encoderType", "STRING");
      }
    } catch (Exception e) {
      log.warn("鑾峰彇浜у搧encoderType澶辫触: productKey={}", productKey, e);
    }
    return "STRING";
  }
}

