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

package cn.universal.persistence.entity.bo;

import cn.universal.common.annotation.Excel;
import jakarta.persistence.Column;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.io.Serializable;
import java.util.Date;
import java.util.Set;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Table(name = "iot_user")
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class IoTUserBO implements Serializable {

  private static final long serialVersionUID = 1L;
  @Id private Long id;

  /** 褰掑睘缁勭粐鏈烘瀯 */
  @Column(name = "org_id")
  private Long orgId;

  /** 鐢ㄦ埛鍚?*/
  private String username;

  /** 瀵嗙爜 */
  private String password;

  /** 鍒悕 */
  private String alias;

  /** 鐢ㄦ埛鍞竴鏍囪瘑 */
  @Column(name = "union_id")
  private String unionId;

  /** 閭 */
  private String email;

  /** 瀵嗙爜鍔犵洂 */
  private String salt;

  /** 鎵嬫満鍙?*/
  private String mobile;

  /** 璐﹀彿鐘舵€侊紙0姝ｅ父锛?鍋滅敤锛?*/
  private Integer status;

  /** 涓婄骇鐢ㄦ埛鍞竴id */
  @Excel(name = "涓婄骇鐢ㄦ埛鍞竴id")
  private String parentUnionId;

  /** 璐﹀彿韬唤 0.瓒呯骇绠＄悊鍛?1.鏅€氱敤鎴?2.瀛愮敤鎴?*/
  @Excel(name = "璐﹀彿韬唤 0.瓒呯骇绠＄悊鍛?1.鏅€氱敤鎴?2.瀛愮敤鎴?)
  private Integer identity;

  /** 澶村儚 */
  private String avatar;

  /** 鐧诲綍IP */
  @Column(name = "login_ip")
  private String loginIp;

  /** 鐧诲綍鏃堕棿 */
  @Column(name = "login_date")
  private Date loginDate;

  /** 鍒涘缓鑰?*/
  @Column(name = "create_by")
  private String createBy;

  /** 鍒涘缓鏃堕棿 */
  @Column(name = "create_date")
  private Date createDate;

  @Column(name = "update_by")
  private String updateBy;

  @Column(name = "update_date")
  private Date updateDate;

  /** 澶囨敞 */
  private String remark;

  /** 0-姝ｅ父锛?-鍒犻櫎 */
  private Integer deleted;

  

  private Set<String> roles;

  /** 瑙掕壊缁?*/
  private Long[] roleIds;

  /** 瑙掕壊ID */
  private Long roleId;

  private String cfg;

  
}

