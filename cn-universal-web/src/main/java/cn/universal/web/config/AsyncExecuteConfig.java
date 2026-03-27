/// *
// *
// * Copyright (c) 2025, LiexIoT. All Rights Reserved.
// *
// * @Description: 鏈枃浠剁敱 gitee.com/LiexIoT 寮€鍙戝苟鎷ユ湁鐗堟潈锛屾湭缁忔巿鏉冧弗绂佹搮鑷晢鐢ㄣ€佸鍒舵垨浼犳挱銆?// * @Author: gitee.com/LiexIoT
// * @Email: wo8335224@gmail.com
// * @Wechat: outlookFil
// *
// *
// */
//
// package cn.universal.web.config;
//
// import java.lang.reflect.Method;
// import java.util.concurrent.Executor;
// import java.util.concurrent.ThreadPoolExecutor;
// import lombok.extern.slf4j.Slf4j;
// import org.springframework.aop.consistent.AsyncUncaughtExceptionHandler;
// import org.springframework.context.annotation.Bean;
// import org.springframework.context.annotation.Configuration;
// import org.springframework.scheduling.annotation.AsyncConfigurer;
// import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
//
// @Configuration
// @Slf4j
// public class AsyncExecuteConfig implements AsyncConfigurer {
//
//  private int corePoolSize;
//
//  private int maxPoolSize;
//
//  private int keepAliveSeconds;
//
//  private int queueCapacity;
//
//  @Bean("taskExecutor")
//  public Executor taskExecutor() {
//    ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
//    //鏍稿績绾跨▼姹犲ぇ灏?//    executor.setCorePoolSize(Runtime.getRuntime().availableProcessors());
//    //鏈€澶х嚎绋嬫暟
//    executor.setMaxPoolSize(Runtime.getRuntime().availableProcessors() * 2);
//    //闃熷垪瀹归噺
//    executor.setQueueCapacity(10);
//    //娲昏穬鏃堕棿
//    executor.setKeepAliveSeconds(60);
//    //绾跨▼鍚嶅瓧鍓嶇紑
//    executor.setThreadNamePrefix("univ-pool-");
//    // 璁剧疆绾跨▼浠诲姟瑁呴グ鍣?//    executor.setTaskDecorator(new AsyncTaskDecorator());
//    // setRejectedExecutionHandler锛氬綋pool宸茬粡杈惧埌max size鐨勬椂鍊欙紝濡備綍澶勭悊鏂颁换鍔?//    // CallerRunsPolicy锛氫笉鍦ㄦ柊绾跨▼涓墽琛屼换鍔★紝鑰屾槸鐢辫皟鐢ㄨ€呮墍鍦ㄧ殑绾跨▼鏉ユ墽琛?//    executor.setRejectedExecutionHandler(new ThreadPoolExecutor.CallerRunsPolicy());
//    executor.setWaitForTasksToCompleteOnShutdown(true);
//    executor.setAwaitTerminationSeconds(60);
//    executor.initialize();
//    return executor;
//  }
//
//  @Override
//  public AsyncUncaughtExceptionHandler getAsyncUncaughtExceptionHandler() {// 寮傛浠诲姟涓紓甯稿鐞?//    return new AsyncUncaughtExceptionHandler() {
//
//      @Override
//      public void handleUncaughtException(Throwable arg0, Method arg1, Object... arg2) {
//        log.error("==========================" + arg0.getMessage() + "=======================",
//            arg0);
//        log.error("exception method:" + arg1.getName());
//      }
//    };
//  }
// }

