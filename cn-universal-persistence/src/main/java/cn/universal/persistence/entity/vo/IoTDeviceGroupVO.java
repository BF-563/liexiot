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

package cn.universal.persistence.entity.vo;

import java.io.Serializable;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class IoTDeviceGroupVO implements Serializable {

  private static final long serialVersionUID = 1L;

  /** 鍒嗙粍ID锛岄潪鑷 */
  private Long id;

  /** 鍒嗙粍鍚嶇О */
  private String groupName;

  /** 鍒嗙粍鏍囪瘑 */
  private String groupCode;

  /** 缇ょ粍鎻忚堪 */
  private String groupDescribe;

  /** 鐖秈d */
  private Long parentId;

  /** 鏄惁鏈夊瓙鍒嗙粍 */
  private Integer hasChild;

  /** 鍒嗙粍绾у埆 */
  private Integer groupLevel;

  /** 璁惧鍒楄〃 */
  private List<IoTDeviceVO> instanceVOS;

  /** 鍒嗙粍瀛愰泦 */
  private List<IoTDeviceGroupVO> children;
}

