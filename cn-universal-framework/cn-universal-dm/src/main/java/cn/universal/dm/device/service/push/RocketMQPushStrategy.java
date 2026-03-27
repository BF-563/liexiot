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

import cn.universal.dm.device.entity.IoTPushResult;
import cn.universal.persistence.base.BaseUPRequest;
import cn.universal.persistence.entity.bo.UPPushBO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * RocketMQ鎺ㄩ€佺瓥鐣ュ疄鐜? *
 * @author gitee.com/LiexIoT
 * @version 1.0
 * @since 2025/1/9
 */
@Slf4j
@Component
public class RocketMQPushStrategy implements PushStrategy {

  private UPPushBO.RocketMQPushConfig rocketMQConfig;

  public void setConfig(UPPushBO.RocketMQPushConfig rocketMQConfig) {
    this.rocketMQConfig = rocketMQConfig;
  }

  @Override
  public IoTPushResult execute(BaseUPRequest request, String messageJson) {
    if (rocketMQConfig == null) {
      log.warn("[RocketMQ鎺ㄩ€乚 閰嶇疆涓虹┖锛岃烦杩囨帹閫?);
      return IoTPushResult.failed(
          request.getIoTDeviceDTO().getThirdPlatform(),
          request.getProductKey(),
          request.getIotId(),
          "RocketMQ",
          messageJson,
          "閰嶇疆涓虹┖",
          "CONFIG_NULL");
    }

    try {
      log.info("[RocketMQ鎺ㄩ€乚 鎺ㄩ€佹秷鎭? {}", request.getIotId());

      // TODO: 瀹炵幇鍏蜂綋鐨凴ocketMQ鎺ㄩ€侀€昏緫
      // 杩欓噷鍙互闆嗘垚RocketMQ瀹㈡埛绔紝姣斿锛?      // - RocketMQ Spring Boot Starter
      // - Apache RocketMQ Client
      // - Alibaba RocketMQ Client
      // rocketMQTemplate.syncSend("platform-topic", messageJson);

      // 鏆傛椂杩斿洖鎴愬姛锛堝疄闄呭疄鐜版椂闇€瑕佹牴鎹甊ocketMQ鎺ㄩ€佺粨鏋滆繑鍥烇級
      return IoTPushResult.success(
          request.getIoTDeviceDTO().getThirdPlatform(),
          request.getProductKey(),
          request.getIotId(),
          "RocketMQ",
          messageJson,
          System.currentTimeMillis());

    } catch (Exception e) {
      log.error("[RocketMQ鎺ㄩ€乚 鎺ㄩ€佸け璐? {}", request.getIotId(), e);
      return IoTPushResult.failed(
          request.getIoTDeviceDTO().getThirdPlatform(),
          request.getProductKey(),
          request.getIotId(),
          "RocketMQ",
          messageJson,
          "鎺ㄩ€佸紓甯? " + e.getMessage(),
          "PUSH_EXCEPTION");
    }
  }

  @Override
  public boolean isSupported() {
    return rocketMQConfig != null && rocketMQConfig.isSupport() && rocketMQConfig.isEnable();
  }
}

