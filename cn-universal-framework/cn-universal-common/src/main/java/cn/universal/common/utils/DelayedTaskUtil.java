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

package cn.universal.common.utils;

import static cn.hutool.script.ScriptUtil.eval;

import java.lang.reflect.Method;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import java.util.stream.Collectors;
import javax.script.ScriptContext;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;

/**
 * 寤惰繜浠诲姟宸ュ叿绫?- 浣跨敤Spring閰嶇疆鐨勮櫄鎷熺嚎绋?@Author gitee.com/LiexIoT
 *
 * @since 2019骞?7鏈?4鏃?涓婂崍09:49
 */
@Slf4j
@Component
public class DelayedTaskUtil {

  @Autowired
  @Qualifier("virtualScheduledExecutor")
  private ScheduledExecutorService scheduledExecutor;

  // 浣跨敤Spring閰嶇疆鐨勮櫄鎷熺嚎绋嬫墽琛屽櫒
  @Autowired
  @Qualifier("virtualThreadExecutor")
  private ExecutorService scriptExecutor;

  /**
   * 娣诲姞寤惰繜浠诲姟
   *
   * @param command 瑕佹墽琛岀殑浠诲姟
   * @param delay 寤惰繜鏃堕棿
   * @param unit 鏃堕棿鍗曚綅
   */
  public void putTask(Runnable command, long delay, TimeUnit unit) {
    log.info(
        "[CORE][瀹氭椂浠诲姟] 绾跨▼: {}, 鎵ц寤惰繜浠诲姟, 鏃堕棿: {}, 寤惰繜: {} {}",
        Thread.currentThread().getName(),
        LocalDateTime.now(),
        delay,
        unit.name().toLowerCase());

    // 浣跨敤Spring閰嶇疆鐨勮櫄鎷熺嚎绋嬭皟搴﹀櫒
    scheduledExecutor.schedule(command, delay, unit);
  }

  /**
   * 娣诲姞鍥哄畾棰戠巼鐨勯噸澶嶄换鍔?   *
   * @param command 瑕佹墽琛岀殑浠诲姟
   * @param initialDelay 鍒濆寤惰繜鏃堕棿
   * @param period 閲嶅鍛ㄦ湡
   * @param unit 鏃堕棿鍗曚綅
   */
  public void putFixedRateTask(Runnable command, long initialDelay, long period, TimeUnit unit) {
    log.info(
        "[CORE][瀹氭椂浠诲姟] 绾跨▼: {}, 鎵ц鍥哄畾棰戠巼浠诲姟, 鏃堕棿: {}, 鍒濆寤惰繜: {}, 鍛ㄦ湡: {} {}",
        Thread.currentThread().getName(),
        LocalDateTime.now(),
        initialDelay,
        period,
        unit.name().toLowerCase());

    scheduledExecutor.scheduleAtFixedRate(command, initialDelay, period, unit);
  }

  /**
   * 娣诲姞鍥哄畾寤惰繜鐨勯噸澶嶄换鍔?   *
   * @param command 瑕佹墽琛岀殑浠诲姟
   * @param initialDelay 鍒濆寤惰繜鏃堕棿
   * @param delay 閲嶅寤惰繜
   * @param unit 鏃堕棿鍗曚綅
   */
  public void putFixedDelayTask(Runnable command, long initialDelay, long delay, TimeUnit unit) {
    log.info(
        "[CORE][瀹氭椂浠诲姟] 绾跨▼: {}, 鎵ц鍥哄畾寤惰繜浠诲姟, 鏃堕棿: {}, 鍒濆寤惰繜: {}, 寤惰繜: {} {}",
        Thread.currentThread().getName(),
        LocalDateTime.now(),
        initialDelay,
        delay,
        unit.name().toLowerCase());

    scheduledExecutor.scheduleWithFixedDelay(command, initialDelay, delay, unit);
  }

  // 浣跨敤Record浼樺寲鏂规硶淇℃伅
  public record ScriptMethodInfo(String name, Class<?> returnType, List<Class<?>> parameters) {

    public static ScriptMethodInfo from(Method method) {
      return new ScriptMethodInfo(
          method.getName(), method.getReturnType(), Arrays.asList(method.getParameterTypes()));
    }
  }

  // 寮傛鎵ц鑴氭湰
  public CompletableFuture<Object> executeAsync(String script, ScriptContext context) {
    return CompletableFuture.supplyAsync(
        () -> {
          try {
            return eval(script, context);
          } catch (Exception e) {
            log.error("[CORE][瀹氭椂浠诲姟] 鑴氭湰鎵ц澶辫触: {}", script, e);
            throw new RuntimeException("鑴氭湰鎵ц澶辫触", e);
          }
        },
        scriptExecutor);
  }

  // 寮傛鎵ц鑴氭湰锛堝甫瓒呮椂锛?  public CompletableFuture<Object> executeAsyncWithTimeout(
      String script, ScriptContext context, long timeout, TimeUnit unit) {
    CompletableFuture<Object> future = executeAsync(script, context);

    return future
        .orTimeout(timeout, unit)
        .exceptionally(
            throwable -> {
              if (throwable instanceof TimeoutException) {
                log.error("[CORE][瀹氭椂浠诲姟] 鑴氭湰鎵ц瓒呮椂: {}", script);
                throw new RuntimeException("鑴氭湰鎵ц瓒呮椂", throwable);
              }
              throw new RuntimeException("鑴氭湰鎵ц澶辫触", throwable);
            });
  }

  // 鎵归噺寮傛鎵ц鑴氭湰
  public List<CompletableFuture<Object>> executeBatchAsync(
      List<String> scripts, ScriptContext context) {
    return scripts.stream()
        .map(script -> executeAsync(script, context))
        .collect(Collectors.toList());
  }

  // 绛夊緟鎵€鏈夎剼鏈墽琛屽畬鎴?  public List<Object> executeBatchAndWait(List<String> scripts, ScriptContext context) {
    List<CompletableFuture<Object>> futures = executeBatchAsync(scripts, context);

    return futures.stream().map(CompletableFuture::join).collect(Collectors.toList());
  }
}

