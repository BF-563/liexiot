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

package cn.universal.dm.device.service;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.map.MapUtil;
import cn.hutool.extra.spring.SpringUtil;
import cn.universal.databridge.processor.DataBridgeAfterPushProcessor;
import cn.universal.dm.device.entity.IoTPushResult;
import cn.universal.dm.device.service.push.UPProcessorManager;
import cn.universal.persistence.base.BaseUPRequest;
import cn.universal.persistence.base.IoTDeviceExtendService;
import cn.universal.persistence.base.IoTUPWrapper;
import cn.universal.persistence.dto.IoTDeviceDTO;
import cn.universal.persistence.entity.bo.UPPushBO;
import jakarta.annotation.Resource;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * @author gitee.com/LiexIoT
 * @version 1.0
 * @since 2025/8/6 11:56
 */
@Slf4j
public abstract class IoTUPPushAdapter<T extends BaseUPRequest> {

  @Resource private IoTDeviceExtendService deviceExtTemplate;

  @Resource private UPProcessorManager upProcessorManager;

  @Resource private UPPushConfigService upPushConfigService;

  @Resource private UPPushExecutor upPushExecutor;

  @Autowired private DataBridgeAfterPushProcessor dataBridgeAfterPushProcessor;

  protected void sendMqtt(String topic, String msg) {
    //    mqttUPWrapper.mqttPush(topic, msg);
  }

  /**
   * 鎺ㄩ€佸墠閽╁瓙鏂规硶锛屽瓙绫诲彲閲嶅啓杩涜娑堟伅杞崲銆佽鍒欏紩鎿庣瓑澶勭悊
   *
   * @param upRequests 涓婅璇锋眰鍒楄〃
   */
  protected void beforePush(List<T> upRequests) {
    // 璋冪敤鐜版湁鐨刡eforePush閫昏緫
    callExistingBeforePush(upRequests);

    // 鎵ц鎻掍欢鍖栧鐞嗗櫒
    if (upProcessorManager != null) {
      List<T> ts = upProcessorManager.executeBeforePush(upRequests);
      if (CollectionUtil.isNotEmpty(ts)) {
        upRequests.clear();
        upRequests.addAll(ts);
      }
    }

    // 瀛愮被鍙噸鍐欐鏂规硶杩涜鎵╁睍
    onBeforePush(upRequests);
  }

  /**
   * 鎺ㄩ€佸悗閽╁瓙鏂规硶锛屽瓙绫诲彲閲嶅啓杩涜缁撴灉澶勭悊銆佹棩蹇楄褰曠瓑
   *
   * @param upRequests 涓婅璇锋眰鍒楄〃
   * @param pushResults 鎺ㄩ€佺粨鏋滃垪琛?   */
  protected void afterPush(List<T> upRequests, List<IoTPushResult> pushResults) {
    // 鎵ц鎻掍欢鍖栧鐞嗗櫒锛堝甫鎺ㄩ€佺粨鏋滐級
    if (upProcessorManager != null) {
      upProcessorManager.executeAfterPush(upRequests, pushResults);
    }

    // 鏁版嵁妗ユ帴澶勭悊锛堝紓姝ワ級
    try {
      if (dataBridgeAfterPushProcessor != null) {
        dataBridgeAfterPushProcessor.executeAfterPush((List<BaseUPRequest>) upRequests);
      }
    } catch (Exception e) {
      log.error("[鏁版嵁妗ユ帴] afterPush 璋冪敤寮傚父", e);
    }

    // 瀛愮被鍙噸鍐欐鏂规硶杩涜鎵╁睍
    onAfterPush(upRequests, pushResults);
  }

  /**
   * 鎺ㄩ€佸墠鎵╁睍鐐癸紝瀛愮被鍙噸鍐?   *
   * @param upRequests 涓婅璇锋眰鍒楄〃
   */
  protected void onBeforePush(List<T> upRequests) {
    // 榛樿绌哄疄鐜帮紝瀛愮被鍙噸鍐?  }

  /**
   * 鎺ㄩ€佸悗鎵╁睍鐐癸紝瀛愮被鍙噸鍐?   *
   * @param upRequests 涓婅璇锋眰鍒楄〃
   * @param pushResults 鎺ㄩ€佺粨鏋滃垪琛?   */
  protected void onAfterPush(List<T> upRequests, List<IoTPushResult> pushResults) {
    // 榛樿绌哄疄鐜帮紝瀛愮被鍙噸鍐?  }

  /**
   * 瀹為檯鐨勬帹閫侀€昏緫
   *
   * @param upRequests 涓婅璇锋眰鍒楄〃
   * @return 鎺ㄩ€佺粨鏋滃垪琛?   */
  protected List<IoTPushResult> executePush(List<T> upRequests) {
    upRequests.forEach(req -> deviceExtTemplate.upExt(req));

    // 鎸夊簲鐢ㄥ垎缁勫鐞嗘帹閫?    Map<String, List<T>> appGroups = groupByApplication(upRequests);
    List<IoTPushResult> allResults = new java.util.ArrayList<>();

    for (Map.Entry<String, List<T>> entry : appGroups.entrySet()) {
      String appId = entry.getKey();
      List<T> requests = entry.getValue();

      try {
        // 鑾峰彇鎺ㄩ€侀厤缃?        UPPushBO pushConfig = upPushConfigService.getPushConfig(appId);
        List<IoTPushResult> results =
            upPushExecutor.executeBatchPush((List<BaseUPRequest>) requests, pushConfig);
        log.debug(
            "[鎺ㄩ€佹墽琛宂 搴旂敤 {} 鎺ㄩ€佸畬鎴愶紝娑堟伅鏁伴噺: {}, 缁撴灉鏁伴噺: {}",
            appId,
            requests.size(),
            results != null ? results.size() : 0);

        // 鏀堕泦鎺ㄩ€佺粨鏋?        if (results != null) {
          allResults.addAll(results);
        }
      } catch (Exception e) {
        log.error("[鎺ㄩ€佹墽琛宂 搴旂敤 {} 鎺ㄩ€佸紓甯?, appId, e);
      }
    }

    return allResults;
  }

  /**
   * 鎸夊簲鐢↖D鍒嗙粍锛岃繃婊ゆ帀鏃犳晥鐨勮姹?   *
   * @param upRequests 涓婅璇锋眰鍒楄〃
   * @return 鍒嗙粍鍚庣殑璇锋眰鏄犲皠
   */
  private Map<String, List<T>> groupByApplication(List<T> upRequests) {
    return upRequests.stream()
        .filter(
            request -> {
              IoTDeviceDTO deviceDTO = request.getIoTDeviceDTO();
              if (deviceDTO == null) {
                log.warn("[鍒嗙粍] 璁惧DTO涓虹┖锛屼涪寮冩秷鎭? {}", request);
                return false;
              }

              String applicationId = deviceDTO.getApplicationId();
              if (applicationId == null || applicationId.trim().isEmpty()) {
                log.warn("[鍒嗙粍] 搴旂敤ID涓虹┖锛岃澶嘔D: {}, 涓㈠純娑堟伅", deviceDTO.getDeviceId());
                return false;
              }
              return true;
            })
        .collect(
            Collectors.groupingBy(
                request -> {
                  IoTDeviceDTO deviceDTO = request.getIoTDeviceDTO();
                  return deviceDTO.getApplicationId();
                }));
  }

  /**
   * 妯℃澘鏂规硶锛氱粺涓€鐨勪笂琛屾秷鎭鐞嗘祦绋?   *
   * @param upRequests 涓婅璇锋眰鍒楄〃
   * @return 澶勭悊缁撴灉
   */
  protected String doUp(List<T> upRequests) {
    if (CollectionUtil.isEmpty(upRequests)) {
      return null;
    }
    // 鎺ㄩ€佸墠澶勭悊
    beforePush(upRequests);

    // 鎵ц鎺ㄩ€?    List<IoTPushResult> pushResults = executePush(upRequests);

    // 鎺ㄩ€佸悗澶勭悊
    afterPush(upRequests, pushResults);

    return null;
  }

  /**
   * 璋冪敤鐜版湁鐨刡eforePush閫昏緫
   *
   * @param upRequests 涓婅璇锋眰鍒楄〃
   */
  private void callExistingBeforePush(List<T> upRequests) {
    Map<String, IoTUPWrapper> downWrapperMap = SpringUtil.getBeansOfType(IoTUPWrapper.class);
    if (MapUtil.isNotEmpty(downWrapperMap)) {
      for (Map.Entry<String, IoTUPWrapper> entry : downWrapperMap.entrySet()) {
        String serviceName = entry.getKey();
        IoTUPWrapper iotDownWrapper = entry.getValue();
        iotDownWrapper.beforePush(upRequests);
        log.debug("璋冪敤鎺ㄩ€佸墠缃鐞?瀹炵幇鍚嶇О={}.杩斿洖缁撴灉={}", serviceName);
      }
    }
  }
}

