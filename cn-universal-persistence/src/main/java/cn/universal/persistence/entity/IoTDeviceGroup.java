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
import jakarta.persistence.Column;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.io.Serializable;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import tk.mybatis.mapper.annotation.KeySql;

@Table(name = "iot_device_group")
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class IoTDeviceGroup implements Serializable {

  private static final long serialVersionUID = 1L;

  /** 鍒嗙粍ID锛岄潪鑷 */
  @Id
  @KeySql(genId = SQenGenId.class)
  private Long id;

  /** 鍒嗙粍鍚嶇О */
  @Column(name = "group_name")
  private String groupName;

  /** 鍒嗙粍鏍囪瘑 */
  @Column(name = "group_code")
  private String groupCode;

  /** 缇ょ粍鎻忚堪 */
  @Column(name = "group_describe")
  private String groupDescribe;

  /** 鐖秈d */
  @Column(name = "parent_id")
  private Long parentId;

  /** 鏄惁鏈夊瓙鍒嗙粍 */
  @Column(name = "has_child")
  private Integer hasChild;

  /** 鍒嗙粍绾у埆 */
  @Column(name = "group_level")
  private Integer groupLevel;

  /** 婵€娲昏澶囨暟 */
  @Column(name = "relat_dev_count")
  private Integer relatDevCount;

  /** 鍏宠仈璁惧鏍?*/
  @Column(name = "active_dev_count")
  private Integer activeDevCount;

  /** 鍒涘缓浜?*/
  @Column(name = "creator_id")
  private String creatorId;

  /** 瀹炰緥缂栧彿 */
  @Column(name = "instance")
  private String instance;

  /** 鏍囩 */
  @Column(name = "tag")
  private String tag;
}

