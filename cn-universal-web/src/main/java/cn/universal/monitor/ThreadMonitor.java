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

package cn.universal.monitor;

import java.lang.management.ManagementFactory;
import java.lang.management.ThreadInfo;
import java.lang.management.ThreadMXBean;
import java.util.concurrent.atomic.AtomicLong;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/**
 * 绾跨▼鐩戞帶鍣?鐢ㄤ簬妫€娴嬫閿併€佺嚎绋嬮樆濉炵瓑闂
 *
 * @author gitee.com/LiexIoT
 * @version 1.0
 * @since 2025/1/20
 */
@Slf4j
@Component
public class ThreadMonitor {

  private final ThreadMXBean threadMXBean = ManagementFactory.getThreadMXBean();
  private final AtomicLong lastThreadCount = new AtomicLong(0);
  private final AtomicLong lastDeadlockCount = new AtomicLong(0);

  /** 姣?0绉掓鏌ヤ竴娆＄嚎绋嬬姸鎬?*/
  @Scheduled(fixedRate = 30000)
  public void monitorThreads() {
    try {
      // 妫€鏌ユ閿?      long[] deadlockedThreadIds = threadMXBean.findDeadlockedThreads();
      if (deadlockedThreadIds != null && deadlockedThreadIds.length > 0) {
        log.error("妫€娴嬪埌姝婚攣锛佹閿佺嚎绋嬫暟閲? {}", deadlockedThreadIds.length);
        for (long threadId : deadlockedThreadIds) {
          ThreadInfo threadInfo = threadMXBean.getThreadInfo(threadId);
          if (threadInfo != null) {
            log.error("姝婚攣绾跨▼: {} - {}", threadInfo.getThreadName(), threadInfo.getThreadState());
          }
        }
      }

      // 妫€鏌ョ嚎绋嬫暟閲忓彉鍖?      int threadCount = threadMXBean.getThreadCount();
      long lastCount = lastThreadCount.get();
      if (lastCount > 0 && threadCount > lastCount + 50) {
        log.warn(
            "绾跨▼鏁伴噺寮傚父澧為暱锛佸綋鍓? {}, 涓婃: {}, 澧為暱: {}", threadCount, lastCount, threadCount - lastCount);
      }
      lastThreadCount.set(threadCount);

      // 妫€鏌ラ暱鏃堕棿杩愯鐨勭嚎绋?      ThreadInfo[] threadInfos = threadMXBean.dumpAllThreads(false, false);
      for (ThreadInfo threadInfo : threadInfos) {
        if (threadInfo.getThreadState() == Thread.State.BLOCKED) {
          log.warn(
              "妫€娴嬪埌闃诲绾跨▼: {} - 闃诲鏃堕棿: {}ms", threadInfo.getThreadName(), threadInfo.getBlockedTime());
        }
      }

      // 瀹氭湡鎵撳嵃绾跨▼缁熻淇℃伅
      if (System.currentTimeMillis() % 300000 < 30000) { // 姣?鍒嗛挓鎵撳嵃涓€娆?        log.debug(
            "绾跨▼缁熻 - 鎬绘暟: {}, 瀹堟姢绾跨▼: {}, 宄板€? {}",
            threadMXBean.getThreadCount(),
            threadMXBean.getDaemonThreadCount(),
            threadMXBean.getPeakThreadCount());
      }

    } catch (Exception e) {
      log.error("绾跨▼鐩戞帶寮傚父", e);
    }
  }

  /** 鑾峰彇绾跨▼杞偍 */
  public String getThreadDump() {
    try {
      ThreadInfo[] threadInfos = threadMXBean.dumpAllThreads(true, true);
      StringBuilder sb = new StringBuilder();
      sb.append("=== 绾跨▼杞偍 ===\n");

      for (ThreadInfo threadInfo : threadInfos) {
        sb.append(
            String.format(
                "绾跨▼: %s (ID: %d, 鐘舵€? %s)\n",
                threadInfo.getThreadName(), threadInfo.getThreadId(), threadInfo.getThreadState()));

        if (threadInfo.getLockName() != null) {
          sb.append(String.format("  绛夊緟閿? %s\n", threadInfo.getLockName()));
        }

        if (threadInfo.getLockOwnerName() != null) {
          sb.append(String.format("  閿佹寔鏈夎€? %s\n", threadInfo.getLockOwnerName()));
        }

        StackTraceElement[] stackTrace = threadInfo.getStackTrace();
        if (stackTrace.length > 0) {
          sb.append("  鍫嗘爤:\n");
          for (int i = 0; i < Math.min(stackTrace.length, 10); i++) {
            sb.append(String.format("    %s\n", stackTrace[i]));
          }
        }
        sb.append("\n");
      }

      return sb.toString();
    } catch (Exception e) {
      log.error("鑾峰彇绾跨▼杞偍澶辫触", e);
      return "鑾峰彇绾跨▼杞偍澶辫触: " + e.getMessage();
    }
  }

  /** 妫€鏌ユ槸鍚︽湁姝婚攣 */
  public boolean hasDeadlock() {
    try {
      long[] deadlockedThreadIds = threadMXBean.findDeadlockedThreads();
      return deadlockedThreadIds != null && deadlockedThreadIds.length > 0;
    } catch (Exception e) {
      log.error("妫€鏌ユ閿佸け璐?, e);
      return false;
    }
  }

  /** 鑾峰彇绾跨▼缁熻淇℃伅 */
  public ThreadStats getThreadStats() {
    return ThreadStats.builder()
        .totalThreads(threadMXBean.getThreadCount())
        .daemonThreads(threadMXBean.getDaemonThreadCount())
        .peakThreads(threadMXBean.getPeakThreadCount())
        .hasDeadlock(hasDeadlock())
        .build();
  }

  /** 绾跨▼缁熻淇℃伅 */
  public static class ThreadStats {

    private final int totalThreads;
    private final int daemonThreads;
    private final int peakThreads;
    private final boolean hasDeadlock;

    public ThreadStats(int totalThreads, int daemonThreads, int peakThreads, boolean hasDeadlock) {
      this.totalThreads = totalThreads;
      this.daemonThreads = daemonThreads;
      this.peakThreads = peakThreads;
      this.hasDeadlock = hasDeadlock;
    }

    public static Builder builder() {
      return new Builder();
    }

    public int getTotalThreads() {
      return totalThreads;
    }

    public int getDaemonThreads() {
      return daemonThreads;
    }

    public int getPeakThreads() {
      return peakThreads;
    }

    public boolean isHasDeadlock() {
      return hasDeadlock;
    }

    public static class Builder {

      private int totalThreads;
      private int daemonThreads;
      private int peakThreads;
      private boolean hasDeadlock;

      public Builder totalThreads(int totalThreads) {
        this.totalThreads = totalThreads;
        return this;
      }

      public Builder daemonThreads(int daemonThreads) {
        this.daemonThreads = daemonThreads;
        return this;
      }

      public Builder peakThreads(int peakThreads) {
        this.peakThreads = peakThreads;
        return this;
      }

      public Builder hasDeadlock(boolean hasDeadlock) {
        this.hasDeadlock = hasDeadlock;
        return this;
      }

      public ThreadStats build() {
        return new ThreadStats(totalThreads, daemonThreads, peakThreads, hasDeadlock);
      }
    }
  }
}

