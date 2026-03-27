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

import cn.hutool.core.util.StrUtil;
import cn.universal.common.annotation.Excel;
import cn.universal.common.annotation.Excel.ColumnType;
import cn.universal.quartz.constant.ScheduleConstants;
import cn.universal.quartz.util.CronUtils;
import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.persistence.Column;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.io.Serializable;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

/** 瀹氭椂浠诲姟璋冨害琛?sys_job @Author ruoyi */
@Data
@Table(name = "sys_job")
@NoArgsConstructor
@AllArgsConstructor
@Accessors(chain = true)
@Builder
public class SysJob implements Serializable {

  private static final long serialVersionUID = 1L;

  /** 浠诲姟ID */
  @Excel(name = "浠诲姟搴忓彿", cellType = ColumnType.NUMERIC)
  @Id
  private Long jobId;

  /** 浠诲姟鍚嶇О */
  @NotBlank(message = "浠诲姟鍚嶇О涓嶈兘涓虹┖")
  @Size(min = 0, max = 64, message = "浠诲姟鍚嶇О涓嶈兘瓒呰繃64涓瓧绗?)
  @Excel(name = "浠诲姟鍚嶇О")
  @Column(name = "job_name")
  private String jobName;

  /** 浠诲姟缁勫悕 */
  @Excel(name = "浠诲姟缁勫悕")
  @Column(name = "job_group")
  private String jobGroup;

  /** 璋冪敤鐩爣瀛楃涓?*/
  @NotBlank(message = "璋冪敤鐩爣瀛楃涓蹭笉鑳戒负绌?)
  @Size(min = 0, max = 500, message = "璋冪敤鐩爣瀛楃涓查暱搴︿笉鑳借秴杩?00涓瓧绗?)
  @Excel(name = "璋冪敤鐩爣瀛楃涓?)
  @Column(name = "invoke_target")
  private String invokeTarget;

  /** cron鎵ц琛ㄨ揪寮?*/
  @NotBlank(message = "Cron鎵ц琛ㄨ揪寮忎笉鑳戒负绌?)
  @Size(min = 0, max = 255, message = "Cron鎵ц琛ㄨ揪寮忎笉鑳借秴杩?55涓瓧绗?)
  @Excel(name = "鎵ц琛ㄨ揪寮?")
  @Column(name = "cron_expression")
  private String cronExpression;

  /** cron璁″垝绛栫暐 */
  @Excel(name = "璁″垝绛栫暐 ", readConverterExp = "0=榛樿,1=绔嬪嵆瑙﹀彂鎵ц,2=瑙﹀彂涓€娆℃墽琛?3=涓嶈Е鍙戠珛鍗虫墽琛?)
  @Column(name = "misfire_policy")
  private String misfirePolicy = ScheduleConstants.MISFIRE_DEFAULT;

  /** 鏄惁骞跺彂鎵ц锛?鍏佽 1绂佹锛?*/
  @Excel(name = "骞跺彂鎵ц", readConverterExp = "0=鍏佽,1=绂佹")
  @Column(name = "concurrent")
  private String concurrent;

  /** 浠诲姟鐘舵€侊紙0姝ｅ父 1鏆傚仠锛?*/
  @Excel(name = "浠诲姟鐘舵€?, readConverterExp = "0=姝ｅ父,1=鏆傚仠")
  @Column(name = "status")
  private String status;

  /** 鍒涘缓鑰?*/
  @Column(name = "create_by")
  private String createBy;

  /** 鍒涘缓鏃堕棿 */
  @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
  @Column(name = "create_time")
  private Date createTime;

  /** 鏇存柊鑰?*/
  @Column(name = "update_by")
  private String updateBy;

  /** 鏇存柊鏃堕棿 */
  @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
  @Column(name = "update_time")
  private Date updateTime;

  /** 澶囨敞 */
  @Column(name = "remark")
  private String remark;

  /** 璇锋眰鍙傛暟 */
  private Map<String, Object> params = new HashMap<>();

  @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
  public Date getNextValidTime() {
    if (StrUtil.isNotEmpty(cronExpression)) {
      return CronUtils.getNextExecution(cronExpression);
    }
    return null;
  }
}

