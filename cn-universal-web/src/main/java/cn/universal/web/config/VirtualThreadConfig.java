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

import cn.universal.common.constant.IoTConstant;
import java.util.concurrent.Executor;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ThreadFactory;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.MDC;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.core.task.TaskDecorator;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.annotation.SchedulingConfigurer;
import org.springframework.scheduling.config.ScheduledTaskRegistrar;
import org.springframework.scheduling.concurrent.ThreadPoolTaskScheduler;
import org.springframework.web.context.request.RequestAttributes;
import org.springframework.web.context.request.RequestContextHolder;

/**
 * 铏氭嫙绾跨▼閰嶇疆 - Spring Boot 3.5 + JDK 21 鏂扮壒鎬? *
 * <p>铏氭嫙绾跨▼浼樺娍锛? * <ul>
 *   <li>杞婚噺绾э細鍙垱寤烘暟鐧句竾涓櫄鎷熺嚎绋?/li>
 *   <li>楂樻€ц兘锛欼/O瀵嗛泦鍨嬩换鍔℃€ц兘澶у箙鎻愬崌</li>
 *   <li>绠€鍖栫紪绋嬶細鏃犻渶鎵嬪姩绠＄悊绾跨▼姹?/li>
 *   <li>閫傚悎IoT鍦烘櫙锛氬ぇ閲忓苟鍙戣繛鎺ュ鐞?/li>
 * </ul>
 *
 * <p><b>娉ㄦ剰锛?/b>@EnableAsync 宸插湪涓诲惎鍔ㄧ被涓叏灞€鍚敤锛屾澶勬棤闇€閲嶅閰嶇疆</p>
 *
 * <p><b>瀹氭椂浠诲姟閰嶇疆锛?/b>瀹炵幇 SchedulingConfigurer 鎺ュ彛锛屽叏灞€閰嶇疆 @Scheduled 娉ㄨВ鐨勭嚎绋嬫睜</p>
 */
@Slf4j
@Configuration
public class VirtualThreadConfig implements SchedulingConfigurer {

  /** 涓昏铏氭嫙绾跨▼鎵ц鍣?- 鐢ㄤ簬涓€鑸紓姝ヤ换鍔?*/
  @Bean("virtualThreadExecutor")
  @Primary
  public ExecutorService virtualThreadExecutor() {
    return Executors.newVirtualThreadPerTaskExecutor();
  }

  /** 鍛藉悕铏氭嫙绾跨▼鎵ц鍣?- 鐢ㄤ簬闇€瑕佺壒瀹氬懡鍚嶇殑浠诲姟 */
  @Bean("namedVirtualThreadExecutor")
  public ExecutorService namedVirtualThreadExecutor() {
    ThreadFactory factory = Thread.ofVirtual().name("IoT-vt-", 0).factory();
    return Executors.newThreadPerTaskExecutor(factory);
  }

  /** 铏氭嫙绾跨▼璋冨害鍣?- 鐢ㄤ簬瀹氭椂浠诲姟 */
  @Bean("virtualScheduledExecutor")
  public ScheduledExecutorService virtualScheduledExecutor() {
    ThreadPoolTaskScheduler scheduler = new ThreadPoolTaskScheduler();
    scheduler.setPoolSize(10);
    scheduler.setThreadNamePrefix("IoT-scheduled-vt-");
    scheduler.setVirtualThreads(true); // 鍚敤铏氭嫙绾跨▼
    scheduler.setTaskDecorator(new VirtualThreadTaskDecorator());
    scheduler.initialize();
    return scheduler.getScheduledExecutor();
  }

  /** 榛樿寮傛鎵ц鍣?- 鏀寔涓婁笅鏂囦紶閫?*/
  @Bean("taskExecutor")
  public Executor taskExecutor() {
    ExecutorService virtualExecutor = Executors.newVirtualThreadPerTaskExecutor();
    return new VirtualThreadContextExecutor(virtualExecutor);
  }

  /**
   * 鍏ㄥ眬閰嶇疆 @Scheduled 瀹氭椂浠诲姟鐨勭嚎绋嬫睜
   *
   * <p>閲嶈锛氳繖涓厤缃細瑕嗙洊 Spring 榛樿鐨勫崟绾跨▼璋冨害鍣紝
   * 璁╂墍鏈?@Scheduled 娉ㄨВ鐨勪换鍔￠兘浣跨敤铏氭嫙绾跨▼鎵ц</p>
   *
   * <p>浼樺娍锛?   * <ul>
   *   <li>骞跺彂鎵ц锛氬涓畾鏃朵换鍔′笉浼氫簰鐩搁樆濉?/li>
   *   <li>铏氭嫙绾跨▼锛氳交閲忕骇锛屽彲鏀寔澶ч噺骞跺彂浠诲姟</li>
   *   <li>涓婁笅鏂囦紶閫掞細鑷姩浼犻€?MDC 鍜岃姹備笂涓嬫枃</li>
   * </ul>
   */
  @Override
  public void configureTasks(ScheduledTaskRegistrar taskRegistrar) {
    ThreadPoolTaskScheduler scheduler = new ThreadPoolTaskScheduler();
    scheduler.setPoolSize(20); // 鏍稿績绾跨▼鏁帮紝鏍规嵁瀹氭椂浠诲姟鏁伴噺璋冩暣
    scheduler.setThreadNamePrefix("Scheduled-VT-");
    scheduler.setVirtualThreads(true); // 鍚敤铏氭嫙绾跨▼
    scheduler.setTaskDecorator(new VirtualThreadTaskDecorator());
    scheduler.setWaitForTasksToCompleteOnShutdown(true);
    scheduler.setAwaitTerminationSeconds(60);
    scheduler.initialize();

    taskRegistrar.setTaskScheduler(scheduler);
    log.info("鉁?宸查厤缃?@Scheduled 鍏ㄥ眬铏氭嫙绾跨▼璋冨害鍣? poolSize=20, virtualThreads=true");
  }

  /** 铏氭嫙绾跨▼浠诲姟瑁呴グ鍣?- 浼犻€扢DC鍜岃姹備笂涓嬫枃 */
  public static class VirtualThreadTaskDecorator implements TaskDecorator {

    @Override
    public Runnable decorate(Runnable runnable) {
      String traceId = MDC.get("traceId");
      RequestAttributes requestAttributes = RequestContextHolder.getRequestAttributes();

      return () -> {
        try {
          // 浼犻€扢DC涓婁笅鏂?          if (traceId != null) {
            MDC.put("traceId", traceId);
          }
          // 浼犻€掕姹備笂涓嬫枃
          if (requestAttributes != null) {
            RequestContextHolder.setRequestAttributes(requestAttributes);
          }
          runnable.run();
        } finally {
          MDC.clear();
          RequestContextHolder.resetRequestAttributes();
        }
      };
    }
  }

  /** 铏氭嫙绾跨▼涓婁笅鏂囨墽琛屽櫒 - 鍖呰铏氭嫙绾跨▼鎵ц鍣?*/
  public static class VirtualThreadContextExecutor implements Executor {

    private final ExecutorService delegate;

    public VirtualThreadContextExecutor(ExecutorService delegate) {
      this.delegate = delegate;
    }

    @Override
    public void execute(Runnable command) {
      String traceId = MDC.get(IoTConstant.TRACE_ID);
      RequestAttributes requestAttributes = RequestContextHolder.getRequestAttributes();

      delegate.execute(
          () -> {
            try {
              if (traceId != null) {
                MDC.put(IoTConstant.TRACE_ID, traceId);
              }
              if (requestAttributes != null) {
                RequestContextHolder.setRequestAttributes(requestAttributes);
              }
              command.run();
            } finally {
              MDC.clear();
              RequestContextHolder.resetRequestAttributes();
            }
          });
    }
  }
}

