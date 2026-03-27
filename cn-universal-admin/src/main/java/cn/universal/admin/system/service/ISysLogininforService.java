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

import cn.universal.persistence.entity.SysLogininfor;
import java.util.List;

/** 绯荤粺璁块棶鏃ュ織鎯呭喌淇℃伅 鏈嶅姟灞?@Author ruoyi */
public interface ISysLogininforService {

  List<SysLogininfor> selectPageLogininforList(SysLogininfor logininfor);

  /**
   * 鏂板绯荤粺鐧诲綍鏃ュ織
   *
   * @param logininfor 璁块棶鏃ュ織瀵硅薄
   */
  public void insertLogininfor(SysLogininfor logininfor);

  /**
   * 鏌ヨ绯荤粺鐧诲綍鏃ュ織闆嗗悎
   *
   * @param logininfor 璁块棶鏃ュ織瀵硅薄
   * @return 鐧诲綍璁板綍闆嗗悎
   */
  public List<SysLogininfor> selectLogininforList(SysLogininfor logininfor);

  /**
   * 鎵归噺鍒犻櫎绯荤粺鐧诲綍鏃ュ織
   *
   * @param infoIds 闇€瑕佸垹闄ょ殑鐧诲綍鏃ュ織ID
   */
  public int deleteLogininforByIds(Long[] infoIds);

  /** 娓呯┖绯荤粺鐧诲綍鏃ュ織 */
  public void cleanLogininfor();
}

