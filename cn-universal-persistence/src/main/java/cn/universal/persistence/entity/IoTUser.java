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

import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import cn.universal.common.annotation.Excel;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.Column;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.io.Serializable;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Table(name = "iot_user")
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@JsonIgnoreProperties(ignoreUnknown = true)
public class IoTUser implements Serializable {

  private static final long serialVersionUID = 1L;
  @Id private Long id;

  /** 褰掑睘缁勭粐鏈烘瀯 */
  @Column(name = "org_id")
  @Excel(name = "褰掑睘缁勭粐鏈烘瀯")
  private Long orgId;

  /** 鐢ㄦ埛鍚?*/
  @Excel(name = "鐢ㄦ埛鍚?)
  private String username;

  /** 瀵嗙爜 */
  @JsonIgnore
  @Excel(name = "瀵嗙爜")
  private String password;

  /** 鍒悕 */
  @Excel(name = "鍒悕")
  private String alias;

  /** 鐢ㄦ埛鍞竴鏍囪瘑 */
  @Excel(name = "鐢ㄦ埛鍞竴鏍囪瘑")
  @Column(name = "union_id")
  private String unionId;

  /** 閭 */
  @Excel(name = "閭")
  private String email;

  /** 瀵嗙爜鍔犵洂 */
  @Excel(name = "瀵嗙爜鍔犵洂")
  private String salt;

  /** 鎵嬫満鍙?*/
  @Excel(name = "鎵嬫満鍙?)
  private String mobile;

  /** 璐﹀彿鐘舵€侊紙0姝ｅ父锛?鍋滅敤锛?*/
  @Excel(name = "璐﹀彿鐘舵€侊紙0姝ｅ父锛?鍋滅敤")
  private String status;

  /** 澶村儚 */
  @Excel(name = "澶村儚")
  private String avatar;

  /** 涓婄骇鐢ㄦ埛鍞竴id */
  @Excel(name = "涓婄骇鐢ㄦ埛鍞竴id")
  private String parentUnionId;

  /** 璐﹀彿韬唤 0.瓒呯骇绠＄悊鍛?1.鏅€氱敤鎴?2.瀛愮敤鎴?*/
  @Excel(name = "璐﹀彿韬唤 0.瓒呯骇绠＄悊鍛?1.鏅€氱敤鎴?2.瀛愮敤鎴?)
  private Integer identity;

  /** 鐧诲綍IP */
  @Column(name = "login_ip")
  @Excel(name = "鐧诲綍IP")
  private String loginIp;

  /** 鐧诲綍鏃堕棿 */
  @Column(name = "login_date")
  @Excel(name = "鐧诲綍鏃堕棿")
  @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
  private Date loginDate;

  /** 鍒涘缓鑰?*/
  @Column(name = "create_by")
  @Excel(name = "鍒涘缓鑰?)
  private String createBy;

  /** 鍒涘缓鏃堕棿 */
  @Column(name = "create_date")
  @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
  @Excel(name = "鍒涘缓鏃堕棿")
  private Date createDate;

  @Column(name = "update_by")
  @Excel(name = "鏇存柊鑰?)
  private String updateBy;

  @Column(name = "update_date")
  @Excel(name = "鏇存柊鏃堕棿")
  @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
  private Date updateDate;

  /** 澶囨敞 */
  @Excel(name = "澶囨敞")
  private String remark;

  private String cfg;

  

  /** 0-姝ｅ父锛?-鍒犻櫎 */
  private Integer deleted;

  /** 璇锋眰鍙傛暟 */
  @Builder.Default private Map<String, Object> params = new HashMap<>();

  public IoTUser(Long userId) {
    this.id = userId;
  }

  public boolean isAdmin() {
    return identity != null && identity == 0;
  }

  public boolean viewAllProduct() {
    if (StrUtil.isBlank(cfg)) {
      return true;
    }
    try {
      JSONObject object = JSONUtil.parseObj(cfg);
      return object.getBool("viewAllProduct", true);
    } catch (Exception e) {
      return false;
    }
  }
}

