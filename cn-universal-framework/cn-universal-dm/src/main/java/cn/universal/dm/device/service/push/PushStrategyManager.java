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

import cn.hutool.json.JSONUtil;
import cn.universal.core.message.UPRequest;
import cn.universal.dm.device.entity.IoTPushResult;
import cn.universal.dm.device.service.push.processor.PushRetryProcessor;
import cn.universal.dm.device.service.push.processor.PushStatisticsProcessor;
import cn.universal.persistence.base.BaseUPRequest;
import cn.universal.persistence.entity.bo.UPPushBO;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * 鎺ㄩ€佺瓥鐣ョ鐞嗗櫒
 *
 * @author gitee.com/LiexIoT
 * @version 1.0
 * @since 2025/1/9
 */
@Slf4j
@Component
public class PushStrategyManager {

  @Autowired private HttpPushStrategy httpPushStrategy;

  @Autowired private MqttPushStrategy mqttPushStrategy;

  @Autowired private KafkaPushStrategy kafkaPushStrategy;

  @Autowired private RocketMQPushStrategy rocketMQPushStrategy;

  @Autowired private UPProcessorManager upProcessorManager;

  @Autowired private PushStatisticsProcessor pushStatisticsProcessor;

  @Autowired private PushRetryProcessor pushRetryProcessor;

  /**
   * 鎵ц鎺ㄩ€?   *
   * @param request 涓婅璇锋眰
   * @param config 鎺ㄩ€侀厤缃?   * @return 鎺ㄩ€佺粨鏋滃垪琛?   */
  public List<IoTPushResult> executePush(BaseUPRequest request, UPPushBO config) {
    if (request == null || config == null) {
      log.warn("[鎺ㄩ€佺瓥鐣ョ鐞嗗櫒] 璇锋眰鎴栭厤缃负绌猴紝璺宠繃鎺ㄩ€?);
      return null;
    }

    String messageJson = JSONUtil.toJsonStr((UPRequest) request);
    log.debug("[鎺ㄩ€佺瓥鐣ョ鐞嗗櫒] 寮€濮嬫帹閫佹秷鎭? {}", request.getIotId());

    List<IoTPushResult> results = new java.util.ArrayList<>();

    // HTTP 鎺ㄩ€?    if (config.getHttp() != null && config.getHttp().isEnable()) {
      httpPushStrategy.setConfig(config.getHttp());
      if (httpPushStrategy.isSupported()) {
        IoTPushResult result = executeSinglePush(httpPushStrategy, request, messageJson, "HTTP");
        if (result != null) {
          results.add(result);
        }
      }
    }

    // MQTT 鎺ㄩ€?    if (config.getMqtt() != null && config.getMqtt().isEnable()) {
      mqttPushStrategy.setConfig(config.getMqtt());
      if (mqttPushStrategy.isSupported()) {
        IoTPushResult result = executeSinglePush(mqttPushStrategy, request, messageJson, "MQTT");
        if (result != null) {
          results.add(result);
        }
      }
    }

    // Kafka 鎺ㄩ€?    if (config.getKafka() != null && config.getKafka().isEnable()) {
      kafkaPushStrategy.setConfig(config.getKafka());
      if (kafkaPushStrategy.isSupported()) {
        IoTPushResult result = executeSinglePush(kafkaPushStrategy, request, messageJson, "Kafka");
        if (result != null) {
          results.add(result);
        }
      }
    }

    // RocketMQ 鎺ㄩ€?    if (config.getRocketMQ() != null && config.getRocketMQ().isEnable()) {
      rocketMQPushStrategy.setConfig(config.getRocketMQ());
      if (rocketMQPushStrategy.isSupported()) {
        IoTPushResult result =
            executeSinglePush(rocketMQPushStrategy, request, messageJson, "RocketMQ");
        if (result != null) {
          results.add(result);
        }
      }
    }

    // 寮傛澶勭悊鎺ㄩ€佺粨鏋?    CompletableFuture.runAsync(
        () -> {
          processPushResults(results, request);
        });

    // 鎵ц鎺ㄩ€佸悗澶勭悊鍣?    upProcessorManager.executeAfterPush(Stream.of(request).collect(Collectors.toList()), results);

    log.debug("[鎺ㄩ€佺瓥鐣ョ鐞嗗櫒] 鎺ㄩ€佸畬鎴? {}", request.getIotId());
    return results;
  }

  /** 鎵ц鍗曚釜鎺ㄩ€佺瓥鐣?*/
  private IoTPushResult executeSinglePush(
      PushStrategy strategy, BaseUPRequest request, String messageJson, String channel) {
    long startTime = System.currentTimeMillis();

    try {
      IoTPushResult result = strategy.execute(request, messageJson);

      // 琛ュ厖鎺ㄩ€佺粨鏋滀俊鎭?      if (result != null) {
        result.setDeviceId(request.getIotId());
        result.setProductKey(request.getProductKey());
        result.setChannel(channel);
        result.setResponseTime(System.currentTimeMillis() - startTime);
        result.setRequestId(request.getIotId() + "_" + System.currentTimeMillis());
      }

      return result;
    } catch (Exception e) {
      log.error("[鎺ㄩ€佺瓥鐣ョ鐞嗗櫒] {} 鎺ㄩ€佸け璐? {}", channel, request.getIotId(), e);

      // 鍒涘缓澶辫触缁撴灉 - 浠庤澶囬厤缃腑鑾峰彇骞冲彴淇℃伅
      String platform = null;
      if (request.getIoTDeviceDTO() != null) {
        platform = request.getIoTDeviceDTO().getThirdPlatform();
      }

      return IoTPushResult.failed(
          platform, // 浠庤澶囬厤缃腑鑾峰彇骞冲彴淇℃伅
          request.getProductKey(),
          request.getIotId(),
          channel,
          messageJson,
          e.getMessage(),
          "PUSH_ERROR");
    }
  }

  /** 澶勭悊鎺ㄩ€佺粨鏋?*/
  private void processPushResults(List<IoTPushResult> results, BaseUPRequest request) {
    if (results == null || results.isEmpty()) {
      return;
    }

    for (IoTPushResult result : results) {
      try {
        // 鍙鐞嗛潪绌虹粨鏋?        if (result != null) {
          // 澶勭悊澶辫触鎺ㄩ€?          if (!result.isOk()) {
            pushRetryProcessor.addToRetryQueue(result);
            pushRetryProcessor.recordFailedPush(result);
            log.warn(
                "[鎺ㄩ€佺瓥鐣ョ鐞嗗櫒] 鎺ㄩ€佸け璐ワ紝宸插姞鍏ラ噸璇曢槦鍒? deviceId={}, channel={}, error={}",
                result.getDeviceId(),
                result.getChannel(),
                result.getErrorMessage());
          } else {
            log.debug(
                "[鎺ㄩ€佺瓥鐣ョ鐞嗗櫒] 鎺ㄩ€佹垚鍔? deviceId={}, channel={}, responseTime={}ms",
                result.getDeviceId(),
                result.getChannel(),
                result.getResponseTime());
          }
        }
      } catch (Exception e) {
        log.error(
            "[鎺ㄩ€佺瓥鐣ョ鐞嗗櫒] 澶勭悊鎺ㄩ€佺粨鏋滃け璐? deviceId={}, channel={}",
            result.getDeviceId(),
            result.getChannel(),
            e);
      }
    }
  }

  /**
   * 鎵归噺鎺ㄩ€?   *
   * @param requests 璇锋眰鍒楄〃
   * @param config 鎺ㄩ€侀厤缃?   * @return 鎵€鏈夋帹閫佺粨鏋?   */
  public List<IoTPushResult> executeBatchPush(List<BaseUPRequest> requests, UPPushBO config) {
    if (requests == null || requests.isEmpty()) {
      log.warn("[鎺ㄩ€佺瓥鐣ョ鐞嗗櫒] 璇锋眰鍒楄〃涓虹┖锛岃烦杩囨壒閲忔帹閫?);
      return null;
    }

    log.debug("[鎺ㄩ€佺瓥鐣ョ鐞嗗櫒] 寮€濮嬫壒閲忔帹閫侊紝娑堟伅鏁伴噺: {}", requests.size());

    // 鎵ц鎺ㄩ€佸墠澶勭悊
    List<BaseUPRequest> processedRequests = upProcessorManager.executeBeforePush(requests);

    List<IoTPushResult> allResults = new java.util.ArrayList<>();

    for (BaseUPRequest request : processedRequests) {
      try {
        List<IoTPushResult> results = executePush(request, config);
        if (results != null) {
          allResults.addAll(results);
        }
      } catch (Exception e) {
        log.error("[鎺ㄩ€佺瓥鐣ョ鐞嗗櫒] 鍗曟潯娑堟伅鎺ㄩ€佸け璐? {}", request.getIotId(), e);

        // 鍒涘缓澶辫触缁撴灉
        IoTPushResult failedResult =
            IoTPushResult.failed(
                request.getIoTDeviceDTO().getThirdPlatform(), // 骞冲彴淇℃伅鏆傛椂璁句负null锛屽悗缁彲浠ヤ粠閰嶇疆涓幏鍙?                request.getProductKey(),
                request.getIotId(),
                "BATCH_PUSH",
                JSONUtil.toJsonStr(request),
                e.getMessage(),
                "BATCH_PUSH_ERROR");
        allResults.add(failedResult);
      }
    }

    log.info("[鎺ㄩ€佺瓥鐣ョ鐞嗗櫒] 鎵归噺鎺ㄩ€佸畬鎴愶紝娑堟伅鏁伴噺: {}, 缁撴灉鏁伴噺: {}", requests.size(), allResults.size());
    return allResults;
  }
}

