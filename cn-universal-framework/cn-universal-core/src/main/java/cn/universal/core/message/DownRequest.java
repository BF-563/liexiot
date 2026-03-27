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

package cn.universal.core.message;

import cn.universal.common.constant.IoTConstant.DownCmd;
import java.io.Serializable;
import java.util.Map;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

/**
 * @author gitee.com/LiexIoT
 * @version 1.0
 * @since 2025/8/13 9:34
 */
@EqualsAndHashCode(callSuper = true)
@AllArgsConstructor
@NoArgsConstructor
@Data
@SuperBuilder
public class DownRequest extends Request implements Serializable {

  /* 缃戝叧缁戝畾璁惧 ProductKey */
  private String gwProductKey;
  /* 缃戝叧缁戝畾璁惧deviceId */
  private String gwDeviceId;

  /** 涓轰簡鍏煎gwDeviceId */
  private String extDeviceId;

  /** 璁惧瀵嗛挜 */
  private String deviceKey;

  /** 浠庣珯鍦板潃 */
  private String slaveAddress;

  /** 鍛戒护鍚嶇О */
  private DownCmd cmd;

  /** 娑堟伅鏍囪瘑绗?*/
  private String msgId;

  /** 澶囨敞 */
  private String detail;

  private Map<String, Object> function;

  private Long storeTime;

  /** 璁惧澶嶇敤 */
  private boolean deviceReuse;

  /** 鏄惁瓒呯 */
  private boolean isAdmin;

  /** 鏄惁鑷姩娉ㄥ唽 */
  private boolean allowInsert;
}

