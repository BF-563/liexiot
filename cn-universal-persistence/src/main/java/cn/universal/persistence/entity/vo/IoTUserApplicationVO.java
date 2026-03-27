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

import cn.universal.common.annotation.Excel;
import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.persistence.Column;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.io.Serializable;
import java.util.Date;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Table(name = "iot_user_application")
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class IoTUserApplicationVO implements Serializable {

  private static final long serialVersionUID = 1L;

  //  @Column(name = "uuid")
  //  private Long uuid;

  @Column(name = "union_id")
  @Excel(name = "鐢ㄦ埛鍞竴鏍囪瘑")
  private String unionId;

  /** 璋冪敤鍑瘉APPID */
  @Column(name = "app_id")
  @Excel(name = "璋冪敤鍑瘉APPID")
  private String appId;

  /** MQ涓婅涓婚锛岃嫳鏂囬€楀彿鍒嗛殧 */
  @Column(name = "up_topic")
  @Excel(name = "MQ涓婅涓婚")
  private String upTopic;

  /** MQ涓嬭涓婚锛岃嫳鏂囬€楀彿鍒嗛殧 */
  @Column(name = "down_topic")
  @Excel(name = "MQ涓嬭涓婚")
  private String downTopic;

  /** 璋冪敤瀵嗛挜 */
  @Column(name = "app_secret")
  @Excel(name = "璋冪敤瀵嗛挜")
  private String appSecret;

  /** 鎺堟潈缁撴潫鏃堕棿 */
  @Column(name = "valid_end_date")
  @Excel(name = "鎺堟潈缁撴潫鏃堕棿")
  private Date validEndDate;

  /** 鎺堟潈鑼冨洿 */
  @Excel(name = "鎺堟潈鑼冨洿")
  private String scope;

  /** 0-姝ｅ父锛?-鍋滅敤 */
  @Column(name = "app_status")
  @Excel(name = "搴旂敤鐘舵€?0-姝ｅ父锛?-鍋滅敤")
  private Integer appStatus;

  /** 0-姝ｅ父锛?-鍒犻櫎 */
  @Excel(name = "鏄惁鍒犻櫎 0姝ｅ父 1鍒犻櫎")
  private Integer deleted;

  @Column(name = "notify_url")
  @Excel(name = "鎺ㄩ€佸湴鍧€")
  private String notifyUrl;

  @Column(name = "app_name")
  @Excel(name = "搴旂敤鍚嶇О")
  private String appName;

  @Id
  @Column(name = "app_unique_id")
  @Excel(name = "搴旂敤鍞竴鏍囪瘑")
  private String appUniqueId;

  @Column(name = "instance")
  @Excel(name = "瀹炰緥鍚嶇О")
  private String instance;

  @Column(name = "remark")
  @Excel(name = "鎻忚堪")
  private String remark;

  @Column(name = "http_enable")
  @Excel(name = "http鍚敤")
  private Boolean httpEnable;

  @Column(name = "mqtt_enable")
  @Excel(name = "mqtt鍚敤")
  private Boolean mqttEnable;

  @Column(name = "create_date")
  @Excel(name = "鍒涘缓鏃堕棿")
  @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
  private Date createDate;

  @Excel(name = "璁惧鏁伴噺")
  private Integer devNum;

  private String cfg;
}

