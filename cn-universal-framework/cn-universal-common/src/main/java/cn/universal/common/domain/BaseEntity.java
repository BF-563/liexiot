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

package cn.universal.common.domain;

import com.fasterxml.jackson.annotation.JsonFormat;
import java.io.Serializable;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import lombok.Data;

/** Entity鍩虹被 @Author ruoyi */
@Data
public class BaseEntity implements Serializable {

  private static final long serialVersionUID = 1L;

  /** 鎼滅储鍊?*/
  private String searchValue;

  /** 鍒涘缓鑰?*/
  private String createBy;

  /** 鍒涘缓鏃堕棿 */
  @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
  private Date createTime;

  /** 鏇存柊鑰?*/
  private String updateBy;

  /** 鏇存柊鏃堕棿 */
  @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
  private Date updateTime;

  /** 澶囨敞 */
  private String remark;

  /** 璇锋眰鍙傛暟 */
  private Map<String, Object> params;

  public Map<String, Object> getParams() {
    if (params == null) {
      params = new HashMap<>();
    }
    return params;
  }
}

