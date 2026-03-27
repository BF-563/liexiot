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

package cn.universal.rule.transmit;

import cn.hutool.json.JSONObject;
import cn.universal.common.exception.IoTException;
import cn.universal.rule.model.RuleTarget;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.springframework.stereotype.Component;

/**
 * 瑙勫垯杞彂妯℃澘 @Author gitee.com/LiexIoT
 *
 * @since 2023/1/14 16:33
 */
@Component
public class RuleTransmitTemplate {

  private final Map<String, RuleTransmit> transmitMap;

  public RuleTransmitTemplate(List<RuleTransmit> transmits) {
    this.transmitMap =
        transmits.stream().collect(Collectors.toMap(RuleTransmit::type, Function.identity()));
  }

  /**
   * 鏁版嵁杞彂浠ｇ悊
   *
   * @param param 鏁版嵁
   * @param target 杞彂妯℃澘
   */
  public String transmit(JSONObject param, RuleTarget target) {
    RuleTransmit ruleTransmit = transmitMap.get(target.getType());
    if (Objects.nonNull(ruleTransmit)) {
      return ruleTransmit.transmit(param, target);
    }
    throw new IoTException("涓嶆敮鎸佽浆鍙戠被鍨?);
  }

  /**
   * 娴嬭瘯鏁版嵁杞彂浠ｇ悊
   *
   * @param param 鏁版嵁
   * @param target 杞彂妯℃澘
   */
  public String testTransmit(JSONObject param, RuleTarget target) {
    RuleTransmit ruleTransmit = transmitMap.get(target.getType());
    if (Objects.nonNull(ruleTransmit)) {
      return ruleTransmit.testTransmit(param, target);
    }
    throw new IoTException("涓嶆敮鎸佽浆鍙戠被鍨?);
  }
}

