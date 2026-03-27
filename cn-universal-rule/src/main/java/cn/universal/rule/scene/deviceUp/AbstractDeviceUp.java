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

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.json.JSONArray;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import cn.universal.core.message.UPRequest;
import cn.universal.persistence.dto.IoTDeviceDTO;
import cn.universal.persistence.entity.IoTDeviceRuleLog;
import cn.universal.persistence.entity.SceneLinkage;
import cn.universal.persistence.entity.bo.TriggerBO;
import cn.universal.persistence.mapper.IoTDeviceRuleLogMapper;
import cn.universal.persistence.mapper.SceneLinkageMapper;
import cn.universal.rule.enums.RunStatus;
import cn.universal.rule.express.ExpressTemplate;
import cn.universal.rule.model.ExeRunContext;
import cn.universal.rule.scene.deviceDown.SenceIoTDeviceDownService;
import jakarta.annotation.Resource;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.util.CollectionUtils;

@Slf4j
public abstract class AbstractDeviceUp implements DeviceUp {

  /** 鍦烘櫙鑱斿姩绫诲瀷 */
  public byte ruleLogType = 1;

  @Resource private SceneLinkageMapper sceneLinkageMapper;
  @Resource private StringRedisTemplate stringRedisTemplate;
  @Resource protected ExpressTemplate expressTemplate;
  @Resource private SenceIoTDeviceDownService senceIoTDeviceDownService;

  @Resource private IoTDeviceRuleLogMapper ioTDeviceRuleLogMapper;

  @Override
  public void consumer(UPRequest upRequest, IoTDeviceDTO ioTDeviceDTO) {
    doTestTrigger(upRequest, ioTDeviceDTO);
  }

  /** 鍒ゆ柇瑙﹀彂鏉′欢鏄惁婊¤冻 */
  public void doTestTrigger(UPRequest upRequest, IoTDeviceDTO ioTDeviceDTO) {
    // 鏌ヨ鍚敤鐨勮鍒?    List<SceneLinkage> sceneLinkageList =
        sceneLinkageMapper.selectSceneLinkageListByProductKeyAndDeviceId(
            ioTDeviceDTO.getProductKey(), ioTDeviceDTO.getDeviceId());
    // 鏄惁瀛樺湪璇ヨ澶囩殑鍦烘櫙鑱斿姩
    if (CollectionUtils.isEmpty(sceneLinkageList)) {
      log.info("鍦烘櫙鑱斿姩缁撴潫锛屾湭鑳藉尮閰嶅埌璁惧,璁惧id:{}", ioTDeviceDTO.getDeviceId());
      return;
    }
    List<IoTDeviceRuleLog> logRules = new ArrayList<>();
    sceneLinkageList.forEach(
        sceneLinkage -> {
          // 鍒涘缓鏃ュ織
          IoTDeviceRuleLog logRule =
              IoTDeviceRuleLog.builder()
                  .cId(sceneLinkage.getId() + "")
                  .conditions("绯荤粺鑷姩")
                  .cName(sceneLinkage.getSceneName())
                  .createBy(sceneLinkage.getCreateBy())
                  .cType(ruleLogType)
                  .createTime(new Date())
                  .build();
          try {
            // 娌夐粯鍛ㄦ湡鍒ゆ柇
            String sleepKey =
                String.format(
                    "scene-trigger-sleep:%s:%s", sceneLinkage.getId(), ioTDeviceDTO.getDeviceId());
            if (StringUtils.isNotEmpty(stringRedisTemplate.opsForValue().get(sleepKey))) {
              log.info(
                  "鍦烘櫙鑱斿姩缁撴潫锛岃鍦烘櫙鑱斿姩澶勪簬娌夐粯鍛ㄦ湡鍐?鍦烘櫙鑱斿姩id:{},璁惧id:{}",
                  sceneLinkage.getId(),
                  ioTDeviceDTO.getDeviceId());
              logRule.setCStatus(RunStatus.error.code);
              logRule.setContent("澶勪簬娌夐粯鍛ㄦ湡涓?);
              //          logRules.add(logRule);
              return;
            }
            // 鏄惁婊¤冻瑙﹀彂鏉′欢
            boolean isTouch = testDeviceTrigger(sceneLinkage, upRequest);
            // 杩涘叆娌夐粯鍛ㄦ湡
            if (isTouch && !sceneLinkage.getSleepCycle().equals(0)) {
              stringRedisTemplate
                  .opsForValue()
                  .set(
                      sleepKey,
                      sceneLinkage.getSleepCycle().toString(),
                      sceneLinkage.getSleepCycle(),
                      TimeUnit.SECONDS);
            }
            if (!isTouch) {
              log.info(
                  "鍦烘櫙鑱斿姩缁撴潫锛屼笉婊¤冻瑙﹀彂鏉′欢,鍦烘櫙鑱斿姩id:{},璁惧id:{}",
                  sceneLinkage.getId(),
                  ioTDeviceDTO.getDeviceId());
              return;
            }
            // 鎵ц鍔ㄤ綔锛岃繑鍥炵粨鏋?            List<ExeRunContext> runContexts =
                senceIoTDeviceDownService.doIoTDeviceFunction(upRequest, sceneLinkage);
            logRule.setCStatus(senceIoTDeviceDownService.matchSuccess(runContexts).code);
            logRule.setCDeviceMeta(buildDeviceMetaInfo(sceneLinkage, upRequest));
            logRule.setContent(JSONUtil.toJsonStr(runContexts));
            logRules.add(logRule);
            // 璁板綍鏃ュ織
          } catch (Exception e) {
            e.printStackTrace();
            log.error(
                "鎵ц鍦烘櫙鑱斿姩瑙﹀彂鏉′欢鍒ゆ柇閿欒锛宻ceneId:{},deviceId:{}",
                sceneLinkage.getId(),
                ioTDeviceDTO.getDeviceId(),
                e.getCause());
            logRule.setCStatus(RunStatus.error.code);
            logRule.setContent("鎵ц鍦烘櫙鑱斿姩瑙﹀彂鏉′欢鍒ゆ柇閿欒");
            logRules.add(logRule);
          }
        });
    if (CollectionUtil.isNotEmpty(logRules)) {
      ioTDeviceRuleLogMapper.insertList(logRules);
    }
  }

  /** 鍒ゆ柇鏄惁瀛樺湪璁惧瑙﹀彂鐨勬潯浠?*/
  public Boolean testDeviceTrigger(SceneLinkage sceneLinkage, UPRequest upRequest) {
    JSONArray jsonArray = JSONUtil.parseArray(sceneLinkage.getTriggerCondition());
    if (CollectionUtils.isEmpty(jsonArray)) {
      log.debug("瑙﹀彂鏉′欢涓虹┖deviceId={}", upRequest.getDeviceId());
      return false;
    }

    List<TriggerBO> triggers =
        jsonArray.stream()
            .map(o -> BeanUtil.toBean(o, TriggerBO.class))
            .filter(
                o ->
                    "device".equals(o.getTrigger())
                        && upRequest.getMessageType().name().equalsIgnoreCase(o.getType()))
            .collect(Collectors.toList());

    if (CollectionUtils.isEmpty(triggers)) {
      log.warn("瑙﹀彂琛屼负涓虹┖");
      return false;
    }
    String separator = "one".equalsIgnoreCase(sceneLinkage.getTouch()) ? " || " : " && ";
    log.info(
        "瑙﹀彂鏉′欢鎵ц,id={},touch={},separator={}",
        sceneLinkage.getId(),
        sceneLinkage.getTouch(),
        separator);
    return testAlarm(triggers, separator, upRequest);
  }

  /** 鍏蜂綋鍒ゆ柇浜嬩欢鎴栧睘鎬?*/
  public boolean testAlarm(List<TriggerBO> triggers, String separator, UPRequest upRequest) {
    return false;
  }

  /**
   * 鏋勫缓璁惧鍏冩暟鎹俊鎭紝鍖呭惈瑙﹀彂鏉′欢鍜屽疄闄呮暟鎹€?   *
   * @param sceneLinkage 鍦烘櫙鑱斿姩閰嶇疆
   * @param upRequest 璁惧涓婅鏁版嵁
   * @return 鏍煎紡鍖栫殑璁惧鍏冩暟鎹甁SON瀛楃涓?   */
  private String buildDeviceMetaInfo(SceneLinkage sceneLinkage, UPRequest upRequest) {
    try {
      JSONObject metaInfo = new JSONObject();
      // 鍩烘湰淇℃伅
      metaInfo.set("sceneId", sceneLinkage.getId());
      metaInfo.set("sceneName", sceneLinkage.getSceneName());
      metaInfo.set("deviceId", upRequest.getDeviceId());
      metaInfo.set("productKey", upRequest.getProductKey());
      metaInfo.set("messageType", upRequest.getMessageType());
      metaInfo.set("timestamp", upRequest.getTime());

      // 瑙﹀彂鏉′欢閰嶇疆
      JSONArray triggerConditions = JSONUtil.parseArray(sceneLinkage.getTriggerCondition());
      metaInfo.set("triggerConditions", triggerConditions);

      // 瀹為檯璁惧鏁版嵁
      JSONObject actualData = new JSONObject();

      // 澶勭悊灞炴€ф暟鎹?      if (upRequest.getProperties() != null && !upRequest.getProperties().isEmpty()) {
        actualData.set("properties", upRequest.getProperties());
      }

      // 澶勭悊浜嬩欢鏁版嵁
      if (upRequest.getEvent() != null) {
        actualData.set("event", upRequest.getEvent());
        actualData.set("eventName", upRequest.getEventName());
      }

      // 澶勭悊鍏朵粬鏁版嵁
      if (upRequest.getData() != null && !upRequest.getData().isEmpty()) {
        actualData.set("data", upRequest.getData());
      }

      metaInfo.set("actualDeviceData", actualData);

      // 鍖归厤鐨勮Е鍙戞潯浠惰鎯?      JSONArray matchedConditions = new JSONArray();
      if (triggerConditions != null) {
        for (Object conditionObj : triggerConditions) {
          JSONObject condition = (JSONObject) conditionObj;
          if ("device".equals(condition.getStr("trigger"))
              && upRequest.getDeviceId().equals(condition.getStr("deviceId"))) {

            JSONObject matchedCondition = new JSONObject();
            matchedCondition.set("deviceId", condition.getStr("deviceId"));
            matchedCondition.set("deviceName", condition.getStr("deviceName"));
            matchedCondition.set("trigger", condition.getStr("trigger"));
            matchedCondition.set("type", condition.getStr("type"));
            matchedCondition.set("filters", condition.get("filters"));

            // 娣诲姞瀹為檯鍖归厤鐨勬暟鎹€?            JSONObject actualValues = new JSONObject();
            if ("properties".equals(condition.getStr("type"))
                && upRequest.getProperties() != null) {
              actualValues.putAll(upRequest.getProperties());
            } else if ("event".equals(condition.getStr("type"))) {
              actualValues.set("event", upRequest.getEvent());
              actualValues.set("eventName", upRequest.getEventName());
            }
            matchedCondition.set("actualValues", actualValues);

            matchedConditions.add(matchedCondition);
          }
        }
      }
      metaInfo.set("matchedConditions", matchedConditions);
      return JSONUtil.toJsonStr(metaInfo);
    } catch (Exception e) {
      log.error("鏋勫缓璁惧鍏冩暟鎹俊鎭け璐?, e);
      // 杩斿洖鍩烘湰鐨勮澶囦俊鎭?      JSONObject basicInfo = new JSONObject();
      basicInfo.set("deviceId", upRequest.getDeviceId());
      basicInfo.set("productKey", upRequest.getProductKey());
      basicInfo.set("messageType", upRequest.getMessageType());
      basicInfo.set("error", "鏋勫缓璁惧鍏冩暟鎹け璐? " + e.getMessage());
      return JSONUtil.toJsonStr(basicInfo);
    }
  }
}

