/*
 *
 * Copyright (c) 2025, LiexIoT. All Rights Reserved.
 *
 * @Description: 寤惰繜鍚姩宸ュ叿绫? * @Author: gitee.com/LiexIoT
 * @Email: wo8335224@gmail.com
 * @Wechat: outlookFil
 *
 */

package cn.universal.common.util;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Component;

/**
 * 寤惰繜鍚姩宸ュ叿绫? * 鎻愪緵杞婚噺绾х殑寤惰繜鍚姩鍔熻兘锛岀瓑寰呮墍鏈塛eb瀹瑰櫒鍚姩瀹屾垚
 *
 * @author gitee.com/LiexIoT
 * @version 1.0
 * @since 2025/1/15
 */
@Slf4j
@Component
public class DelayedStartupUtil {

    @Autowired
    private ApplicationContext applicationContext;

    /**
     * 寤惰繜鎵ц浠诲姟
     *
     * @param task 瑕佹墽琛岀殑浠诲姟
     * @param delaySeconds 寤惰繜绉掓暟
     * @param executorService 鎵ц鍣?     */
    public void executeWithDelay(Runnable task, long delaySeconds, ExecutorService executorService) {
        CompletableFuture.runAsync(() -> {
            try {
                log.info("寤惰繜鍚姩浠诲姟锛岀瓑寰厈}绉掑悗鎵ц...", delaySeconds);
                Thread.sleep(delaySeconds * 1000);
                log.info("寮€濮嬫墽琛屽欢杩熷惎鍔ㄤ换鍔?..");
                task.run();
                log.info("寤惰繜鍚姩浠诲姟鎵ц瀹屾垚");
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                log.warn("寤惰繜鍚姩浠诲姟琚腑鏂?, e);
            } catch (Exception e) {
                log.error("寤惰繜鍚姩浠诲姟鎵ц澶辫触", e);
            }
        }, executorService);
    }

    /**
     * 寤惰繜鎵ц浠诲姟锛堜娇鐢ㄩ粯璁ゅ欢杩熸椂闂达級
     *
     * @param task 瑕佹墽琛岀殑浠诲姟
     * @param executorService 鎵ц鍣?     */
    public void executeWithDelay(Runnable task, ExecutorService executorService) {
        executeWithDelay(task, 5, executorService); // 榛樿寤惰繜5绉?    }

    /**
     * 绛夊緟鐗瑰畾Bean鍒濆鍖栧畬鎴愬悗鍐嶆墽琛屼换鍔?     *
     * @param task 瑕佹墽琛岀殑浠诲姟
     * @param beanName Bean鍚嶇О
     * @param maxWaitSeconds 鏈€澶х瓑寰呯鏁?     * @param executorService 鎵ц鍣?     */
    public void executeAfterBeanReady(Runnable task, String beanName, int maxWaitSeconds, ExecutorService executorService) {
        CompletableFuture.runAsync(() -> {
            try {
                log.info("绛夊緟Bean {} 鍒濆鍖栧畬鎴?..", beanName);
                
                // 绛夊緟Bean鍒濆鍖栧畬鎴?                for (int i = 0; i < maxWaitSeconds * 10; i++) { // 姣?00ms妫€鏌ヤ竴娆?                    try {
                        if (applicationContext.containsBean(beanName)) {
                            Object bean = applicationContext.getBean(beanName);
                            if (bean != null) {
                                log.info("Bean {} 宸插垵濮嬪寲瀹屾垚锛屽紑濮嬫墽琛屼换鍔?, beanName);
                                task.run();
                                log.info("浠诲姟鎵ц瀹屾垚");
                                return;
                            }
                        }
                    } catch (Exception e) {
                        // Bean杩樻湭鍒濆鍖栧畬鎴愶紝缁х画绛夊緟
                    }
                    Thread.sleep(100);
                }
                
                log.warn("绛夊緟Bean {} 瓒呮椂锛屽己鍒舵墽琛屼换鍔?, beanName);
                task.run();
                
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                log.warn("绛夊緟Bean鍒濆鍖栬涓柇", e);
            } catch (Exception e) {
                log.error("绛夊緟Bean鍒濆鍖栧悗鎵ц浠诲姟澶辫触", e);
            }
        }, executorService);
    }

  /**
   * 绛夊緟Web瀹瑰櫒瀹屽叏鍚姩鍚庡啀鎵ц浠诲姟
   *
   * @param task 瑕佹墽琛岀殑浠诲姟
   * @param executorService 鎵ц鍣?   */
  public void executeAfterWebReady(Runnable task, ExecutorService executorService) {
    executeWithDelay(() -> {
      try {
        // 妫€鏌ュ叧閿甒eb缁勪欢鏄惁宸插惎鍔?        String[] webBeans = {
            "dispatcherServlet",
            "requestMappingHandlerMapping", 
            "requestMappingHandlerAdapter",
            "webMvcConfigurer"
        };
        
        boolean allReady = true;
        for (String beanName : webBeans) {
          if (!applicationContext.containsBean(beanName)) {
            allReady = false;
            log.debug("Web缁勪欢 {} 灏氭湭灏辩华", beanName);
            break;
          }
        }
        
        // 棰濆妫€鏌ワ細纭繚鎵€鏈塁ontroller閮藉凡娉ㄥ唽
        try {
          Object handlerMapping = applicationContext.getBean("requestMappingHandlerMapping");
          if (handlerMapping != null) {
            // 閫氳繃鍙嶅皠妫€鏌andlerMapping鏄惁宸插畬鍏ㄥ垵濮嬪寲
            java.lang.reflect.Method getHandlerMethods = handlerMapping.getClass().getMethod("getHandlerMethods");
            Object handlerMethods = getHandlerMethods.invoke(handlerMapping);
            if (handlerMethods != null) {
              log.info("Web瀹瑰櫒宸插畬鍏ㄥ惎鍔紝鎵€鏈塁ontroller宸叉敞鍐岋紝寮€濮嬫墽琛屼换鍔?);
              task.run();
              return;
            }
          }
        } catch (Exception e) {
          log.debug("妫€鏌andlerMapping鐘舵€佹椂鍑洪敊: {}", e.getMessage());
        }
        
        if (allReady) {
          log.info("Web瀹瑰櫒宸插畬鍏ㄥ惎鍔紝寮€濮嬫墽琛屼换鍔?);
          task.run();
        } else {
          log.warn("Web瀹瑰櫒鏈畬鍏ㄥ惎鍔紝浣嗙户缁墽琛屼换鍔?);
          task.run();
        }
      } catch (Exception e) {
        log.error("妫€鏌eb瀹瑰櫒鐘舵€佸け璐ワ紝鐩存帴鎵ц浠诲姟", e);
        task.run();
      }
    }, 5, executorService); // 澧炲姞寤惰繜鏃堕棿鍒?绉?  }

  /**
   * 绛夊緟Web鎺ュ彛瀹屽叏灏辩华锛堝寘鎷墍鏈塁ontroller鍜岃矾鐢辨敞鍐屽畬鎴愶級
   * 鐗瑰埆閫傜敤浜庨渶瑕乄ebhook鍥炶皟鐨勫満鏅?   *
   * @param task 瑕佹墽琛岀殑浠诲姟
   * @param executorService 鎵ц鍣?   */
  public void executeAfterWebInterfaceReady(Runnable task, ExecutorService executorService) {
    CompletableFuture.runAsync(() -> {
      try {
        log.info("绛夊緟Web鎺ュ彛瀹屽叏灏辩华...");
        
        // 绛夊緟Web瀹瑰櫒鍚姩
        Thread.sleep(3000);
        
        // 妫€鏌ュ叧閿甒eb缁勪欢
        String[] criticalBeans = {
            "dispatcherServlet",
            "requestMappingHandlerMapping",
            "requestMappingHandlerAdapter"
        };
        
        for (int attempt = 0; attempt < 10; attempt++) {
          boolean allReady = true;
          for (String beanName : criticalBeans) {
            if (!applicationContext.containsBean(beanName)) {
              allReady = false;
              break;
            }
          }
          
          if (allReady) {
            // 棰濆绛夊緟锛岀‘淇濇墍鏈塁ontroller閮藉凡娉ㄥ唽
            Thread.sleep(2000);
            
            // 妫€鏌ユ槸鍚︽湁娉ㄥ唽鐨凥andler
            try {
              Object handlerMapping = applicationContext.getBean("requestMappingHandlerMapping");
              if (handlerMapping != null) {
                java.lang.reflect.Method getHandlerMethods = handlerMapping.getClass().getMethod("getHandlerMethods");
                Object handlerMethods = getHandlerMethods.invoke(handlerMapping);
                if (handlerMethods != null) {
                  log.info("Web鎺ュ彛宸插畬鍏ㄥ氨缁紝鎵€鏈塁ontroller宸叉敞鍐岋紝寮€濮嬫墽琛屼换鍔?);
                  task.run();
                  return;
                }
              }
            } catch (Exception e) {
              log.debug("妫€鏌andlerMapping鏃跺嚭閿? {}", e.getMessage());
            }
          }
          
          log.debug("Web鎺ュ彛灏氭湭瀹屽叏灏辩华锛岀瓑寰呬腑... (绗瑊}娆℃鏌?", attempt + 1);
          Thread.sleep(1000);
        }
        
        log.warn("绛夊緟Web鎺ュ彛灏辩华瓒呮椂锛屽己鍒舵墽琛屼换鍔?);
        task.run();
        
      } catch (InterruptedException e) {
        Thread.currentThread().interrupt();
        log.warn("绛夊緟Web鎺ュ彛灏辩华琚腑鏂?, e);
      } catch (Exception e) {
        log.error("绛夊緟Web鎺ュ彛灏辩华澶辫触", e);
        task.run();
      }
    }, executorService);
  }
}

