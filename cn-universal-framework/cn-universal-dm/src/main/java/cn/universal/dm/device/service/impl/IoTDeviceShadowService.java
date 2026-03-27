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

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import cn.universal.common.constant.IoTConstant;
import cn.universal.common.constant.IoTConstant.MessageType;
import cn.universal.core.message.UPRequest;
import cn.universal.core.metadata.AbstractPropertyMetadata;
import cn.universal.core.metadata.PropertyMode;
import cn.universal.dm.device.entity.IoTDevicePropertiesBO;
import cn.universal.persistence.dto.IoTDeviceDTO;
import cn.universal.persistence.dto.LogStorePolicyDTO;
import cn.universal.persistence.entity.IoTDeviceShadow;
import cn.universal.persistence.entity.admin.SysDictData;
import cn.universal.persistence.mapper.IoTDeviceMapper;
import cn.universal.persistence.mapper.IoTDeviceShadowMapper;
import cn.universal.persistence.mapper.admin.SysDictDataMapper;
import cn.universal.persistence.shadow.Shadow;
import cn.universal.persistence.shadow.State;
import jakarta.annotation.Resource;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

/**
 * 璁惧褰卞瓙澶勭悊
 *
 * @author gitee.com/LiexIoT
 * @version 1.0
 * @since 2025/9/17
 */
@Component
@Slf4j
public class IoTDeviceShadowService {

  @Resource private IoTDeviceShadowMapper ioTDeviceShadowMapper;

  @Resource private IoTCacheRemoveService iotCacheRemoveService;

  @Resource private IoTDeviceMapper ioTDeviceMapper;

  @Resource private StringRedisTemplate stringRedisTemplate;

  @Resource private SysDictDataMapper dictDataMapper;

  @Resource private IoTProductDeviceService iotProductDeviceService;

  @Value("${shadow.cache.enabled:true}")
  private boolean shadowCacheEnabled;

  @Value("${shadow.cache.key-prefix:shadow}")
  private String shadowKeyPrefix;

  @Value("${shadow.cache.ttl-seconds:604800}") // 7 days
  private long shadowCacheTtlSeconds;

  @Value("${shadow.flush.zset-key:shadow:flush}")
  private String shadowFlushZsetKey;

  @Value("${shadow.flush.base-interval-ms:7200000}") // 24h
  private long flushBaseIntervalMs;

  @Value("${shadow.flush.jitter-rate:0.2}") // 卤20%
  private double flushJitterRate;

  // 寮哄埗鍒风洏閰嶇疆 - 浣跨敤榛樿鍊硷紝涓嶅鍔犵幆澧冮厤缃?  private static final long MAX_DELAY_MS = 86400000L; // 24灏忔椂鏈€澶у欢杩?  private static final long MIN_INTERVAL_MS = 3600000L; // 鏈€灏忛棿闅旓細1灏忔椂
  private static final int VERSION_THRESHOLD = 10; // 鐗堟湰鍙烽槇鍊硷細10
  private static final long FORCE_FLUSH_DELAY_MS = 30000L; // 寮哄埗鍒风洏寤惰繜锛?0绉掞紙纭繚鑳借5鍒嗛挓鎵弿闂撮殧鎹曡幏锛?
  private String buildShadowKey(String iotId) {
    return shadowKeyPrefix + ":" + iotId;
  }

  private Long calcNextFlushAtMs(String iotId) {
    long now = System.currentTimeMillis();

    // 鑾峰彇褰撳墠宸茶缃殑鍒风洏鏃堕棿
    Double currentScore = stringRedisTemplate.opsForZSet().score(shadowFlushZsetKey, iotId);

    if (currentScore != null) {
      long currentFlushTime = currentScore.longValue();
      long timeSinceLastFlush = now - (currentFlushTime - flushBaseIntervalMs);

      // 1. 鏈€澶у欢杩熸椂闂存鏌?      if (timeSinceLastFlush > MAX_DELAY_MS) {
        log.debug("[ShadowFlush] 鏈€澶у欢杩熷己鍒跺埛鐩? iotId={}, 寤惰繜鏃堕棿={}ms", iotId, timeSinceLastFlush);
        return now + FORCE_FLUSH_DELAY_MS;
      }

      // 2. 鏈€灏忛棿闅旀鏌?      if (timeSinceLastFlush >= MIN_INTERVAL_MS) {
        log.debug("[ShadowFlush] 鏈€灏忛棿闅斿己鍒跺埛鐩? iotId={}, 闂撮殧鏃堕棿={}ms", iotId, timeSinceLastFlush);
        return now + FORCE_FLUSH_DELAY_MS;
      }

      // 3. 鐗堟湰鍙锋鏌?      if (checkVersionThreshold(iotId)) {
        log.debug("[ShadowFlush] 鐗堟湰鍙峰己鍒跺埛鐩? iotId={}", iotId);
        return now + FORCE_FLUSH_DELAY_MS;
      }

      // 濡傛灉褰撳墠鍒风洏鏃堕棿杩樻病鍒帮紝淇濇寔鍘熸椂闂?      if (currentFlushTime > now) {
        return currentFlushTime;
      }
    }

    // 姝ｅ父璁＄畻鏂扮殑鍒风洏鏃堕棿
    double jitter = (Math.random() * 2 * flushJitterRate) - flushJitterRate;
    long offset = (long) (flushBaseIntervalMs * (1 + jitter));
    return now + Math.max(0L, offset);
  }

  private Shadow readShadowFromCache(String iotId) {
    if (!shadowCacheEnabled) {
      return null;
    }
    final String json = buildAndGetFromRedis(iotId);
    if (json == null) return null;
    try {
      return JSONUtil.toBean(json, Shadow.class);
    } catch (Exception e) {
      log.warn("[Shadow][Cache] parse error iotId={}, err={}", iotId, e.getMessage());
      return null;
    }
  }

  private String buildAndGetFromRedis(String iotId) {
    String key = buildShadowKey(iotId);
    String json = stringRedisTemplate.opsForValue().get(key);
    if (StrUtil.isBlank(json)) {
      return null;
    }
    return json;
  }

  public void writeShadowToCache(String iotId, Shadow shadow) {
    if (!shadowCacheEnabled || shadow == null) {
      return;
    }
    String key = buildShadowKey(iotId);
    stringRedisTemplate
        .opsForValue()
        .set(key, JSONUtil.toJsonStr(shadow), shadowCacheTtlSeconds, TimeUnit.SECONDS);
  }

  private void markShadowDirtyForFlush(String iotId) {
    if (!shadowCacheEnabled) {
      return;
    }
    try {
      Long nextAt = calcNextFlushAtMs(iotId);
      stringRedisTemplate.opsForZSet().add(shadowFlushZsetKey, iotId, nextAt.doubleValue());
    } catch (Exception e) {
      log.warn("[Shadow][Flush] mark dirty failed iotId={}, err={}", iotId, e.getMessage());
    }
  }

  public JSONObject getDeviceShadowObj(String productKey, String deviceId) {
    if (StrUtil.isBlank(productKey) || StrUtil.isBlank(deviceId)) {
      return null;
    }
    String s = buildAndGetFromRedis(productKey + deviceId);
    // 缂撳瓨鎷垮埌锛岀洿鎺ヨ繑鍥炵紦瀛樼殑
    if (StrUtil.isNotBlank(s)) {
      return JSONUtil.parseObj(s);
    }
    String shadowMetadata = ioTDeviceShadowMapper.getShadowMetadata(productKey, deviceId);
    if (StrUtil.isBlank(shadowMetadata)) {
      return null;
    }
    return JSONUtil.parseObj(shadowMetadata);
  }

  /** 鏍煎紡鍖栫殑灞炴€?*/
  public List<IoTDevicePropertiesBO> getDevState(String iotId) {
    List<IoTDevicePropertiesBO> result = new ArrayList<>();

    // Cache-first
    Shadow cached = readShadowFromCache(iotId);
    Shadow shadow = null;
    IoTDeviceShadow ioTDeviceShadow = null;
    if (cached != null) {
      shadow = cached;
    } else {
      ioTDeviceShadow =
          ioTDeviceShadowMapper.selectOne(IoTDeviceShadow.builder().iotId(iotId).build());
      if (ioTDeviceShadow == null) {
        log.warn("璁惧=[{}]褰卞瓙涓嶅瓨鍦?娓呮鏌?, iotId);
        return result;
      }
      shadow = JSONUtil.toBean(ioTDeviceShadow.getMetadata(), Shadow.class);
      // backfill cache
      writeShadowToCache(iotId, shadow);
    }
    JSONObject properties =
        shadow.getState() != null ? shadow.getState().getReported() : new JSONObject();
    JSONObject desireProperties =
        shadow.getState() != null ? shadow.getState().getDesired() : new JSONObject();
    Shadow finalShadow = shadow;
    JSONObject finalProperties = properties;
    JSONObject finalDesireProperties = desireProperties;
    Map<String, Object> map = new HashMap<>();
    map.put("iotId", iotId);
    IoTDeviceDTO ioTDeviceDTO = ioTDeviceMapper.selectIoTDeviceBO(map);
    List<AbstractPropertyMetadata> propertyMetadataList =
        ioTDeviceDTO.getDeviceMetadata().getProperties();
    if (CollectionUtil.isEmpty(propertyMetadataList)) {
      return result;
    }
    LogStorePolicyDTO storePolicyDTO =
        iotProductDeviceService.getProductLogStorePolicy(ioTDeviceDTO.getProductKey());
    propertyMetadataList.stream()
        .filter(
            s -> {
              Object reported = finalProperties.get(s.getId());
              Object desired = finalDesireProperties.get(s.getId());
              if (s.getMode() != null && PropertyMode.r.name().equalsIgnoreCase(s.getMode())) {
                return reported != null;
              }
              return reported != null || desired != null;
            })
        .forEach(
            s -> {
              Object obj = finalProperties.get(s.getId());
              IoTDevicePropertiesBO entity = new IoTDevicePropertiesBO();
              Long ts =
                  finalShadow.getMetadata() != null
                          && finalShadow.getMetadata().getReported() != null
                          && finalShadow.getMetadata().getReported().getJSONObject(s.getId())
                              != null
                      ? finalShadow
                          .getMetadata()
                          .getReported()
                          .getJSONObject(s.getId())
                          .getLong("timestamp")
                      : DateUtil.currentSeconds();
              Object desiredObj = finalDesireProperties.get(s.getId());
              entity.setDesireValue(desiredObj);
              if (desiredObj != null) {
                entity.withDesire(s.getValueType(), desiredObj);
              }
              if (obj != null) {
                entity.withValue(s.getValueType(), obj);
              }
              entity.setPropertyName(s.getName());
              entity.setIotId(iotId);
              entity.setDeviceId(ioTDeviceDTO.getDeviceId());
              entity.setTimestamp(ts);
              entity.setProperty(s.getId());
              entity.setStoragePolicy(storePolicyDTO.getProperties().containsKey(s.getId()));
              if (finalDesireProperties.get(s.getId()) != null) {
                entity.setCustomized(IoTConstant.DEVICE_SHADOW_DESIRED_PROPERTY);
              }
              result.add(entity);
            });
    result.addAll(commonProperties(ioTDeviceDTO));
    return result;
  }

  private List<SysDictData> queryCommonPropertyDict() {
    String key = "dict:" + IoTConstant.DEVICE_SHADOW_CUSTOMIZED_PROPERTY;
    String jsonStr = stringRedisTemplate.opsForValue().get(key);
    List<SysDictData> sysDictData = null;
    if (StrUtil.isNotBlank(jsonStr)) {
      try {
        sysDictData = JSONUtil.toList(jsonStr, SysDictData.class);
      } catch (Exception e) {
        log.warn("Failed to deserialize Redis data for key: {}, error: {}", key, e.getMessage());
      }
    }
    if (CollectionUtil.isEmpty(sysDictData)) {
      sysDictData =
          dictDataMapper.selectDictDataByType(IoTConstant.DEVICE_SHADOW_CUSTOMIZED_PROPERTY);
      if (CollectionUtil.isNotEmpty(sysDictData)) {
        stringRedisTemplate
            .opsForValue()
            .set(key, JSONUtil.toJsonStr(sysDictData), 2, TimeUnit.HOURS);
      }
    }
    return sysDictData;
  }

  /**
   * imei锛宒eviceId瀛楁
   *
   * <p>dict瀛楀吀琛細`device_common_property`
   */
  private List<IoTDevicePropertiesBO> commonProperties(IoTDeviceDTO ioTDeviceDTO) {
    List<IoTDevicePropertiesBO> result = new ArrayList<>();
    if (ioTDeviceDTO == null) {
      return result;
    }
    if (StrUtil.isNotBlank(ioTDeviceDTO.getDevConfiguration())) {
      JSONObject cfg = JSONUtil.parseObj(ioTDeviceDTO.getDevConfiguration());
      List<SysDictData> property = queryCommonPropertyDict();
      if (CollectionUtil.isNotEmpty(property)) {
        property.stream()
            .forEach(
                s -> {
                  if (cfg.containsKey(s.getDictValue())) {
                    IoTDevicePropertiesBO imeiValue =
                        IoTDevicePropertiesBO.builder()
                            .iotId(ioTDeviceDTO.getIotId())
                            .deviceId(ioTDeviceDTO.getDeviceId())
                            .formatValue(cfg.getStr(s.getDictValue()))
                            .property(s.getDictValue())
                            .propertyName(s.getDictLabel())
                            .value(cfg.getStr(s.getDictValue()))
                            .timestamp(0L)
                            .stringValue(cfg.getStr(s.getDictValue()))
                            .customized(IoTConstant.DEVICE_SHADOW_CUSTOMIZED_PROPERTY)
                            .build();
                    result.add(imeiValue);
                  }
                });
      }
    }
    return result;
  }

  public void doShadowOriginal(UPRequest upRequest, IoTDeviceDTO ioTDeviceDTO) {
    // 璁惧褰卞瓙鍒涘缓鎴栨洿鏂?    boolean flag =
        stringRedisTemplate
            .opsForValue()
            .setIfAbsent("doCreateShadow:" + ioTDeviceDTO.getIotId(), "1", 10, TimeUnit.MINUTES);
    if (!ioTDeviceDTO.isShadow() && flag) {
      IoTDeviceShadow ioTDeviceShadow =
          IoTDeviceShadow.builder()
              .iotId(ioTDeviceDTO.getIotId())
              .extDeviceId(ioTDeviceDTO.getExtDeviceId())
              .productKey(ioTDeviceDTO.getProductKey())
              .deviceId(ioTDeviceDTO.getDeviceId())
              .activeTime(new Date())
              .onlineTime(new Date())
              .updateDate(new Date())
              .lastTime(new Date())
              .build();
      State state = State.builder().desired(new JSONObject()).reported(new JSONObject()).build();
      State metadata = State.builder().desired(new JSONObject()).reported(new JSONObject()).build();
      Shadow shadow =
          Shadow.builder()
              .state(state)
              .metadata(metadata)
              .timestamp(DateUtil.currentSeconds())
              .version(1L)
              .build();
      doDesired(shadow, ioTDeviceDTO, upRequest);
      ioTDeviceShadow.setMetadata(JSONUtil.toJsonStr(shadow));
      ioTDeviceShadowMapper.insertSelective(ioTDeviceShadow);
      // 浠ｇ悊璋冪敤鍐呴儴鏂规硶锛屾竻闄ょ紦瀛?      //      iotCacheRemoveService.removeDevInstanceBOCache();
    } else {
      // 鏇存柊鏈€鍚庨€氫俊鏃堕棿
      IoTDeviceShadow ioTDeviceShadow =
          IoTDeviceShadow.builder().iotId(upRequest.getIotId()).build();
      ioTDeviceShadow = ioTDeviceShadowMapper.selectOne(ioTDeviceShadow);
      Shadow shadow = null;
      if (ioTDeviceShadow == null || StrUtil.isBlank(ioTDeviceShadow.getMetadata())) {
        shadow = Shadow.builder().timestamp(DateUtil.currentSeconds()).version(1L).build();
      } else {
        shadow = JSONUtil.toBean(ioTDeviceShadow.getMetadata(), Shadow.class);
      }
      doDesired(shadow, ioTDeviceDTO, upRequest);
      ioTDeviceShadow.setMetadata(JSONUtil.toJsonStr(shadow));
      ioTDeviceShadow.setLastTime(new Date());
      ioTDeviceShadow.setUpdateDate(new Date());
      ioTDeviceShadowMapper.updateByPrimaryKeySelective(ioTDeviceShadow);
    }
  }

  /**
   * 褰卞瓙鏈熸湜鍊?   *
   * @param shadow 褰卞瓙
   * @param ioTDeviceDTO 璁惧淇℃伅
   * @param request 娑堟伅鍘熸枃
   */
  private void doDesired(Shadow shadow, IoTDeviceDTO ioTDeviceDTO, UPRequest request) {
    if (request == null) {
      return;
    }
    Map<String, Object> properties = request.getProperties();
    Map<String, Object> data = request.getData();
    // 灞炴€т笂鎶?    if (CollectionUtil.isNotEmpty(properties)) {
      // 濡傛灉灞炴€т腑瀛樺湪iccid锛岃繘琛屽瓨鍌?      Object iccid = properties.get("iccid");
      if (iccid != null) {
        String iccidLast = null;
        JSONObject configuration = JSONUtil.parseObj(ioTDeviceDTO.getDevConfiguration());
        String icc = configuration.getStr("iccid");
        if (iccid != null && !iccid.equals(icc)) {
          iccidLast = iccid.toString();
        }
        configuration.set("iccid", iccidLast);
        Map<String, String> map = new HashMap<>();
        map.put("deviceId", ioTDeviceDTO.getDeviceId());
        map.put("configuration", configuration.toString());
        ioTDeviceMapper.updateDevConfiguration(map);
      }

      /** 寮€濮嬪鐞唖tate */
      State state = shadow.getState() != null ? shadow.getState() : new State();
      // 澶勭悊state-reported
      JSONObject stateReported =
          state.getReported() != null ? state.getReported() : new JSONObject();
      properties.forEach(
          (property, value) -> {
            stateReported.set(property, value);
          });
      state.setReported(stateReported);
      // 澶勭悊state-reported
      // TODO 璁惧鏈熸湜鍊煎姛鑳芥殏鏈疄鐜帮紝
      JSONObject stateDesired = state.getDesired() != null ? state.getDesired() : new JSONObject();
      state.setDesired(stateDesired);
      /** 寮€濮嬪鐞唌etadata */
      State metadata = shadow.getMetadata() != null ? shadow.getMetadata() : new State();
      // 澶勭悊state-reported
      JSONObject metadataReported =
          metadata.getReported() != null ? metadata.getReported() : new JSONObject();

      properties.forEach(
          (property, value) -> {
            metadataReported.set(property, new Timestamp(DateUtil.currentSeconds()));
          });
      // 澶勭悊state-reported
      // TODO 璁惧鏈熸湜鍊煎姛鑳芥殏鏈疄鐜帮紝
      JSONObject metadataDesired =
          metadata.getDesired() != null ? metadata.getDesired() : new JSONObject();
      metadata.setDesired(metadataDesired);
      metadata.setReported(metadataReported);

      shadow.setMetadata(metadata);
      shadow.setState(state);
      // 澶勭悊鏃堕棿鍜岀増鏈?      shadow.setTimestamp(DateUtil.currentSeconds());
      shadow.setVersion(
          (shadow.getVersion() == null || shadow.getVersion() <= 0)
              ? 1L
              : (shadow.getVersion() + 1));
    }

    // 澶勭悊娑堟伅绫诲瀷涓簉eply涓攄ata涓嶄负绌?    if (MessageType.REPLY.equals(request.getMessageType()) && CollectionUtil.isNotEmpty(data)) {
      /** 寮€濮嬪鐞唖tate */
      State state = shadow.getState() != null ? shadow.getState() : new State();
      JSONObject stateReported =
          state.getReported() != null ? state.getReported() : new JSONObject();
      JSONObject stateDesired = state.getDesired() != null ? state.getDesired() : new JSONObject();

      // 澶勭悊metadata
      State metadata = shadow.getMetadata() != null ? shadow.getMetadata() : new State();
      JSONObject metadataReported =
          metadata.getReported() != null ? metadata.getReported() : new JSONObject();
      JSONObject metadataDesired =
          metadata.getReported() != null ? metadata.getDesired() : new JSONObject();

      data.forEach(
          (key, value) -> {
            if (stateDesired.containsKey(key)) {
              stateReported.set(key, stateDesired.get(key));
              // 鍒犻櫎褰撳墠reply鍥炲鐨勬湡鏈?              stateDesired.remove(key);
              metadataDesired.remove(key);
              metadataReported.set(key, new Timestamp(DateUtil.currentSeconds()));
            }
            // 鍥炲鍐呮湁鏁版嵁鏃朵互鍥炲涓哄噯
            if (!"".equals(value)) {
              stateReported.set(key, value);
              metadataReported.set(key, new Timestamp(DateUtil.currentSeconds()));
            }
          });
      state.setReported(stateReported);
      state.setDesired(stateDesired);
      metadata.setDesired(metadataDesired);
      metadata.setReported(metadataReported);
      shadow.setMetadata(metadata);
      shadow.setState(state);
      // 澶勭悊鏃堕棿鍜岀増鏈?      shadow.setTimestamp(DateUtil.currentSeconds());
      shadow.setVersion(
          (shadow.getVersion() == null || shadow.getVersion() <= 0)
              ? 1L
              : (shadow.getVersion() + 1));
    }
  }

  @AllArgsConstructor
  @Getter
  private class Timestamp {

    private Long timestamp;
  }

  // ==================== 鏂颁紭鍖栨柟娉?====================

  /** 浼樺寲鐨勮澶囧奖瀛愬鐞嗘柟娉?- 鐩存帴璋冪敤浼樺寲绫?*/
  public void doShadow(UPRequest upRequest, IoTDeviceDTO ioTDeviceDTO) {
    if (shadowCacheEnabled) {
      doShadowCache(upRequest, ioTDeviceDTO);
      return;
    }
    doShadowOriginal(upRequest, ioTDeviceDTO);
  }

  /** 鏂板锛氫粎缂撳瓨涓庢爣璁板埛鐩樼殑褰卞瓙澶勭悊锛屼笉鏀瑰姩鍘熸湁 doShadowOriginal */
  public void doShadowCache(UPRequest upRequest, IoTDeviceDTO ioTDeviceDTO) {
    if (!shadowCacheEnabled) {
      // 鍥為€€鍒板師濮嬮€昏緫
      doShadowOriginal(upRequest, ioTDeviceDTO);
      return;
    }
    String iotId = ioTDeviceDTO.getIotId();
    Shadow shadow = readShadowFromCache(iotId);
    if (shadow == null) {
      // fallback DB
      IoTDeviceShadow fromDb =
          ioTDeviceShadowMapper.selectOne(IoTDeviceShadow.builder().iotId(iotId).build());
      if (fromDb != null && StrUtil.isNotBlank(fromDb.getMetadata())) {
        shadow = JSONUtil.toBean(fromDb.getMetadata(), Shadow.class);
      } else {
        shadow = Shadow.builder().timestamp(DateUtil.currentSeconds()).version(1L).build();
      }
    }
    // 鍚堝苟鏈熸湜/涓婃姤骞惰嚜澧炵増鏈?    doDesired(shadow, ioTDeviceDTO, upRequest);
    // 鍐欑紦瀛?    writeShadowToCache(iotId, shadow);
    // 鏍囪鍒风洏
    markShadowDirtyForFlush(iotId);
    // 娓呴櫎鐩稿叧涓氬姟缂撳瓨
    //    iotCacheRemoveService.removeDevInstanceBOCache();
  }

  /** 妫€鏌ョ増鏈彿鏄惁瓒呰繃闃堝€硷紝闇€瑕佸己鍒跺埛鐩?*/
  private boolean checkVersionThreshold(String iotId) {
    try {
      String cacheJson = stringRedisTemplate.opsForValue().get(buildShadowKey(iotId));
      if (StrUtil.isBlank(cacheJson)) {
        return false;
      }

      JSONObject shadow = JSONUtil.parseObj(cacheJson);
      Long currentVersion = shadow.getLong("version", 1L);

      IoTDeviceShadow dbShadow =
          ioTDeviceShadowMapper.selectOne(IoTDeviceShadow.builder().iotId(iotId).build());
      if (dbShadow != null && StrUtil.isNotBlank(dbShadow.getMetadata())) {
        // 鏁版嵁搴撹褰曞瓨鍦細姝ｅ父姣旇緝
        JSONObject dbShadowObj = JSONUtil.parseObj(dbShadow.getMetadata());
        Long dbVersion = dbShadowObj.getLong("version", 1L);

        return currentVersion != null
            && dbVersion != null
            && (currentVersion - dbVersion) >= VERSION_THRESHOLD;
      } else {
        // 鏁版嵁搴撹褰曚笉瀛樺湪锛氱珛鍗宠Е鍙戝埛鐩橈紙鍒涘缓璁板綍锛?        log.debug(
            "[ShadowFlush] 鏁版嵁搴撹褰曚笉瀛樺湪锛岀珛鍗冲埛鐩? iotId={}, currentVersion={}", iotId, currentVersion);
        return true;
      }
    } catch (Exception e) {
      log.warn("[ShadowFlush] 鐗堟湰鍙锋鏌ュけ璐? iotId={}, error={}", iotId, e.getMessage());
    }
    return false;
  }
}

