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

import cn.universal.common.constant.IoTUserConstants;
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

/** 瀛楀吀鏁版嵁琛?sys_dict_data @Author ruoyi */
@Data
@NoArgsConstructor
@Accessors(chain = true)
@Builder
@AllArgsConstructor
@Table(name = "sys_dict_data")
public class SysDictData implements Serializable {

  private static final long serialVersionUID = 1L;

  /** 瀛楀吀缂栫爜 */
  //  @Excel(name = "瀛楀吀缂栫爜", cellType = Excel.ColumnType.NUMERIC)
  @Id private Long dictCode;

  /** 瀛楀吀鎺掑簭 */
  //  @Excel(name = "瀛楀吀鎺掑簭", cellType = Excel.ColumnType.NUMERIC)
  @Column(name = "dict_sort")
  private Long dictSort;

  /** 瀛楀吀鏍囩 */
  //  @Excel(name = "瀛楀吀鏍囩")
  @NotBlank(message = "瀛楀吀鏍囩涓嶈兘涓虹┖")
  @Size(min = 0, max = 100, message = "瀛楀吀鏍囩闀垮害涓嶈兘瓒呰繃100涓瓧绗?)
  @Column(name = "dict_label")
  private String dictLabel;

  /** 瀛楀吀閿€?*/
  //  @Excel(name = "瀛楀吀閿€?)
  @NotBlank(message = "瀛楀吀閿€间笉鑳戒负绌?)
  @Column(name = "dict_value")
  @Size(min = 0, max = 100, message = "瀛楀吀閿€奸暱搴︿笉鑳借秴杩?00涓瓧绗?)
  private String dictValue;

  /** 瀛楀吀绫诲瀷 */
  //  @Excel(name = "瀛楀吀绫诲瀷")
  @NotBlank(message = "瀛楀吀绫诲瀷涓嶈兘涓虹┖")
  @Column(name = "dict_type")
  @Size(min = 0, max = 100, message = "瀛楀吀绫诲瀷闀垮害涓嶈兘瓒呰繃100涓瓧绗?)
  private String dictType;

  /** 鏍峰紡灞炴€э紙鍏朵粬鏍峰紡鎵╁睍锛?*/
  @Size(min = 0, max = 100, message = "鏍峰紡灞炴€ч暱搴︿笉鑳借秴杩?00涓瓧绗?)
  @Column(name = "css_class")
  private String cssClass;

  /** 琛ㄦ牸瀛楀吀鏍峰紡 */
  @Column(name = "list_class")
  private String listClass;

  /** 鏄惁榛樿锛圷鏄?N鍚︼級 */
  //  @Excel(name = "鏄惁榛樿", readConverterExp = "Y=鏄?N=鍚?)
  @Column(name = "is_default")
  private String isDefault;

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

  public boolean getDefault() {
    return IoTUserConstants.YES.equals(this.isDefault);
  }
}

