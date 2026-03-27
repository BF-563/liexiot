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

import cn.hutool.core.util.NumberUtil;
import cn.hutool.core.util.StrUtil;
import cn.universal.common.constant.IoTConstant;
import cn.universal.core.message.UPRequest;
import cn.universal.persistence.entity.bo.TriggerBO;
import cn.universal.persistence.entity.bo.TriggerBO.Operator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@Slf4j
public class DevicePropertiesUp extends AbstractDeviceUp implements DeviceUp {

  @Override
  public String messageType() {
    return IoTConstant.MessageType.PROPERTIES.name();
  }

  @Override
  public boolean testAlarm(List<TriggerBO> triggers, String separator, UPRequest upRequest) {
    Map<String, Object> properties = upRequest.getProperties();
    String express =
        triggers.stream()
            .map(
                triggerBo -> {
                  String filterExpress =
                      triggerBo.getFilters().stream()
                          .filter(item -> properties.containsKey(item.getKey()))
                          .map(
                              filter ->
                                  String.format(
                                      "%s %s %s",
                                      filter.getKey(),
                                      Operator.valueOf(filter.getOperator()).getSymbol(),
                                      NumberUtil.isNumber(filter.getValue())
                                          ? filter.getValue()
                                          : String.format("'%s'", filter.getValue())))
                          .collect(Collectors.joining(separator));
                  return StrUtil.isEmpty(filterExpress) ? "" : String.format("(%s)", filterExpress);
                })
            .filter(StrUtil::isNotEmpty)
            .collect(Collectors.joining(separator));
    if (StrUtil.isEmpty(express)) {
      return false;
    }
    log.info("鎵ц鍦烘櫙鑱斿姩鏉′欢,express={},properties={}", express, properties);
    return expressTemplate.executeTest(express, properties);
  }
}

