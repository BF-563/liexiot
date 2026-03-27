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

package cn.universal.persistence.entity;

import java.io.Serializable;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class IoTDeviceFunction implements Serializable {

  /** 鍔熻兘鏍囪瘑 */
  private String id;

  /** 鍔熻兘鍚嶇О */
  private String name;

  /** 鏄惁鏄厤缃?*/
  private boolean config;

  /** 鎻忚堪 */
  private String description;

  /** 鍔熻兘鏉ユ簮 */
  private String source;

  /** 杈撳叆 */
  private String inputs;
}

