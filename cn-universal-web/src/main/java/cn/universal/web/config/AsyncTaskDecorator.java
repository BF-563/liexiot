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
// import java.util.concurrent.Executor;
// import java.util.concurrent.ExecutorService;
// import java.util.concurrent.Executors;
// import java.util.concurrent.ScheduledExecutorService;
// import org.slf4j.MDC;
// import org.springframework.context.annotation.Bean;
// import org.springframework.context.annotation.Configuration;
// import org.springframework.scheduling.concurrent.ThreadPoolTaskScheduler;
// import org.springframework.web.context.request.RequestAttributes;
// import org.springframework.web.context.request.RequestContextHolder;
//
// @Configuration
// public class AsyncTaskDecorator {
//
//  @Bean("virtualThreadExecutor")
//  public ExecutorService virtualThreadExecutor() {
//    return Executors.newVirtualThreadPerTaskExecutor();
//  }
//
//  @Bean("virtualScheduledExecutor")
//  public ScheduledExecutorService virtualScheduledExecutor() {
//    // 浣跨敤Spring Boot鐨凾hreadPoolTaskScheduler锛屾敮鎸佽櫄鎷熺嚎绋?//    ThreadPoolTaskScheduler scheduler = new ThreadPoolTaskScheduler();
//    scheduler.setPoolSize(10);
//    scheduler.setThreadNamePrefix("virtual-scheduled-");
//    scheduler.setVirtualThreads(true); // 鍚敤铏氭嫙绾跨▼
//    scheduler.initialize();
//    return scheduler.getScheduledExecutor();
//  }
//
//  // 璁剧疆榛樿鐨勫紓姝ユ墽琛屽櫒涓鸿櫄鎷熺嚎绋嬶紝骞舵敮鎸丮DC浼犻€掑拰璇锋眰涓婁笅鏂囦紶閫?//  @Bean("taskExecutor")
//  public Executor taskExecutor() {
//    ExecutorService virtualExecutor = Executors.newVirtualThreadPerTaskExecutor();
//    // 杩斿洖鍖呰鍚庣殑Executor锛屾敮鎸丮DC浼犻€掑拰璇锋眰涓婁笅鏂囦紶閫?//    return new Executor() {
//      @Override
//      public void execute(Runnable command) {
//        String traceId = MDC.get("traceId");
//        // 鑾峰彇褰撳墠璇锋眰涓婁笅鏂?//        RequestAttributes requestAttributes = RequestContextHolder.getRequestAttributes();
//
//        virtualExecutor.execute(() -> {
//          try {
//            // 浼犻€扢DC涓婁笅鏂?//            if (traceId != null) {
//              MDC.put("traceId", traceId);
//            }
//            // 浼犻€掕姹備笂涓嬫枃鍒板紓姝ョ嚎绋?//            if (requestAttributes != null) {
//              RequestContextHolder.setRequestAttributes(requestAttributes);
//            }
//            command.run();
//          } finally {
//            // 娓呯悊MDC鍜岃姹備笂涓嬫枃
//            MDC.remove("traceId");
//            RequestContextHolder.resetRequestAttributes();
//          }
//        });
//      }
//    };
//  }
// }

