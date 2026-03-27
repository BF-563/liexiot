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

package cn.universal.persistence.entity.admin;

import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.persistence.Column;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

/** 鍙傛暟閰嶇疆琛?sys_config @Author ruoyi */
@Data
@NoArgsConstructor
@Accessors(chain = true)
@Builder
@AllArgsConstructor
@Table(name = "sys_config")
public class SysConfig {

  private static final long serialVersionUID = 1L;

  /** 鍙傛暟涓婚敭 */
  @Id private Long configId;

  /** 鍙傛暟鍚嶇О */
  @Column(name = "config_name")
  private String configName;

  /** 鍙傛暟閿悕 */
  @Column(name = "config_key")
  private String configKey;

  /** 鍙傛暟閿€?*/
  @Column(name = "config_value")
  private String configValue;

  /** 绯荤粺鍐呯疆锛圷鏄?N鍚︼級 */
  @Column(name = "config_type")
  private String configType;

  /** 鍒涘缓鑰?*/
  @Column(name = "create_by")
  private String createBy;

  /** 鍒涘缓鏃堕棿 */
  @Column(name = "create_time")
  @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
  private Date createTime;

  /** 鏇存柊鑰?*/
  @Column(name = "update_by")
  private String updateBy;

  /** 鏇存柊鏃堕棿 */
  @Column(name = "update_time")
  @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
  private Date updateTime;

  /** 澶囨敞 */
  private String remark;

  /** 璇锋眰鍙傛暟 */
  //  @TableField(exist = false)
  private Map<String, Object> params = new HashMap<>();
}

