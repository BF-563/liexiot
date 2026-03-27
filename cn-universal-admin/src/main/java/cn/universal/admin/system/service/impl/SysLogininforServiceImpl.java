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

package cn.universal.admin.system.service.impl;

import cn.universal.admin.common.service.BaseServiceImpl;
import cn.universal.admin.system.service.ISysLogininforService;
import cn.universal.persistence.entity.SysLogininfor;
import cn.universal.persistence.mapper.SysLogininforMapper;
import jakarta.annotation.Resource;
import java.util.Arrays;
import java.util.Date;
import java.util.List;
import org.springframework.stereotype.Service;

/** 绯荤粺璁块棶鏃ュ織鎯呭喌淇℃伅 鏈嶅姟灞傚鐞?@Author ruoyi */
@Service
public class SysLogininforServiceImpl extends BaseServiceImpl implements ISysLogininforService {

  @Resource private SysLogininforMapper sysLogininforMapper;

  @Override
  public List<SysLogininfor> selectPageLogininforList(SysLogininfor logininfor) {
    List<SysLogininfor> sysLogininfors = sysLogininforMapper.selectList(logininfor);
    return sysLogininfors;
  }

  /**
   * 鏂板绯荤粺鐧诲綍鏃ュ織
   *
   * @param logininfor 璁块棶鏃ュ織瀵硅薄
   */
  @Override
  public void insertLogininfor(SysLogininfor logininfor) {
    logininfor.setLoginTime(new Date());
    sysLogininforMapper.insert(logininfor);
  }

  /**
   * 鏌ヨ绯荤粺鐧诲綍鏃ュ織闆嗗悎
   *
   * @param logininfor 璁块棶鏃ュ織瀵硅薄
   * @return 鐧诲綍璁板綍闆嗗悎
   */
  @Override
  public List<SysLogininfor> selectLogininforList(SysLogininfor logininfor) {
    List<SysLogininfor> sysLogininfors = sysLogininforMapper.selectList(logininfor);
    return sysLogininfors;
  }

  /**
   * 鎵归噺鍒犻櫎绯荤粺鐧诲綍鏃ュ織
   *
   * @param infoIds 闇€瑕佸垹闄ょ殑鐧诲綍鏃ュ織ID
   */
  @Override
  public int deleteLogininforByIds(Long[] infoIds) {
    return sysLogininforMapper.deleteByIds(Arrays.toString(infoIds));
  }

  /** 娓呯┖绯荤粺鐧诲綍鏃ュ織 */
  @Override
  public void cleanLogininfor() {}
}

