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

package cn.universal.admin.system.quartz;

import cn.hutool.core.util.StrUtil;
import cn.universal.admin.common.utils.ExcelUtil;
import cn.universal.persistence.page.TableDataInfo;
import cn.universal.persistence.query.AjaxResult;
import cn.universal.quartz.constant.Constants;
import cn.universal.quartz.domain.SysJob;
import cn.universal.quartz.service.ISysJobService;
import cn.universal.quartz.util.CronUtils;
import cn.universal.security.BaseController;
import cn.universal.security.utils.SecurityUtils;
import java.util.List;
import org.quartz.SchedulerException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** 璋冨害浠诲姟淇℃伅鎿嶄綔澶勭悊 @Author ruoyi */
@RestController
@RequestMapping("/admin/quartz/job")
public class SysJobController extends BaseController {

  @Autowired private ISysJobService jobService;

  /** 鏌ヨ瀹氭椂浠诲姟鍒楄〃 */
  @GetMapping("/list")
  public TableDataInfo list(SysJob sysJob) {
    startPage();
    return getDataTable(jobService.selectJobList(sysJob));
  }

  /** 瀵煎嚭瀹氭椂浠诲姟鍒楄〃 */
  @GetMapping("/export")
  public AjaxResult export(SysJob sysJob) {
    List<SysJob> list = jobService.selectJobList(sysJob);
    ExcelUtil<SysJob> util = new ExcelUtil<SysJob>(SysJob.class);
    return util.exportExcel(list, "瀹氭椂浠诲姟");
  }

  /** 鑾峰彇瀹氭椂浠诲姟璇︾粏淇℃伅 */
  @GetMapping(value = "/{jobId}")
  public AjaxResult getInfo(@PathVariable("jobId") Long jobId) {
    return AjaxResult.success(jobService.selectJobById(jobId));
  }

  /** 鏂板瀹氭椂浠诲姟 */
  @PostMapping
  public AjaxResult add(@RequestBody SysJob sysJob) throws SchedulerException {
    if (!CronUtils.isValid(sysJob.getCronExpression())) {
      return AjaxResult.error("鏂板浠诲姟'" + sysJob.getJobName() + "'澶辫触锛孋ron琛ㄨ揪寮忎笉姝ｇ‘");
    } else if (StrUtil.containsIgnoreCase(sysJob.getInvokeTarget(), Constants.LOOKUP_RMI)) {
      return AjaxResult.error("鏂板浠诲姟'" + sysJob.getJobName() + "'澶辫触锛岀洰鏍囧瓧绗︿覆涓嶅厑璁?rmi://'璋冪敤");
    }
    sysJob.setCreateBy(loginIoTUnionUser(SecurityUtils.getUnionId()).getUnionId());
    return toAjax(jobService.insertJob(sysJob));
  }

  /** 淇敼瀹氭椂浠诲姟 */
  @PutMapping
  public AjaxResult edit(@RequestBody SysJob sysJob) throws SchedulerException {
    if (!CronUtils.isValid(sysJob.getCronExpression())) {
      return AjaxResult.error("淇敼浠诲姟'" + sysJob.getJobName() + "'澶辫触锛孋ron琛ㄨ揪寮忎笉姝ｇ‘");
    } else if (StrUtil.containsIgnoreCase(sysJob.getInvokeTarget(), Constants.LOOKUP_RMI)) {
      return AjaxResult.error("淇敼浠诲姟'" + sysJob.getJobName() + "'澶辫触锛岀洰鏍囧瓧绗︿覆涓嶅厑璁?rmi://'璋冪敤");
    }
    sysJob.setUpdateBy(loginIoTUnionUser(SecurityUtils.getUnionId()).getUnionId());
    return toAjax(jobService.updateJob(sysJob));
  }

  /** 瀹氭椂浠诲姟鐘舵€佷慨鏀?*/
  @PutMapping("/changeStatus")
  public AjaxResult changeStatus(@RequestBody SysJob job) throws SchedulerException {
    SysJob newJob = jobService.selectJobById(job.getJobId());
    newJob.setStatus(job.getStatus());
    return toAjax(jobService.changeStatus(newJob));
  }

  /** 瀹氭椂浠诲姟绔嬪嵆鎵ц涓€娆?*/
  @PutMapping("/run")
  public AjaxResult run(@RequestBody SysJob job) throws SchedulerException {
    jobService.run(job);
    return AjaxResult.success();
  }

  /** 鍒犻櫎瀹氭椂浠诲姟 */
  @DeleteMapping("/{jobIds}")
  public AjaxResult remove(@PathVariable Long[] jobIds) throws SchedulerException {
    jobService.deleteJobByIds(jobIds);
    return AjaxResult.success();
  }
}

