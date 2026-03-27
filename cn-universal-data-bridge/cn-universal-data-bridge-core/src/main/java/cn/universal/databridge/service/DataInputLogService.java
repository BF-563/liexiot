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

package cn.universal.databridge.service;

import cn.universal.databridge.entity.DataInputLog;
import cn.universal.databridge.mapper.DataInputLogMapper;
import jakarta.annotation.Resource;
import java.time.LocalDateTime;
import java.util.List;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 鏁版嵁杈撳叆鏃ュ織鏈嶅姟
 *
 * @author gitee.com/LiexIoT
 * @version 1.0
 * @since 2025/1/15
 */
@Service
@Slf4j
public class DataInputLogService {

  @Resource private DataInputLogMapper dataInputLogMapper;

  /** 淇濆瓨鏃ュ織 */
  @Transactional(rollbackFor = Exception.class)
  public void save(DataInputLog log) {
    if (log.getCreateTime() == null) {
      log.setCreateTime(LocalDateTime.now());
    }
    dataInputLogMapper.insertSelective(log);
  }

  /** 鏍规嵁閰嶇疆ID鏌ヨ鏃ュ織 */
  public List<DataInputLog> getByConfigId(Long configId) {
    DataInputLog condition = new DataInputLog();
    condition.setConfigId(configId);
    return dataInputLogMapper.select(condition);
  }

  /** 鏌ヨ鏈€杩戠殑鏃ュ織 */
  public List<DataInputLog> getRecentLogs(Long configId, int limit) {
    return dataInputLogMapper.selectRecentLogs(configId, limit);
  }

  /** 缁熻鎴愬姛鐜?*/
  public Double getSuccessRate(Long configId, LocalDateTime startTime, LocalDateTime endTime) {
    return dataInputLogMapper.calculateSuccessRate(configId, startTime, endTime);
  }

  /** 鍒犻櫎杩囨湡鏃ュ織 */
  @Transactional(rollbackFor = Exception.class)
  public int deleteExpiredLogs(LocalDateTime expireTime) {
    return dataInputLogMapper.deleteExpiredLogs(expireTime);
  }
}

