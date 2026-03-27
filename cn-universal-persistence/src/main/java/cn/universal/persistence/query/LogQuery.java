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

package cn.universal.persistence.query;

import java.util.Map;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

/**
 * @author gitee.com/LiexIoT
 * @version 1.0
 * @since 2025/11/15
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = false)
@Builder
public class LogQuery extends BasePage {

  /** 鏃ュ織ID锛岄潪鑷 */
  private String id;

  /** 璁惧缂栫爜 */
  private String iotId;

  /** 璁惧搴忓垪鍙?*/
  private String deviceId;

  /** 绗笁鏂硅澶嘔D鍞竴鏍囪瘑绗?*/
  private String extDeviceId;

  /** 浜у搧ID */
  private String productKey;

  /** 璁惧鍚嶇О */
  private String deviceName;

  /** 娑堟伅绫诲瀷 */
  private String messageType;

  /** 浜嬩欢鍚嶇О */
  private String event;

  /** 璇锋眰鍙傛暟 */
  private Map<String, Object> params;

  private Long endCreateTime;

  private Long beginCreateTime;

  /** 灞炴€?*/
  private String property;
}

