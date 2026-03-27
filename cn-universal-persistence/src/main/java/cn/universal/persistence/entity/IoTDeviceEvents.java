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
public class IoTDeviceEvents implements Serializable {

  /** 浜嬩欢鏍囪瘑 */
  private String id;

  /** 浜嬩欢鍚嶇О */
  private String name;

  /** 浜嬩欢绾у埆 */
  private String level;

  /** 鎻忚堪 */
  private String description;

  /** 浜嬩欢鎬绘暟 */
  private String qty;

  /** 鏈€鏂颁簨浠朵笂鎶ユ椂闂?*/
  private String time;

  // 鏄惁璁剧疆瀛樺偍绛栫暐
  private boolean storagePolicy;
}

