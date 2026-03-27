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

package cn.universal.rule.service;

import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import cn.universal.common.exception.IoTException;
import cn.universal.core.message.UPRequest;
import cn.universal.persistence.dto.IoTDeviceDTO;
import cn.universal.persistence.entity.RuleModel;
import cn.universal.persistence.entity.RuleModelInstance;
import cn.universal.persistence.entity.bo.RuleModelBO;
import cn.universal.persistence.entity.vo.RuleModelVO;
import cn.universal.persistence.mapper.RuleModelInstanceMapper;
import cn.universal.persistence.mapper.RuleModelMapper;
import cn.universal.rule.engine.RuleEngine;
import cn.universal.rule.enums.RuleDataLevel;
import cn.universal.rule.model.RuleConfig;
import cn.universal.rule.model.bo.RuleBo;
import cn.universal.rule.model.bo.RuleTargetTestBO;
import cn.universal.rule.transmit.RuleTransmitTemplate;
import jakarta.annotation.Resource;
import java.util.Date;
import java.util.List;
import java.util.Objects;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;
import tk.mybatis.mapper.entity.Example;

/**
 * 瑙勫垯寮曟搸鏈嶅姟 @Author gitee.com/LiexIoT
 *
 * @since 2023/1/13 14:34
 */
@Service
@Slf4j
public class RuleService {

  @Resource private RuleModelMapper ruleModelMapper;

  @Resource private RuleModelInstanceMapper ruleModelInstanceMapper;

  @Resource private RuleTransmitTemplate ruleTransmitTemplate;

  @Resource private RuleEngine ruleEngine;

  @Async("taskExecutor")
  public void rule(UPRequest param, IoTDeviceDTO instance) {
    doExecuteRule(JSONUtil.parseObj(param), instance);
  }

  public void doExecuteRule(JSONObject param, IoTDeviceDTO instance) {
    RuleModelBO ruleModelBo = new RuleModelBO();
    ruleModelBo.setProductKey(instance.getProductKey());
    ruleModelBo.setCreatorId(instance.getUserUnionId());
    ruleModelBo.setGroupIds(instance.getDevGroupId());
    ruleModelBo.setIotId(instance.getIotId());
    List<RuleModel> ruleModels = ruleModelMapper.selectRuleByBo(ruleModelBo);
    if (CollectionUtils.isEmpty(ruleModels)) {
      return;
    }
    ruleModels.forEach(
        ruleModel -> {
          try {
            RuleConfig ruleConfig = JSONUtil.toBean(ruleModel.getConfig(), RuleConfig.class);

            JSONObject result =
                ruleEngine.executeRule(param, ruleConfig.getSql(), instance.getAppId());

            if (Objects.nonNull(result)) {
              ruleConfig
                  .getTargets()
                  .forEach(
                      target -> {
                        try {
                          log.info(
                              "鍖归厤鍒拌鍒欏紩鎿庯紝璋冪敤杞彂ruleId:{},deviceId={}",
                              ruleModel.getId(),
                              instance.getDeviceId());
                          ruleTransmitTemplate.transmit(result, target);
                        } catch (Exception e) {
                          log.error(
                              "鎵ц瑙勫垯閿欒,璋冪敤杞彂鐩爣澶辫触,deviceId:{},iotId:{},ruleId:{},data:{},target:{}",
                              instance.getDeviceId(),
                              instance.getIotId(),
                              ruleModel.getId(),
                              result,
                              target);
                          log.error("鎵ц瑙勫垯閿欒,璋冪敤杞彂鐩爣澶辫触", e);
                        }
                      });
            }
          } catch (Exception e) {
            log.error(
                "鎵ц瑙勫垯閿欒,deviceId:{},iotId:{},ruleId:{}, ruleName:{}",
                instance.getDeviceId(),
                instance.getIotId(),
                ruleModel.getId(),
                ruleModel.getRuleName(),
                e);
          }
        });
  }

  public JSONObject testExecuteRule(RuleBo sqlBo) {
    JSONObject jsonObject;
    try {
      jsonObject = JSONUtil.parseObj(sqlBo.getPayload());
    } catch (Exception e) {
      throw new IoTException("payload蹇呴』涓簀son鏍煎紡");
    }
    return ruleEngine.executeRule(
        jsonObject, sqlBo.getConfig().getSql(), sqlBo.getConfig().getAppId());
  }

  /**
   * 鏌ヨ瑙勫垯妯″瀷
   *
   * @param ruleModelBo
   * @return
   */
  public List<RuleModelVO> queryRuleListByBo(RuleModelBO ruleModelBo) {
    return ruleModelMapper.selectRuleListByBo(ruleModelBo);
  }

  public RuleModel queryByIdAndCreator(Long id, String creator) {
    RuleModel ruleModel =
        ruleModelMapper.selectOne(RuleModel.builder().id(id).creatorId(creator).build());
    if (Objects.isNull(ruleModel)) {
      throw new IoTException("鏈兘鍖归厤鍒拌鍒?);
    }
    return ruleModel;
  }

  /**
   * 鏌ヨ瑙勫垯Vo
   *
   * @param id
   * @param creator
   * @return
   */
  public RuleModelVO queryVoByIdAndCreator(Long id, String creator) {
    RuleModel ruleModel = queryByIdAndCreator(id, creator);
    List<RuleModelInstance> instances =
        ruleModelInstanceMapper.select(RuleModelInstance.builder().modelId(id).build());

    return new RuleModelVO(ruleModel, instances);
  }

  /**
   * 鏇存柊瑙勫垯鐘舵€?   *
   * @param ruleModelBo
   */
  public void changeStatus(RuleModelBO ruleModelBo) {
    RuleModel ruleModel = queryByIdAndCreator(ruleModelBo.getId(), ruleModelBo.getCreatorId());
    ruleModel.setStatus(ruleModelBo.getStatus());
    ruleModel.setUpdateTime(new Date());
    ruleModelMapper.updateByPrimaryKeySelective(ruleModel);
  }

  /**
   * 鏂板瑙勫垯
   *
   * @param ruleBo
   */
  public Long addRule(RuleBo ruleBo) {
    RuleModel ruleModel = new RuleModel();
    ruleModel.setStatus("stop");
    ruleModel.setRuleName(ruleBo.getRuleName());
    ruleModel.setCreatorId(ruleBo.getCreatorId());
    ruleModel.setConfig(JSONUtil.toJsonStr(ruleBo.getConfig()));
    ruleModel.setCreateTime(new Date());

    ruleModel.setDataLevel(ruleBo.getDataLevel());
    ruleModel.setProductKey(ruleBo.getProductKey());
    ruleModelMapper.insert(ruleModel);

    saveRuleInstance(ruleBo, ruleModel);

    return ruleModel.getId();
  }

  public void deletedRule(Long id, String creator) {
    Example example = new Example(RuleModel.class);
    example.createCriteria().andEqualTo("id", id).andEqualTo("creatorId", creator);
    ruleModelMapper.deleteByExample(example);
  }

  /**
   * 淇濆瓨瑙勫垯瀹炰緥
   *
   * @param ruleBo
   * @param ruleModel
   */
  private void saveRuleInstance(RuleBo ruleBo, RuleModel ruleModel) {
    if (RuleDataLevel.product.name().equals(ruleBo.getDataLevel())) {
      if (StringUtils.isEmpty(ruleBo.getProductKey())) {
        throw new IoTException("ProductKey涓嶈兘涓虹┖");
      }
      RuleModelInstance instance = new RuleModelInstance();
      instance.setModelId(ruleModel.getId());
      instance.setRelationType(ruleModel.getDataLevel());
      instance.setRelationId(ruleModel.getProductKey());
      ruleModelInstanceMapper.insertSelective(instance);
    } else if (RuleDataLevel.group.name().equals(ruleBo.getDataLevel())) {
      if (StringUtils.isEmpty(ruleBo.getGroupId())) {
        throw new IoTException("鍏宠仈璁惧涓嶈兘涓虹┖");
      }
      RuleModelInstance instance = new RuleModelInstance();
      instance.setModelId(ruleModel.getId());
      instance.setRelationType(ruleModel.getDataLevel());
      instance.setRelationId(ruleBo.getGroupId());
      ruleModelInstanceMapper.insertSelective(instance);
    } else {
      if (CollectionUtils.isEmpty(ruleBo.getRelationIds())) {
        throw new IoTException("鍏宠仈璁惧涓嶈兘涓虹┖");
      }
      ruleBo
          .getRelationIds()
          .forEach(
              id -> {
                RuleModelInstance instance = new RuleModelInstance();
                instance.setModelId(ruleModel.getId());
                instance.setRelationType(ruleModel.getDataLevel());
                instance.setRelationId(id);
                ruleModelInstanceMapper.insertSelective(instance);
              });
    }
  }

  /**
   * 鏇存柊瑙勫垯
   *
   * @param ruleBo
   */
  @Transactional(rollbackFor = Exception.class)
  public void updateRule(RuleBo ruleBo) {
    RuleModel ruleModel = queryByIdAndCreator(ruleBo.getId(), ruleBo.getCreatorId());
    ruleModel.setRuleName(ruleBo.getRuleName());
    ruleModel.setProductKey(ruleBo.getProductKey());
    ruleModel.setDataLevel(ruleBo.getDataLevel());
    ruleModel.setCreatorId(ruleBo.getCreatorId());
    ruleModel.setConfig(JSONUtil.toJsonStr(ruleBo.getConfig()));
    ruleModel.setUpdateTime(new Date());
    ruleModel.setDescription(ruleBo.getDescription());
    ruleModelMapper.updateByPrimaryKey(ruleModel);

    ruleModelInstanceMapper.delete(RuleModelInstance.builder().modelId(ruleBo.getId()).build());

    saveRuleInstance(ruleBo, ruleModel);
  }

  /**
   * 娴嬭瘯杞彂璋冪敤鐩爣
   *
   * @param testBo
   */
  public String testRuleTarget(RuleTargetTestBO testBo) {
    JSONObject jsonObject;
    try {
      jsonObject = JSONUtil.parseObj(testBo.getParam());
    } catch (Exception e) {
      throw new IoTException("璇锋眰鍙傛暟蹇呴』涓簀son鏍煎紡");
    }
    return ruleTransmitTemplate.testTransmit(jsonObject, testBo.ruleTarget);
  }

  /**
   * 鏇存柊瑙勫垯杞彂鐩爣
   *
   * @param ruleBo
   */
  public void updateRuleTargets(RuleBo ruleBo) {
    RuleModel ruleModel = queryByIdAndCreator(ruleBo.getId(), ruleBo.getCreatorId());

    RuleConfig ruleConfig = JSONUtil.toBean(ruleModel.getConfig(), RuleConfig.class);
    ruleConfig.setTargets(ruleBo.getConfig().getTargets());
    ruleModel.setConfig(JSONUtil.toJsonStr(ruleConfig));
    ruleModel.setUpdateTime(new Date());

    ruleModelMapper.updateByPrimaryKeySelective(ruleModel);
  }
}

