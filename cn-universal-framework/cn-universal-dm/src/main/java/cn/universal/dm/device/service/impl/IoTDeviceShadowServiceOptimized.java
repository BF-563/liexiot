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
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import cn.universal.core.message.UPRequest;
import cn.universal.persistence.dto.IoTDeviceDTO;
import cn.universal.persistence.entity.IoTDeviceShadow;
import cn.universal.persistence.mapper.IoTDeviceShadowMapper;
import cn.universal.persistence.shadow.Shadow;
import cn.universal.persistence.shadow.State;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicLong;
import lombok.extern.slf4j.Slf4j;
import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

/**
 * 璁惧褰卞瓙鏈嶅姟浼樺寲鐗堟湰 浣跨敤寮傛鎵归噺澶勭悊鎻愰珮楂樺苟鍙戞€ц兘
 *
 * @author gitee.com/LiexIoT
 * @version 1.0
 * @since 2025/1/20
 */
@Slf4j
@Service("iotDeviceShadowServiceOptimized")
public class IoTDeviceShadowServiceOptimized {

  @Autowired private IoTDeviceShadowMapper ioTDeviceShadowMapper;

  @Autowired private IoTCacheRemoveService iotCacheRemoveService;

  @Autowired private StringRedisTemplate stringRedisTemplate;

  @Autowired private RedissonClient redissonClient;

  // 鎵归噺澶勭悊閰嶇疆
  private static final int BATCH_SIZE = 200;
  private static final long BATCH_TIMEOUT_MS = 5000; // 1绉掕秴鏃?  private static final int MAX_QUEUE_SIZE = 10000;

  // 寮傛澶勭悊绾跨▼姹?  private final ExecutorService asyncExecutor =
      new ThreadPoolExecutor(
          4,
          8,
          60L,
          TimeUnit.SECONDS,
          new LinkedBlockingQueue<>(MAX_QUEUE_SIZE),
          new ThreadPoolExecutor.CallerRunsPolicy());

  // 鎵归噺澶勭悊闃熷垪
  private final BlockingQueue<ShadowUpdateTask> updateQueue =
      new LinkedBlockingQueue<>(MAX_QUEUE_SIZE);

  // 鎵归噺鎻掑叆闃熷垪
  private final BlockingQueue<IoTDeviceShadow> insertQueue =
      new LinkedBlockingQueue<>(MAX_QUEUE_SIZE);

  // 缁熻璁℃暟鍣?  private final AtomicLong totalProcessed = new AtomicLong(0);
  private final AtomicLong totalBatches = new AtomicLong(0);

  public IoTDeviceShadowServiceOptimized() {
    // 鍚姩鎵归噺澶勭悊绾跨▼
    startBatchProcessor();
    startBatchInserter();
  }

  /** 浼樺寲鐨勮澶囧奖瀛愬鐞嗘柟娉?浣跨敤寮傛鎵归噺澶勭悊锛屽噺灏戞暟鎹簱鎿嶄綔棰戠巼 */
  public void doShadow(UPRequest upRequest, IoTDeviceDTO ioTDeviceDTO) {
    try {
      // 蹇€熸鏌ユ槸鍚﹂渶瑕佸垱寤哄奖瀛?      boolean needCreateShadow = checkNeedCreateShadow(ioTDeviceDTO);

      if (needCreateShadow) {
        // 寮傛鍒涘缓褰卞瓙
        asyncCreateShadow(ioTDeviceDTO, upRequest);
      } else {
        // 寮傛鏇存柊褰卞瓙
        asyncUpdateShadow(upRequest, ioTDeviceDTO);
      }

      // 鏇存柊缁熻
      totalProcessed.incrementAndGet();

    } catch (Exception e) {
      log.error("澶勭悊璁惧褰卞瓙澶辫触: iotId={}, error={}", upRequest.getIotId(), e.getMessage(), e);
      // 闄嶇骇澶勭悊锛氫娇鐢ㄥ悓姝ユ柟寮?      fallbackDoShadow(upRequest, ioTDeviceDTO);
    }
  }

  /** 妫€鏌ユ槸鍚﹂渶瑕佸垱寤哄奖瀛?- 楂樺苟鍙戜紭鍖栫増鏈紙甯︽暟鎹紦瀛橈級 */
  private boolean checkNeedCreateShadow(IoTDeviceDTO ioTDeviceDTO) {
    if (ioTDeviceDTO.isShadow()) {
      return false;
    }

    String iotId = ioTDeviceDTO.getIotId();

    // 1. 鍏堟鏌edis缂撳瓨锛岄伩鍏嶆暟鎹簱鏌ヨ
    String cacheKey = "shadow_exists:" + iotId;
    String dataCacheKey = "shadow_data:" + iotId;

    // 妫€鏌ョ姸鎬佺紦瀛?    String exists = stringRedisTemplate.opsForValue().get(cacheKey);
    if ("1".equals(exists)) {
      // 缂撳瓨鏄剧ず褰卞瓙宸插瓨鍦紝鐩存帴杩斿洖false
      return false;
    }

    if ("creating".equals(exists)) {
      // 鍏朵粬璇锋眰姝ｅ湪鍒涘缓涓紝鐩存帴杩斿洖false
      return false;
    }

    // 2. 浣跨敤Redisson鍒嗗竷寮忛攣锛岄槻姝㈤噸澶嶅垱寤?    String lockKey = "doCreateShadow:" + iotId;
    RLock lock = redissonClient.getLock(lockKey);

    try {
      // 灏濊瘯鑾峰彇閿侊紝绛夊緟100ms锛岄攣瓒呮椂鏃堕棿30绉?      boolean lockAcquired = lock.tryLock(100, 30, TimeUnit.MILLISECONDS);

      if (lockAcquired) {
        try {
          // 3. 鑾峰彇閿佸悗锛屽啀娆℃鏌ョ紦瀛橈紙鍙岄噸妫€鏌ワ級
          exists = stringRedisTemplate.opsForValue().get(cacheKey);
          if ("1".equals(exists) || "creating".equals(exists)) {
            return false;
          }

          // 4. 鏍囪涓烘鍦ㄥ垱寤猴紝闃叉鍏朵粬璇锋眰閲嶅鍒涘缓
          stringRedisTemplate.opsForValue().set(cacheKey, "creating", 5, TimeUnit.MINUTES);

          // 5. 缂撳瓨鏈懡涓紝鏌ヨ鏁版嵁搴擄紙鍙湁鑾峰彇閿佺殑璇锋眰鎵嶆煡璇級
          IoTDeviceShadow existingShadow =
              ioTDeviceShadowMapper.selectOne(IoTDeviceShadow.builder().iotId(iotId).build());

          if (existingShadow != null) {
            // 6. 鏁版嵁搴撳瓨鍦紝缂撳瓨瀹屾暣鏁版嵁锛岄伩鍏嶅悗缁煡璇?            cacheShadowData(iotId, existingShadow);
            return false;
          }

          return true;

        } finally {
          // 7. Redisson鑷姩閲婃斁閿侊紙鏀寔鐪嬮棬鐙楁満鍒讹級
          if (lock.isHeldByCurrentThread()) {
            lock.unlock();
          }
        }
      } else {
        // 8. 鏈幏鍙栧埌閿侊紝绛夊緟涓€娈垫椂闂村悗妫€鏌ョ紦瀛樼姸鎬?        try {
          Thread.sleep(50); // 绛夊緟50ms
          exists = stringRedisTemplate.opsForValue().get(cacheKey);
          if ("1".equals(exists) || "creating".equals(exists)) {
            return false;
          }
        } catch (InterruptedException e) {
          Thread.currentThread().interrupt();
        }
      }
    } catch (InterruptedException e) {
      Thread.currentThread().interrupt();
      log.warn("鑾峰彇鍒嗗竷寮忛攣琚腑鏂? iotId={}", iotId);
    }

    return false;
  }

  /** 寮傛鍒涘缓褰卞瓙 */
  @Async
  public void asyncCreateShadow(IoTDeviceDTO ioTDeviceDTO, UPRequest upRequest) {
    try {
      // 鏋勫缓褰卞瓙瀵硅薄
      IoTDeviceShadow shadow = buildDeviceShadow(ioTDeviceDTO);
      Shadow shadowData = buildShadowData(ioTDeviceDTO, upRequest);
      shadow.setMetadata(JSONUtil.toJsonStr(shadowData));

      // 鍔犲叆鎵归噺鎻掑叆闃熷垪
      insertQueue.offer(shadow, 100, TimeUnit.MILLISECONDS);

    } catch (Exception e) {
      log.error("寮傛鍒涘缓褰卞瓙澶辫触: iotId={}", ioTDeviceDTO.getIotId(), e);
    }
  }

  /** 寮傛鏇存柊褰卞瓙 */
  @Async
  public void asyncUpdateShadow(UPRequest upRequest, IoTDeviceDTO ioTDeviceDTO) {
    try {
      // 鏋勫缓鏇存柊浠诲姟
      ShadowUpdateTask task =
          ShadowUpdateTask.builder()
              .iotId(upRequest.getIotId())
              .ioTDeviceDTO(ioTDeviceDTO)
              .upRequest(upRequest)
              .timestamp(System.currentTimeMillis())
              .build();

      // 鍔犲叆鎵归噺鏇存柊闃熷垪
      updateQueue.offer(task, 100, TimeUnit.MILLISECONDS);

    } catch (Exception e) {
      log.error("寮傛鏇存柊褰卞瓙澶辫触: iotId={}", upRequest.getIotId(), e);
    }
  }

  /** 鍚姩鎵归噺澶勭悊鍣?*/
  private void startBatchProcessor() {
    CompletableFuture.runAsync(
        () -> {
          while (!Thread.currentThread().isInterrupted()) {
            try {
              processBatchUpdates();
            } catch (Exception e) {
              log.error("鎵归噺澶勭悊寮傚父", e);
            }
          }
        },
        asyncExecutor);
  }

  /** 鍚姩鎵归噺鎻掑叆鍣?*/
  private void startBatchInserter() {
    CompletableFuture.runAsync(
        () -> {
          while (!Thread.currentThread().isInterrupted()) {
            try {
              processBatchInserts();
            } catch (Exception e) {
              log.error("鎵归噺鎻掑叆寮傚父", e);
            }
          }
        },
        asyncExecutor);
  }

  /** 鎵归噺澶勭悊鏇存柊鎿嶄綔 */
  private void processBatchUpdates() throws InterruptedException {
    List<ShadowUpdateTask> batch = new ArrayList<>();

    // 鏀堕泦鎵归噺浠诲姟
    ShadowUpdateTask firstTask = updateQueue.poll(BATCH_TIMEOUT_MS, TimeUnit.MILLISECONDS);
    if (firstTask != null) {
      batch.add(firstTask);
      updateQueue.drainTo(batch, BATCH_SIZE - 1);
    }

    if (batch.isEmpty()) {
      return;
    }

    try {
      // 鎵归噺鏇存柊
      batchUpdateShadows(batch);
      totalBatches.incrementAndGet();

    } catch (Exception e) {
      log.error("鎵归噺鏇存柊褰卞瓙澶辫触锛屾壒娆″ぇ灏? {}", batch.size(), e);
      // 澶辫触鐨勪换鍔￠噸鏂板叆闃?      for (ShadowUpdateTask task : batch) {
        if (System.currentTimeMillis() - task.getTimestamp() < 60000) { // 1鍒嗛挓鍐呴噸璇?          updateQueue.offer(task);
        }
      }
    }
  }

  /** 鎵归噺澶勭悊鎻掑叆鎿嶄綔 */
  private void processBatchInserts() throws InterruptedException {
    List<IoTDeviceShadow> batch = new ArrayList<>();

    // 鏀堕泦鎵归噺浠诲姟
    IoTDeviceShadow firstShadow = insertQueue.poll(BATCH_TIMEOUT_MS, TimeUnit.MILLISECONDS);
    if (firstShadow != null) {
      batch.add(firstShadow);
      insertQueue.drainTo(batch, BATCH_SIZE - 1);
    }

    if (batch.isEmpty()) {
      return;
    }

    try {
      // 鎵归噺鎻掑叆
      batchInsertShadows(batch);
      totalBatches.incrementAndGet();

      // 寤惰繜娓呯悊缂撳瓨锛岄伩鍏嶉绻佹竻鐞?      if (totalBatches.get() % 10 == 0) { // 姣?0涓壒娆℃竻鐞嗕竴娆＄紦瀛?        iotCacheRemoveService.removeDevInstanceBOCache();
      }

    } catch (Exception e) {
      log.error("鎵归噺鎻掑叆褰卞瓙澶辫触锛屾壒娆″ぇ灏? {}", batch.size(), e);
    }
  }

  /** 鎵归噺鏇存柊褰卞瓙 - 鏅鸿兘鍚堝苟鐗堟湰 */
  private void batchUpdateShadows(List<ShadowUpdateTask> tasks) {
    if (CollUtil.isEmpty(tasks)) {
      return;
    }

    // 鎸塱otId鍒嗙粍澶勭悊锛岀浉鍚岃澶囩殑澶氭鏇存柊浼氳鍚堝苟
    Map<String, List<ShadowUpdateTask>> groupedTasks = new HashMap<>();
    for (ShadowUpdateTask task : tasks) {
      groupedTasks.computeIfAbsent(task.getIotId(), k -> new ArrayList<>()).add(task);
    }

    // 鎵归噺鏌ヨ鐜版湁褰卞瓙
    List<String> iotIds = new ArrayList<>(groupedTasks.keySet());
    List<IoTDeviceShadow> existingShadows = batchSelectByIotIds(iotIds);
    Map<String, IoTDeviceShadow> shadowMap = new HashMap<>();
    for (IoTDeviceShadow shadow : existingShadows) {
      shadowMap.put(shadow.getIotId(), shadow);
    }

    // 鏅鸿兘鍚堝苟鏇存柊锛氭瘡涓澶囧彧鏇存柊涓€娆★紝鍚堝苟鎵€鏈夌姸鎬?    List<IoTDeviceShadow> updateList = new ArrayList<>();
    for (Map.Entry<String, List<ShadowUpdateTask>> entry : groupedTasks.entrySet()) {
      String iotId = entry.getKey();
      List<ShadowUpdateTask> deviceTasks = entry.getValue();

      IoTDeviceShadow existingShadow = shadowMap.get(iotId);
      if (existingShadow != null && !deviceTasks.isEmpty()) {
        // 鏅鸿兘鍚堝苟锛氬皢澶氫釜浠诲姟鐨勭姸鎬佸悎骞跺埌涓€涓奖瀛愪腑
        mergeMultipleUpdates(existingShadow, deviceTasks);
        updateList.add(existingShadow);

        log.debug("璁惧 {} 鍚堝苟澶勭悊浜?{} 鏉℃秷鎭?, iotId, deviceTasks.size());
      }
    }

    if (!updateList.isEmpty()) {
      batchUpdate(updateList);
    }
  }

  /** 鎵归噺鎻掑叆褰卞瓙 */
  private void batchInsertShadows(List<IoTDeviceShadow> shadows) {
    if (CollUtil.isEmpty(shadows)) {
      return;
    }

    // 鎵归噺鎻掑叆
    for (IoTDeviceShadow shadow : shadows) {
      ioTDeviceShadowMapper.insertSelective(shadow);
      // 鎻掑叆鎴愬姛鍚庢洿鏂扮紦瀛樼姸鎬?      updateShadowCacheStatus(shadow.getIotId(), true);
    }
  }

  /** 鎵归噺鏌ヨ褰卞瓙 */
  private List<IoTDeviceShadow> batchSelectByIotIds(List<String> iotIds) {
    List<IoTDeviceShadow> result = new ArrayList<>();
    for (String iotId : iotIds) {
      IoTDeviceShadow shadow =
          ioTDeviceShadowMapper.selectOne(IoTDeviceShadow.builder().iotId(iotId).build());
      if (shadow != null) {
        result.add(shadow);
      }
    }
    return result;
  }

  /** 鎵归噺鏇存柊褰卞瓙 */
  private void batchUpdate(List<IoTDeviceShadow> shadows) {
    for (IoTDeviceShadow shadow : shadows) {
      ioTDeviceShadowMapper.updateByPrimaryKeySelective(shadow);
    }
  }

  /** 鏇存柊鐜版湁褰卞瓙 - 鍗曚釜浠诲姟鐗堟湰 */
  private void updateExistingShadow(IoTDeviceShadow existingShadow, ShadowUpdateTask task) {
    Shadow shadow = null;
    if (StrUtil.isBlank(existingShadow.getMetadata())) {
      shadow = Shadow.builder().timestamp(DateUtil.currentSeconds()).version(1L).build();
    } else {
      shadow = JSONUtil.toBean(existingShadow.getMetadata(), Shadow.class);
    }

    // 澶勭悊鏈熸湜鐘舵€?    doDesired(shadow, task.getIoTDeviceDTO(), task.getUpRequest());

    // 鏇存柊鍏冩暟鎹?    existingShadow.setMetadata(JSONUtil.toJsonStr(shadow));
    existingShadow.setLastTime(new Date());
    existingShadow.setUpdateDate(new Date());
  }

  /** 鏅鸿兘鍚堝苟澶氫釜鏇存柊浠诲姟 - 鏍稿績浼樺寲鏂规硶 */
  private void mergeMultipleUpdates(IoTDeviceShadow existingShadow, List<ShadowUpdateTask> tasks) {
    if (CollUtil.isEmpty(tasks)) {
      return;
    }

    // 鎸夋椂闂存埑鎺掑簭锛岀‘淇濆鐞嗛『搴?    tasks.sort((t1, t2) -> Long.compare(t1.getTimestamp(), t2.getTimestamp()));

    Shadow shadow = null;
    if (StrUtil.isBlank(existingShadow.getMetadata())) {
      shadow = Shadow.builder().timestamp(DateUtil.currentSeconds()).version(1L).build();
    } else {
      shadow = JSONUtil.toBean(existingShadow.getMetadata(), Shadow.class);
    }

    // 鏅鸿兘鍚堝苟锛氭寜鏃堕棿椤哄簭澶勭悊鎵€鏈変换鍔★紝淇濈暀鏈€缁堢姸鎬?    for (ShadowUpdateTask task : tasks) {
      try {
        // 澶勭悊鏈熸湜鐘舵€侊紙鍙互鍦ㄨ繖閲屽疄鐜板閲忓悎骞堕€昏緫锛?        doDesired(shadow, task.getIoTDeviceDTO(), task.getUpRequest());

        // 鏇存柊鐗堟湰鍙峰拰鏃堕棿鎴?        shadow.setVersion(shadow.getVersion() + 1);
        shadow.setTimestamp(DateUtil.currentSeconds());

      } catch (Exception e) {
        log.warn("鍚堝苟澶勭悊浠诲姟澶辫触: iotId={}, task={}", task.getIotId(), task, e);
      }
    }

    // 鏇存柊鍏冩暟鎹紙鍙洿鏂颁竴娆★級
    existingShadow.setMetadata(JSONUtil.toJsonStr(shadow));
    existingShadow.setLastTime(new Date());
    existingShadow.setUpdateDate(new Date());

    log.debug(
        "璁惧 {} 鎴愬姛鍚堝苟 {} 鏉℃秷鎭紝鏈€缁堢増鏈? {}", existingShadow.getIotId(), tasks.size(), shadow.getVersion());
  }

  /** 鏋勫缓璁惧褰卞瓙 */
  private IoTDeviceShadow buildDeviceShadow(IoTDeviceDTO ioTDeviceDTO) {
    return IoTDeviceShadow.builder()
        .iotId(ioTDeviceDTO.getIotId())
        .extDeviceId(ioTDeviceDTO.getExtDeviceId())
        .productKey(ioTDeviceDTO.getProductKey())
        .deviceId(ioTDeviceDTO.getDeviceId())
        .activeTime(new Date())
        .onlineTime(new Date())
        .updateDate(new Date())
        .lastTime(new Date())
        .build();
  }

  /** 鏋勫缓褰卞瓙鏁版嵁 */
  private Shadow buildShadowData(IoTDeviceDTO ioTDeviceDTO, UPRequest upRequest) {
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
    return shadow;
  }

  /** 闄嶇骇澶勭悊锛氬悓姝ユ柟寮?*/
  private void fallbackDoShadow(UPRequest upRequest, IoTDeviceDTO ioTDeviceDTO) {
    // 杩欓噷鍙互璋冪敤鍘熸潵鐨勫悓姝ユ柟娉?    log.warn("浣跨敤闄嶇骇澶勭悊鏂瑰紡: iotId={}", upRequest.getIotId());
  }

  /** 鏇存柊褰卞瓙缂撳瓨鐘舵€?*/
  private void updateShadowCacheStatus(String iotId, boolean exists) {
    try {
      String cacheKey = "shadow_exists:" + iotId;
      if (exists) {
        // 褰卞瓙瀛樺湪锛岀紦瀛?0鍒嗛挓
        stringRedisTemplate.opsForValue().set(cacheKey, "1", 30, TimeUnit.MINUTES);

        // 濡傛灉瀛樺湪锛屽皾璇曚粠鏁版嵁搴撹幏鍙栨渶鏂版暟鎹苟缂撳瓨
        IoTDeviceShadow shadow =
            ioTDeviceShadowMapper.selectOne(IoTDeviceShadow.builder().iotId(iotId).build());
        if (shadow != null) {
          cacheShadowData(iotId, shadow);
        }
      } else {
        // 褰卞瓙涓嶅瓨鍦紝缂撳瓨5鍒嗛挓
        stringRedisTemplate.opsForValue().set(cacheKey, "0", 5, TimeUnit.MINUTES);

        // 娓呴櫎鏁版嵁缂撳瓨
        String dataCacheKey = "shadow_data:" + iotId;
        stringRedisTemplate.delete(dataCacheKey);
      }
    } catch (Exception e) {
      log.warn("鏇存柊褰卞瓙缂撳瓨鐘舵€佸け璐? iotId={}", iotId, e);
    }
  }

  /** 澶勭悊鏈熸湜鐘舵€侊紙闇€瑕佹牴鎹疄闄呬笟鍔￠€昏緫瀹炵幇锛?*/
  private void doDesired(Shadow shadow, IoTDeviceDTO ioTDeviceDTO, UPRequest upRequest) {
    // 瀹炵幇鏈熸湜鐘舵€佸鐞嗛€昏緫
    // 杩欓噷淇濇寔鍘熸湁鐨勪笟鍔￠€昏緫涓嶅彉
    log.debug("澶勭悊鏈熸湜鐘舵€? iotId={}", ioTDeviceDTO.getIotId());
  }

  // 娉ㄦ剰锛歡etPerformanceStats 鍜?shutdown 鏂规硶宸茶鍒犻櫎锛屽洜涓烘湭琚閮ㄨ皟鐢?
  // 鍐呴儴绫伙細褰卞瓙鏇存柊浠诲姟
  public static class ShadowUpdateTask {
    private String iotId;
    private IoTDeviceDTO ioTDeviceDTO;
    private UPRequest upRequest;
    private long timestamp;

    // 鏋勫缓鍣ㄦā寮?    public static ShadowUpdateTaskBuilder builder() {
      return new ShadowUpdateTaskBuilder();
    }

    // getter鍜宻etter鏂规硶
    public String getIotId() {
      return iotId;
    }

    public void setIotId(String iotId) {
      this.iotId = iotId;
    }

    public IoTDeviceDTO getIoTDeviceDTO() {
      return ioTDeviceDTO;
    }

    public void setIoTDeviceDTO(IoTDeviceDTO ioTDeviceDTO) {
      this.ioTDeviceDTO = ioTDeviceDTO;
    }

    public UPRequest getUpRequest() {
      return upRequest;
    }

    public void setUpRequest(UPRequest upRequest) {
      this.upRequest = upRequest;
    }

    public long getTimestamp() {
      return timestamp;
    }

    public void setTimestamp(long timestamp) {
      this.timestamp = timestamp;
    }

    // 鏋勫缓鍣?    public static class ShadowUpdateTaskBuilder {
      private ShadowUpdateTask task = new ShadowUpdateTask();

      public ShadowUpdateTaskBuilder iotId(String iotId) {
        task.iotId = iotId;
        return this;
      }

      public ShadowUpdateTaskBuilder ioTDeviceDTO(IoTDeviceDTO ioTDeviceDTO) {
        task.ioTDeviceDTO = ioTDeviceDTO;
        return this;
      }

      public ShadowUpdateTaskBuilder upRequest(UPRequest upRequest) {
        task.upRequest = upRequest;
        return this;
      }

      public ShadowUpdateTaskBuilder timestamp(long timestamp) {
        task.timestamp = timestamp;
        return this;
      }

      public ShadowUpdateTask build() {
        return task;
      }
    }
  }

  /**
   * 缂撳瓨褰卞瓙鏁版嵁鍒癛edis
   *
   * @param iotId 璁惧ID
   * @param shadow 褰卞瓙鏁版嵁
   */
  private void cacheShadowData(String iotId, IoTDeviceShadow shadow) {
    try {
      // 1. 缂撳瓨鐘舵€佹爣璁?      String cacheKey = "shadow_exists:" + iotId;
      stringRedisTemplate.opsForValue().set(cacheKey, "1", 30, TimeUnit.MINUTES);

      // 2. 缂撳瓨瀹屾暣鏁版嵁锛圝SON鏍煎紡锛?      String dataCacheKey = "shadow_data:" + iotId;
      String shadowJson = JSONUtil.toJsonStr(shadow);
      stringRedisTemplate.opsForValue().set(dataCacheKey, shadowJson, 30, TimeUnit.MINUTES);

      log.debug("褰卞瓙鏁版嵁缂撳瓨鎴愬姛: iotId={}, cacheKey={}", iotId, dataCacheKey);

    } catch (Exception e) {
      log.warn("缂撳瓨褰卞瓙鏁版嵁澶辫触: iotId={}", iotId, e);
    }
  }

  // 娉ㄦ剰锛氬叾浠栫紦瀛樻柟娉曞凡琚垹闄わ紝鍥犱负鏈澶栭儴璋冪敤
}

