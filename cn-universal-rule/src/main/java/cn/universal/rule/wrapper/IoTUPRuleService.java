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

package cn.universal.rule.wrapper;

import cn.hutool.core.collection.CollectionUtil;
import cn.universal.common.constant.IoTConstant.MessageType;
import cn.universal.dm.device.service.wrapper.IoTDeviceUPIntercept;
import cn.universal.persistence.base.BaseUPRequest;
import cn.universal.persistence.base.IoTUPWrapper;
import cn.universal.persistence.dto.IoTDeviceDTO;
import cn.universal.rule.fence.service.FenceService;
import cn.universal.rule.scene.service.SceneLinkageService;
import cn.universal.rule.service.RuleService;
import jakarta.annotation.Resource;
import java.util.List;
import org.springframework.stereotype.Service;

/**
 * @author gitee.com/LiexIoT
 * @version 1.0
 * @since 2023/1/20
 */
@Service("iotUPRuleService")
public class IoTUPRuleService implements IoTUPWrapper<BaseUPRequest> {

  @Resource private SceneLinkageService sceneLinkageService;

  @Resource private RuleService ruleService;

  @Resource private FenceService fenceService;

  @Resource private IoTDeviceUPIntercept iotDeviceUPWrapper;

  @Override
  //  @Async
  public void beforePush(List<BaseUPRequest> baseUPRequests) {
    if (CollectionUtil.isEmpty(baseUPRequests)) {
      return;
    }
    baseUPRequests.stream()
        .filter(s -> s != null)
        .forEach(
            baseUPRequest -> {
              IoTDeviceDTO dev = baseUPRequest.getIoTDeviceDTO();
              if (dev == null) {
                return;
              }
              // 璋冪敤瑙勫垯寮曟搸
              ruleService.rule(baseUPRequest, dev);
              // 璋冪敤鍦烘櫙鑱斿姩
              sceneLinkageService.rule(baseUPRequest, dev);
              /*
               * 涓婅娑堟伅锛屽睘鎬у拰浜嬩欢涓婃姤鐨勫悗缃鐞嗭紝鍖呮嫭
               */
              iotDeviceUPWrapper.messageProcess(baseUPRequest);

              if (dev != null && dev.getProductConfig() != null) {
                if (dev.getProductConfig().containsKey("isGps")
                    && dev.getProductConfig().getBool("isGps")
                    && baseUPRequest.getMessageType().equals(MessageType.PROPERTIES)) {
                  fenceService.testFence(baseUPRequest, dev);
                }
              }
            });
  }
}

