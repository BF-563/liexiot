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
package cn.universal.dm.device.util;

import java.util.concurrent.TimeUnit;
import java.util.function.Supplier;
import lombok.extern.slf4j.Slf4j;
import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * 鍒嗗竷寮忛攣宸ュ叿绫?鎻愪緵渚挎嵎鐨勯攣鎿嶄綔鏂规硶
 *
 * @author gitee.com/LiexIoT
 * @version 1.0
 * @since 2025/1/20
 */
@Slf4j
@Component
public class DistributedLockUtil {

  @Autowired private RedissonClient redissonClient;

  /**
   * 灏濊瘯鑾峰彇閿佸苟鎵ц鎿嶄綔
   *
   * @param lockKey 閿佺殑閿?   * @param waitTime 绛夊緟鑾峰彇閿佺殑鏃堕棿
   * @param leaseTime 閿佺殑鎸佹湁鏃堕棿
   * @param timeUnit 鏃堕棿鍗曚綅
   * @param supplier 瑕佹墽琛岀殑鎿嶄綔
   * @param <T> 杩斿洖鍊肩被鍨?   * @return 鎿嶄綔缁撴灉锛屽鏋滆幏鍙栭攣澶辫触杩斿洖null
   */
  public <T> T tryLockAndExecute(
      String lockKey, long waitTime, long leaseTime, TimeUnit timeUnit, Supplier<T> supplier) {
    RLock lock = redissonClient.getLock(lockKey);

    try {
      boolean lockAcquired = lock.tryLock(waitTime, leaseTime, timeUnit);
      if (lockAcquired) {
        try {
          log.debug("鎴愬姛鑾峰彇鍒嗗竷寮忛攣: {}", lockKey);
          return supplier.get();
        } finally {
          if (lock.isHeldByCurrentThread()) {
            lock.unlock();
            log.debug("閲婃斁鍒嗗竷寮忛攣: {}", lockKey);
          }
        }
      } else {
        log.warn("鑾峰彇鍒嗗竷寮忛攣澶辫触: {}", lockKey);
        return null;
      }
    } catch (InterruptedException e) {
      Thread.currentThread().interrupt();
      log.warn("鑾峰彇鍒嗗竷寮忛攣琚腑鏂? {}", lockKey);
      return null;
    } catch (Exception e) {
      log.error("鎵ц鍒嗗竷寮忛攣鎿嶄綔寮傚父: {}", lockKey, e);
      return null;
    }
  }

  /**
   * 灏濊瘯鑾峰彇閿佸苟鎵ц鎿嶄綔锛堟棤杩斿洖鍊硷級
   *
   * @param lockKey 閿佺殑閿?   * @param waitTime 绛夊緟鑾峰彇閿佺殑鏃堕棿
   * @param leaseTime 閿佺殑鎸佹湁鏃堕棿
   * @param timeUnit 鏃堕棿鍗曚綅
   * @param runnable 瑕佹墽琛岀殑鎿嶄綔
   * @return 鏄惁鎴愬姛鎵ц
   */
  public boolean tryLockAndExecute(
      String lockKey, long waitTime, long leaseTime, TimeUnit timeUnit, Runnable runnable) {
    RLock lock = redissonClient.getLock(lockKey);

    try {
      boolean lockAcquired = lock.tryLock(waitTime, leaseTime, timeUnit);
      if (lockAcquired) {
        try {
          log.debug("鎴愬姛鑾峰彇鍒嗗竷寮忛攣: {}", lockKey);
          runnable.run();
          return true;
        } finally {
          if (lock.isHeldByCurrentThread()) {
            lock.unlock();
            log.debug("閲婃斁鍒嗗竷寮忛攣: {}", lockKey);
          }
        }
      } else {
        log.warn("鑾峰彇鍒嗗竷寮忛攣澶辫触: {}", lockKey);
        return false;
      }
    } catch (InterruptedException e) {
      Thread.currentThread().interrupt();
      log.warn("鑾峰彇鍒嗗竷寮忛攣琚腑鏂? {}", lockKey);
      return false;
    } catch (Exception e) {
      log.error("鎵ц鍒嗗竷寮忛攣鎿嶄綔寮傚父: {}", lockKey, e);
      return false;
    }
  }

  /**
   * 妫€鏌ラ攣鏄惁琚寔鏈?   *
   * @param lockKey 閿佺殑閿?   * @return 鏄惁琚寔鏈?   */
  public boolean isLocked(String lockKey) {
    RLock lock = redissonClient.getLock(lockKey);
    return lock.isLocked();
  }

  /**
   * 妫€鏌ラ攣鏄惁琚綋鍓嶇嚎绋嬫寔鏈?   *
   * @param lockKey 閿佺殑閿?   * @return 鏄惁琚綋鍓嶇嚎绋嬫寔鏈?   */
  public boolean isHeldByCurrentThread(String lockKey) {
    RLock lock = redissonClient.getLock(lockKey);
    return lock.isHeldByCurrentThread();
  }

  /**
   * 寮哄埗閲婃斁閿侊紙璋ㄦ厧浣跨敤锛?   *
   * @param lockKey 閿佺殑閿?   */
  public void forceUnlock(String lockKey) {
    RLock lock = redissonClient.getLock(lockKey);
    if (lock.isLocked()) {
      lock.forceUnlock();
      log.warn("寮哄埗閲婃斁鍒嗗竷寮忛攣: {}", lockKey);
    }
  }
}

