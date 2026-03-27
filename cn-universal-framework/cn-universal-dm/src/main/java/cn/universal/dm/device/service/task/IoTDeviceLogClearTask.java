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

package cn.universal.dm.device.service.task;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.date.DateField;
import cn.hutool.core.date.DateTime;
import cn.hutool.core.date.DateUtil;
import cn.universal.common.constant.IoTConstant;
import cn.universal.dm.device.service.impl.IoTDeviceService;
import cn.universal.dm.device.service.impl.IoTProductDeviceService;
import cn.universal.persistence.base.IoTDeviceLifeCycle;
import cn.universal.persistence.dto.IoTDeviceLogMaxStorageTime;
import cn.universal.persistence.mapper.IoTDeviceLogMapper;
import cn.universal.persistence.mapper.IoTDeviceLogMetadataMapper;
import cn.universal.persistence.mapper.IoTDeviceMapper;
import jakarta.annotation.Resource;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.TimeUnit;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/**
 * 鏃ュ織娓呴櫎浠诲姟
 *
 * @author gitee.com/LiexIoT
 * @version 1.0
 * @since 2023/2/15
 */
@Component
@Slf4j
public class IoTDeviceLogClearTask {

  private final String KEY = "job:devLogClear";

  @Value("${shard.log.table.number:1}")
  private int logTableNumber;

  @Resource private StringRedisTemplate stringRedisTemplate;

  @Resource private IoTProductDeviceService iotProductDeviceService;

  @Resource private IoTDeviceMapper ioTDeviceMapper;

  @Resource(name = "ioTDeviceActionAfterService")
  private IoTDeviceLifeCycle ioTDeviceLifeCycle;

  @Resource private IoTDeviceService iotDeviceService;

  @Resource private IoTDeviceLogMapper ioTDeviceLogMapper;

  @Resource private IoTDeviceLogMetadataMapper ioTDeviceLogMetadataMapper;

  /** 鍔犺浇绗笁鏂瑰钩鍙扮殑鐢熷懡鍛ㄦ湡鏀寔鎯呭喌 */
  private Map<String, Set<String>> lifecycleSupportedConfig = new HashMap<>();

  @Scheduled(cron = "0 10 1 * *  ? ")
  public void doLogDelWithOutCondition() {
    Long t1 = System.currentTimeMillis();

    try {
      // 鍒嗗竷寮忛攣,鍙墽琛?娆★紝蹇呴』璁剧疆澶辨晥鏃堕棿
      boolean flag = stringRedisTemplate.opsForValue().setIfAbsent(KEY, "0", 5, TimeUnit.MINUTES);
      if (!flag) {
        return;
      }
      log.info("寮€濮嬫墽琛屾棩蹇楁竻闄ゆ壂鎻?);

      int days = IoTConstant.DEFAULT_LOG_MAX_STORAGE_TIME;
      // 璁＄畻鍑鸿秴杩囪繃鏈熺殑unix鏃堕棿鎴?      DateTime offsetDay = DateUtil.offset(new Date(), DateField.DAY_OF_YEAR, -days);
      Long time = offsetDay.getTime() / 1000L;
      // 姝ゅtablesIndex=-1 鏄洜涓鸿〃鍚嶉棶棰?      for (int tablesIndex = -1; tablesIndex < logTableNumber; tablesIndex++) {
        // 寮€濮嬪垹闄ot_device_log琛?        Long id = ioTDeviceLogMapper.queryLogIdByTime(tablesIndex, time);
        int total = 0;
        if (id != null && id > 0L) {
          int count;
          do {
            count = ioTDeviceLogMapper.deleteLogById(tablesIndex, id);
            total += count;
          } while (count != 0);
          log.info("iot_device_log 浠诲姟娓呴櫎,琛╥ndex={},鏉℃暟={},鑺傜偣鏃堕棿={}", tablesIndex, total, offsetDay);
        }
        // 寮€濮嬪垹闄?iot_device_log_metadata 琛?        Long metaId = ioTDeviceLogMetadataMapper.queryLogMetaIdByTime(tablesIndex, time);
        int totalMeta = 0;
        if (metaId != null && metaId > 0L) {
          int metaCount;
          do {
            metaCount = ioTDeviceLogMetadataMapper.deleteLogMetaById(tablesIndex, metaId);
            totalMeta += metaCount;
          } while (metaCount != 0);
          log.info(
              "iot_device_log_metadata 浠诲姟娓呴櫎,琛╥ndex={},鏉℃暟={},鑺傜偣鏃堕棿={}",
              tablesIndex,
              totalMeta,
              offsetDay);
        }
      }
    } catch (Exception e) {
      log.error("鏃ュ織娓呴櫎浠诲姟鎵ц寮傚父={}", e);
    }
    Long t2 = System.currentTimeMillis();

    log.info("缁撴潫鎵ц鏃ュ織娓呴櫎鎵弿,鑰楁椂={}", (t2 - t1) / 1000L);
  }

  /** 鏆傛椂鍋滅敤 */
  //  @Scheduled(cron = "0 30 2 * *  ? ")
  public void doLogDel() {
    try {
      // 鍒嗗竷寮忛攣,鍙墽琛?娆★紝蹇呴』璁剧疆澶辨晥鏃堕棿
      boolean flag = stringRedisTemplate.opsForValue().setIfAbsent(KEY, "0", 5, TimeUnit.MINUTES);
      if (!flag) {
        return;
      }
      log.info("寮€濮嬫墽琛屾棩蹇楁竻闄ゆ壂鎻?);
      // 鏌ヨ鎵€鏈変骇鍝佺殑鍒楄〃
      List<IoTDeviceLogMaxStorageTime> logMaxStorageList =
          iotProductDeviceService.getProductLogMaxStorage();
      if (CollectionUtil.isNotEmpty(logMaxStorageList)) {
        // 寮€濮嬫寜鐓т笉鍚屼骇鍝?        for (IoTDeviceLogMaxStorageTime s : logMaxStorageList) {
          String productKey = s.getProductKey();
          int days = s.getDays();
          // 璁＄畻鍑鸿秴杩囪繃鏈熺殑unix鏃堕棿鎴?          DateTime offsetDay = DateUtil.offset(new Date(), DateField.DAY_OF_YEAR, -days);
          Long time = offsetDay.getTime() / 1000L;
          // 姝ゅtablesIndex=-1 鏄洜涓鸿〃鍚嶉棶棰?          for (int tablesIndex = -1; tablesIndex < logTableNumber; tablesIndex++) {
            // 寮€濮嬪垹闄ot_device_log琛?            Long id =
                ioTDeviceLogMapper.queryLogIdByProductKeyAndTime(tablesIndex, productKey, time);
            if (id != null && id > 0L) {
              int count = ioTDeviceLogMapper.deleteLogByTask(tablesIndex, productKey, id);
              log.info(
                  "iot_device_log 浠诲姟娓呴櫎,琛╥ndex={},productKey={},鏉℃暟={},鑺傜偣鏃堕棿={}",
                  tablesIndex,
                  productKey,
                  count,
                  offsetDay);
            }
            // 寮€濮嬪垹闄?iot_device_log_metadata 琛?            Long metaId =
                ioTDeviceLogMetadataMapper.queryLogMetaIdByProductKeyAndTime(
                    tablesIndex, productKey, time);
            if (metaId != null && metaId > 0L) {
              int metaCount =
                  ioTDeviceLogMetadataMapper.deleteLogMetaByTask(tablesIndex, productKey, metaId);
              log.info(
                  "iot_device_log_metadata 浠诲姟娓呴櫎,琛╥ndex={},productKey={},鏉℃暟={},鑺傜偣鏃堕棿={}",
                  tablesIndex,
                  productKey,
                  metaCount,
                  offsetDay);
            }
          }
        }
      }
    } catch (Exception e) {
      log.error("鏃ュ織娓呴櫎浠诲姟鎵ц寮傚父={}", e);
    }
    log.info("缁撴潫鎵ц鏃ュ織娓呴櫎鎵弿");
  }
}

