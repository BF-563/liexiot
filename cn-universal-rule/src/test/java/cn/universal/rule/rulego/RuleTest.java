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

package cn.universal.rule.rulego;

import static org.junit.jupiter.api.Assertions.*;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import cn.universal.databridge.util.ConnectionTester;
import cn.universal.rule.model.RuleTarget;
import cn.universal.rule.model.bo.RuleBo;
import cn.universal.rule.transmit.RuleTransmitTemplate;
import cn.universal.rule.transmit.impl.RuleHttpTransmitStrategy;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;

/**
 * 杩炴帴娴嬭瘯鍣ㄦ祴璇曠被
 *
 * @author gitee.com/LiexIoT
 * @version 1.0
 * @since 2025/1/15
 */
public class RuleTest {

  private final ConnectionTester connectionTester = new ConnectionTester();

  @Test
  public void testMySQLConnection() {
    String parem =
        """
    {"id":"1978752281910370304","ruleName":"娴嬭瘯","description":null,"dataLevel":"device","productKey":"RpZ3VQIa6YE2","status":"stop","payload":"{\\n  \\"time\\": 1644303132765,\\n  \\"iotId\\": \\"ae0e2153ef644d5ea2f61668c7ac38d6\\",\\n  \\"deviceId\\": \\"1234567890\\",\\n  \\"deviceName\\": \\"璁惧鍚嶇О\\",\\n  \\"deviceNode\\": \\"DEVICE\\",\\n  \\"productKey\\": \\"浜у搧缂栧彿\\",\\n  \\"properties\\": {\\n    \\"battery\\": \\"70\\",\\n    \\"temperature\\": 100\\n  },\\n  \\"messageType\\": \\"PROPERTIES\\"\\n}","groupId":null,"relationIds":[null],"config":{"appId":"*","fields":"*","targets":[],"condition":"properties.temperature &gt; 120"},"creatorId":"test","createTime":"2025-10-16 17:18:02"}
    """;
    RuleBo bean = BeanUtil.toBean(parem, RuleBo.class);
    JSONObject payload = JSONUtil.parseObj(bean.getPayload());
    String str =
        """
        {
          "time": 1644303132765,
          "iotId": "ae0e2153ef644d5ea2f61668c7ac38d6",
          "deviceId": "1234567890",
          "deviceName": "璁惧鍚嶇О",
          "deviceNode": "DEVICE",
          "productKey": "浜у搧缂栧彿",
          "properties": {
            "battery": "70",
            "temperature": 100
          },
          "messageType": "PROPERTIES"
        }

        """;
    JSONObject jsonObject = JSONUtil.parseObj(parem);
    RuleHttpTransmitStrategy ruleHttpTransmitStrategy = new RuleHttpTransmitStrategy();
    RuleTransmitTemplate template =
        new RuleTransmitTemplate(
            Stream.of(ruleHttpTransmitStrategy).collect(Collectors.toUnmodifiableList()));
    RuleTarget target = new RuleTarget();
    target.setId("1");
    target.setType("http");
    target.setUrl("sss");
    template.testTransmit(jsonObject, target);
  }
}

