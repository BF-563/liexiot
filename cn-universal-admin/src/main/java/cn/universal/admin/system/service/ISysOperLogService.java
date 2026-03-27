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

package cn.universal.admin.system.service;

import cn.universal.persistence.entity.SysOperLog;
import java.util.List;

/** 鎿嶄綔鏃ュ織 鏈嶅姟灞?@Author ruoyi */
public interface ISysOperLogService {

  List<SysOperLog> selectPageOperLogList(SysOperLog operLog);

  /**
   * 鏂板鎿嶄綔鏃ュ織
   *
   * @param operLog 鎿嶄綔鏃ュ織瀵硅薄
   */
  public void insertOperlog(SysOperLog operLog);

  /**
   * 鏌ヨ绯荤粺鎿嶄綔鏃ュ織闆嗗悎
   *
   * @param operLog 鎿嶄綔鏃ュ織瀵硅薄
   * @return 鎿嶄綔鏃ュ織闆嗗悎
   */
  public List<SysOperLog> selectOperLogList(SysOperLog operLog);

  /**
   * 鎵归噺鍒犻櫎绯荤粺鎿嶄綔鏃ュ織
   *
   * @param operIds 闇€瑕佸垹闄ょ殑鎿嶄綔鏃ュ織ID
   * @return 缁撴灉
   */
  public int deleteOperLogByIds(Long[] operIds);

  /**
   * 鏌ヨ鎿嶄綔鏃ュ織璇︾粏
   *
   * @param operId 鎿嶄綔ID
   * @return 鎿嶄綔鏃ュ織瀵硅薄
   */
  public SysOperLog selectOperLogById(Long operId);

  /** 娓呯┖鎿嶄綔鏃ュ織 */
  public void cleanOperLog();
}

