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

import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.persistence.Column;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

/** 鑿滃崟鏉冮檺琛?sys_menu @Author ruoyi */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Accessors(chain = true)
@Table(name = "sys_menu")
public class SysMenu implements Serializable {

  private static final long serialVersionUID = 1L;

  /** 鑿滃崟ID */
  @Id private Long menuId;

  /** 鑿滃崟鍚嶇О */
  @Column(name = "menu_name")
  private String menuName;

  /** 鐖惰彍鍗曞悕绉?*/
  //  @Column(name = "parent_name")
  //  private String parentName;

  /** 鐖惰彍鍗旾D */
  @Column(name = "parent_id")
  private Long parentId;

  /** 鏄剧ず椤哄簭 */
  @Column(name = "order_num")
  private String orderNum;

  /** 璺敱鍦板潃 */
  private String path;

  /** 缁勪欢璺緞 */
  private String component;

  /** 鏄惁涓哄閾撅紙0鏄?1鍚︼級 */
  @Column(name = "is_frame")
  private String isFrame;

  /** 鏄惁缂撳瓨锛?缂撳瓨 1涓嶇紦瀛橈級 */
  @Column(name = "is_cache")
  private String isCache;

  /** 绫诲瀷锛圡鐩綍 C鑿滃崟 F鎸夐挳锛?*/
  @Column(name = "menu_type")
  private String menuType;

  /** 鏄剧ず鐘舵€侊紙0鏄剧ず 1闅愯棌锛?*/
  private String visible;

  /** 鑿滃崟鐘舵€侊紙0鏄剧ず 1闅愯棌锛?*/
  private String status;

  /** 鏉冮檺瀛楃涓?*/
  private String perms;

  /** 鑿滃崟鍥炬爣 */
  private String icon;

  /** 鍒涘缓鑰?*/
  @Column(name = "create_by")
  private String createBy;

  /** 鍒涘缓鏃堕棿 */
  @Column(name = "create_time")
  @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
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

  /** 瀛愯彍鍗?*/
  @Builder.Default private List<SysMenu> children = new ArrayList<SysMenu>();
}

