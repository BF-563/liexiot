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

import cn.hutool.core.exceptions.ExceptionUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.crypto.digest.MD5;
import cn.hutool.http.Header;
import cn.hutool.http.HttpException;
import cn.hutool.http.HttpRequest;
import cn.hutool.http.HttpResponse;
import cn.hutool.http.HttpUtil;
import cn.universal.dm.device.entity.IoTPushResult;
import cn.universal.persistence.base.BaseUPRequest;
import cn.universal.persistence.entity.bo.UPPushBO;
import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;
import java.util.concurrent.TimeUnit;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * HTTP鎺ㄩ€佺瓥鐣ュ疄鐜? *
 * @author gitee.com/LiexIoT
 * @version 1.0
 * @since 2025/1/9
 */
@Slf4j
@Component
public class HttpPushStrategy implements PushStrategy {

  /** HTTP璇锋眰瓒呮椂鏃堕棿锛堟绉掞級 */
  private static final Integer HTTP_TIME_OUT = 1200;

  /** URL榛戝悕鍗曠紦瀛?*/
  private static final Cache<String, Integer> blockUrl =
      Caffeine.newBuilder().expireAfterWrite(5, TimeUnit.MINUTES).maximumSize(256).build();

  /** 瓒呰繃澶辫触娆℃暟鍒欏叆榛戝悕鍗?*/
  private static final Integer BLOCK_COUNT = 30;

  private static final String CACHE_NOTICE = "DNotice:";

  private UPPushBO.HttpPushConfig httpConfig;

  public void setConfig(UPPushBO.HttpPushConfig httpConfig) {
    this.httpConfig = httpConfig;
  }

  @Override
  public IoTPushResult execute(BaseUPRequest request, String messageJson) {
    if (httpConfig == null) {
      log.warn("[HTTP鎺ㄩ€乚 閰嶇疆涓虹┖锛岃烦杩囨帹閫?);
      return IoTPushResult.failed(
          request.getIoTDeviceDTO().getThirdPlatform(),
          request.getProductKey(),
          request.getIotId(),
          "HTTP",
          messageJson,
          "閰嶇疆涓虹┖",
          "CONFIG_NULL");
    }

    try {
      if (StrUtil.isBlank(httpConfig.getUrl())) {
        log.warn("[HTTP鎺ㄩ€乚 URL涓虹┖锛岃烦杩囨帹閫?);
        return IoTPushResult.failed(
            request.getIoTDeviceDTO().getThirdPlatform(),
            request.getProductKey(),
            request.getIotId(),
            "HTTP",
            messageJson,
            "URL涓虹┖",
            "URL_EMPTY");
      }

      // 妫€鏌RL鏄惁琚喕缁?      if (isUrlBlocked(httpConfig.getUrl())) {
        log.warn("[HTTP鎺ㄩ€乚 URL {} 鍥犲娆℃帹閫佸け璐ュ凡琚喕缁?, httpConfig.getUrl());
        return IoTPushResult.failed(
            request.getIoTDeviceDTO().getThirdPlatform(),
            request.getProductKey(),
            request.getIotId(),
            "HTTP",
            messageJson,
            "URL宸茶鍐荤粨",
            "URL_BLOCKED");
      }

      // 鍒涘缓HTTP璇锋眰
      HttpRequest httpRequest = HttpUtil.createPost(httpConfig.getUrl());
      httpRequest.timeout(HTTP_TIME_OUT);

      // 娣诲姞鏃堕棿鎴冲拰绛惧悕
      String timestamp = String.valueOf(System.currentTimeMillis());
      httpRequest.header("X-Timestamp", timestamp);
      if (StrUtil.isNotBlank(httpConfig.getHeader())
          && StrUtil.isNotBlank(httpConfig.getSecret())) {
        httpRequest.header(httpConfig.getHeader(), httpConfig.getSecret());
      }
      httpRequest.header(Header.CONTENT_TYPE, "application/json");

      // 娣诲姞鑷畾涔夎姹傚ご锛堝鏋滄湁閰嶇疆锛?      if (StrUtil.isNotBlank(httpConfig.getHeader())) {
        httpRequest.header(
            httpConfig.getHeader(),
            StrUtil.isBlank(httpConfig.getSecret())
                ? MD5.create().digestHex(httpConfig.getHeader())
                : httpConfig.getSecret());
      }

      // 璁剧疆璇锋眰浣?      httpRequest.body(messageJson);

      // 鎵ц璇锋眰
      HttpResponse response = httpRequest.execute();
      String result = response.body();

      // 妫€鏌ュ搷搴旂姸鎬?      if (response == null || response.getStatus() != 200) {
        log.warn(
            "[HTTP鎺ㄩ€乚 鎺ㄩ€佸け璐? url={}, status={}, response={}",
            httpConfig.getUrl(),
            response != null ? response.getStatus() : "null",
            result);
        countFail(httpConfig.getUrl());
        return IoTPushResult.failed(
            request.getIoTDeviceDTO().getThirdPlatform(),
            request.getProductKey(),
            request.getIotId(),
            "HTTP",
            messageJson,
            "HTTP鐘舵€佺爜閿欒: " + (response != null ? response.getStatus() : "null"),
            "HTTP_ERROR");
      }
      log.info(
          "[HTTP鎺ㄩ€乚 鎺ㄩ€佹垚鍔? url={}, status={}, messageJson={}",
          httpConfig.getUrl(),
          response != null ? response.getStatus() : "null",
          result);
      removeSuccess(httpConfig.getUrl());

      return IoTPushResult.success(
          request.getIoTDeviceDTO().getThirdPlatform(),
          request.getProductKey(),
          request.getIotId(),
          "HTTP",
          messageJson,
          System.currentTimeMillis());

    } catch (HttpException e) {
      log.warn(
          "[HTTP鎺ㄩ€乚 鎺ㄩ€佸紓甯? url={}, deviceId={}, error={}",
          httpConfig.getUrl(),
          request.getIotId(),
          ExceptionUtil.getRootCause(e));
      countFail(httpConfig.getUrl());
      return IoTPushResult.failed(
          request.getIoTDeviceDTO().getThirdPlatform(),
          request.getProductKey(),
          request.getIotId(),
          "HTTP",
          messageJson,
          "HTTP寮傚父: " + e.getMessage(),
          "HTTP_EXCEPTION");
    } catch (Exception e) {
      log.error("[HTTP鎺ㄩ€乚 鎺ㄩ€佸け璐? {}, url={}", request.getIotId(), httpConfig.getUrl(), e);
      countFail(httpConfig.getUrl());
      return IoTPushResult.failed(
          request.getIoTDeviceDTO().getThirdPlatform(),
          request.getProductKey(),
          request.getIotId(),
          "HTTP",
          messageJson,
          "鎺ㄩ€佸紓甯? " + e.getMessage(),
          "PUSH_EXCEPTION");
    }
  }

  @Override
  public boolean isSupported() {
    return httpConfig != null && httpConfig.isSupport() && httpConfig.isEnable();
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

