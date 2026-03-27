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

package cn.universal.web.config;

import com.github.benmanes.caffeine.cache.Caffeine;
import java.util.concurrent.TimeUnit;
import org.springframework.cache.CacheManager;
import org.springframework.cache.caffeine.CaffeineCacheManager;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class GuavaCacheConfig {

  /**
   * 閰嶇疆缂撳瓨绠＄悊鍣?   *
   * @return 缂撳瓨绠＄悊鍣?   */
  @Bean("caffeineCacheManager")
  public CacheManager cacheManager() {
    CaffeineCacheManager cacheManager = new CaffeineCacheManager();
    cacheManager.setCaffeine(
        Caffeine.newBuilder()
            // 璁剧疆鏈€鍚庝竴娆″啓鍏ユ垨璁块棶鍚庣粡杩囧浐瀹氭椂闂磋繃鏈?            .expireAfterWrite(300, TimeUnit.SECONDS)
            // 鍒濆鐨勭紦瀛樼┖闂村ぇ灏?            .initialCapacity(100)
            // 缂撳瓨鐨勬渶澶ф潯鏁?            .maximumSize(5000));
    //        .scheduler(Scheduler.forScheduledExecutorService(Executors.newScheduledThreadPool(1)))
    //        .removalListener((RemovalListener) (o, o2, removalCause) -> {
    //          System.out.printf("Key %s  value %s  was removed (%s)%n", o, o2, removalCause);
    //        }));
    return cacheManager;
  }
}

