/*
 *
 * Copyright (c) 2025, LiexIoT. All Rights Reserved.
 *
 * @Description: 瑙嗛骞冲彴瀹炰緥瀹炰綋
 * @Author: gitee.com/LiexIoT
 * @Email: wo8335224@gmail.com
 * @Wechat: outlookFil
 *
 *
 */

package cn.universal.persistence.entity;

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

@Table(name = "video_platform_instance")
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class VideoPlatformInstance implements Serializable {

  private static final long serialVersionUID = 1L;

  /** 涓婚敭ID */
  @Id private Long id;

  /** 骞冲彴绫诲瀷锛歸vp/ics/icc */
  @Column(name = "platform_type")
  private String platformType;

  /** 瀹炰緥鍞竴鏍囪瘑 */
  @Column(name = "instance_key")
  private String instanceKey;

  /** 瀹炰緥鍚嶇О */
  @Column(name = "name")
  private String name;

  /** 骞冲彴API鍦板潃鎴栧煙 */
  @Column(name = "endpoint")
  private String endpoint;

  /** 閴存潈閰嶇疆锛圝SON锛?*/
  @Column(name = "auth")
  private String auth;

  /** 骞冲彴鐗堟湰 */
  @Column(name = "version")
  private String version;

  /** 鍏朵粬閫夐」閰嶇疆锛圝SON锛?*/
  @Column(name = "options")
  private String options;

  /** WVP鏄惁鑷姩鍒涘缓GB/绾ц仈浜у搧 */
  @Column(name = "auto_create_products")
  private Integer autoCreateProducts;

  /** 鏄惁鍚敤 */
  @Column(name = "enabled")
  private Integer enabled;

  /** 鍒涘缓鑰匢D */
  @Column(name = "creator_id")
  private String creatorId;

  /** 鍒涘缓鏃堕棿 */
  @Column(name = "create_time")
  @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
  private Date createTime;

  /** 鏇存柊鏃堕棿 */
  @Column(name = "update_time")
  @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
  private Date updateTime;
}

