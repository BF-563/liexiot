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

import jakarta.persistence.Column;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.io.Serializable;
import java.util.Date;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Table(name = "iot_network")
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class Network implements Serializable {

  @Id private Integer id;

  /** TCP_CLIENT,MQTT_CLIENT,HTTP_CLIENT,WEB_SOCKET_CLIENT */
  private String type;

  /** 鍞竴鏍囪瘑 */
  @Column(name = "product_key")
  private String productKey;

  @Column(name = "union_id")
  private String unionId;

  private String name;

  /** 璇︾粏鎻忚堪 */
  private String description;

  @Column(name = "create_date")
  private Date createDate;

  /** enable,disable */
  private Boolean state;

  /** 閰嶇疆鍐呭 */
  private String configuration;

  /** 鍒涘缓鐢ㄦ埛 */
  @Column(name = "create_user")
  private String createUser;

  private static final long serialVersionUID = 1L;
}

