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

package cn.universal.quartz.service;

import cn.universal.quartz.domain.SysJob;
import java.util.List;
import org.quartz.SchedulerException;

/** 瀹氭椂浠诲姟璋冨害淇℃伅淇℃伅 鏈嶅姟灞?@Author ruoyi */
public interface ISysJobService {

  /**
   * 鑾峰彇quartz璋冨害鍣ㄧ殑璁″垝浠诲姟
   *
   * @param job 璋冨害淇℃伅
   * @return 璋冨害浠诲姟闆嗗悎
   */
  //  public TableDataInfo<SysJob> selectPageJobList(SysJob job);
  public List<SysJob> selectJobList(SysJob job);

  /**
   * 閫氳繃璋冨害浠诲姟ID鏌ヨ璋冨害淇℃伅
   *
   * @param jobId 璋冨害浠诲姟ID
   * @return 璋冨害浠诲姟瀵硅薄淇℃伅
   */
  public SysJob selectJobById(Long jobId);

  /**
   * 閫氳繃璋冨害浠诲姟鍚嶇О鏌ヨ璋冨害淇℃伅
   *
   * @param jobName
   * @return
   */
  public List<SysJob> selectJobByName(String jobName);

  /**
   * 鏆傚仠浠诲姟
   *
   * @param job 璋冨害淇℃伅
   * @return 缁撴灉
   */
  public int pauseJob(SysJob job) throws SchedulerException;

  /**
   * 鎭㈠浠诲姟
   *
   * @param job 璋冨害淇℃伅
   * @return 缁撴灉
   */
  public int resumeJob(SysJob job) throws SchedulerException;

  /**
   * 鍒犻櫎浠诲姟鍚庯紝鎵€瀵瑰簲鐨則rigger涔熷皢琚垹闄?   *
   * @param job 璋冨害淇℃伅
   * @return 缁撴灉
   */
  public int deleteJob(SysJob job) throws SchedulerException;

  /**
   * 鎵归噺鍒犻櫎璋冨害淇℃伅
   *
   * @param jobIds 闇€瑕佸垹闄ょ殑浠诲姟ID
   * @return 缁撴灉
   */
  public void deleteJobByIds(Long[] jobIds) throws SchedulerException;

  /**
   * 浠诲姟璋冨害鐘舵€佷慨鏀?   *
   * @param job 璋冨害淇℃伅
   * @return 缁撴灉
   */
  public int changeStatus(SysJob job) throws SchedulerException;

  /**
   * 绔嬪嵆杩愯浠诲姟
   *
   * @param job 璋冨害淇℃伅
   * @return 缁撴灉
   */
  public void run(SysJob job) throws SchedulerException;

  /**
   * 鏂板浠诲姟
   *
   * @param job 璋冨害淇℃伅
   * @return 缁撴灉
   */
  public int insertJob(SysJob job) throws SchedulerException;

  /**
   * 鏇存柊浠诲姟
   *
   * @param job 璋冨害淇℃伅
   * @return 缁撴灉
   */
  public int updateJob(SysJob job) throws SchedulerException;

  /**
   * 鏍￠獙cron琛ㄨ揪寮忔槸鍚︽湁鏁?   *
   * @param cronExpression 琛ㄨ揪寮?   * @return 缁撴灉
   */
  public boolean checkCronExpressionIsValid(String cronExpression);
}

