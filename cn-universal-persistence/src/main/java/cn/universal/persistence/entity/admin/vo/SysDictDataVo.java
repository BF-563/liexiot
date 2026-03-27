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

package cn.universal.persistence.entity.admin.vo;

import cn.universal.common.constant.IoTUserConstants;
import java.io.Serializable;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/** 瀛楀吀鏁版嵁琛?sys_dict_data @Author ruoyi */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class SysDictDataVo implements Serializable {

  private static final long serialVersionUID = 1L;

  /** 瀛楀吀缂栫爜 */
  private Long dictCode;

  /** 瀛楀吀鎺掑簭 */
  private Long dictSort;

  /** 瀛楀吀鏍囩 */
  private String dictLabel;

  /** 瀛楀吀閿€?*/
  private String dictValue;

  /** 瀛楀吀绫诲瀷 */
  private String dictType;

  /** 鏍峰紡灞炴€э紙鍏朵粬鏍峰紡鎵╁睍锛?*/
  private String cssClass;

  /** 琛ㄦ牸瀛楀吀鏍峰紡 */
  private String listClass;

  /** 鏄惁榛樿锛圷鏄?N鍚︼級 */
  private String isDefault;

  /** 鐘舵€侊紙0姝ｅ父 1鍋滅敤锛?*/
  private String status;

  /** 鍒涘缓鑰?*/
  private String createBy;

  /** 鍒涘缓鏃堕棿 */
  private Date createTime;

  /** 鏇存柊鑰?*/
  private String updateBy;

  /** 鏇存柊鏃堕棿 */
  private Date updateTime;

  /** 寮€濮嬫椂闂?*/
  private String startTime;

  /** 缁撴潫鏃堕棿 */
  private String endTime;

  /** 澶囨敞 */
  private String remark;

  /** 璇锋眰鍙傛暟 */
  //  @TableField(exist = false)
  private Map<String, Object> params = new HashMap<>();

  public boolean getDefault() {
    return IoTUserConstants.YES.equals(this.isDefault);
  }
}

