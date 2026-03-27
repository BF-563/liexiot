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

package cn.universal.cache.impl;

import cn.universal.cache.config.MultiLevelCacheProperties;
import cn.universal.cache.statistics.CacheStatistics;
import cn.universal.cache.strategy.CacheStrategy;
import java.util.HashSet;
import java.util.Set;
import java.util.concurrent.Callable;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import java.util.concurrent.Executors;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.Cache;
import org.springframework.cache.support.SimpleValueWrapper;
import org.springframework.data.redis.connection.RedisConnection;
import org.springframework.data.redis.core.Cursor;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.ScanOptions;

/**
 * 澶氱骇缂撳瓨瀹炵幇
 *
 * @author gitee.com/LiexIoT
 * @version 1.0
 * @since 2025/1/20
 */
@Slf4j
public class MultiLevelCache implements Cache {

  private final String name;
  private final Cache l1Cache;
  private final Cache l2Cache;
  private final MultiLevelCacheProperties properties;
  private final Executor asyncExecutor;
  private final CacheStatistics statistics = new CacheStatistics();

  public MultiLevelCache(
      String name, Cache l1Cache, Cache l2Cache, MultiLevelCacheProperties properties) {
    this.name = name;
    this.l1Cache = l1Cache;
    this.l2Cache = l2Cache;
    this.properties = properties;
    this.asyncExecutor =
        Executors.newFixedThreadPool(
            2,
            r -> {
              Thread t = new Thread(r, "multi-level-cache-async-" + name);
              t.setDaemon(true);
              return t;
            });
  }

  @Override
  public String getName() {
    return name;
  }

  @Override
  public Object getNativeCache() {
    return this;
  }

  @Override
  public ValueWrapper get(Object key) {
    if (key == null) {
      return null;
    }
    String cacheKey = key.toString();
    try {
      if (l1Cache != null) {
        ValueWrapper l1Value = l1Cache.get(key);
        if (l1Value != null) {
          statistics.recordL1Hit();
          log.debug("L1缂撳瓨鍛戒腑: {} -> {}", cacheKey, name);
          return l1Value;
        } else {
          statistics.recordL1Miss();
        }
      }
    } catch (Exception e) {
      log.warn("L1缂撳瓨 get 寮傚父: {} -> {}", cacheKey, name, e);
    }
    try {
      if (l2Cache != null) {
        ValueWrapper l2Value = l2Cache.get(key);
        if (l2Value != null) {
          statistics.recordL2Hit();
          if (l1Cache != null) {
            try {
              l1Cache.put(key, l2Value.get());
              log.debug("L2缂撳瓨鍛戒腑锛屽洖濉獿1: {} -> {}", cacheKey, name);
            } catch (Exception e) {
              log.warn("L1缂撳瓨鍥炲～寮傚父: {} -> {}", cacheKey, name, e);
            }
          }
          return l2Value;
        } else {
          statistics.recordL2Miss();
        }
      }
    } catch (Exception e) {
      log.warn("L2缂撳瓨 get 寮傚父: {} -> {}", cacheKey, name, e);
    }
    log.debug("缂撳瓨鏈懡涓? {} -> {}", cacheKey, name);
    return null;
  }

  @Override
  public <T> T get(Object key, Class<T> type) {
    try {
      ValueWrapper value = get(key);
      if (value != null && type.isInstance(value.get())) {
        return type.cast(value.get());
      }
    } catch (Exception e) {
      log.warn("缂撳瓨 get(Class) 寮傚父: {} -> {}", key, name, e);
    }
    return null;
  }

  @Override
  public <T> T get(Object key, Callable<T> valueLoader) {
    if (key == null) {
      return null;
    }
    String cacheKey = key.toString();
    try {
      ValueWrapper value = get(key);
      if (value != null) {
        @SuppressWarnings("unchecked")
        T result = (T) value.get();
        return result;
      }
    } catch (Exception e) {
      log.warn("缂撳瓨 get(Callable) 寮傚父: {} -> {}", cacheKey, name, e);
    }
    try {
      T loadedValue = valueLoader.call();
      if (loadedValue != null) {
        try {
          put(key, loadedValue);
          log.debug("浣跨敤valueLoader鍔犺浇鏁版嵁骞剁紦瀛? {} -> {}", cacheKey, name);
        } catch (Exception e) {
          log.warn("缂撳瓨 put 寮傚父: {} -> {}", cacheKey, name, e);
        }
      }
      return loadedValue;
    } catch (Exception e) {
      log.error("浣跨敤valueLoader鍔犺浇鏁版嵁澶辫触: {} -> {}", cacheKey, name, e);
      return null;
    }
  }

  @Override
  public void put(Object key, Object value) {
    if (key == null || value == null) {
      return;
    }
    String cacheKey = key.toString();
    CacheStrategy strategy = properties.getDefaults().getStrategy();
    try {
      switch (strategy) {
        case WRITE_THROUGH:
          if (l1Cache != null) {
            try {
              l1Cache.put(key, value);
              statistics.recordL1Put();
            } catch (Exception e) {
              log.warn("L1 put 寮傚父: {} -> {}", cacheKey, name, e);
            }
          }
          if (l2Cache != null) {
            try {
              l2Cache.put(key, value);
              statistics.recordL2Put();
            } catch (Exception e) {
              log.warn("L2 put 寮傚父: {} -> {}", cacheKey, name, e);
            }
          }
          log.debug("WRITE_THROUGH绛栫暐鍐欏叆: {} -> {}", cacheKey, name);
          break;
        case WRITE_BEHIND:
          if (l1Cache != null) {
            try {
              l1Cache.put(key, value);
              statistics.recordL1Put();
            } catch (Exception e) {
              log.warn("L1 put 寮傚父: {} -> {}", cacheKey, name, e);
            }
          }
          if (l2Cache != null) {
            CompletableFuture.runAsync(
                () -> {
                  try {
                    l2Cache.put(key, value);
                    statistics.recordL2Put();
                    log.debug("WRITE_BEHIND绛栫暐寮傛鍐欏叆L2: {} -> {}", cacheKey, name);
                  } catch (Exception e) {
                    log.warn("寮傛鍐欏叆L2缂撳瓨澶辫触: {} -> {}", cacheKey, name, e);
                  }
                },
                asyncExecutor);
          }
          log.debug("WRITE_BEHIND绛栫暐鍐欏叆L1: {} -> {}", cacheKey, name);
          break;
        case WRITE_AROUND:
          if (l2Cache != null) {
            try {
              l2Cache.put(key, value);
              statistics.recordL2Put();
              log.debug("WRITE_AROUND绛栫暐鍐欏叆L2: {} -> {}", cacheKey, name);
            } catch (Exception e) {
              log.warn("L2 put 寮傚父: {} -> {}", cacheKey, name, e);
            }
          }
          break;
      }
    } catch (Exception e) {
      log.warn("缂撳瓨 put 寮傚父: {} -> {}", cacheKey, name, e);
    }
  }

  @Override
  public ValueWrapper putIfAbsent(Object key, Object value) {
    if (key == null || value == null) {
      return null;
    }
    try {
      ValueWrapper existing = get(key);
      if (existing != null) {
        return existing;
      }
      put(key, value);
      return new SimpleValueWrapper(value);
    } catch (Exception e) {
      log.warn("缂撳瓨 putIfAbsent 寮傚父: {} -> {}", key, name, e);
      return null;
    }
  }

  @Override
  public void evict(Object key) {
    if (key == null) {
      return;
    }
    String cacheKey = key.toString();
    try {
      if (l1Cache != null) {
        try {
          l1Cache.evict(key);
          statistics.recordL1Evict();
        } catch (Exception e) {
          log.warn("L1 evict 寮傚父: {} -> {}", cacheKey, name, e);
        }
      }
      if (l2Cache != null) {
        try {
          l2Cache.evict(key);
          statistics.recordL2Evict();
        } catch (Exception e) {
          log.warn("L2 evict 寮傚父: {} -> {}", cacheKey, name, e);
        }
      }
      log.debug("缂撳瓨椹遍€? {} -> {}", cacheKey, name);
    } catch (Exception e) {
      log.warn("缂撳瓨 evict 寮傚父: {} -> {}", cacheKey, name, e);
    }
  }

  @Override
  public void clear() {
    try {
      if (l1Cache != null) {
        try {
          l1Cache.clear();
          log.debug("L1缂撳瓨娓呯┖鎴愬姛: {}", name);
        } catch (Exception e) {
          log.warn("L1缂撳瓨娓呯┖澶辫触: {}", name, e);
        }
      }
      if (l2Cache != null) {
        try {
          if (l2Cache.getNativeCache() instanceof RedisTemplate) {
            RedisTemplate<?, ?> redisTemplate = (RedisTemplate<?, ?>) l2Cache.getNativeCache();
            String pattern = name + "::*";
            RedisConnection connection = redisTemplate.getConnectionFactory().getConnection();
            try {
              Set<byte[]> keys = new HashSet<>();
              Cursor<byte[]> cursor =
                  connection.scan(ScanOptions.scanOptions().match(pattern).count(100).build());
              while (cursor.hasNext()) {
                keys.add(cursor.next());
              }
              if (!keys.isEmpty()) {
                connection.del(keys.toArray(new byte[0][]));
                log.debug("L2缂撳瓨浣跨敤SCAN娓呯┖鎴愬姛锛屽垹闄}涓敭: {}", keys.size(), name);
              } else {
                log.debug("L2缂撳瓨娌℃湁鎵惧埌鍖归厤鐨勯敭: {}", name);
              }
            } finally {
              connection.close();
            }
          } else {
            l2Cache.clear();
            log.debug("L2缂撳瓨浣跨敤榛樿鏂瑰紡娓呯┖鎴愬姛: {}", name);
          }
        } catch (Exception e) {
          log.warn("L2缂撳瓨娓呯┖澶辫触锛屽皾璇曚娇鐢ㄩ粯璁ゆ柟寮? {}", name, e);
          try {
            l2Cache.clear();
            log.debug("L2缂撳瓨闄嶇骇娓呯┖鎴愬姛: {}", name);
          } catch (Exception fallbackException) {
            log.error("L2缂撳瓨闄嶇骇娓呯┖涔熷け璐? {}", name, fallbackException);
          }
        }
      }
      log.info("缂撳瓨娓呯┖鎿嶄綔瀹屾垚: {}", name);
    } catch (Exception e) {
      log.error("缂撳瓨娓呯┖鎿嶄綔澶辫触: {}", name, e);
    }
  }

  /** 鑾峰彇L1缂撳瓨 */
  public Cache getL1Cache() {
    return l1Cache;
  }

  /** 鑾峰彇L2缂撳瓨 */
  public Cache getL2Cache() {
    return l2Cache;
  }

  /** 棰勭儹缂撳瓨 */
  public void warmUp(Object key, Object value) {
    if (key == null || value == null) {
      return;
    }

    String cacheKey = key.toString();

    // 棰勭儹L1缂撳瓨
    if (l1Cache != null) {
      l1Cache.put(key, value);
      log.debug("L1缂撳瓨棰勭儹: {} -> {}", cacheKey, name);
    }

    // 棰勭儹L2缂撳瓨
    if (l2Cache != null) {
      l2Cache.put(key, value);
      log.debug("L2缂撳瓨棰勭儹: {} -> {}", cacheKey, name);
    }
  }

  /** 鑾峰彇缂撳瓨缁熻淇℃伅 */
  public CacheStatistics getCacheStatistics() {
    return statistics;
  }
}

