package cn.universal.common.config;

import cn.hutool.core.util.StrUtil;
import jakarta.annotation.Resource;
import java.net.InetAddress;
import java.net.UnknownHostException;
import java.util.concurrent.TimeUnit;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.web.ServerProperties;
import org.springframework.core.env.Environment;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/**
 * 瀹炰緥ID鎻愪緵鑰?鐢ㄤ簬鐢熸垚鍞竴鐨勫簲鐢ㄥ疄渚嬫爣璇?鏀寔蹇冭烦鏈哄埗鍜孴TL绠＄悊锛岀‘淇濆疄渚嬬姸鎬佸彲杩借釜
 *
 * @author gitee.com/LiexIoT
 * @version 1.0
 * @since 2025/1/27
 */
@Component
@Slf4j
public class InstanceIdProvider {

  @Value("${server.instance.id:platform}")
  private String configInstanceId;

  @Value("${node.offline.threshold.minutes:2}")
  private int offlineThresholdMinutes;

  @Resource private ServerProperties serverProperties;

  @Autowired private Environment environment;

  @Autowired(required = false)
  private StringRedisTemplate redisTemplate;

  private String instanceId;
  private static final String HEARTBEAT_KEY_PREFIX = "instance:heartbeat:";
  private static final String INSTANCE_INFO_KEY_PREFIX = "instance:info:";
  private static final int HEARTBEAT_TTL_MINUTES = 10; // 蹇冭烦TTL鏃堕棿

  public InstanceIdProvider() {
    // 鏋勯€犲嚱鏁颁腑涓嶇敓鎴愬疄渚婭D锛屽欢杩熷埌渚濊禆娉ㄥ叆瀹屾垚鍚?  }

  /** 鍒濆鍖栧疄渚婭D 鍦ㄤ緷璧栨敞鍏ュ畬鎴愬悗璋冪敤 */
  @jakarta.annotation.PostConstruct
  public void init() {
    this.instanceId = generateInstanceId();
    log.info("瀹炰緥ID鍒濆鍖栧畬鎴? {}", instanceId);
  }

  /**
   * 鐢熸垚瀹炰緥ID 鏍煎紡: hostname-ip-port-stableId 浣跨敤鍩轰簬鏈哄櫒鐗瑰緛鐨勭ǔ瀹欼D锛岀‘淇濆悓涓€鍙版満鍣ㄦ瘡娆″惎鍔ㄧ殑瀹炰緥ID涓€鑷?   *
   * @return 瀹炰緥ID
   */
  private String generateInstanceId() {
    try {
      String hostname = InetAddress.getLocalHost().getHostName();
      String ip = InetAddress.getLocalHost().getHostAddress();
      String port = environment != null ? environment.getProperty("server.port", "8080") : "8080";

      // 浣跨敤閰嶇疆鐨勫疄渚婭D鎴栫敓鎴愬熀浜庢満鍣ㄧ壒寰佺殑绋冲畾ID
      String stableId;
      if (StrUtil.isNotBlank(configInstanceId)) {
        stableId = configInstanceId;
      } else {
        // 鍩轰簬鏈哄櫒鐗瑰緛鐢熸垚绋冲畾ID锛歨ostname + ip + port 鐨刪ash鍊?        String machineSignature = hostname + "-" + ip + "-" + port;
        int hash = Math.abs(machineSignature.hashCode());
        stableId = String.format("%08x", hash & 0xFFFFFFFF); // 8浣嶅崄鍏繘鍒?      }

      return String.format("%s-%s-%s-%s", hostname, ip, port, stableId);
    } catch (UnknownHostException e) {
      log.warn("鏃犳硶鑾峰彇涓绘満淇℃伅锛屼娇鐢ㄩ粯璁ゅ疄渚婭D", e);
      String fallbackId = StrUtil.isNotBlank(configInstanceId) ? configInstanceId : "default";
      return "univ-" + fallbackId;
    }
  }

  /**
   * 鑾峰彇褰撳墠瀹炰緥ID
   *
   * @return 瀹炰緥ID
   */
  public String getInstanceId() {
    if (instanceId == null) {
      // 濡傛灉瀹炰緥ID杩樻湭鍒濆鍖栵紝绔嬪嵆鐢熸垚
      this.instanceId = generateInstanceId();
      log.info("瀹炰緥ID寤惰繜鍒濆鍖栧畬鎴? {}", instanceId);
    }
    return instanceId;
  }

  /**
   * 妫€鏌ユ秷鎭槸鍚︽潵鑷綋鍓嶅疄渚?   *
   * @param sourceId 娑堟伅婧怚D
   * @return true琛ㄧず鏉ヨ嚜褰撳墠瀹炰緥
   */
  public boolean isOwnMessage(String sourceId) {
    return getInstanceId().equals(sourceId);
  }

  /**
   * 鑾峰彇绠€鍖栫殑瀹炰緥鏍囪瘑锛堢敤浜庢棩蹇楃瓑鍦烘櫙锛?   *
   * @return 绠€鍖栧疄渚嬫爣璇?   */
  public String getSimpleInstanceId() {
    String id = getInstanceId();
    return id.substring(0, Math.min(id.length(), 20)) + "...";
  }

  /** 鏇存柊瀹炰緥蹇冭烦 姣?5绉掓墽琛屼竴娆★紝淇濇寔瀹炰緥娲昏穬鐘舵€?*/
  @Scheduled(fixedRate = 15 * 1000) // 15绉掞紙浠?0绉掓敼涓?5绉掞級
  public void updateHeartbeat() {
    if (redisTemplate == null) {
      return;
    }

    try {
      String heartbeatKey = HEARTBEAT_KEY_PREFIX + getInstanceId();
      String infoKey = INSTANCE_INFO_KEY_PREFIX + getInstanceId();

      long currentTime = System.currentTimeMillis();

      // 鏇存柊蹇冭烦鏃堕棿鎴?      redisTemplate
          .opsForValue()
          .set(heartbeatKey, String.valueOf(currentTime), HEARTBEAT_TTL_MINUTES, TimeUnit.MINUTES);

      // 鏇存柊瀹炰緥淇℃伅
      String instanceInfo =
          String.format(
              "hostname:%s,ip:%s,port:%s,startTime:%d",
              InetAddress.getLocalHost().getHostName(),
              InetAddress.getLocalHost().getHostAddress(),
              environment != null ? environment.getProperty("server.port", "8080") : "8080",
              currentTime);
      redisTemplate
          .opsForValue()
          .set(infoKey, instanceInfo, HEARTBEAT_TTL_MINUTES, TimeUnit.MINUTES);

      log.debug("瀹炰緥蹇冭烦宸叉洿鏂? instanceId={}, time={}", getInstanceId(), currentTime);
    } catch (Exception e) {
      log.warn("鏇存柊瀹炰緥蹇冭烦澶辫触: instanceId={}, error={}", getInstanceId(), e.getMessage());
    }
  }

  /**
   * 妫€鏌ュ疄渚嬫槸鍚︽椿璺?浣跨敤鍙厤缃殑鏃堕棿宸鍒ゆ柇锛岃€屼笉鏄緷璧朤TL鏃堕棿
   *
   * @param targetInstanceId 鐩爣瀹炰緥ID
   * @return true琛ㄧず瀹炰緥娲昏穬
   */
  public boolean isInstanceActive(String targetInstanceId) {
    if (redisTemplate == null || StrUtil.isBlank(targetInstanceId)) {
      return false;
    }

    try {
      String heartbeatKey = HEARTBEAT_KEY_PREFIX + targetInstanceId;
      String lastHeartbeat = redisTemplate.opsForValue().get(heartbeatKey);

      if (lastHeartbeat == null) {
        log.debug("瀹炰緥鏃犲績璺宠褰? instanceId={}", targetInstanceId);
        return false;
      }

      // 妫€鏌ュ績璺虫椂闂存槸鍚﹀湪鍚堢悊鑼冨洿鍐?      long lastTime = Long.parseLong(lastHeartbeat);
      long currentTime = System.currentTimeMillis();
      long timeDiff = currentTime - lastTime;

      // 浣跨敤鍙厤缃殑绂荤嚎闃堝€硷紝鑰屼笉鏄緷璧朤TL鏃堕棿
      long offlineThreshold = offlineThresholdMinutes * 60 * 1000;
      boolean isActive = timeDiff < offlineThreshold;

      log.debug(
          "瀹炰緥娲昏穬鎬ф鏌? instanceId={}, lastHeartbeat={}, timeDiff={}ms, threshold={}ms, isActive={}",
          targetInstanceId,
          lastTime,
          timeDiff,
          offlineThreshold,
          isActive);

      return isActive;
    } catch (Exception e) {
      log.warn("妫€鏌ュ疄渚嬫椿璺冩€уけ璐? instanceId={}, error={}", targetInstanceId, e.getMessage());
      return false;
    }
  }

  /**
   * 鑾峰彇瀹炰緥淇℃伅
   *
   * @param targetInstanceId 鐩爣瀹炰緥ID
   * @return 瀹炰緥淇℃伅
   */
  public String getInstanceInfo(String targetInstanceId) {
    if (redisTemplate == null || StrUtil.isBlank(targetInstanceId)) {
      return null;
    }

    try {
      String infoKey = INSTANCE_INFO_KEY_PREFIX + targetInstanceId;
      return redisTemplate.opsForValue().get(infoKey);
    } catch (Exception e) {
      log.warn("鑾峰彇瀹炰緥淇℃伅澶辫触: instanceId={}, error={}", targetInstanceId, e.getMessage());
      return null;
    }
  }

  /**
   * 娓呯悊瀹炰緥蹇冭烦鏁版嵁
   *
   * @param targetInstanceId 鐩爣瀹炰緥ID
   */
  public void cleanupInstanceHeartbeat(String targetInstanceId) {
    if (redisTemplate == null || StrUtil.isBlank(targetInstanceId)) {
      return;
    }

    try {
      String heartbeatKey = HEARTBEAT_KEY_PREFIX + targetInstanceId;
      String infoKey = INSTANCE_INFO_KEY_PREFIX + targetInstanceId;

      redisTemplate.delete(heartbeatKey);
      redisTemplate.delete(infoKey);

      log.info("瀹炰緥蹇冭烦鏁版嵁宸叉竻鐞? instanceId={}", targetInstanceId);
    } catch (Exception e) {
      log.warn("娓呯悊瀹炰緥蹇冭烦鏁版嵁澶辫触: instanceId={}, error={}", targetInstanceId, e.getMessage());
    }
  }

  /**
   * 鑾峰彇鎵€鏈夋椿璺冨疄渚婭D
   *
   * @return 娲昏穬瀹炰緥ID鍒楄〃
   */
  public java.util.Set<String> getActiveInstanceIds() {
    if (redisTemplate == null) {
      return new java.util.HashSet<>();
    }

    try {
      java.util.Set<String> activeInstances = new java.util.HashSet<>();

      // 浣跨敤SCAN鍛戒护鏇夸唬KEYS鍛戒护锛屽吋瀹圭鐢ㄤ簡KEYS鐨凴edis鏈嶅姟鍣?      String pattern = HEARTBEAT_KEY_PREFIX + "*";
      java.util.Set<String> heartbeatKeys = scanKeys(pattern);

      for (String heartbeatKey : heartbeatKeys) {
        String instanceId = heartbeatKey.substring(HEARTBEAT_KEY_PREFIX.length());
        if (isInstanceActive(instanceId)) {
          activeInstances.add(instanceId);
        }
      }

      log.debug("鑾峰彇娲昏穬瀹炰緥鍒楄〃: count={}, instances={}", activeInstances.size(), activeInstances);
      return activeInstances;
    } catch (Exception e) {
      log.warn("鑾峰彇娲昏穬瀹炰緥鍒楄〃澶辫触: error={}", e.getMessage());
      return new java.util.HashSet<>();
    }
  }

  /**
   * 浣跨敤SCAN鍛戒护鎵弿鍖归厤鐨勯敭
   *
   * @param pattern 鍖归厤妯″紡
   * @return 鍖归厤鐨勯敭闆嗗悎
   */
  private java.util.Set<String> scanKeys(String pattern) {
    java.util.Set<String> keys = new java.util.HashSet<>();

    try {
      // 浣跨敤SCAN鍛戒护鏇夸唬KEYS鍛戒护
      redisTemplate.execute(
          (org.springframework.data.redis.core.RedisCallback<java.util.Set<String>>)
              connection -> {
                org.springframework.data.redis.core.Cursor<byte[]> cursor =
                    connection.scan(
                        org.springframework.data.redis.core.ScanOptions.scanOptions()
                            .match(pattern)
                            .count(100)
                            .build());

                while (cursor.hasNext()) {
                  byte[] keyBytes = cursor.next();
                  String key = new String(keyBytes, java.nio.charset.StandardCharsets.UTF_8);
                  keys.add(key);
                }

                return keys;
              });

      log.debug("SCAN鍛戒护鎵弿瀹屾垚: pattern={}, foundKeys={}", pattern, keys.size());

    } catch (Exception e) {
      log.warn("SCAN鍛戒护鎵ц澶辫触: pattern={}, error={}", pattern, e.getMessage());

      // 濡傛灉SCAN涔熷け璐ワ紝灏濊瘯浣跨敤KEYS鍛戒护锛堜綔涓哄閫夋柟妗堬級
      try {
        java.util.Set<String> keysResult = redisTemplate.keys(pattern);
        if (keysResult != null) {
          keys.addAll(keysResult);
          log.debug("浣跨敤KEYS鍛戒护浣滀负澶囬€夋柟妗? pattern={}, foundKeys={}", pattern, keys.size());
        }
      } catch (Exception keysException) {
        log.error("KEYS鍛戒护涔熷け璐? pattern={}, error={}", pattern, keysException.getMessage());
      }
    }

    return keys;
  }
}

