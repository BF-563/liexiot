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

package cn.universal.rule.scene.service;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.date.DateUtil;
import cn.hutool.json.JSONUtil;
import cn.universal.core.message.UPRequest;
import cn.universal.persistence.dto.IoTDeviceDTO;
import cn.universal.persistence.entity.IoTDeviceRuleLog;
import cn.universal.persistence.entity.SceneLinkage;
import cn.universal.persistence.entity.bo.SceneLinkageBO;
import cn.universal.persistence.entity.bo.TriggerBO;
import cn.universal.persistence.entity.vo.SceneLinkageLogVO;
import cn.universal.persistence.mapper.IoTDeviceRuleLogMapper;
import cn.universal.persistence.mapper.SceneLinkageMapper;
import cn.universal.quartz.domain.SysJob;
import cn.universal.quartz.service.ISysJobService;
import cn.universal.rule.model.ExeRunContext;
import cn.universal.rule.scene.deviceDown.SenceIoTDeviceDownService;
import cn.universal.rule.scene.deviceUp.DeviceUp;
import com.github.pagehelper.PageHelper;
import jakarta.annotation.Resource;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;
import java.util.function.Function;
import java.util.stream.Collectors;
import lombok.extern.slf4j.Slf4j;
import org.quartz.SchedulerException;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;
import tk.mybatis.mapper.entity.Example;

/**
 * 鍦烘櫙鑱斿姩Service涓氬姟灞傚鐞?@Author gitee.com/LiexIoT
 *
 * @since 2023-03-01
 */
@Service("sceneLinkageService")
@Slf4j
public class SceneLinkageService {

  @Resource private SceneLinkageMapper sceneLinkageMapper;
  @Resource private SenceIoTDeviceDownService senceIoTDeviceDownService;

  private final Map<String, DeviceUp> deviceUpMap;

  @Resource private ISysJobService iSysJobService;

  @Resource private IoTDeviceRuleLogMapper ioTDeviceRuleLogMapper;

  @Resource private StringRedisTemplate stringRedisTemplate;

  public SceneLinkageService(List<DeviceUp> deviceUps) {
    //    Map<String, DeviceUp> beans = SpringUtil.getBeansOfType(DeviceUp.class);
    deviceUpMap =
        deviceUps.stream().collect(Collectors.toMap(DeviceUp::messageType, Function.identity()));
  }

  // 璁惧娑堟伅涓婅 杩涜瑙﹀彂鍣ㄥ垽鏂?  @Async("virtualThreadExecutor")
  public void rule(UPRequest upRequest, IoTDeviceDTO instance) {
    DeviceUp deviceUp = deviceUpMap.get(upRequest.getMessageType().name());
    if (deviceUp == null) {
      return;
    }
    deviceUp.consumer(upRequest, instance);
  }

  /**
   * 鏌ヨ鍦烘櫙鑱斿姩
   *
   * @param id 鍦烘櫙鑱斿姩ID
   * @return 鍦烘櫙鑱斿姩
   */
  public SceneLinkage selectSceneLinkageById(Long id) {
    return sceneLinkageMapper.selectSceneLinkageById(id);
  }

  public Boolean checkSelf(Long id, String unionId) {
    return sceneLinkageMapper.checkSelf(id, unionId) > 0;
  }

  /**
   * 鏌ヨ鍦烘櫙鑱斿姩鍒楄〃
   *
   * @param sceneLinkage 鍦烘櫙鑱斿姩
   * @return 鍦烘櫙鑱斿姩
   */
  public List<SceneLinkage> selectSceneLinkageList(SceneLinkage sceneLinkage) {
    return sceneLinkageMapper.selectSceneLinkageList(sceneLinkage);
  }

  /**
   * 鏂板鍦烘櫙鑱斿姩
   *
   * @param sceneLinkage 鍦烘櫙鑱斿姩
   * @return 缁撴灉
   */
  @Transactional
  public int insertSceneLinkage(SceneLinkageBO sceneLinkage) {
    sceneLinkage.setStatus(0);
    SceneLinkage sceneLinkage1 = BeanUtil.toBean(sceneLinkage, SceneLinkage.class);
    sceneLinkage1.setTriggerCondition(JSONUtil.toJsonStr(sceneLinkage.getTriggerCondition()));
    sceneLinkage1.setExecAction(JSONUtil.toJsonStr(sceneLinkage.getExecAction()));
    int rows = sceneLinkageMapper.insertSceneLinkage(sceneLinkage1);
    //    int result = 0;
    if (rows != 0) {
      SysJob sysJob = new SysJob();
      sysJob.setCreateBy(sceneLinkage.getCreateBy());
      sysJob.setUpdateBy(sceneLinkage.getCreateBy());
      Date date = new Date();
      sysJob.setUpdateTime(date);
      sysJob.setCreateTime(date);
      sceneLinkage.setId(sceneLinkage1.getId());
      // 瀹氭椂浠诲姟缁撴灉 -1涓烘病鏈夊畾鏃惰Е鍙? 0鏂板澶辫触 1鎴愬姛
      addJob(sceneLinkage, sysJob);
    }
    return rows;
  }

  /**
   * 淇敼鍦烘櫙鑱斿姩
   *
   * @param sceneLinkage 鍦烘櫙鑱斿姩
   * @return 缁撴灉
   */
  @Transactional
  public int updateSceneLinkage(SceneLinkageBO sceneLinkage) {
    SceneLinkage sceneLinkage1 = BeanUtil.toBean(sceneLinkage, SceneLinkage.class);
    sceneLinkage1.setTriggerCondition(JSONUtil.toJsonStr(sceneLinkage.getTriggerCondition()));
    sceneLinkage1.setExecAction(JSONUtil.toJsonStr(sceneLinkage.getExecAction()));
    int rows = sceneLinkageMapper.updateSceneLinkage(sceneLinkage1);
    if (rows > 0) {
      // 鍦烘櫙鑱斿姩淇敼
      if (sceneLinkage.getTriggerCondition() != null) {
        delJob(sceneLinkage.getId());
        SysJob sysJob = new SysJob();
        sysJob.setCreateBy(sceneLinkage.getCreateBy());
        sysJob.setUpdateBy(sceneLinkage.getCreateBy());
        Date date = new Date();
        sysJob.setUpdateTime(date);
        sysJob.setCreateTime(date);
        addJob(sceneLinkage, sysJob);
      }
      // 鍙洿鏀逛簡鍦烘櫙鍚敤鐘舵€?      else {
        // 鎭㈠鍦烘櫙
        if (sceneLinkage.getStatus() == 0) {
          resumeJob(sceneLinkage.getId());
        }
        // 鏆傚仠鍦烘櫙
        else {
          pauseJob(sceneLinkage.getId());
        }
      }
    }
    return rows;
  }

  /**
   * 鍒犻櫎鍦烘櫙鑱斿姩瀵硅薄
   *
   * @param ids 闇€瑕佸垹闄ょ殑鏁版嵁ID
   * @return 缁撴灉
   */
  @Transactional
  public int deleteSceneLinkageByIds(Long[] ids) {
    int rows = sceneLinkageMapper.deleteSceneLinkageByIds(ids);
    if (rows > 0) {
      delJob(ids[0]);
    }
    return rows;
  }

  /**
   * 鍒犻櫎鍦烘櫙鑱斿姩淇℃伅
   *
   * @param id 鍦烘櫙鑱斿姩ID
   * @return 缁撴灉
   */
  public int deleteSceneLinkageById(Long id) {
    return sceneLinkageMapper.deleteSceneLinkageById(id);
  }

  /** 鎵ц鍔ㄤ綔 */
  public List<ExeRunContext> functionDown(Long id) {
    SceneLinkage sceneLinkage = selectSceneLinkageById(id);
    List<ExeRunContext> runContexts =
        senceIoTDeviceDownService.doIoTDeviceFunction(new UPRequest(), sceneLinkage);
    // 鍒涘缓鏃ュ織
    IoTDeviceRuleLog logRule =
        IoTDeviceRuleLog.builder()
            .cId(sceneLinkage.getId() + "")
            .cName(sceneLinkage.getSceneName())
            .cType((byte) 1)
            .createBy(sceneLinkage.getCreateBy())
            .conditions("鎵嬪姩鎿嶄綔")
            .createTime(new Date())
            .content(JSONUtil.toJsonStr(runContexts))
            .cStatus(senceIoTDeviceDownService.matchSuccess(runContexts).code)
            .build();
    ioTDeviceRuleLogMapper.insertSelective(logRule);
    return runContexts;
  }

  /** 鎵ц鍔ㄤ綔 */
  public List<ExeRunContext> quartzFunctionDown(Long id) {
    String key = "quartzFunctionDown:exec:";
    boolean flag =
        stringRedisTemplate.opsForValue().setIfAbsent(key + id, "0", 5, TimeUnit.MINUTES);
    if (!flag) {
      log.info("鑾峰緱閿佸け璐ヤ腑姝㈡墽琛?id={}", id);
      return null;
    }
    SceneLinkage sceneLinkage = selectSceneLinkageById(id);
    List<ExeRunContext> runContexts =
        senceIoTDeviceDownService.doIoTDeviceFunction(new UPRequest(), sceneLinkage);
    // 鍒涘缓鏃ュ織
    IoTDeviceRuleLog logRule =
        IoTDeviceRuleLog.builder()
            .cId(sceneLinkage.getId() + "")
            .cName(sceneLinkage.getSceneName())
            .cType((byte) 1)
            .conditions("瀹氭椂鑷姩")
            .createBy(sceneLinkage.getCreateBy())
            .createTime(new Date())
            .content(JSONUtil.toJsonStr(runContexts))
            .cStatus(senceIoTDeviceDownService.matchSuccess(runContexts).code)
            .build();
    ioTDeviceRuleLogMapper.insertSelective(logRule);
    return runContexts;
  }

  // 鏂板璋冨害浠诲姟
  public int addJob(SceneLinkageBO sceneLinkage, SysJob sysJob) {
    // 涓嶅瓨鍦ㄥ畾鏃朵换鍔?    int rows = -1;
    List<TriggerBO> timeTrigger =
        sceneLinkage.getTriggerCondition().stream()
            .filter(
                triggerBo -> {
                  return "timer".equals(triggerBo.getTrigger());
                })
            .collect(Collectors.toList());

    // 瀛樺湪瀹氭椂瑙﹀彂鐨勬潯浠?    if (!CollectionUtils.isEmpty(timeTrigger)) {
      Date date = new Date();
      sysJob.setJobGroup("鍦烘櫙鑱斿姩鍔熻兘涓嬪彂");
      sysJob.setInvokeTarget(
          "sceneLinkageService.quartzFunctionDown(" + sceneLinkage.getId() + "L)");
      // 鐘舵€侊紙0姝ｅ父 1鏆傚仠锛?      sysJob.setStatus("0");
      // 鏄惁骞跺彂鎵ц锛?鍏佽 1绂佹锛?      sysJob.setConcurrent("1");
      // 璁″垝鎵ц閿欒绛栫暐锛?绔嬪嵆鎵ц 2鎵ц涓€娆?3鏀惧純鎵ц锛?      sysJob.setMisfirePolicy("3");
      timeTrigger.forEach(
          triggerBo -> {
            sysJob.setJobName("sceneId:" + sceneLinkage.getId());
            sysJob.setCronExpression(triggerBo.getCron());
            try {
              iSysJobService.insertJob(sysJob);
            } catch (SchedulerException e) {
              log.error(
                  "鍦烘櫙鑱斿姩璋冨害浠诲姟鏂板澶辫触锛屽満鏅?{},鍚嶇О={}", sceneLinkage.getId(), sceneLinkage.getSceneName());
            }
          });
    }

    return rows;
  }

  /** 鏍规嵁鍦烘櫙鑱斿姩id 鍒犻櫎璋冨害浠诲姟 */
  public void delJob(Long id) {
    // 鏍规嵁璋冨害浠诲姟鍚嶆煡鎵惧搴斾换鍔?    List<SysJob> jobs = iSysJobService.selectJobByName("sceneId:" + id);
    if (!CollectionUtils.isEmpty(jobs)) {
      try {
        iSysJobService.deleteJobByIds(jobs.stream().map(SysJob::getJobId).toArray(Long[]::new));
      } catch (Exception e) {
        log.error("鍦烘櫙鑱斿姩璋冨害浠诲姟鍒犻櫎澶辫触,鍦烘櫙id:{}", id);
      }
    }
  }

  /** 鏍规嵁鍦烘櫙鑱斿姩id 鏆傚仠璋冨害浠诲姟 */
  public void pauseJob(Long id) {
    List<SysJob> jobs = iSysJobService.selectJobByName("sceneId:" + id);
    if (!CollectionUtils.isEmpty(jobs)) {
      jobs.forEach(
          sysJob -> {
            try {
              iSysJobService.pauseJob(sysJob);
            } catch (SchedulerException e) {
              log.error("鍦烘櫙鑱斿姩璋冨害浠诲姟鏆傚仠澶辫触,鍦烘櫙id:{}", id);
            }
          });
    }
  }

  /** 鏍规嵁鍦烘櫙鑱斿姩id 鎭㈠璋冨害浠诲姟 */
  public void resumeJob(Long id) {
    List<SysJob> jobs = iSysJobService.selectJobByName("sceneId:" + id);
    if (!CollectionUtils.isEmpty(jobs)) {
      jobs.forEach(
          sysJob -> {
            try {
              iSysJobService.resumeJob(sysJob);
            } catch (SchedulerException e) {
              log.error("鍦烘櫙鑱斿姩璋冨害浠诲姟鎭㈠澶辫触,鍦烘櫙id:{}", id);
            }
          });
    }
  }

  /** 鍒嗛〉鏌ヨ鍦烘櫙鑱斿姩鎵ц鏃ュ織 */
  public List<IoTDeviceRuleLog> getSceneLinkageLogPage(String sceneId, int pageNum, int pageSize) {
    // 鍒嗛〉
    PageHelper.startPage(pageNum, pageSize);
    Example example = new Example(IoTDeviceRuleLog.class);
    example.createCriteria().andEqualTo("cId", sceneId).andEqualTo("cType", (byte) 1);
    example.orderBy("createTime").desc();
    List<IoTDeviceRuleLog> logs = ioTDeviceRuleLogMapper.selectByExample(example);
    return logs;
  }

  /** 浣跨敤MyBatis鍏宠仈鏌ヨ鍦烘櫙鑱斿姩鎵ц鏃ュ織 */
  public List<SceneLinkageLogVO> getRuleLogPageWithSceneInfo(
      IoTDeviceRuleLog ioTDeviceRuleLog, String triggerType) {
    String createTimeStart = null;
    String createTimeEnd = null;

    if (ioTDeviceRuleLog.getCreateTime() != null) {
      createTimeStart = DateUtil.format(ioTDeviceRuleLog.getCreateTime(), "yyyy-MM-dd HH:mm:ss");
    }
    if (ioTDeviceRuleLog.getUpdateTime() != null) {
      createTimeEnd = DateUtil.format(ioTDeviceRuleLog.getUpdateTime(), "yyyy-MM-dd HH:mm:ss");
    }

    return ioTDeviceRuleLogMapper.selectSceneLinkageLogs(
        ioTDeviceRuleLog.getCName(),
        ioTDeviceRuleLog.getCStatus(),
        ioTDeviceRuleLog.getCId(),
        ioTDeviceRuleLog.getCType(),
        triggerType,
        ioTDeviceRuleLog.getCreateBy(),
        createTimeStart,
        createTimeEnd);
  }
}

