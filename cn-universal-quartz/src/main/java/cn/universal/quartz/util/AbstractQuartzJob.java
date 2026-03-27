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

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.exceptions.ExceptionUtil;
import cn.hutool.core.lang.Validator;
import cn.hutool.core.util.StrUtil;
import cn.universal.common.utils.SpringUtils;
import cn.universal.quartz.constant.Constants;
import cn.universal.quartz.constant.ScheduleConstants;
import cn.universal.quartz.domain.SysJob;
import cn.universal.quartz.domain.SysJobLog;
import cn.universal.quartz.service.ISysJobLogService;
import java.util.Date;
import org.quartz.Job;
import org.quartz.JobExecutionContext;
import org.quartz.JobExecutionException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/** 鎶借薄quartz璋冪敤 @Author ruoyi */
public abstract class AbstractQuartzJob implements Job {

  private static final Logger log = LoggerFactory.getLogger(AbstractQuartzJob.class);

  /** 绾跨▼鏈湴鍙橀噺 */
  private static ThreadLocal<Date> threadLocal = new ThreadLocal<>();

  @Override
  public void execute(JobExecutionContext context) throws JobExecutionException {
    SysJob sysJob = new SysJob();
    BeanUtil.copyProperties(
        context.getMergedJobDataMap().get(ScheduleConstants.TASK_PROPERTIES), sysJob);
    try {
      before(context, sysJob);
      if (Validator.isNotNull(sysJob)) {
        doExecute(context, sysJob);
      }
      after(context, sysJob, null);
    } catch (Exception e) {
      log.error("浠诲姟鎵ц寮傚父  - 锛?, e);
      after(context, sysJob, e);
    }
  }

  /**
   * 鎵ц鍓?   *
   * @param context 宸ヤ綔鎵ц涓婁笅鏂囧璞?   * @param sysJob 绯荤粺璁″垝浠诲姟
   */
  protected void before(JobExecutionContext context, SysJob sysJob) {
    threadLocal.set(new Date());
  }

  /**
   * 鎵ц鍚?   *
   * @param context 宸ヤ綔鎵ц涓婁笅鏂囧璞?   * @param sysJob 绯荤粺璁″垝浠诲姟
   */
  protected void after(JobExecutionContext context, SysJob sysJob, Exception e) {
    Date startTime = threadLocal.get();
    threadLocal.remove();

    final SysJobLog sysJobLog = new SysJobLog();
    sysJobLog.setJobName(sysJob.getJobName());
    sysJobLog.setJobGroup(sysJob.getJobGroup());
    sysJobLog.setInvokeTarget(sysJob.getInvokeTarget());
    sysJobLog.setStartTime(startTime);
    sysJobLog.setStopTime(new Date());
    long runMs = sysJobLog.getStopTime().getTime() - sysJobLog.getStartTime().getTime();
    sysJobLog.setJobMessage(sysJobLog.getJobName() + " 鎬诲叡鑰楁椂锛? + runMs + "姣");
    if (e != null) {
      sysJobLog.setStatus(Constants.FAIL);
      String errorMsg = StrUtil.sub(ExceptionUtil.stacktraceToString(e), 0, 2000);
      sysJobLog.setExceptionInfo(errorMsg);
    } else {
      sysJobLog.setStatus(Constants.SUCCESS);
    }
    sysJobLog.setCreateTime(new Date());
    // 鍐欏叆鏁版嵁搴撳綋涓?    SpringUtils.getBean(ISysJobLogService.class).addJobLog(sysJobLog);
  }

  /**
   * 鎵ц鏂规硶锛岀敱瀛愮被閲嶈浇
   *
   * @param context 宸ヤ綔鎵ц涓婁笅鏂囧璞?   * @param sysJob 绯荤粺璁″垝浠诲姟
   * @throws Exception 鎵ц杩囩▼涓殑寮傚父
   */
  protected abstract void doExecute(JobExecutionContext context, SysJob sysJob) throws Exception;
}

