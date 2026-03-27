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

import cn.universal.quartz.domain.SysJobLog;
import cn.universal.quartz.mapper.SysJobLogMapper;
import cn.universal.quartz.service.ISysJobLogService;
import jakarta.annotation.Resource;
import java.util.List;
import org.springframework.stereotype.Service;

/** 瀹氭椂浠诲姟璋冨害鏃ュ織淇℃伅 鏈嶅姟灞?@Author ruoyi */
@Service
public class SysJobLogServiceImpl implements ISysJobLogService {

  @Resource private SysJobLogMapper sysJobLogMapper;

  /**
   * 鑾峰彇quartz璋冨害鍣ㄦ棩蹇楃殑璁″垝浠诲姟
   *
   * @param jobLog 璋冨害鏃ュ織淇℃伅
   * @return 璋冨害浠诲姟鏃ュ織闆嗗悎
   */
  @Override
  public List<SysJobLog> selectJobLogList(SysJobLog jobLog) {
    //    Map<String, Object> params = jobLog.getParams();
    return sysJobLogMapper.select(jobLog);
  }

  /**
   * 閫氳繃璋冨害浠诲姟鏃ュ織ID鏌ヨ璋冨害淇℃伅
   *
   * @param jobLogId 璋冨害浠诲姟鏃ュ織ID
   * @return 璋冨害浠诲姟鏃ュ織瀵硅薄淇℃伅
   */
  @Override
  public SysJobLog selectJobLogById(Long jobLogId) {
    return sysJobLogMapper.selectByPrimaryKey(jobLogId);
  }

  /**
   * 鏂板浠诲姟鏃ュ織
   *
   * @param jobLog 璋冨害鏃ュ織淇℃伅
   */
  @Override
  public void addJobLog(SysJobLog jobLog) {
    sysJobLogMapper.insert(jobLog);
  }

  //  /**
  //   * 鎵归噺鍒犻櫎璋冨害鏃ュ織淇℃伅
  //   *
  //   * @param logIds 闇€瑕佸垹闄ょ殑鏁版嵁ID
  //   * @return 缁撴灉
  //   */
  //  @Override
  //  public int deleteJobLogByIds(Long[] logIds) {
  //    return sysJobLogMapper.delete(Arrays.asList(logIds));
  //  }

  /**
   * 鍒犻櫎浠诲姟鏃ュ織
   *
   * @param jobId 璋冨害鏃ュ織ID
   */
  @Override
  public int deleteJobLogById(Long jobId) {
    return sysJobLogMapper.deleteByPrimaryKey(jobId);
  }

  /** 娓呯┖浠诲姟鏃ュ織 */
  @Override
  public void cleanJobLog() {
    sysJobLogMapper.delete(new SysJobLog());
  }
}

