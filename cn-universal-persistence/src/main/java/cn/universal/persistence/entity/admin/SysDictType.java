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
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.io.Serializable;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

/** 瀛楀吀绫诲瀷琛?sys_dict_type @Author ruoyi */
@Data
@NoArgsConstructor
@Accessors(chain = true)
@Table(name = "sys_dict_type")
public class SysDictType implements Serializable {

  private static final long serialVersionUID = 1L;

  /** 瀛楀吀涓婚敭 */
  //  @Excel(name = "瀛楀吀涓婚敭", cellType = Excel.ColumnType.NUMERIC)
  //  @TableId(value = "dict_id", type = IdType.AUTO)
  @Id private Long dictId;

  /** 瀛楀吀鍚嶇О */
  //  @Excel(name = "瀛楀吀鍚嶇О")
  @NotBlank(message = "瀛楀吀鍚嶇О涓嶈兘涓虹┖")
  @Size(min = 0, max = 100, message = "瀛楀吀绫诲瀷鍚嶇О闀垮害涓嶈兘瓒呰繃100涓瓧绗?)
  @Column(name = "dict_name")
  private String dictName;

  /** 瀛楀吀绫诲瀷 */
  //  @Excel(name = "瀛楀吀绫诲瀷")
  @NotBlank(message = "瀛楀吀绫诲瀷涓嶈兘涓虹┖")
  @Size(min = 0, max = 100, message = "瀛楀吀绫诲瀷绫诲瀷闀垮害涓嶈兘瓒呰繃100涓瓧绗?)
  @Column(name = "dict_type")
  private String dictType;

  /** 鐘舵€侊紙0姝ｅ父 1鍋滅敤锛?*/
  //  @Excel(name = "鐘舵€?, readConverterExp = "0=姝ｅ父,1=鍋滅敤")
  private String status;

  /** 鍒涘缓鑰?*/
  //  @TableField(fill = FieldFill.INSERT)
  @Column(name = "create_by")
  private String createBy;

  /** 鍒涘缓鏃堕棿 */
  //  @TableField(fill = FieldFill.INSERT)
  @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
  @Column(name = "create_time")
  private Date createTime;

  /** 鏇存柊鑰?*/
  //  @TableField(fill = FieldFill.INSERT_UPDATE)
  @Column(name = "update_by")
  private String updateBy;

  /** 鏇存柊鏃堕棿 */
  //  @TableField(fill = FieldFill.INSERT_UPDATE)
  @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
  @Column(name = "update_time")
  private Date updateTime;

  /** 澶囨敞 */
  private String remark;

  /** 璇锋眰鍙傛暟 */
  //  @TableField(exist = false)
  private Map<String, Object> params = new HashMap<>();
}

