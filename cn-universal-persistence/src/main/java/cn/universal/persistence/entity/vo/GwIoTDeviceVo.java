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

import lombok.Data;

@Data
public class GwIoTDeviceVo {
  private String iotId;
  private String productKey;
  private String deviceId;
  private String deviceName;
  private String productName;
  private Boolean state;
  private Long onlineTime;
  private String ext1; // 浠庣珯鍦板潃
  private String signalStrength; // CSQ淇″彿寮哄害
  private String deviceTag; // 璁惧鏍囩
  private String deviceAddress; // 璁惧鍦板潃
  private String photoUrl;
}

