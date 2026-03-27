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

package cn.universal.monitor;

import cn.universal.cache.manager.MultiLevelCacheManager;
import cn.universal.cache.statistics.CacheStatistics;
import cn.universal.dm.device.service.push.processor.PushRetryProcessor;
import java.util.Collection;
import java.util.HashMap;
import java.util.Map;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.Cache;
import org.springframework.cache.CacheManager;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 缂撳瓨鐩戞帶鎺у埗鍣?鎻愪緵缂撳瓨鐘舵€佹煡璇€佹竻鐞嗙瓑鍔熻兘
 *
 * @author gitee.com/LiexIoT
 * @version 1.0
 * @since 2025/1/20
 */
@Slf4j
@RestController
@RequestMapping("/monitor/cache")
public class CacheMonitorController {

  private final CacheManager cacheManager;
  private final ThreadMonitor threadMonitor;
  private final PushRetryProcessor pushRetryProcessor;

  public CacheMonitorController(
      CacheManager cacheManager,
      ThreadMonitor threadMonitor,
      PushRetryProcessor pushRetryProcessor) {
    this.cacheManager = cacheManager;
    this.threadMonitor = threadMonitor;
    this.pushRetryProcessor = pushRetryProcessor;
  }

  /** 鑾峰彇缂撳瓨缁熻淇℃伅 */
  @GetMapping("/stats")
  public Map<String, Object> getCacheStats() {
    Map<String, Object> result = new HashMap<>();

    try {
      if (cacheManager instanceof MultiLevelCacheManager) {
        MultiLevelCacheManager mlCacheManager = (MultiLevelCacheManager) cacheManager;
        Map<String, CacheStatistics> stats = mlCacheManager.getCacheStatistics();

        Map<String, Object> cacheStats = new HashMap<>();
        for (Map.Entry<String, CacheStatistics> entry : stats.entrySet()) {
          CacheStatistics stat = entry.getValue();
          Map<String, Object> statMap = new HashMap<>();
          statMap.put("l1Hits", stat.getL1Hits());
          statMap.put("l1Misses", stat.getL1Misses());
          statMap.put("l2Hits", stat.getL2Hits());
          statMap.put("l2Misses", stat.getL2Misses());
          statMap.put("l1HitRate", stat.getL1HitRate());
          statMap.put("l2HitRate", stat.getL2HitRate());
          statMap.put("totalHits", stat.getTotalHits());
          statMap.put("totalMisses", stat.getTotalMisses());
          statMap.put("overallHitRate", stat.getOverallHitRate());
          cacheStats.put(entry.getKey(), statMap);
        }
        result.put("multiLevelCacheStats", cacheStats);
      }

      // 鑾峰彇绾跨▼缁熻
      ThreadMonitor.ThreadStats threadStats = threadMonitor.getThreadStats();
      Map<String, Object> threadInfo = new HashMap<>();
      threadInfo.put("totalThreads", threadStats.getTotalThreads());
      threadInfo.put("daemonThreads", threadStats.getDaemonThreads());
      threadInfo.put("peakThreads", threadStats.getPeakThreads());
      threadInfo.put("hasDeadlock", threadStats.isHasDeadlock());
      result.put("threadStats", threadInfo);

      result.put("success", true);

    } catch (Exception e) {
      log.error("鑾峰彇缂撳瓨缁熻淇℃伅澶辫触", e);
      result.put("success", false);
      result.put("error", e.getMessage());
    }

    return result;
  }

  /** 娓呯悊鎸囧畾缂撳瓨 */
  @PostMapping("/clear/{cacheName}")
  public Map<String, Object> clearCache(@PathVariable String cacheName) {
    Map<String, Object> result = new HashMap<>();

    try {
      Cache cache = cacheManager.getCache(cacheName);
      if (cache != null) {
        cache.clear();
        log.info("缂撳瓨 {} 宸叉竻鐞?, cacheName);
        result.put("success", true);
        result.put("message", "缂撳瓨 " + cacheName + " 宸叉竻鐞?);
      } else {
        result.put("success", false);
        result.put("error", "缂撳瓨 " + cacheName + " 涓嶅瓨鍦?);
      }
    } catch (Exception e) {
      log.error("娓呯悊缂撳瓨 {} 澶辫触", cacheName, e);
      result.put("success", false);
      result.put("error", e.getMessage());
    }

    return result;
  }

  /** 娓呯悊鎵€鏈夌紦瀛?*/
  @PostMapping("/clear-all")
  public Map<String, Object> clearAllCaches() {
    Map<String, Object> result = new HashMap<>();

    try {
      if (cacheManager instanceof MultiLevelCacheManager) {
        MultiLevelCacheManager mlCacheManager = (MultiLevelCacheManager) cacheManager;
        mlCacheManager.clearAll();
        log.info("鎵€鏈夊绾х紦瀛樺凡娓呯悊");
        result.put("success", true);
        result.put("message", "鎵€鏈夊绾х紦瀛樺凡娓呯悊");
      } else {
        // 娓呯悊鎵€鏈夊凡鐭ョ紦瀛?        final Collection<String> cacheNames = cacheManager.getCacheNames();
        for (String cacheName : cacheNames) {
          Cache cache = cacheManager.getCache(cacheName);
          if (cache != null) {
            cache.clear();
          }
        }
        log.info("鎵€鏈夌紦瀛樺凡娓呯悊");
        result.put("success", true);
        result.put("message", "鎵€鏈夌紦瀛樺凡娓呯悊");
      }
    } catch (Exception e) {
      log.error("娓呯悊鎵€鏈夌紦瀛樺け璐?, e);
      result.put("success", false);
      result.put("error", e.getMessage());
    }

    return result;
  }

  /** 鑾峰彇绾跨▼杞偍 */
  @GetMapping("/thread-dump")
  public Map<String, Object> getThreadDump() {
    Map<String, Object> result = new HashMap<>();

    try {
      String threadDump = threadMonitor.getThreadDump();
      result.put("success", true);
      result.put("threadDump", threadDump);
    } catch (Exception e) {
      log.error("鑾峰彇绾跨▼杞偍澶辫触", e);
      result.put("success", false);
      result.put("error", e.getMessage());
    }

    return result;
  }

  /** 妫€鏌ョ郴缁熷仴搴风姸鎬?*/
  @GetMapping("/health")
  public Map<String, Object> getHealthStatus() {
    Map<String, Object> result = new HashMap<>();

    try {
      ThreadMonitor.ThreadStats threadStats = threadMonitor.getThreadStats();

      Map<String, Object> health = new HashMap<>();
      health.put("threadCount", threadStats.getTotalThreads());
      health.put("hasDeadlock", threadStats.isHasDeadlock());
      health.put("status", threadStats.isHasDeadlock() ? "UNHEALTHY" : "HEALTHY");

      // 妫€鏌ョ紦瀛樼鐞嗗櫒鐘舵€?      health.put("cacheManagerType", cacheManager.getClass().getSimpleName());
      health.put("cacheCount", cacheManager.getCacheNames().size());

      result.put("success", true);
      result.put("health", health);

    } catch (Exception e) {
      log.error("鑾峰彇鍋ュ悍鐘舵€佸け璐?, e);
      result.put("success", false);
      result.put("error", e.getMessage());
    }

    return result;
  }

  /** 鑾峰彇鎺ㄩ€侀噸璇曠嚎绋嬫睜鐘舵€?*/
  @GetMapping("/push-retry/thread-pool")
  public Map<String, Object> getPushRetryThreadPoolStatus() {
    Map<String, Object> result = new HashMap<>();

    try {
      String threadPoolStatus = pushRetryProcessor.getThreadPoolStatus();

      result.put("success", true);
      result.put("threadPoolStatus", threadPoolStatus);
      result.put("timestamp", System.currentTimeMillis());

      log.info("[鐩戞帶API] 鑾峰彇鎺ㄩ€侀噸璇曠嚎绋嬫睜鐘舵€? {}", threadPoolStatus);

    } catch (Exception e) {
      log.error("[鐩戞帶API] 鑾峰彇鎺ㄩ€侀噸璇曠嚎绋嬫睜鐘舵€佸け璐?, e);
      result.put("success", false);
      result.put("error", e.getMessage());
    }

    return result;
  }
}

