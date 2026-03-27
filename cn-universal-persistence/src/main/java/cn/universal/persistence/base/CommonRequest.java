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

package cn.universal.persistence.base;

import cn.hutool.core.date.DateUtil;
import cn.hutool.core.exceptions.ExceptionUtil;
import cn.hutool.crypto.digest.MD5;
import cn.hutool.http.Header;
import cn.hutool.http.HttpException;
import cn.hutool.http.HttpRequest;
import cn.hutool.http.HttpResponse;
import cn.hutool.http.HttpUtil;
import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import lombok.extern.slf4j.Slf4j;

@Slf4j
public class CommonRequest {

  /** http璇锋眰瓒呮椂鏃堕棿 */
  private static final Integer HTTP_TIME_OUT = 1200;

  /** URL鐘舵€佷俊鎭?*/
  public static class UrlStatus {

    private int failureCount = 0;
    private long lastFailureTime = 0;
    private long nextAllowTime = 0;

    public UrlStatus() {}

    public int getFailureCount() {
      return failureCount;
    }

    public void setFailureCount(int failureCount) {
      this.failureCount = failureCount;
    }

    public long getLastFailureTime() {
      return lastFailureTime;
    }

    public void setLastFailureTime(long lastFailureTime) {
      this.lastFailureTime = lastFailureTime;
    }

    public long getNextAllowTime() {
      return nextAllowTime;
    }

    public void setNextAllowTime(long nextAllowTime) {
      this.nextAllowTime = nextAllowTime;
    }
  }

  private static String CACHE_NOTICE = "DNotice:";

  // 瀛樺偍URL鐘舵€佷俊鎭紝30鍒嗛挓鍚庤繃鏈?  private static Cache<String, UrlStatus> urlStatusCache =
      Caffeine.newBuilder().expireAfterWrite(30, TimeUnit.MINUTES).maximumSize(256).build();

  /** 鍒嗙骇闃堝€奸厤缃?*/
  private static final int LEVEL_1_THRESHOLD = 3; // 杞诲井鏁呴殰闃堝€?
  private static final int LEVEL_2_THRESHOLD = 6; // 涓瓑鏁呴殰闃堝€?  private static final int LEVEL_3_THRESHOLD = 10; // 涓ラ噸鏁呴殰闃堝€?
  /** 鍩虹寤惰繜鏃堕棿锛堢锛?*/
  private static final int BASE_DELAY_SECONDS = 30;

  /** 鏈€澶у欢杩熸椂闂达紙鍒嗛挓锛?*/
  private static final int MAX_DELAY_MINUTES = 10;

  private static ExecutorService executor = Executors.newVirtualThreadPerTaskExecutor();

  public static void downTransfer(String url, String body) {
    executor.execute(() -> doRequest(url, body));
  }

  public static String downTransferSync(String url, String body) {
    return doRequest(url, body);
  }

  public static String doRequest(String url, String body) {
    return doRequest(url, body, false);
  }

  public static String doRequest(String url, String body, boolean needMd5) {
    // 妫€鏌RL鏄惁琚檺鍒惰闂?    if (isUrlBlocked(url)) {
      UrlStatus status = urlStatusCache.getIfPresent(url);
      long remainingSeconds = (status.getNextAllowTime() - System.currentTimeMillis()) / 1000;
      log.warn("褰撳墠鍦板潃[{}]鍥犺繛缁け璐}娆★紝鏆傛椂闄愬埗璁块棶锛岃繕闇€绛夊緟{}绉?, url, status.getFailureCount(), remainingSeconds);
      return null;
    }

    try {
      HttpRequest request = HttpUtil.createPost(url);
      request.timeout(HTTP_TIME_OUT);
      String timestamp = String.valueOf(System.currentTimeMillis());
      String signature = MD5.create().digestHex16((timestamp + body));
      request.header("X-Timestamp", timestamp);
      request.header("X-Signature", signature);
      request.header(Header.CONTENT_TYPE, "application/json");
      request.body(body);
      HttpResponse postBody = request.execute();
      String result = postBody.body();
      if (postBody == null || postBody.getStatus() != 200) {
        log.warn("鎺ㄩ€佺涓夋柟澶辫触,url={} body={} 杩斿洖={}", url, body, result);
        handleFailure(url);
        return result;
      }
      log.info("鎺ㄩ€佺涓夋柟鎴愬姛={},鍐呭={}", url, body);
      handleSuccess(url);
      return result;
    } catch (HttpException e) {
      log.warn("鎺ㄩ€佺涓夋柟澶辫触,url={} body={} 寮傚父={}", url, body, ExceptionUtil.getRootCause(e));
      handleFailure(url);
    }
    return null;
  }

  /** 妫€鏌RL鏄惁琚樆姝?*/
  private static boolean isUrlBlocked(String url) {
    UrlStatus status = urlStatusCache.getIfPresent(url);
    if (status == null) {
      return false;
    }

    long currentTime = System.currentTimeMillis();
    return currentTime < status.getNextAllowTime();
  }

  /** 澶勭悊璇锋眰鎴愬姛 */
  private static void handleSuccess(String url) {
    UrlStatus status = urlStatusCache.getIfPresent(url);
    if (status != null) {
      // 鎴愬姛鍚庨噸缃け璐ヨ鏁帮紝浣嗕繚鐣欑姸鎬佷互閬垮厤棰戠箒鍒涘缓瀵硅薄
      status.setFailureCount(0);
      status.setNextAllowTime(0);
      log.debug("URL[{}]璇锋眰鎴愬姛锛岄噸缃け璐ヨ鏁?, url);
    }
  }

  /** 澶勭悊璇锋眰澶辫触 - 鏅鸿兘閫€閬跨瓥鐣?*/
  private static void handleFailure(String url) {
    UrlStatus status = urlStatusCache.getIfPresent(url);
    if (status == null) {
      status = new UrlStatus();
      urlStatusCache.put(url, status);
    }

    status.setFailureCount(status.getFailureCount() + 1);
    status.setLastFailureTime(System.currentTimeMillis());

    int failureCount = status.getFailureCount();
    long delayMillis = calculateDelay(failureCount);
    status.setNextAllowTime(System.currentTimeMillis() + delayMillis);

    String delayInfo = formatDelayInfo(delayMillis);
    log.warn(
        "URL[{}]绗瑊}娆″け璐ワ紝閲囩敤{}绛栫暐锛屼笅娆″彲璁块棶鏃堕棿锛歿}",
        url,
        failureCount,
        getStrategyLevel(failureCount),
        delayInfo);

    // 涓ラ噸鏁呴殰鏃跺彂閫侀€氱煡
    if (failureCount >= LEVEL_3_THRESHOLD) {
      sendFailureNotification(url, failureCount);
    }
  }

  /** 璁＄畻寤惰繜鏃堕棿 - 鎸囨暟閫€閬跨畻娉?*/
  private static long calculateDelay(int failureCount) {
    if (failureCount <= 1) {
      return 0; // 棣栨澶辫触涓嶅欢杩?    }

    long delaySeconds;

    if (failureCount <= LEVEL_1_THRESHOLD) {
      // 杞诲井鏁呴殰锛氱嚎鎬у闀?30s, 60s, 90s
      delaySeconds = failureCount * BASE_DELAY_SECONDS;
    } else if (failureCount <= LEVEL_2_THRESHOLD) {
      // 涓瓑鏁呴殰锛氭寚鏁板闀匡紝浣嗘湁涓婇檺
      delaySeconds = (long) (BASE_DELAY_SECONDS * Math.pow(2, failureCount - LEVEL_1_THRESHOLD));
    } else {
      // 涓ラ噸鏁呴殰锛氬浐瀹氶暱鏃堕棿寤惰繜
      delaySeconds = MAX_DELAY_MINUTES * 60;
    }

    // 闄愬埗鏈€澶у欢杩熸椂闂?    delaySeconds = Math.min(delaySeconds, MAX_DELAY_MINUTES * 60);

    return delaySeconds * 1000; // 杞崲涓烘绉?  }

  /** 鑾峰彇绛栫暐绾у埆鎻忚堪 */
  private static String getStrategyLevel(int failureCount) {
    if (failureCount <= LEVEL_1_THRESHOLD) {
      return "杞诲井鏁呴殰-绾挎€ч€€閬?;
    } else if (failureCount <= LEVEL_2_THRESHOLD) {
      return "涓瓑鏁呴殰-鎸囨暟閫€閬?;
    } else {
      return "涓ラ噸鏁呴殰-闀挎椂闂撮檺鍒?;
    }
  }

  /** 鏍煎紡鍖栧欢杩熶俊鎭?*/
  private static String formatDelayInfo(long delayMillis) {
    long seconds = delayMillis / 1000;
    if (seconds < 60) {
      return seconds + "绉掑悗";
    } else {
      long minutes = seconds / 60;
      long remainingSeconds = seconds % 60;
      if (remainingSeconds == 0) {
        return minutes + "鍒嗛挓鍚?;
      } else {
        return minutes + "鍒? + remainingSeconds + "绉掑悗";
      }
    }
  }

  /** 鍙戦€佸け璐ラ€氱煡 */
  private static void sendFailureNotification(String url, int failureCount) {
    String noticeKey = CACHE_NOTICE + url;
    UrlStatus noticeStatus = urlStatusCache.getIfPresent(noticeKey);

    // 姣忓皬鏃舵渶澶氬彂閫佷竴娆￠€氱煡
    if (noticeStatus == null
        || (System.currentTimeMillis() - noticeStatus.getLastFailureTime())
            > TimeUnit.HOURS.toMillis(1)) {

      log.error("涓ラ噸鏁呴殰璀﹀憡锛歎RL[{}]杩炵画澶辫触{}娆★紝宸茶繘鍏ラ暱鏃堕棿闄愬埗鐘舵€?, url, failureCount);

      // 璁板綍閫氱煡鏃堕棿
      UrlStatus newNoticeStatus = new UrlStatus();
      newNoticeStatus.setLastFailureTime(System.currentTimeMillis());
      urlStatusCache.put(noticeKey, newNoticeStatus);

      // TODO: 闆嗘垚閽夐拤/浼佸井绛夐€氱煡
      // DingTalkUtil.send("涓ラ噸鏁呴殰锛氬湴鍧€ " + url + " 杩炵画澶辫触 " + failureCount + " 娆?);
    }
  }

  private static void md5(String body, boolean needMd5, HttpRequest request) {
    if (needMd5) {
      String now = DateUtil.now();
      request.header("times", now);
      request.header("cn-universal-sign", MD5.create().digestHex(body + now));
    }
  }
}

