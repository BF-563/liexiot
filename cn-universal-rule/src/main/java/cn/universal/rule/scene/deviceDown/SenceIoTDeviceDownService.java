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

package cn.universal.rule.scene.deviceDown;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import cn.universal.common.domain.R;
import cn.universal.core.message.UPRequest;
import cn.universal.core.message.UnifiedDownlinkCommand;
import cn.universal.core.service.IoTDownlFactory;
import cn.universal.manager.notice.model.NoticeSendRequest;
import cn.universal.manager.notice.service.NoticeService;
import cn.universal.manager.notice.service.channel.NoticeSendResult;
import cn.universal.persistence.entity.IoTDevice;
import cn.universal.persistence.entity.IoTDeviceTags;
import cn.universal.persistence.entity.IoTProduct;
import cn.universal.persistence.entity.SceneLinkage;
import cn.universal.persistence.entity.bo.TriggerBO;
import cn.universal.persistence.entity.bo.TriggerBO.ExecData;
import cn.universal.persistence.mapper.IoTDeviceMapper;
import cn.universal.persistence.mapper.IoTProductMapper;
import cn.universal.persistence.query.IoTDeviceQuery;
import cn.universal.rule.enums.RunStatus;
import cn.universal.rule.model.ExeRunContext;
import cn.universal.rule.model.ExeRunContext.ExeRunContextBuilder;
import cn.universal.rule.model.bo.DownResult;
import jakarta.annotation.Resource;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@Slf4j
public class SenceIoTDeviceDownService {

  @Resource private IoTDeviceMapper ioTDeviceMapper;
  @Resource private IoTProductMapper ioTProductMapper;
  @Resource private NoticeService noticeService;

  public RunStatus matchSuccess(List<ExeRunContext> exeRunContexts) {
    if (CollectionUtil.isEmpty(exeRunContexts)) {
      return RunStatus.error;
    }
    boolean allSuccess = exeRunContexts.stream().allMatch(ExeRunContext::isSuccess);
    boolean allError = exeRunContexts.stream().noneMatch(ExeRunContext::isSuccess);
    if (allSuccess) {
      return RunStatus.success;
    } else if (allError) {
      return RunStatus.error;
    } else {
      return RunStatus.exist_success;
    }
  }

  public List<ExeRunContext> doIoTDeviceFunction(UPRequest upRequest, SceneLinkage sceneLinkage) {
    // 瑙ｆ瀽execAction
    List<TriggerBO> execs =
        JSONUtil.parseArray(sceneLinkage.getExecAction()).stream()
            .map(o -> BeanUtil.toBean(o, TriggerBO.class))
            .collect(Collectors.toList());
    String unionId = sceneLinkage.getCreateBy();
    List<ExeRunContext> runContexts = new ArrayList<>();
    for (TriggerBO exec : execs) {
      ExeRunContextBuilder exeRunContextBuilder =
          ExeRunContext.builder().trigger(exec.getTrigger());
      if (TriggerBO.ExecTriggerType.device.name().equals(exec.getTrigger())) {
        exeRunContextBuilder.target(exec.getDeviceId());
        exeRunContextBuilder.param(exec.getExecData());
        String downRequest = getDownRequest(exec, unionId);
        if (StrUtil.isEmpty(downRequest)) {
          exeRunContextBuilder.result("璁惧涓嶅瓨鍦?);
          runContexts.add(exeRunContextBuilder.build());
          // 璁惧涓嶅瓨鍦?          continue;
        }
        try {
          DownResult downResult = functionDown(downRequest);
          log.debug("device鍦烘櫙鑱斿姩缁撴灉={}", JSONUtil.toJsonStr(downResult));
          if (!downResult.getSuccess()) {
            log.warn("鍦烘櫙鑱斿姩鎸囦护涓嬪彂{},璁惧缂栧彿:{},鍦烘櫙缂栧彿:{}", "寮傚父", exec.getDeviceId(), sceneLinkage.getId());
            exeRunContextBuilder.success(false);
          } else {
            exeRunContextBuilder.success(true);
          }
          exeRunContextBuilder.result(
              downResult.getDownResult() == null ? "" : downResult.getDownResult());
        } catch (Exception e) {
          exeRunContextBuilder.success(false);
          exeRunContextBuilder.result("杩斿洖涓虹┖锛屽け璐?);
          log.error("鍦烘櫙鑱斿姩鎸囦护涓嬪彂澶辫触锛岃澶囩紪鍙?{}", exec.getDeviceId());
        }
        runContexts.add(exeRunContextBuilder.build());
      } else if (TriggerBO.ExecTriggerType.notice.name().equals(exec.getTrigger())) {
        exeRunContextBuilder.target(exec.getNoticeTemplateId());
        exeRunContextBuilder.targetName(exec.getNoticeTemplateName());
        // 缁勮閫氱煡鍙傛暟
        NoticeSendRequest req = new NoticeSendRequest();
        if (exec.getNoticeTemplateId() != null) {
          req.setTemplateId(Long.valueOf(exec.getNoticeTemplateId()));
        }
        // 缁勮params
        HashMap<String, Object> params = new HashMap<>();
        params.put("sceneName", sceneLinkage.getSceneName());
        params.put("sceneId", sceneLinkage.getId());
        params.put("execTime", DateUtil.now());
        params.put("trigger", sceneLinkage.getTriggerCondition());
        params.put("action", exec);
        params.putAll(JSONUtil.parseObj(upRequest));
        req.setParams(params);
        req.setReceivers(exec.getReceivers());
        try {
          NoticeSendResult rs = noticeService.sendR(req);
          log.info("notice鎺ㄩ€佺粨鏋?{}", JSONUtil.toJsonStr(rs));
          if (rs != null && rs.isSuccess()) {
            exeRunContextBuilder.success(true);
            exeRunContextBuilder.result(
                Map.of(
                    "receivers",
                    rs.getReceivers() == null ? "" : rs.getReceivers(),
                    "content",
                    rs.getContent() == null ? "" : rs.getContent()));
          } else {
            exeRunContextBuilder.success(false);
            exeRunContextBuilder.result(rs != null ? rs.getErrorMessage() : "");
          }
          log.info(
              "鍦烘櫙鑱斿姩瑙﹀彂閫氱煡鎴愬姛, 鍦烘櫙id:{}, 妯℃澘id:{}", sceneLinkage.getId(), exec.getNoticeTemplateId());
        } catch (Exception e) {
          log.error(
              "鍦烘櫙鑱斿姩瑙﹀彂閫氱煡澶辫触, 鍦烘櫙id:{}, 妯℃澘id:{}", sceneLinkage.getId(), exec.getNoticeTemplateId(), e);
          exeRunContextBuilder.success(false);
        }
        runContexts.add(exeRunContextBuilder.build());
      }
    }
    return runContexts;
  }

  // 鎷艰鍔熻兘涓嬭鎸囦护
  private String getDownRequest(TriggerBO o, String unionId) {
    JSONObject downRequest = new JSONObject();
    // 姝ゅ妤肩瓑锛屽弬鏁版病鏈夊甫productKey
    IoTDevice ioTDevice =
        ioTDeviceMapper.getOneByDeviceId(
            IoTDeviceQuery.builder().deviceId(o.getDeviceId()).build());
    if (ioTDevice == null) {
      return null;
    }
    String productKey = ioTDevice.getProductKey();
    downRequest.set("appUnionId", unionId);
    downRequest.set("productKey", productKey);
    downRequest.set("deviceId", o.getDeviceId());
    downRequest.set("cmd", "DEV_FUNCTION");

    JSONObject function = new JSONObject();
    function.set("messageType", "FUNCTIONS");
    function.set("function", o.getModelId());

    JSONObject data = new JSONObject();
    for (ExecData execData : o.getExecData()) {
      data.set(execData.getId(), execData.getParams());
    }
    function.set("data", data);
    downRequest.set("function", function);

    return JSONUtil.toJsonStr(downRequest);
  }

  // 鎸囦护涓嬪彂
  private DownResult functionDown(String downRequest) {
    JSONObject jsonObject = JSONUtil.parseObj(downRequest);
    String deviceId = jsonObject.getStr("deviceId");
    String productKey = jsonObject.getStr("productKey");
    String appUnionId = jsonObject.getStr("appUnionId");
    IoTDevice ioTDeviceBo = ioTDeviceMapper.selectIoTDevice(productKey, deviceId);
    if (!ioTDeviceBo.getCreatorId().equals(appUnionId)) {
      log.error("鏁版嵁涓嶅睘浜庝綘锛岀敤鎴穥}锛岃澶嘔D锛歿}", appUnionId, deviceId);
      return DownResult.builder().success(false).downResult("鏃犳潈闄愭搷浣滆澶囥€?).build();
    }
    IoTProduct ioTProduct = ioTProductMapper.getProductByProductKey(productKey);
    IoTDeviceTags devTag = new IoTDeviceTags();
    devTag.setKey("geoPoint");
    devTag.setIotId(ioTDeviceBo.getIotId());
    // 杞崲涓篣nifiedDownlinkCommand锛堜繚鎸佹墍鏈夊弬鏁帮級
    UnifiedDownlinkCommand command = UnifiedDownlinkCommand.fromJson(JSONUtil.parseObj(downRequest));
    R result = IoTDownlFactory.getIDown(ioTProduct.getThirdPlatform()).doAction(command);
    log.info("鍦烘櫙鑱斿姩,deviceId={} function={} 杩斿洖={}", deviceId, downRequest, JSONUtil.toJsonStr(result));
    if (result!=null && result.isSuccess()) {
      return DownResult.builder().success(true).downResult(result.getData()).build();
    } else {
      log.warn("鍦烘櫙鑱斿姩鎸囦护涓嬪彂澶辫触锛岄敊璇俊鎭細{}", result.getMsg());
      return DownResult.builder().success(false).downResult(result.getMsg()).build();
    }
  }
}

