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

package cn.universal.quartz.util;

import cn.universal.common.exception.IoTException;
import cn.universal.quartz.constant.ScheduleConstants;
import cn.universal.quartz.domain.SysJob;
import org.quartz.CronScheduleBuilder;
import org.quartz.CronTrigger;
import org.quartz.Job;
import org.quartz.JobBuilder;
import org.quartz.JobDetail;
import org.quartz.JobKey;
import org.quartz.Scheduler;
import org.quartz.SchedulerException;
import org.quartz.TriggerBuilder;
import org.quartz.TriggerKey;

/** 瀹氭椂浠诲姟宸ュ叿绫?@Author ruoyi */
public class ScheduleUtils {

  /**
   * 寰楀埌quartz浠诲姟绫?   *
   * @param sysJob 鎵ц璁″垝
   * @return 鍏蜂綋鎵ц浠诲姟绫?   */
  private static Class<? extends Job> getQuartzJobClass(SysJob sysJob) {
    boolean isConcurrent = "0".equals(sysJob.getConcurrent());
    return isConcurrent ? QuartzJobExecution.class : QuartzDisallowConcurrentExecution.class;
  }

  /** 鏋勫缓浠诲姟瑙﹀彂瀵硅薄 */
  public static TriggerKey getTriggerKey(Long jobId, String jobGroup) {
    return TriggerKey.triggerKey(ScheduleConstants.TASK_CLASS_NAME + jobId, jobGroup);
  }

  /** 鏋勫缓浠诲姟閿璞?*/
  public static JobKey getJobKey(Long jobId, String jobGroup) {
    return JobKey.jobKey(ScheduleConstants.TASK_CLASS_NAME + jobId, jobGroup);
  }

  /** 鍒涘缓瀹氭椂浠诲姟 */
  public static void createScheduleJob(Scheduler scheduler, SysJob job) throws SchedulerException {
    Class<? extends Job> jobClass = getQuartzJobClass(job);
    // 鏋勫缓job淇℃伅
    Long jobId = job.getJobId();
    String jobGroup = job.getJobGroup();
    JobDetail jobDetail =
        JobBuilder.newJob(jobClass).withIdentity(getJobKey(jobId, jobGroup)).build();

    // 琛ㄨ揪寮忚皟搴︽瀯寤哄櫒
    CronScheduleBuilder cronScheduleBuilder =
        CronScheduleBuilder.cronSchedule(job.getCronExpression());
    cronScheduleBuilder = handleCronScheduleMisfirePolicy(job, cronScheduleBuilder);

    // 鎸夋柊鐨刢ronExpression琛ㄨ揪寮忔瀯寤轰竴涓柊鐨則rigger
    CronTrigger trigger =
        TriggerBuilder.newTrigger()
            .withIdentity(getTriggerKey(jobId, jobGroup))
            .withSchedule(cronScheduleBuilder)
            .build();

    // 鏀惧叆鍙傛暟锛岃繍琛屾椂鐨勬柟娉曞彲浠ヨ幏鍙?    jobDetail.getJobDataMap().put(ScheduleConstants.TASK_PROPERTIES, job);

    // 鍒ゆ柇鏄惁瀛樺湪
    if (scheduler.checkExists(getJobKey(jobId, jobGroup))) {
      // 闃叉鍒涘缓鏃跺瓨鍦ㄦ暟鎹棶棰?鍏堢Щ闄わ紝鐒跺悗鍦ㄦ墽琛屽垱寤烘搷浣?      scheduler.deleteJob(getJobKey(jobId, jobGroup));
    }

    scheduler.scheduleJob(jobDetail, trigger);

    // 鏆傚仠浠诲姟
    if (job.getStatus().equals(ScheduleConstants.Status.PAUSE.getValue())) {
      scheduler.pauseJob(ScheduleUtils.getJobKey(jobId, jobGroup));
    }
  }

  /** 璁剧疆瀹氭椂浠诲姟绛栫暐 */
  public static CronScheduleBuilder handleCronScheduleMisfirePolicy(
      SysJob job, CronScheduleBuilder cb) throws IoTException {
    switch (job.getMisfirePolicy()) {
      case ScheduleConstants.MISFIRE_DEFAULT:
        return cb;
      case ScheduleConstants.MISFIRE_IGNORE_MISFIRES:
        return cb.withMisfireHandlingInstructionIgnoreMisfires();
      case ScheduleConstants.MISFIRE_FIRE_AND_PROCEED:
        return cb.withMisfireHandlingInstructionFireAndProceed();
      case ScheduleConstants.MISFIRE_DO_NOTHING:
        return cb.withMisfireHandlingInstructionDoNothing();
      default:
        throw new IoTException(
            "The task misfire policy '"
                + job.getMisfirePolicy()
                + "' cannot be used in cron schedule tasks");
    }
  }
}

