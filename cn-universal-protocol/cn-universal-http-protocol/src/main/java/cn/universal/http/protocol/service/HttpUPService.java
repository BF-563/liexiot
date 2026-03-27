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

package cn.universal.http.protocol.service;

import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import cn.universal.core.message.UPRequest;
import cn.universal.core.service.ICodecService;
import cn.universal.dm.device.service.AbstractUPService;
import cn.universal.dm.device.service.action.IoTDeviceActionAfterService;
import cn.universal.http.protocol.config.HttpModuleInfo;
import cn.universal.http.protocol.entity.HttpUPRequest;
import cn.universal.http.protocol.handle.HttpUPHandle;
import cn.universal.http.protocol.processor.HttpUProcessorChain;
import cn.universal.persistence.dto.IoTDeviceDTO;
import cn.universal.persistence.query.IoTDeviceQuery;
import jakarta.annotation.Resource;
import java.util.ArrayList;
import java.util.List;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

/**
 * http骞冲彴涓婅娑堟伅澶勭悊
 *
 * @author gitee.com/LiexIoT
 * @version 1.0
 * @since 2023/02/24 11:19
 */
@Service("httpUPService")
@Slf4j
public class HttpUPService extends AbstractUPService<HttpUPRequest> {

  @Value("${iot.register.auto.unionId}")
  private String unionId;

  @Value("${iot.register.auto.latitude}")
  private String latitude;

  @Value("${iot.register.auto.longitude}")
  private String longitude;

  @Resource private HttpModuleInfo httpModuleInfo;
  @Resource private HttpUPHandle httpUPHandle;

  @Resource private IoTDeviceActionAfterService ioTDeviceActionAfterService;

  @Resource private HttpUProcessorChain processorChain;

  @Autowired private ICodecService codecService;

  @Override
  protected List<HttpUPRequest> convert(String content) {
    List<HttpUPRequest> requests = new ArrayList<>();
    log.info("[HTTP涓婅] 鍘熷鎶ユ枃 content={}", content);
    JSONObject jsonObject = JSONUtil.parseObj(content);
    /**
     * http 涓婅鎶ユ枃鎺ユ敹鐨勬椂鍊欑粺涓€澶勭悊涓€涓嬶紝 澧炲姞涓€涓?key = deviceId锛泇alue = 銆愯澶囧簭鍒楀彿銆?鐨勯敭鍊煎 缁熶竴浣跨敤 deviceId 閿幏鍙栬澶囧簭鍒楀彿锛屾煡璇㈣澶囪鎯?     */
    // .iotId(jsonObject.getStr("iotId"))
    IoTDeviceDTO ioTDeviceDTO =
        lifeCycleDevInstance(
            IoTDeviceQuery.builder()
                .productKey(jsonObject.getStr("productKey"))
                .iotId(jsonObject.getStr("iotId"))
                .deviceId(jsonObject.getStr("deviceId"))
                .extDeviceId(jsonObject.getStr("extDeviceId"))
                .thirdPlatform(name())
                .build());
    // 璁剧疆鍘熷€硷紝蹇呴』
    if (ioTDeviceDTO == null) {
      return null;
    }
    ioTDeviceDTO.setPayload(content);
    processorChain.process(jsonObject, ioTDeviceDTO, requests);
    return requests;
  }

  @Override
  public Object realUPAction(String upMsg) {
    List<HttpUPRequest> ctwingUPRequest = convert(upMsg);
    return httpUPHandle.up(ctwingUPRequest);
  }

  @Override
  @Async
  public void debugAsyncUP(String debugMsg) {
    JSONObject jsonObject = JSONUtil.parseObj(debugMsg);
    List<HttpUPRequest> httpUPRequests = new ArrayList<>();
    IoTDeviceDTO ioTDeviceDTO =
        lifeCycleDevInstance(
            IoTDeviceQuery.builder()
                .productKey(jsonObject.getStr("productKey"))
                .iotId(jsonObject.getStr("iotId"))
                .deviceId(jsonObject.getStr("deviceId"))
                .extDeviceId(jsonObject.getStr("extDeviceId"))
                .thirdPlatform(name())
                .build());
    // 璁剧疆鍘熷€硷紝蹇呴』
    if (ioTDeviceDTO == null) {
      return;
    }
    ioTDeviceDTO.setPayload(debugMsg);
    processorChain.process(jsonObject, ioTDeviceDTO, httpUPRequests);
    log.info("[HTTP涓婅][妯℃嫙璋冭瘯] httpUPRequests.size={} content={}", httpUPRequests.size(), debugMsg);
    httpUPHandle.up(httpUPRequests);
  }

  @Override
  public List<UPRequest> decode(String productKey, String payload) {
    if (StrUtil.isBlank(payload)) {
      return null;
    }
    return codecService.decode(productKey, payload);
  }

  @Override
  public String name() {
    return httpModuleInfo.getCode();
  }

  @Override
  protected String currentComponent() {
    return name();
  }
}

