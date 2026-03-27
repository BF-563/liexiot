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

import cn.universal.common.annotation.Excel;
import com.fasterxml.jackson.annotation.JsonFormat;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * 浜у搧鍒嗙被瀵硅薄 iot_product_sort @Author gitee.com/LiexIoT
 *
 * @since 2025-12-29
 */
public class IoTProductSort implements Serializable {

  private static final long serialVersionUID = 1L;

  /** id */
  private String id;

  /** 鐖秈d */
  @Excel(name = "鐖秈d")
  private String parentId;

  /** 鏄惁鏈夊瓙鑺傜偣 */
  @Excel(name = "鏄惁鏈夊瓙鑺傜偣")
  private Integer hasChild;

  /** 鏍囪瘑 */
  @Excel(name = "鏍囪瘑")
  private String identification;

  /** 鍒嗙被鍚嶇О */
  @Excel(name = "鍒嗙被鍚嶇О")
  private String classifiedName;

  /** 璇存槑 */
  @Excel(name = "璇存槑")
  private String description;

  /** 鍒涘缓鏃堕棿 */
  @Excel(name = "鍒涘缓鏃堕棿")
  @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
  private Date createTime;

  /** 鍒涘缓鑰?*/
  @Excel(name = "鍒涘缓鑰?)
  private String createBy;

  /** 瀛愬垎绫?*/
  private List<IoTProductSort> children = new ArrayList<IoTProductSort>();

  public List<IoTProductSort> getChildren() {
    return children;
  }

  public void setChildren(List<IoTProductSort> children) {
    this.children = children;
  }

  public static long getSerialVersionUID() {
    return serialVersionUID;
  }

  public String getId() {
    return id;
  }

  public void setId(String id) {
    this.id = id;
  }

  public String getParentId() {
    return parentId;
  }

  public void setParentId(String parentId) {
    this.parentId = parentId;
  }

  public Integer getHasChild() {
    return hasChild;
  }

  public void setHasChild(Integer hasChild) {
    this.hasChild = hasChild;
  }

  public String getIdentification() {
    return identification;
  }

  public void setIdentification(String identification) {
    this.identification = identification;
  }

  public String getClassifiedName() {
    return classifiedName;
  }

  public void setClassifiedName(String classifiedName) {
    this.classifiedName = classifiedName;
  }

  public String getDescription() {
    return description;
  }

  public void setDescription(String description) {
    this.description = description;
  }

  public Date getCreateTime() {
    return createTime;
  }

  public void setCreateTime(Date createTime) {
    this.createTime = createTime;
  }

  public String getCreateBy() {
    return createBy;
  }

  public void setCreateBy(String createBy) {
    this.createBy = createBy;
  }
}

