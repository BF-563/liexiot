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

import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.io.Serializable;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Table(name = "support_map_areas")
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class SupportMapAreas implements Serializable {

  private static final long serialVersionUID = 1L;
  @Id private String id;

  /** 鐖秈d */
  private String pid;

  /** 鍦板潃 */
  private String name;

  /** 璇︾粏鍦板潃 */
  private String fullName;

  /** 娣卞害 */
  private String deep;

  /** 鏍稿績鐐瑰潗鏍?*/
  private String location;

  /** 鑼冨洿鍧愭爣 */
  private String polygon;
}

