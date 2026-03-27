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

import cn.hutool.json.JSONObject;
import lombok.Data;

/**
 * @author gitee.com/LiexIoT
 * @version 1.0
 * @since 2023/10/11
 */
@Data
public class DownCommonData {

  /** imei杩愯惀鍟哊B鍙风爜锛岄暱搴?5 */
  private String imei;

  /** 闀垮害涓嶈秴杩?5 */
  private String imsi;

  /** 姘寸數琛?琛ㄥ彿 */
  private String meterNo;

  /** 璁惧鍨嬪彿 */
  private String deviceModel;

  /** 璁惧鍚嶇О */
  private String deviceName;

  /** 鍏徃鍚嶇О */
  private String companyNo;

  private JSONObject configuration;

  /** 缁忓害 */
  private String longitude;

  /** 缁村害 */
  private String latitude;

  /** 瀹夎浣嶇疆 */
  private String location;

  /** extDeviceId */
  private String extDeviceId;

  /** 缃戝叧璁惧deviceId */
  private String gwDeviceId;

  /** 瀵嗛挜锛堜箰姗欍€佸叾浠栬澶囷級 */
  private String appKey;

  /** 浠庣珯鍦板潃 */
  private String slaveAddress;
}

