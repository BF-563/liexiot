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

package cn.universal.rule.transmit.impl;

import cn.hutool.json.JSONObject;
import cn.universal.persistence.base.CommonRequest;
import cn.universal.rule.model.RuleTarget;
import cn.universal.rule.transmit.RuleTransmit;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * http杞彂 @Author gitee.com/LiexIoT
 *
 * @since 2023/1/14 16:31
 */
@Component
@Slf4j
public class RuleHttpTransmitStrategy implements RuleTransmit {

  @Override
  public String type() {
    return "http";
  }

  @Override
  public String transmit(JSONObject data, RuleTarget target) {
    if (data == null || target == null) {
      return null;
    }
    String body = data.toString();
    log.info("瑙勫垯寮曟搸,id={},url={},body={}", target.getId(), target.getUrl(), body);
    return CommonRequest.doRequest(target.getUrl(), body);
  }

  @Override
  public String testTransmit(JSONObject data, RuleTarget target) {
    String body = data.toString();
    log.info("瑙勫垯寮曟搸娴嬭瘯,id={},url={},body={}", target.getId(), target.getUrl(), body);
    return CommonRequest.doRequest(target.getUrl(), body);
  }
}

