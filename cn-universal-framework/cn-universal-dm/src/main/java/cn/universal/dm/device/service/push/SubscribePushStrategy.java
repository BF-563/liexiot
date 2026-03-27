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

package cn.universal.dm.device.service.push;

import cn.hutool.core.util.StrUtil;
import cn.hutool.http.Header;
import cn.hutool.http.HttpRequest;
import cn.hutool.http.HttpResponse;
import cn.hutool.http.HttpUtil;
import cn.universal.dm.device.entity.IoTPushResult;
import cn.universal.persistence.base.BaseUPRequest;
import cn.universal.persistence.entity.IoTDeviceSubscribe;
import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;
import java.util.List;
import java.util.concurrent.TimeUnit;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * HTTP璁㈤槄鎺ㄩ€佺瓥鐣ュ疄鐜? *
 * @author gitee.com/LiexIoT
 * @version 1.0
 * @since 2025/1/9
 */
@Slf4j
@Component
public class SubscribePushStrategy implements PushStrategy {

  /** HTTP璇锋眰瓒呮椂鏃堕棿锛堟绉掞級 */
  private static final Integer HTTP_TIME_OUT = 1200;

  /** URL榛戝悕鍗曠紦瀛?*/
  private static final Cache<String, Integer> blockUrl =
      Caffeine.newBuilder().expireAfterWrite(5, TimeUnit.MINUTES).maximumSize(256).build();

  /** 瓒呰繃澶辫触娆℃暟鍒欏叆榛戝悕鍗?*/
  private static final Integer BLOCK_COUNT = 30;

  private static final String CACHE_NOTICE = "DNotice:";

  @Override
  public IoTPushResult execute(BaseUPRequest request, String messageJson) {

    // 璁㈤槄鐨勬帹閫?    try {
      Object devSubObj = request.getDevSubscribe();
      if (devSubObj != null) {
        List<IoTDeviceSubscribe> subscribes = (List<IoTDeviceSubscribe>) devSubObj;
        for (IoTDeviceSubscribe subscribe : subscribes) {
          if (StrUtil.isBlank(subscribe.getUrl())) {
            log.warn("[HTTP璁㈤槄鎺ㄩ€乚 URL涓虹┖锛岃烦杩囨帹閫?);
            return IoTPushResult.failed(
                request.getIoTDeviceDTO().getThirdPlatform(),
                request.getProductKey(),
                request.getIotId(),
                "Subscribe",
                messageJson,
                "URL涓虹┖",
                "URL_EMPTY");
          }

          // 妫€鏌RL鏄惁琚喕缁?          if (isUrlBlocked(subscribe.getUrl())) {
            log.warn("[HTTP璁㈤槄鎺ㄩ€乚 URL {} 鍥犲娆℃帹閫佸け璐ュ凡琚喕缁?, subscribe.getUrl());
            return IoTPushResult.failed(
                request.getIoTDeviceDTO().getThirdPlatform(),
                request.getProductKey(),
                request.getIotId(),
                "Subscribe",
                messageJson,
                "URL宸茶鍐荤粨",
                "URL_BLOCKED");
          }

          // 鍒涘缓HTTP璇锋眰
          HttpRequest httpRequest = HttpUtil.createPost(subscribe.getUrl());
          httpRequest.timeout(HTTP_TIME_OUT);

          // 娣诲姞鏃堕棿鎴冲拰绛惧悕
          String timestamp = String.valueOf(System.currentTimeMillis());
          //      String signature = String.valueOf((timestamp + httpConfig.getUrl()).hashCode());
          httpRequest.header("X-Timestamp", timestamp);
          //      httpRequest.header("X-Signature", signature);
          httpRequest.header(Header.CONTENT_TYPE, "application/json");

          // 璁剧疆璇锋眰浣?          httpRequest.body(messageJson);

          // 鎵ц璇锋眰
          HttpResponse response = httpRequest.execute();
          String result = response.body();

          // 妫€鏌ュ搷搴旂姸鎬?          if (response == null || response.getStatus() != 200) {
            log.warn(
                "[HTTP璁㈤槄鎺ㄩ€乚 鎺ㄩ€佸け璐? url={}, status={}, response={}",
                subscribe.getUrl(),
                response != null ? response.getStatus() : "null",
                result);
            countFail(subscribe.getUrl());
            return IoTPushResult.failed(
                request.getIoTDeviceDTO().getThirdPlatform(),
                request.getProductKey(),
                request.getIotId(),
                "Subscribe",
                messageJson,
                "HTTP鐘舵€佺爜閿欒: " + (response != null ? response.getStatus() : "null"),
                "HTTP_ERROR");
          }

          log.info("[HTTP璁㈤槄鎺ㄩ€乚 鎺ㄩ€佹垚鍔? url={}, deviceId={}", subscribe.getUrl(), request.getIotId());
          removeSuccess(subscribe.getUrl());
        }
      }

      // 濡傛灉娌℃湁璁㈤槄鎴栨墍鏈夎闃呴兘鎴愬姛锛岃繑鍥炴垚鍔?      return IoTPushResult.success(
          request.getIoTDeviceDTO().getThirdPlatform(),
          request.getProductKey(),
          request.getIotId(),
          "Subscribe",
          messageJson,
          System.currentTimeMillis());

    } catch (Exception e) {
      log.error("[HTTP璁㈤槄鎺ㄩ€乚 鎺ㄩ€佸け璐? {}", request.getIotId(), e);
      return IoTPushResult.failed(
          request.getIoTDeviceDTO().getThirdPlatform(),
          request.getProductKey(),
          request.getIotId(),
          "Subscribe",
          messageJson,
          "鎺ㄩ€佸紓甯? " + e.getMessage(),
          "PUSH_EXCEPTION");
    }
  }

  @Override
  public boolean isSupported() {
    return true;
  }

  /** 妫€鏌RL鏄惁琚喕缁?*/
  private boolean isUrlBlocked(String url) {
    return blockUrl.getIfPresent(url) != null && blockUrl.getIfPresent(url) >= BLOCK_COUNT;
  }

  /** 璁板綍澶辫触娆℃暟 */
  private void countFail(String url) {
    int failure = blockUrl.getIfPresent(url) == null ? 0 : (blockUrl.getIfPresent(url) + 1);
    if (failure > BLOCK_COUNT) {
      // 5鍒嗛挓鍙帹閫佷竴娆?      if (blockUrl.getIfPresent(CACHE_NOTICE + url) != null) {
        log.warn("鍦板潃锛歿} 鎺ㄩ€佸け璐ヨ秴杩囬槇鍊?, url);
        blockUrl.put(CACHE_NOTICE + url, 0);
      }
    } else {
      blockUrl.put(url, failure);
    }
  }

  /** 绉婚櫎鎴愬姛璁板綍 */
  private void removeSuccess(String url) {
    if (blockUrl.getIfPresent(url) != null) {
      blockUrl.invalidate(url);
      blockUrl.invalidate(CACHE_NOTICE + url);
    }
  }
}

