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

package cn.universal.persistence.entity;

import cn.universal.common.annotation.Excel;
import cn.universal.common.annotation.Excel.ColumnType;
import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.persistence.Id;
import jakarta.persistence.Transient;
import java.io.Serializable;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

/** 绯荤粺璁块棶璁板綍琛?sys_logininfor @Author ruoyi */
@Data
@NoArgsConstructor
@Accessors(chain = true)
public class SysLogininfor implements Serializable {

  private static final long serialVersionUID = 1L;

  /** ID */
  @Excel(name = "搴忓彿", cellType = ColumnType.NUMERIC)
  @Id
  private Long infoId;

  /** 鐢ㄦ埛璐﹀彿 */
  @Excel(name = "鐢ㄦ埛璐﹀彿")
  private String userName;

  /** 鐧诲綍鐘舵€?0鎴愬姛 1澶辫触 */
  @Excel(name = "鐧诲綍鐘舵€?, readConverterExp = "0=鎴愬姛,1=澶辫触")
  private String status;

  /** 鐧诲綍IP鍦板潃 */
  @Excel(name = "鐧诲綍鍦板潃")
  private String ipaddr;

  /** 鐧诲綍鍦扮偣 */
  @Excel(name = "鐧诲綍鍦扮偣")
  private String loginLocation;

  /** 娴忚鍣ㄧ被鍨?*/
  @Excel(name = "娴忚鍣?)
  private String browser;

  /** 鎿嶄綔绯荤粺 */
  @Excel(name = "鎿嶄綔绯荤粺")
  private String os;

  /** 鎻愮ず娑堟伅 */
  @Excel(name = "鎻愮ず娑堟伅")
  private String msg;

  /** 璁块棶鏃堕棿 */
  @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
  @Excel(name = "璁块棶鏃堕棿", width = 30, dateFormat = "yyyy-MM-dd HH:mm:ss")
  private Date loginTime;

  /** 璇锋眰鍙傛暟 */
  @Transient private Map<String, Object> params = new HashMap<>();
}

