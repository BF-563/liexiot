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

import jakarta.persistence.Column;
import java.io.Serializable;
import java.util.Date;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 寰俊鐢ㄦ埛淇℃伅瀵硅薄 wx_user_info @Author gitee.com/LiexIoT
 *
 * @since 2025-10-19
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class WxMiniUserInfoVO implements Serializable {

  private static final long serialVersionUID = 1L;

  /** $column.columnComment */
  private Long uuid;

  // 鐢ㄦ埛鏄惁璁㈤槄璇ュ叕浼楀彿鏍囪瘑锛屽€间负0鏃讹紝浠ｈ〃姝ょ敤鎴锋病鏈夊叧娉ㄨ鍏紬鍙枫€?  private Integer subscribe;

  /** 鐢ㄦ埛寰俊openid */
  @Column(name = "open_id")
  private String openId;

  /** 寮€鏀惧钩鍙癷d */
  @Column(name = "union_id")
  private String unionId;

  /** 寰俊鍚?*/
  @Column(name = "nick_name")
  private String nickName;

  /** 鍏紬鍙穒d */
  @Column(name = "app_id")
  private String appId;

  /** 寰俊澶村儚 */
  @Column(name = "head_img_url")
  private String headImgUrl;

  @Column(name = "create_time")
  private Date createTime;

  @Column(name = "update_time")
  private Date updateTime;

  /** 鎵嬫満 */
  @Column(name = "phone")
  private String phone;
}

