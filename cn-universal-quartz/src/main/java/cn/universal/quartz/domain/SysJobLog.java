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

package cn.universal.quartz.domain;

import cn.universal.common.annotation.Excel;
import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.persistence.Column;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Transient;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

/** 瀹氭椂浠诲姟璋冨害鏃ュ織琛?sys_job_log @Author ruoyi */
@Data
@NoArgsConstructor
@Accessors(chain = true)
@Table(name = "sys_job_log")
public class SysJobLog {

  private static final long serialVersionUID = 1L;

  /** ID */
  @Excel(name = "鏃ュ織搴忓彿")
  @Id
  private Long jobLogId;

  /** 浠诲姟鍚嶇О */
  @Excel(name = "浠诲姟鍚嶇О")
  @Column(name = "job_name")
  private String jobName;

  /** 浠诲姟缁勫悕 */
  @Excel(name = "浠诲姟缁勫悕")
  @Column(name = "job_group")
  private String jobGroup;

  /** 璋冪敤鐩爣瀛楃涓?*/
  @Excel(name = "璋冪敤鐩爣瀛楃涓?)
  @Column(name = "invoke_target")
  private String invokeTarget;

  /** 鏃ュ織淇℃伅 */
  @Excel(name = "鏃ュ織淇℃伅")
  @Column(name = "job_message")
  private String jobMessage;

  /** 鎵ц鐘舵€侊紙0姝ｅ父 1澶辫触锛?*/
  @Excel(name = "鎵ц鐘舵€?, readConverterExp = "0=姝ｅ父,1=澶辫触")
  @Column(name = "status")
  private String status;

  /** 寮傚父淇℃伅 */
  @Excel(name = "寮傚父淇℃伅")
  @Column(name = "exception_info")
  private String exceptionInfo;

  /** 鍒涘缓鏃堕棿 */
  @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
  @Column(name = "create_time")
  private Date createTime;

  /** 璇锋眰鍙傛暟 */
  @Transient private Map<String, Object> params = new HashMap<>();

  /** 寮€濮嬫椂闂?*/
  @Transient private Date startTime;

  /** 鍋滄鏃堕棿 */
  @Transient private Date stopTime;
}

