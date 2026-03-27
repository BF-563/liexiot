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

import cn.universal.admin.system.service.ISysOperLogService;
import cn.universal.persistence.entity.SysOperLog;
import cn.universal.persistence.mapper.SysOperLogMapper;
import jakarta.annotation.Resource;
import java.util.Arrays;
import java.util.Date;
import java.util.List;
import org.springframework.stereotype.Service;

/** 鎿嶄綔鏃ュ織 鏈嶅姟灞傚鐞?@Author ruoyi */
@Service
public class SysOperLogServiceImpl implements ISysOperLogService {

  @Resource private SysOperLogMapper sysOperLogMapper;

  @Override
  public List<SysOperLog> selectPageOperLogList(SysOperLog operLog) {
    List<SysOperLog> sysOperLogs = sysOperLogMapper.selectList(operLog);
    return sysOperLogs;
  }

  /**
   * 鏂板鎿嶄綔鏃ュ織
   *
   * @param operLog 鎿嶄綔鏃ュ織瀵硅薄
   */
  @Override
  public void insertOperlog(SysOperLog operLog) {
    operLog.setOperTime(new Date());
    sysOperLogMapper.insert(operLog);
  }

  /**
   * 鏌ヨ绯荤粺鎿嶄綔鏃ュ織闆嗗悎
   *
   * @param operLog 鎿嶄綔鏃ュ織瀵硅薄
   * @return 鎿嶄綔鏃ュ織闆嗗悎
   */
  @Override
  public List<SysOperLog> selectOperLogList(SysOperLog operLog) {
    List<SysOperLog> sysOperLogs = sysOperLogMapper.selectList(operLog);
    return sysOperLogs;
  }

  /**
   * 鎵归噺鍒犻櫎绯荤粺鎿嶄綔鏃ュ織
   *
   * @param operIds 闇€瑕佸垹闄ょ殑鎿嶄綔鏃ュ織ID
   * @return 缁撴灉
   */
  @Override
  public int deleteOperLogByIds(Long[] operIds) {
    return sysOperLogMapper.deleteByIds(Arrays.toString(operIds));
  }

  /**
   * 鏌ヨ鎿嶄綔鏃ュ織璇︾粏
   *
   * @param operId 鎿嶄綔ID
   * @return 鎿嶄綔鏃ュ織瀵硅薄
   */
  @Override
  public SysOperLog selectOperLogById(Long operId) {
    return sysOperLogMapper.selectByPrimaryKey(operId);
  }

  /** 娓呯┖鎿嶄綔鏃ュ織 */
  @Override
  public void cleanOperLog() {}
}

