/*
 * Copyright (c) 2025, LiexIoT. All Rights Reserved.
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

@Table(name = "video_platform_org_cache")
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class VideoPlatformOrgCache implements Serializable {
  private static final long serialVersionUID = 1L;

  @Id private Long id;

  @Column(name = "instance_key")
  private String instanceKey;

  @Column(name = "org_id")
  private String orgId;

  @Column(name = "parent_org_id")
  private String parentOrgId;

  @Column(name = "org_name")
  private String orgName;

  /** 缁勭粐璺緞锛堝彲閫夛級 */
  @Column(name = "path")
  private String path;

  /** 鍒涘缓鑰匢D */
  @Column(name = "create_id")
  private String createId;

  /** 鏇存柊鑰匢D */
  @Column(name = "update_id")
  private String updateId;

  @Column(name = "create_time")
  @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
  private Date createTime;

  @Column(name = "update_time")
  @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
  private Date updateTime;
}

