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

package cn.universal.databridge.mapper;

import cn.universal.databridge.entity.DataInputLog;
import java.time.LocalDateTime;
import java.util.List;
import org.apache.ibatis.annotations.Param;
import tk.mybatis.mapper.common.Mapper;

/**
 * 鏁版嵁杈撳叆鏃ュ織Mapper
 *
 * @author gitee.com/LiexIoT
 * @version 1.0
 * @since 2025/1/15
 */
public interface DataInputLogMapper extends Mapper<DataInputLog> {

  /** 鏌ヨ鏈€杩戠殑鏃ュ織 */
  List<DataInputLog> selectRecentLogs(@Param("configId") Long configId, @Param("limit") int limit);

  /** 璁＄畻鎴愬姛鐜?*/
  Double calculateSuccessRate(
      @Param("configId") Long configId,
      @Param("startTime") LocalDateTime startTime,
      @Param("endTime") LocalDateTime endTime);

  /** 鍒犻櫎杩囨湡鏃ュ織 */
  int deleteExpiredLogs(@Param("expireTime") LocalDateTime expireTime);
}

