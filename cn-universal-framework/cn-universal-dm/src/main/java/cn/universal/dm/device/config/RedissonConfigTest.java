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
package cn.universal.dm.device.config;

import java.util.concurrent.TimeUnit;
import lombok.extern.slf4j.Slf4j;
import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;

/**
 * Redisson 閰嶇疆娴嬭瘯绫? * 鐢ㄤ簬楠岃瘉涓嶅悓妯″紡鐨勮繛鎺ユ槸鍚︽甯? *
 * @author gitee.com/LiexIoT
 * @version 1.0
 * @since 2025/1/20
 */
@Slf4j
//@Component
public class RedissonConfigTest implements CommandLineRunner {

  @Autowired
  private RedissonClient redissonClient;

  @Override
  public void run(String... args) throws Exception {
    log.info("寮€濮嬫祴璇?Redisson 杩炴帴...");
    
    try {
      // 娴嬭瘯鍩烘湰杩炴帴
      testBasicConnection();
      
      // 娴嬭瘯鍒嗗竷寮忛攣
      testDistributedLock();
      
      // 娴嬭瘯Redis鎿嶄綔
      testRedisOperations();
      
      log.info("Redisson 杩炴帴娴嬭瘯瀹屾垚锛屾墍鏈夋祴璇曢€氳繃锛?);
      
    } catch (Exception e) {
      log.error("Redisson 杩炴帴娴嬭瘯澶辫触: {}", e.getMessage(), e);
      // 涓嶆姏鍑哄紓甯革紝閬垮厤褰卞搷搴旂敤鍚姩
    }
  }

  /** 娴嬭瘯鍩烘湰杩炴帴 */
  private void testBasicConnection() {
    log.info("娴嬭瘯鍩烘湰杩炴帴...");
    
    // 娴嬭瘯鍩烘湰鎿嶄綔
    String testKey = "test:redisson:connection";
    redissonClient.getBucket(testKey).set("test");
    Object value = redissonClient.getBucket(testKey).get();
    log.info("Redis 杩炴帴娴嬭瘯閫氳繃: {} = {}", testKey, value);
    
    // 娓呯悊娴嬭瘯鏁版嵁
    redissonClient.getBucket(testKey).delete();
  }

  /** 娴嬭瘯鍒嗗竷寮忛攣 */
  private void testDistributedLock() {
    log.info("娴嬭瘯鍒嗗竷寮忛攣...");
    
    String lockKey = "test:redisson:lock";
    RLock lock = redissonClient.getLock(lockKey);
    
    try {
      // 灏濊瘯鑾峰彇閿?      boolean locked = lock.tryLock(5, 10, TimeUnit.SECONDS);
      if (locked) {
        log.info("鎴愬姛鑾峰彇鍒嗗竷寮忛攣: {}", lockKey);
        
        // 妯℃嫙涓氬姟澶勭悊
        Thread.sleep(1000);
        
        // 閲婃斁閿?        lock.unlock();
        log.info("鎴愬姛閲婃斁鍒嗗竷寮忛攣: {}", lockKey);
      } else {
        log.warn("鑾峰彇鍒嗗竷寮忛攣澶辫触: {}", lockKey);
      }
    } catch (InterruptedException e) {
      Thread.currentThread().interrupt();
      log.error("鍒嗗竷寮忛攣娴嬭瘯琚腑鏂? {}", lockKey);
    } catch (Exception e) {
      log.error("鍒嗗竷寮忛攣娴嬭瘯澶辫触: {}", e.getMessage());
    }
  }

  /** 娴嬭瘯Redis鎿嶄綔 */
  private void testRedisOperations() {
    log.info("娴嬭瘯Redis鎿嶄綔...");
    
    try {
      // 娴嬭瘯瀛楃涓叉搷浣?      String testKey = "test:redisson:string";
      String testValue = "Hello Redisson!";
      
      redissonClient.getBucket(testKey).set(testValue);
      String retrievedValue = redissonClient.getBucket(testKey).get().toString();
      
      if (testValue.equals(retrievedValue)) {
        log.info("瀛楃涓叉搷浣滄祴璇曢€氳繃: {} = {}", testKey, retrievedValue);
      } else {
        log.warn("瀛楃涓叉搷浣滄祴璇曞け璐? 鏈熸湜={}, 瀹為檯={}", testValue, retrievedValue);
      }
      
      // 娓呯悊娴嬭瘯鏁版嵁
      redissonClient.getBucket(testKey).delete();
      
      // 娴嬭瘯Hash鎿嶄綔
      String hashKey = "test:redisson:hash";
      redissonClient.getMap(hashKey).put("field1", "value1");
      redissonClient.getMap(hashKey).put("field2", "value2");
      
      int hashSize = redissonClient.getMap(hashKey).size();
      log.info("Hash鎿嶄綔娴嬭瘯閫氳繃: {} 鍖呭惈 {} 涓瓧娈?, hashKey, hashSize);
      
      // 娓呯悊娴嬭瘯鏁版嵁
      redissonClient.getMap(hashKey).delete();
      
      // 娴嬭瘯Set鎿嶄綔
      String setKey = "test:redisson:set";
      redissonClient.getSet(setKey).add("item1");
      redissonClient.getSet(setKey).add("item2");
      redissonClient.getSet(setKey).add("item3");
      
      int setSize = redissonClient.getSet(setKey).size();
      log.info("Set鎿嶄綔娴嬭瘯閫氳繃: {} 鍖呭惈 {} 涓厓绱?, setKey, setSize);
      
      // 娓呯悊娴嬭瘯鏁版嵁
      redissonClient.getSet(setKey).delete();
      
    } catch (Exception e) {
      log.error("Redis鎿嶄綔娴嬭瘯澶辫触: {}", e.getMessage());
    }
  }
}

