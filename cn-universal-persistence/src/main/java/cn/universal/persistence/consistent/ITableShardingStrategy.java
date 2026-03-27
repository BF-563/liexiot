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

package cn.universal.persistence.consistent;

import cn.hutool.core.util.StrUtil;

public interface ITableShardingStrategy {

  /**
   * @param tableNamePrefix 琛ㄥ墠缂€鍚?   * @param value 鍊?   */
  String generateTableName(String tableNamePrefix, Object value);

  /** 楠岃瘉tableNamePrefix */
  default void verificationTableNamePrefix(String tableNamePrefix) {
    if (StrUtil.isBlank(tableNamePrefix)) {
      throw new RuntimeException("tableNamePrefix is null");
    }
  }
}

