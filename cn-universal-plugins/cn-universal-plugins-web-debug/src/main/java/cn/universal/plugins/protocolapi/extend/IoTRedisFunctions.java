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

package cn.universal.plugins.protocolapi.extend;

import cn.universal.core.engine.annotation.Comment;
import cn.universal.core.engine.annotation.Function;
import jakarta.annotation.Resource;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.geo.Point;
import org.springframework.data.redis.connection.RedisGeoCommands;
import org.springframework.data.redis.core.RedisCallback;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.springframework.data.redis.core.script.RedisScript;
import org.springframework.stereotype.Component;

@Component
@Slf4j
public class IoTRedisFunctions {

  @Resource private StringRedisTemplate stringRedisTemplate;
  private static final String DEVICE_PREFIX = "univiot:device:";

  // 瑙ｆ瀽鏃堕棿瀛楃涓蹭负姣 (鏀寔鏍煎紡: 10s, 5m, 1h)
  private long parseTimeout(String timeoutStr) {
    if (timeoutStr == null || timeoutStr.isEmpty()) {
      return 0;
    }

    String unit = timeoutStr.replaceAll("\\d", "").toLowerCase();
    long value = Long.parseLong(timeoutStr.replaceAll("[^0-9]", ""));

    switch (unit) {
      case "ms":
        return value;
      case "s":
        return value * 1000;
      case "m":
        return value * 60 * 1000;
      case "h":
        return value * 60 * 60 * 1000;
      case "d":
        return value * 24 * 60 * 60 * 1000;
      default:
        return value * 1000; // 榛樿绉?    }
  }

  // ==================== 鍩虹鏁版嵁鎿嶄綔 ====================
  @Function
  @Comment("璁剧疆瀛楃涓插€?)
  public void set(String key, String value, String expire) {
    try {
      stringRedisTemplate
          .opsForValue()
          .set(key, value, parseTimeout(expire), TimeUnit.MILLISECONDS);
    } catch (Exception e) {
      log.error("璁剧疆寮傚父 - Key: {}", key, e);
    }
  }

  @Function
  @Comment("鑾峰彇瀛楃涓插€?)
  public String get(String key) {
    try {
      return stringRedisTemplate.opsForValue().get(key);
    } catch (Exception e) {
      log.error("鑾峰彇寮傚父 - Key: {}", key, e);
      return null;
    }
  }

  @Function
  @Comment("璁剧疆Hash瀛楁")
  public void hset(String key, String field, String value, String expire) {
    try {
      stringRedisTemplate.opsForHash().put(key, field, value);
      stringRedisTemplate.expire(key, parseTimeout(expire), TimeUnit.MILLISECONDS);
    } catch (Exception e) {
      log.error("Hash璁剧疆寮傚父 - Key: {}", key, e);
    }
  }

  @Function
  @Comment("鑾峰彇Hash瀛楁")
  public String hget(String key, String field) {
    try {
      Object val = stringRedisTemplate.opsForHash().get(key, field);
      return val != null ? val.toString() : null;
    } catch (Exception e) {
      log.error("Hash鑾峰彇寮傚父 - Key: {}", key, e);
      return null;
    }
  }

  // ==================== 鐗╄仈缃戣澶囨搷浣?====================
  @Function
  @Comment("鏇存柊璁惧鐘舵€?)
  public void updateStatus(String deviceId, String field, String value, String expire) {
    String key = DEVICE_PREFIX + "status:" + deviceId;
    hset(key, field, value, expire);
  }

  @Function
  @Comment("鑾峰彇璁惧鐘舵€?)
  public Map<String, String> getStatus(String deviceId) {
    String key = DEVICE_PREFIX + "status:" + deviceId;
    try {
      Map<Object, Object> raw = stringRedisTemplate.opsForHash().entries(key);
      Map<String, String> result = new HashMap<>();
      raw.forEach((k, v) -> result.put(k.toString(), v.toString()));
      return result;
    } catch (Exception e) {
      log.error("鐘舵€佽幏鍙栧紓甯?- Device: {}", deviceId, e);
      return Collections.emptyMap();
    }
  }

  @Function
  @Comment("鎺ㄩ€佽澶囨寚浠?)
  public void pushCommand(String deviceId, String type, String params, String expire) {
    String key = DEVICE_PREFIX + "cmd:" + deviceId;
    String command =
        String.format(
            "{\"type\":\"%s\",\"params\":%s,\"ts\":%d}", type, params, System.currentTimeMillis());

    stringRedisTemplate.executePipelined(
        (RedisCallback<Object>)
            conn -> {
              conn.rPush(key.getBytes(), command.getBytes());
              conn.expire(key.getBytes(), TimeUnit.MILLISECONDS.toSeconds(parseTimeout(expire)));
              return null;
            });
  }

  @Function
  @Comment("鑾峰彇骞剁Щ闄ゆ寚浠?)
  public String popCommand(String deviceId) {
    return stringRedisTemplate.opsForList().leftPop(DEVICE_PREFIX + "cmd:" + deviceId);
  }

  // ==================== 鍦扮悊浣嶇疆鎿嶄綔 ====================
  @Function
  @Comment("璁板綍璁惧浣嶇疆")
  public void recordLocation(String deviceId, double lng, double lat) {
    stringRedisTemplate
        .opsForGeo()
        .add(
            DEVICE_PREFIX + "geo:devices",
            new RedisGeoCommands.GeoLocation<>(deviceId, new Point(lng, lat)));
  }

  @Function
  @Comment("鑾峰彇璁惧浣嶇疆")
  public Point getLocation(String deviceId) {
    List<Point> points =
        stringRedisTemplate.opsForGeo().position(DEVICE_PREFIX + "geo:devices", deviceId);
    return (points != null && !points.isEmpty()) ? points.get(0) : null;
  }

  // ==================== 鍒嗗竷寮忛攣瀹炵幇 ====================
  private static final String LOCK_SCRIPT =
      "if redis.call('setnx', KEYS[1], ARGV[1]) == 1 then "
          + "   redis.call('pexpire', KEYS[1], ARGV[2]) "
          + "   return 1 "
          + "else return 0 end";

  private static final String UNLOCK_SCRIPT =
      "if redis.call('get', KEYS[1]) == ARGV[1] then "
          + "   return redis.call('del', KEYS[1]) "
          + "else return 0 end";

  @Function
  @Comment("鑾峰彇璁惧閿?)
  public boolean acquireLock(String deviceId, String lockId, String expire) {
    String key = DEVICE_PREFIX + "lock:" + deviceId;
    try {
      RedisScript<Boolean> script = new DefaultRedisScript<>(LOCK_SCRIPT, Boolean.class);
      return Boolean.TRUE.equals(
          stringRedisTemplate.execute(
              script,
              Collections.singletonList(key),
              lockId,
              String.valueOf(parseTimeout(expire))));
    } catch (Exception e) {
      log.error("閿佽幏鍙栧紓甯?- Device: {}", deviceId, e);
      return false;
    }
  }

  @Function
  @Comment("閲婃斁璁惧閿?)
  public boolean releaseLock(String deviceId, String lockId) {
    String key = DEVICE_PREFIX + "lock:" + deviceId;
    try {
      RedisScript<Long> script = new DefaultRedisScript<>(UNLOCK_SCRIPT, Long.class);
      Long result = stringRedisTemplate.execute(script, Collections.singletonList(key), lockId);
      return result != null && result == 1;
    } catch (Exception e) {
      log.error("閿侀噴鏀惧紓甯?- Device: {}", deviceId, e);
      return false;
    }
  }

  @Function
  @Comment("妫€鏌ラ攣鐘舵€?)
  public boolean checkLock(String deviceId, String lockId) {
    String key = DEVICE_PREFIX + "lock:" + deviceId;
    String current = stringRedisTemplate.opsForValue().get(key);
    return lockId.equals(current);
  }

  // ==================== 鏁版嵁鍘嗗彶璁板綍 ====================
  @Function
  @Comment("缂撳瓨璁惧鏁版嵁")
  public void cacheData(String deviceId, String dataType, String value, String expire) {
    String currentKey = DEVICE_PREFIX + "data:current:" + deviceId + ":" + dataType;
    String lastValue = stringRedisTemplate.opsForValue().get(currentKey);

    if (lastValue != null) {
      String historyKey = DEVICE_PREFIX + "data:history:" + deviceId + ":" + dataType;
      stringRedisTemplate.executePipelined(
          (RedisCallback<Object>)
              conn -> {
                conn.zAdd(historyKey.getBytes(), System.currentTimeMillis(), lastValue.getBytes());
                conn.zRemRange(historyKey.getBytes(), 0, -101);
                return null;
              });
    }
    set(currentKey, value, expire);
  }

  @Function
  @Comment("鑾峰彇褰撳墠鏁版嵁")
  public String getCurrentData(String deviceId, String dataType) {
    return get(DEVICE_PREFIX + "data:current:" + deviceId + ":" + dataType);
  }
}

