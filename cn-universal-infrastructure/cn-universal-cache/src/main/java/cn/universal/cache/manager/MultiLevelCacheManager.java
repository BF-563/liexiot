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

package cn.universal.cache.manager;

import cn.universal.cache.config.MultiLevelCacheProperties;
import cn.universal.cache.impl.MultiLevelCache;
import cn.universal.cache.statistics.CacheStatistics;
import java.util.Collection;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.cache.Cache;
import org.springframework.cache.CacheManager;

/**
 * 澶氱骇缂撳瓨绠＄悊鍣? *
 * @author gitee.com/LiexIoT
 * @version 1.0
 * @since 2025/1/20
 */
@Slf4j
public class MultiLevelCacheManager implements CacheManager {

  private final ConcurrentMap<String, MultiLevelCache> caches = new ConcurrentHashMap<>();

  @Autowired(required = false)
  @Qualifier("l1CacheManager")
  private CacheManager l1CacheManager;

  @Autowired(required = false)
  @Qualifier("l2CacheManager")
  private CacheManager l2CacheManager;

  private MultiLevelCacheProperties properties;

  public void setProperties(MultiLevelCacheProperties properties) {
    this.properties = properties;
  }

  @Override
  public Cache getCache(String name) {
    return caches.computeIfAbsent(name, this::createMultiLevelCache);
  }

  @Override
  public Collection<String> getCacheNames() {
    return caches.keySet();
  }

  /** 鍒涘缓澶氱骇缂撳瓨 */
  private MultiLevelCache createMultiLevelCache(String name) {
    Cache l1Cache = null;
    Cache l2Cache = null;

    // 鑾峰彇L1缂撳瓨
    if (l1CacheManager != null) {
      l1Cache = l1CacheManager.getCache(name);
      log.debug("L1缂撳瓨鍒涘缓鎴愬姛: {}", name);
    } else {
      log.warn("L1缂撳瓨绠＄悊鍣ㄦ湭閰嶇疆锛岃烦杩嘗1缂撳瓨");
    }

    // 鑾峰彇L2缂撳瓨
    if (l2CacheManager != null) {
      l2Cache = l2CacheManager.getCache(name);
      log.debug("L2缂撳瓨鍒涘缓鎴愬姛: {}", name);
    } else {
      log.warn("L2缂撳瓨绠＄悊鍣ㄦ湭閰嶇疆锛岃烦杩嘗2缂撳瓨");
    }

    // 濡傛灉涓や釜缂撳瓨閮芥湭閰嶇疆锛屾姏鍑哄紓甯?    if (l1Cache == null && l2Cache == null) {
      throw new IllegalStateException("鑷冲皯闇€瑕侀厤缃竴涓紦瀛樼鐞嗗櫒锛圠1鎴朙2锛?);
    }

    MultiLevelCache multiLevelCache = new MultiLevelCache(name, l1Cache, l2Cache, properties);
    log.info(
        "澶氱骇缂撳瓨鍒涘缓鎴愬姛: {}, L1: {}, L2: {}",
        name,
        l1Cache != null ? "鍚敤" : "绂佺敤",
        l2Cache != null ? "鍚敤" : "绂佺敤");

    return multiLevelCache;
  }

  /** 娓呴櫎鎸囧畾缂撳瓨 */
  public void evictCache(String name) {
    MultiLevelCache cache = caches.remove(name);
    if (cache != null) {
      cache.clear();
      log.info("缂撳瓨宸叉竻闄? {}", name);
    }
  }

  /** 娓呴櫎鎵€鏈夌紦瀛?*/
  public void evictAllCaches() {
    caches.values().forEach(Cache::clear);
    caches.clear();
    log.info("鎵€鏈夌紦瀛樺凡娓呴櫎");
  }

  /** 鑾峰彇鎸囧畾缂撳瓨鐨勭粺璁′俊鎭?*/
  public CacheStatistics getCacheStatistics(String name) {
    MultiLevelCache cache = caches.get(name);
    if (cache != null) {
      return cache.getCacheStatistics();
    }
    throw new IllegalArgumentException("缂撳瓨涓嶅瓨鍦? " + name);
  }

  /** 鑾峰彇鎵€鏈夌紦瀛樼殑缁熻淇℃伅 */
  public Map<String, CacheStatistics> getCacheStatistics() {
    Map<String, CacheStatistics> statistics = new HashMap<>();
    for (Map.Entry<String, MultiLevelCache> entry : caches.entrySet()) {
      statistics.put(entry.getKey(), entry.getValue().getCacheStatistics());
    }
    return statistics;
  }

  /** 娓呴櫎鎵€鏈夌紦瀛橈紙鍒悕鏂规硶锛?*/
  public void clearAll() {
    evictAllCaches();
  }
}

