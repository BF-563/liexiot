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

import cn.universal.admin.common.utils.ExcelUtil;
import cn.universal.persistence.page.TableDataInfo;
import cn.universal.persistence.query.AjaxResult;
import cn.universal.quartz.domain.SysJobLog;
import cn.universal.quartz.service.ISysJobLogService;
import cn.universal.security.BaseController;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** 璋冨害鏃ュ織鎿嶄綔澶勭悊 @Author ruoyi */
@RestController
@RequestMapping("/admin/quartz/jobLog")
public class SysJobLogController extends BaseController {

  @Autowired private ISysJobLogService jobLogService;

  /** 鏌ヨ瀹氭椂浠诲姟璋冨害鏃ュ織鍒楄〃 */
  @GetMapping("/list")
  public TableDataInfo list(SysJobLog sysJobLog) {
    startPage();
    return getDataTable(jobLogService.selectJobLogList(sysJobLog));
  }

  /** 瀵煎嚭瀹氭椂浠诲姟璋冨害鏃ュ織鍒楄〃 */
  @GetMapping("/export")
  public AjaxResult export(SysJobLog sysJobLog) {
    List<SysJobLog> list = jobLogService.selectJobLogList(sysJobLog);
    ExcelUtil<SysJobLog> util = new ExcelUtil<SysJobLog>(SysJobLog.class);
    return util.exportExcel(list, "璋冨害鏃ュ織");
  }

  /** 鏍规嵁璋冨害缂栧彿鑾峰彇璇︾粏淇℃伅 */
  @GetMapping(value = "/{configId}")
  public AjaxResult getInfo(@PathVariable Long jobLogId) {
    return AjaxResult.success(jobLogService.selectJobLogById(jobLogId));
  }

  /** 鍒犻櫎瀹氭椂浠诲姟璋冨害鏃ュ織 */
  @DeleteMapping("/{jobLogId}")
  public AjaxResult remove(@PathVariable Long jobLogId) {
    return toAjax(jobLogService.deleteJobLogById(jobLogId));
  }

  /** 娓呯┖瀹氭椂浠诲姟璋冨害鏃ュ織 */
  @DeleteMapping("/clean")
  public AjaxResult clean() {
    jobLogService.cleanJobLog();
    return AjaxResult.success();
  }
}

