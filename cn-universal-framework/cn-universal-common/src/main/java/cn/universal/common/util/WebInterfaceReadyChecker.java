/*
 *
 * Copyright (c) 2025, LiexIoT. All Rights Reserved.
 *
 * @Description: Web鎺ュ彛灏辩华妫€鏌ュ櫒
 * @Author: gitee.com/LiexIoT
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
import org.springframework.web.servlet.mvc.method.annotation.RequestMappingHandlerMapping;

/**
 * Web鎺ュ彛灏辩华妫€鏌ュ櫒
 * 涓撻棬鐢ㄤ簬妫€鏌eb鎺ュ彛鏄惁瀹屽叏灏辩华锛岀壒鍒€傜敤浜嶹ebhook鍦烘櫙
 *
 * @author gitee.com/LiexIoT
 * @version 1.0
 * @since 2025/1/15
 */
@Slf4j
@Component
public class WebInterfaceReadyChecker {

    @Autowired
    private ApplicationContext applicationContext;

    /**
     * 妫€鏌eb鎺ュ彛鏄惁瀹屽叏灏辩华
     *
     * @return true濡傛灉Web鎺ュ彛宸插氨缁紝false鍚﹀垯
     */
    public boolean isWebInterfaceReady() {
        try {
            // 1. 妫€鏌ュ叧閿甒eb缁勪欢
            String[] criticalBeans = {
                "dispatcherServlet",
                "requestMappingHandlerMapping",
                "requestMappingHandlerAdapter"
            };
            
            for (String beanName : criticalBeans) {
                if (!applicationContext.containsBean(beanName)) {
                    log.debug("Web缁勪欢 {} 灏氭湭灏辩华", beanName);
                    return false;
                }
            }
            
            // 2. 妫€鏌equestMappingHandlerMapping鏄惁宸插畬鍏ㄥ垵濮嬪寲
            RequestMappingHandlerMapping handlerMapping = 
                applicationContext.getBean(RequestMappingHandlerMapping.class);
            
            if (handlerMapping == null) {
                log.debug("RequestMappingHandlerMapping 灏氭湭灏辩华");
                return false;
            }
            
            // 3. 妫€鏌ユ槸鍚︽湁娉ㄥ唽鐨凥andler
            try {
                var handlerMethods = handlerMapping.getHandlerMethods();
                if (handlerMethods == null || handlerMethods.isEmpty()) {
                    log.debug("灏氭湭鏈塇andler娉ㄥ唽");
                    return false;
                }
                
                // 4. 妫€鏌ユ槸鍚︽湁Webhook鐩稿叧鐨凜ontroller
                boolean hasWebhookController = handlerMethods.entrySet().stream()
                    .anyMatch(entry -> {
                        String path = entry.getKey().toString();
                        return path.contains("webhook") || 
                               path.contains("callback") || 
                               path.contains("hook");
                    });
                
                if (hasWebhookController) {
                    log.info("妫€娴嬪埌Webhook鐩稿叧Controller宸叉敞鍐?);
                } else {
                    log.debug("鏈娴嬪埌Webhook鐩稿叧Controller");
                }
                
                log.info("Web鎺ュ彛宸插畬鍏ㄥ氨缁紝鍏辨敞鍐?{} 涓狧andler", handlerMethods.size());
                return true;
                
            } catch (Exception e) {
                log.debug("妫€鏌andlerMapping鏃跺嚭閿? {}", e.getMessage());
                return false;
            }
            
        } catch (Exception e) {
            log.debug("妫€鏌eb鎺ュ彛鐘舵€佹椂鍑洪敊: {}", e.getMessage());
            return false;
        }
    }

    /**
     * 绛夊緟Web鎺ュ彛灏辩华
     *
     * @param maxWaitSeconds 鏈€澶х瓑寰呯鏁?     * @param checkIntervalMs 妫€鏌ラ棿闅旀绉掓暟
     * @return true濡傛灉Web鎺ュ彛鍦ㄦ寚瀹氭椂闂村唴灏辩华锛宖alse鍚﹀垯
     */
    public boolean waitForWebInterfaceReady(int maxWaitSeconds, long checkIntervalMs) {
        long startTime = System.currentTimeMillis();
        long maxWaitMs = maxWaitSeconds * 1000L;
        
        while (System.currentTimeMillis() - startTime < maxWaitMs) {
            if (isWebInterfaceReady()) {
                return true;
            }
            
            try {
                Thread.sleep(checkIntervalMs);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                log.warn("绛夊緟Web鎺ュ彛灏辩华琚腑鏂?);
                return false;
            }
        }
        
        log.warn("绛夊緟Web鎺ュ彛灏辩华瓒呮椂 ({}绉?", maxWaitSeconds);
        return false;
    }

    /**
     * 寮傛绛夊緟Web鎺ュ彛灏辩华鍚庢墽琛屼换鍔?     *
     * @param task 瑕佹墽琛岀殑浠诲姟
     * @param executorService 鎵ц鍣?     * @param maxWaitSeconds 鏈€澶х瓑寰呯鏁?     */
    public void executeAfterWebInterfaceReady(Runnable task, ExecutorService executorService, int maxWaitSeconds) {
        CompletableFuture.runAsync(() -> {
            try {
                log.info("绛夊緟Web鎺ュ彛瀹屽叏灏辩华...");
                
                // 鍏堢瓑寰呬竴娈垫椂闂磋Web瀹瑰櫒鍚姩
                Thread.sleep(2000);
                
                // 绛夊緟Web鎺ュ彛灏辩华
                boolean ready = waitForWebInterfaceReady(maxWaitSeconds, 1000);
                
                if (ready) {
                    log.info("Web鎺ュ彛宸插畬鍏ㄥ氨缁紝寮€濮嬫墽琛屼换鍔?);
                    task.run();
                } else {
                    log.warn("Web鎺ュ彛灏辩华瓒呮椂锛屽己鍒舵墽琛屼换鍔?);
                    task.run();
                }
                
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                log.warn("绛夊緟Web鎺ュ彛灏辩华琚腑鏂?, e);
            } catch (Exception e) {
                log.error("绛夊緟Web鎺ュ彛灏辩华澶辫触", e);
                task.run();
            }
        }, executorService);
    }

    /**
     * 寮傛绛夊緟Web鎺ュ彛灏辩华鍚庢墽琛屼换鍔★紙浣跨敤榛樿鍙傛暟锛?     *
     * @param task 瑕佹墽琛岀殑浠诲姟
     * @param executorService 鎵ц鍣?     */
    public void executeAfterWebInterfaceReady(Runnable task, ExecutorService executorService) {
        executeAfterWebInterfaceReady(task, executorService, 15); // 榛樿绛夊緟15绉?    }
}

