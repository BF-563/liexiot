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
public class IoTDeviceProperties implements Serializable {

  private static final long serialVersionUID = 1L;

  /** 灞炴€ф爣璇?*/
  private String id;

  /** 灞炴€у悕绉?*/
  private String name;

  /** 鏁版嵁绫诲瀷 */
  private String type;

  /** 灞炴€у€兼潵婧?*/
  private String source;

  /** 鍗曚綅 */
  private String unit;

  /** 鏋氫妇閿€?*/
  private String elements;

  /** 鎻忚堪 */
  private String description;

  /** 璇诲啓 */
  private String mode;
}

