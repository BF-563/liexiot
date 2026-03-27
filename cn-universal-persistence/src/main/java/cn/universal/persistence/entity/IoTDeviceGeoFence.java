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

import cn.universal.persistence.common.inteceptor.SQenGenId;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Transient;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import tk.mybatis.mapper.annotation.KeySql;

/**
 * 璁惧鍥存爮 @Author gitee.com/LiexIoT
 *
 * @since 2023/8/5 8:47
 */
@Table(name = "iot_device_geo_fence")
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class IoTDeviceGeoFence implements Serializable {

  @Id
  @KeySql(genId = SQenGenId.class)
  private Long id;

  /** 鍥存爮鍚嶇О */
  private String name;

  /** 鍥存爮鐘舵€?0.鍚敤 1.鍋滅敤 */
  private Integer status;

  /** 瑙﹀彂妯″紡 in.杩涘叆 out.绂诲紑 all.杩涘叆&绂诲紑 */
  private String touchWay;

  /** 鑼冨洿 */
  private String fence;

  /** 绫诲瀷 circle.鍦?polygon.澶氳竟褰?*/
  private String type;

  /** 鍦嗗舰涓績鐐?*/
  private String point;

  /** 鍗婂緞 */
  private BigDecimal radius;

  /** 鍒涘缓浜?*/
  private String creatorId;

  /** 鍛ㄨЕ鍙?澶? */
  private String weekTime;

  /** 澶╄Е鍙戝紑濮嬫椂闂?鏃? */
  private String beginTime;

  /** 澶╄Е鍙戠粨鏉熸椂闂?鏃? */
  private String endTime;

  /** 褰掑睘绗笁鏂瑰簲鐢?*/
  private String creatorUser;

  @Transient private List<String> queryUserList;

  /** 鍒涘缓鏃堕棿 */
  private Date createDate;

  /** 鏇存柊鏃堕棿 */
  private Date updateDate;

  /** 涓嶈Е鍙戞椂闂?*/
  private String noTriggerTime;

  /** 寤惰繜鏃堕棿 鍒嗛挓 */
  private Integer delayTime;
}

