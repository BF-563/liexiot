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

package cn.universal.quartz.service.impl;

import cn.hutool.core.util.StrUtil;
import cn.universal.common.exception.IoTException;
import cn.universal.quartz.constant.Constants;
import cn.universal.quartz.constant.ScheduleConstants;
import cn.universal.quartz.domain.SysJob;
import cn.universal.quartz.mapper.SysJobMapper;
import cn.universal.quartz.service.ISysJobService;
import cn.universal.quartz.util.CronUtils;
import cn.universal.quartz.util.ScheduleUtils;
import jakarta.annotation.PostConstruct;
import jakarta.annotation.Resource;
import java.util.List;
import org.quartz.JobDataMap;
import org.quartz.JobKey;
import org.quartz.Scheduler;
import org.quartz.SchedulerException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tk.mybatis.mapper.entity.Example;

/** 瀹氭椂浠诲姟璋冨害淇℃伅 鏈嶅姟灞?@Author ruoyi */
@Service
public class SysJobServiceImpl implements ISysJobService {

  @Autowired private Scheduler scheduler;
  @Resource private SysJobMapper sysJobMapper;

  /** 椤圭洰鍚姩鏃讹紝鍒濆鍖栧畾鏃跺櫒 涓昏鏄槻姝㈡墜鍔ㄤ慨鏀规暟鎹簱瀵艰嚧鏈悓姝ュ埌瀹氭椂浠诲姟澶勭悊锛堟敞锛氫笉鑳芥墜鍔ㄤ慨鏀规暟鎹簱ID鍜屼换鍔＄粍鍚嶏紝鍚﹀垯浼氬鑷磋剰鏁版嵁锛?*/
  @PostConstruct
  public void init() throws SchedulerException {
    scheduler.clear();
    List<SysJob> jobList = sysJobMapper.selectAll();
    for (SysJob job : jobList) {
      ScheduleUtils.createScheduleJob(scheduler, job);
    }
  }

  /**
   * 鑾峰彇quartz璋冨害鍣ㄧ殑璁″垝浠诲姟鍒楄〃
   *
   * @param job 璋冨害淇℃伅
   * @return
   */
  @Override
  public List<SysJob> selectJobList(SysJob job) {
    return sysJobMapper.select(job);
  }

  /**
   * 閫氳繃璋冨害浠诲姟ID鏌ヨ璋冨害淇℃伅
   *
   * @param jobId 璋冨害浠诲姟ID
   * @return 璋冨害浠诲姟瀵硅薄淇℃伅
   */
  @Override
  public SysJob selectJobById(Long jobId) {
    return sysJobMapper.selectByPrimaryKey(jobId);
  }

  @Override
  public List<SysJob> selectJobByName(String jobName) {
    Example example = new Example(SysJob.class);
    example.createCriteria().andEqualTo("jobName", jobName);
    return sysJobMapper.selectByExample(example);
  }

  /**
   * 鏆傚仠浠诲姟
   *
   * @param job 璋冨害淇℃伅
   */
  @Override
  @Transactional
  public int pauseJob(SysJob job) throws SchedulerException {
    Long jobId = job.getJobId();
    String jobGroup = job.getJobGroup();
    job.setStatus(ScheduleConstants.Status.PAUSE.getValue());
    int rows = sysJobMapper.updateByPrimaryKeySelective(job);
    if (rows > 0) {
      scheduler.pauseJob(ScheduleUtils.getJobKey(jobId, jobGroup));
    }
    return rows;
  }

  /**
   * 鎭㈠浠诲姟
   *
   * @param job 璋冨害淇℃伅
   */
  @Override
  @Transactional
  public int resumeJob(SysJob job) throws SchedulerException {
    Long jobId = job.getJobId();
    String jobGroup = job.getJobGroup();
    job.setStatus(ScheduleConstants.Status.NORMAL.getValue());
    int rows = sysJobMapper.updateByPrimaryKeySelective(job);
    if (rows > 0) {
      scheduler.resumeJob(ScheduleUtils.getJobKey(jobId, jobGroup));
    }
    return rows;
  }

  /**
   * 鍒犻櫎浠诲姟鍚庯紝鎵€瀵瑰簲鐨則rigger涔熷皢琚垹闄?   *
   * @param job 璋冨害淇℃伅
   */
  @Override
  @Transactional
  public int deleteJob(SysJob job) throws SchedulerException {
    Long jobId = job.getJobId();
    String jobGroup = job.getJobGroup();
    int rows = sysJobMapper.deleteByPrimaryKey(jobId);
    if (rows > 0) {
      scheduler.deleteJob(ScheduleUtils.getJobKey(jobId, jobGroup));
    }
    return rows;
  }

  /**
   * 鎵归噺鍒犻櫎璋冨害淇℃伅
   *
   * @param jobIds 闇€瑕佸垹闄ょ殑浠诲姟ID
   * @return 缁撴灉
   */
  @Override
  @Transactional
  public void deleteJobByIds(Long[] jobIds) throws SchedulerException {
    for (Long jobId : jobIds) {
      SysJob job = sysJobMapper.selectByPrimaryKey(jobId);
      deleteJob(job);
    }
  }

  /**
   * 浠诲姟璋冨害鐘舵€佷慨鏀?   *
   * @param job 璋冨害淇℃伅
   */
  @Override
  @Transactional
  public int changeStatus(SysJob job) throws SchedulerException {
    int rows = 0;
    String status = job.getStatus();
    if (ScheduleConstants.Status.NORMAL.getValue().equals(status)) {
      rows = resumeJob(job);
    } else if (ScheduleConstants.Status.PAUSE.getValue().equals(status)) {
      rows = pauseJob(job);
    }
    return rows;
  }

  /**
   * 绔嬪嵆杩愯浠诲姟
   *
   * @param job 璋冨害淇℃伅
   */
  @Override
  @Transactional
  public void run(SysJob job) throws SchedulerException {
    Long jobId = job.getJobId();
    String jobGroup = job.getJobGroup();
    SysJob properties = selectJobById(job.getJobId());
    // 鍙傛暟
    JobDataMap dataMap = new JobDataMap();
    dataMap.put(ScheduleConstants.TASK_PROPERTIES, properties);
    scheduler.triggerJob(ScheduleUtils.getJobKey(jobId, jobGroup), dataMap);
  }

  /**
   * 鏂板浠诲姟
   *
   * @param job 璋冨害淇℃伅 璋冨害淇℃伅
   */
  @Override
  @Transactional
  public int insertJob(SysJob job) throws SchedulerException {
    if (!CronUtils.isValid(job.getCronExpression())) {
      throw new IoTException("鏂板浠诲姟'" + job.getJobName() + "'澶辫触锛孋ron琛ㄨ揪寮忎笉姝ｇ‘");
    } else if (StrUtil.containsIgnoreCase(job.getInvokeTarget(), Constants.LOOKUP_RMI)) {
      throw new IoTException("鏂板浠诲姟'" + job.getJobName() + "'澶辫触锛岀洰鏍囧瓧绗︿覆涓嶅厑璁?rmi://'璋冪敤");
    }
    //    job.setStatus(ScheduleConstants.Status.PAUSE.getValue());
    int rows = sysJobMapper.insertJob(job);
    if (rows > 0) {
      ScheduleUtils.createScheduleJob(scheduler, job);
    }
    return rows;
  }

  /**
   * 鏇存柊浠诲姟鐨勬椂闂磋〃杈惧紡
   *
   * @param job 璋冨害淇℃伅
   */
  @Override
  @Transactional
  public int updateJob(SysJob job) throws SchedulerException {
    SysJob properties = selectJobById(job.getJobId());
    int rows = sysJobMapper.updateByPrimaryKeySelective(job);
    if (rows > 0) {
      updateSchedulerJob(job, properties.getJobGroup());
    }
    return rows;
  }

  /**
   * 鏇存柊浠诲姟
   *
   * @param job 浠诲姟瀵硅薄
   * @param jobGroup 浠诲姟缁勫悕
   */
  public void updateSchedulerJob(SysJob job, String jobGroup) throws SchedulerException {
    Long jobId = job.getJobId();
    // 鍒ゆ柇鏄惁瀛樺湪
    JobKey jobKey = ScheduleUtils.getJobKey(jobId, jobGroup);
    if (scheduler.checkExists(jobKey)) {
      // 闃叉鍒涘缓鏃跺瓨鍦ㄦ暟鎹棶棰?鍏堢Щ闄わ紝鐒跺悗鍦ㄦ墽琛屽垱寤烘搷浣?      scheduler.deleteJob(jobKey);
    }
    ScheduleUtils.createScheduleJob(scheduler, job);
  }

  /**
   * 鏍￠獙cron琛ㄨ揪寮忔槸鍚︽湁鏁?   *
   * @param cronExpression 琛ㄨ揪寮?   * @return 缁撴灉
   */
  @Override
  public boolean checkCronExpressionIsValid(String cronExpression) {
    return CronUtils.isValid(cronExpression);
  }
}

