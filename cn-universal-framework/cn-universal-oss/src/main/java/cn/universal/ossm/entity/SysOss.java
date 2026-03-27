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

package cn.universal.ossm.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.io.Serializable;
import java.util.Date;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

/** OSS浜戝瓨鍌ㄥ璞?@Author Lion Li */
@Data
@NoArgsConstructor
@Accessors(chain = true)
@Builder
@AllArgsConstructor
@Table(name = "sys_oss")
public class SysOss implements Serializable {

  private static final long serialVersionUID = 1L;

  /** 浜戝瓨鍌ㄤ富閿?*/
  //  @TableId(value = "oss_id", type = IdType.AUTO)
  @Id private Long ossId;

  /** 鏂囦欢鍚?*/
  @Column(name = "file_name")
  private String fileName;

  /** 鍘熷悕 */
  @Column(name = "original_name")
  private String originalName;

  /** 鏂囦欢鍚庣紑鍚?*/
  @Column(name = "file_suffix")
  private String fileSuffix;

  /** URL鍦板潃 */
  @Column(name = "url")
  private String url;

  /** 鍒涘缓鏃堕棿 */
  //  @TableField(fill = FieldFill.INSERT)
  @Column(name = "create_time")
  private Date createTime;

  /** 涓婁紶浜?*/
  //  @TableField(fill = FieldFill.INSERT)
  @Column(name = "create_by")
  private String createBy;

  /** 鏇存柊鏃堕棿 */
  //  @TableField(fill = FieldFill.INSERT_UPDATE)
  @Column(name = "update_time")
  private Date updateTime;

  /** 鏇存柊浜?*/
  //  @TableField(fill = FieldFill.INSERT_UPDATE)
  @Column(name = "update_by")
  private String updateBy;

  /** 鏈嶅姟鍟?*/
  @Column(name = "service")
  private String service;
}

