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

package cn.universal.persistence.query;

import lombok.Data;

/**
 * @Author gitee.com/LiexIoT
 *
 * @since 2018骞?2鏈?7鏃?涓婂崍10:59
 */
@Data
public class BasePage {

  private Integer page = 1;
  private Integer size = 10;
  private Integer pageNum = 1;
  private Integer pageSize = 10;
  // 鐗硅壊鍦烘櫙浣跨敤
  private Integer halfSize;

  public Integer getHalfSize() {
    return pageSize / 2;
  }
}

