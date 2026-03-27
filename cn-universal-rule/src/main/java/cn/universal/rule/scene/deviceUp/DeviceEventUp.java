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

package cn.universal.rule.scene.deviceUp;

import cn.universal.common.constant.IoTConstant;
import cn.universal.core.message.UPRequest;
import cn.universal.persistence.entity.bo.TriggerBO;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@Slf4j
public class DeviceEventUp extends AbstractDeviceUp implements DeviceUp {

  @Override
  public String messageType() {
    return IoTConstant.MessageType.EVENT.name();
  }

  @Override
  public boolean testAlarm(List<TriggerBO> triggers, String separator, UPRequest upRequest) {
    String express =
        triggers.stream()
            .map(triggerBo -> String.format("'%s'== event", triggerBo.getModelId()))
            .collect(Collectors.joining(separator));
    Map<String, Object> content = new HashMap<>(2);
    content.put("event", upRequest.getEvent());
    content.put("eventName", upRequest.getEventName());
    content.put("eventData", upRequest.getData());
    log.info("鎵ц鍦烘櫙鑱斿姩鏉′欢,express={},properties={}", express, content);
    return expressTemplate.executeTest(express, content);
  }
}

