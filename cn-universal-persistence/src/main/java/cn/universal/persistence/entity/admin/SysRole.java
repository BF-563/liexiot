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

package cn.universal.persistence.entity.admin;

import cn.universal.common.annotation.Excel;
import com.fasterxml.jackson.annotation.JsonFormat;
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
import lombok.experimental.Accessors;

/** 瑙掕壊琛?sys_role @Author ruoyi */
@Data
@NoArgsConstructor
@Accessors(chain = true)
@AllArgsConstructor
@Builder
@Table(name = "sys_role")
public class SysRole implements Serializable {

  private static final long serialVersionUID = 1L;

  /** 瑙掕壊ID */
  @Id private Long roleId;

  /** 瑙掕壊鍚嶇О */
  @Excel(name = "瑙掕壊鍚嶇О")
  @Column(name = "role_name")
  private String roleName;

  /** 瑙掕壊鏉冮檺 */
  @Column(name = "role_key")
  private String roleKey;

  /** 瑙掕壊鎺掑簭 */
  @Column(name = "role_sort")
  private String roleSort;

  /** 鏁版嵁鑼冨洿锛?锛氭墍鏈夋暟鎹潈闄愶紱2锛氳嚜瀹氫箟鏁版嵁鏉冮檺锛?锛氭湰閮ㄩ棬鏁版嵁鏉冮檺锛?锛氭湰閮ㄩ棬鍙婁互涓嬫暟鎹潈闄愶紱5锛氫粎鏈汉鏁版嵁鏉冮檺锛?*/
  @Column(name = "data_scope")
  private String dataScope;

  /** 鑿滃崟鏍戦€夋嫨椤规槸鍚﹀叧鑱旀樉绀猴紙 0锛氱埗瀛愪笉浜掔浉鍏宠仈鏄剧ず 1锛氱埗瀛愪簰鐩稿叧鑱旀樉绀猴級 */
  @Column(name = "menu_check_strictly")
  private Boolean menuCheckStrictly;

  /** 閮ㄩ棬鏍戦€夋嫨椤规槸鍚﹀叧鑱旀樉绀猴紙0锛氱埗瀛愪笉浜掔浉鍏宠仈鏄剧ず 1锛氱埗瀛愪簰鐩稿叧鑱旀樉绀?锛?*/
  @Column(name = "dept_check_strictly")
  private Boolean deptCheckStrictly;

  /** 瑙掕壊鐘舵€侊紙0姝ｅ父 1鍋滅敤锛?*/
  private String status;

  /** 鍒涘缓鑰?*/
  @Column(name = "create_by")
  private String createBy;

  /** 鍒涘缓鏃堕棿 */
  @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
  @Column(name = "create_time")
  private Date createTime;

  /** 鏇存柊鑰?*/
  @Column(name = "update_by")
  private String updateBy;

  /** 鏇存柊鏃堕棿 */
  @Column(name = "update_time")
  @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
  private Date updateTime;

  /** 澶囨敞 */
  private String remark;

  /** 璇锋眰鍙傛暟 */
  @Builder.Default private Map<String, Object> params = new HashMap<>();

  /** 鐢ㄦ埛鏄惁瀛樺湪姝よ鑹叉爣璇?榛樿涓嶅瓨鍦?*/
  private boolean flag = false;

  /** 鑿滃崟缁?*/
  private Long[] menuIds;

  /** 閮ㄩ棬缁勶紙鏁版嵁鏉冮檺锛?*/

  //  private Long[] deptIds;
  public SysRole(Long roleId) {
    this.roleId = roleId;
  }

  public boolean isAdmin() {
    return isAdmin(this.roleId);
  }

  public static boolean isAdmin(Long roleId) {
    return roleId != null && 1L == roleId;
  }
}

