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
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import cn.universal.common.constant.IoTConstant.DevLifeCycle;
import cn.universal.dm.device.service.impl.IoTProductDeviceService;
import cn.universal.persistence.base.IoTDeviceLifeCycle;
import cn.universal.persistence.dto.IoTDeviceOfflineThesholdBO;
import cn.universal.persistence.mapper.IoTDeviceMapper;
import jakarta.annotation.Resource;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/**
 * 绂荤嚎瀹氬埗浠诲姟
 *
 * @author gitee.com/LiexIoT
 * @version 1.0
 * @since 2023/2/9
 */
@Component
@Slf4j
public class IoTDeviceOffOnlineTask {

  /** 绂荤嚎瀹氬埗浠诲姟redis-key */
  private final String KEY = "job:Offline:task:";

  @Resource private StringRedisTemplate stringRedisTemplate;

  @Resource private IoTProductDeviceService iotProductDeviceService;

  @Resource private IoTDeviceMapper ioTDeviceMapper;

  @Resource(name = "ioTDeviceActionAfterService")
  private IoTDeviceLifeCycle ioTDeviceLifeCycle;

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

  /** 鏍￠獙鍏朵粬骞冲彴鏄惁鏀寔璁惧涓婄嚎绂荤嚎鐨勭敓鍛藉懆鏈?*/
  public boolean thirdSupport(String platform, DevLifeCycle devLifeCycle) {
    if (lifecycleSupportedConfig.containsKey(platform)) {
      return lifecycleSupportedConfig.get(platform).contains(devLifeCycle.name());
    }
    return false;
  }

  @Scheduled(cron = "0 0/35 * * * ?") // 姣?5鍒嗛挓鎵ц涓€娆?  public void doOfflineTask() {
    try {
      boolean flag = stringRedisTemplate.opsForValue().setIfAbsent(KEY, "0", 5, TimeUnit.MINUTES);
      if (!flag) {
        return;
      }
      log.debug("寮€濮嬫墽琛岃澶囩绾夸换鍔?);
      // 鏌ヨ鎵€鏈変骇鍝佺殑绂荤嚎閰嶇疆椤?      List<IoTDeviceOfflineThesholdBO> productOfflineThresholds =
          iotProductDeviceService.getProductOfflineThresholds();
      if (CollectionUtil.isNotEmpty(productOfflineThresholds)) {
        // 寮€濮嬫寜鐓т笉鍚屼骇鍝?        for (IoTDeviceOfflineThesholdBO s : productOfflineThresholds) {
          if (s == null) {
            log.warn("getOfflineThreshold null s={}", productOfflineThresholds);
            continue;
          }
          long currentSeconds = DateUtil.currentSeconds();
          // 鍗曚綅鍒嗛挓锛岃浆鎹负绉?          long configThresholds = s.getOfflineThreshold() * 60;
          // 宸
          long difference = currentSeconds - configThresholds;
          // 鏈€鍚庝竴娆￠€氫俊鏃堕棿锛坥nline_time锛夋瘮宸杩樺皬锛屽垯绂荤嚎
          List<String> deviceIds =
              ioTDeviceMapper.selectOfflineThresholdIotIds(s.getProductKey(), difference + "");
          if (CollectionUtil.isEmpty(deviceIds)) {
            continue;
          }
          // 绗笁鏂逛笉鏀寔鐢熷懡鍛ㄦ湡鐨勶紝杩涘叆鏂规硶
          if (!thirdSupport(s.getPlatform(), DevLifeCycle.offline)) {
            deviceIds.forEach(
                deviceId -> {
                  // 鎵ц绂荤嚎浜嬩欢
                  log.info(
                      "productKey={} ,deviceId={} ,褰撳墠鏃堕棿={},璁惧畾绂荤嚎鍊?min)={},涓庡綋鍓嶅樊棰?{} 婊¤冻鏉′欢",
                      s.getProductKey(),
                      deviceId,
                      currentSeconds,
                      configThresholds,
                      difference);
                  ioTDeviceLifeCycle.offline(s.getProductKey(), deviceId);
                });
          } else {
            log.info("鏈夌涓夋柟鐨勯厤缃紝productKey={}", s.getProductKey());
          }
        }
      }
    } catch (Exception e) {
      log.error("璁惧鐢熷懡鍛ㄦ湡鎵ц寮傚父={}", e);
    }

    log.debug("缁撴潫鎵ц璁惧绂荤嚎浠诲姟");
  }
}

