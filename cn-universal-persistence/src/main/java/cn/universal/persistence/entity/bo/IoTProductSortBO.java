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

import cn.universal.persistence.entity.IoTProductSort;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.io.Serializable;
import lombok.Data;

/**
 * 浜у搧鍒嗙被涓氬姟瀵硅薄
 *
 * @since 2025-12-29
 */
@Data
public class IoTProductSortBO implements Serializable {

  private static final long serialVersionUID = 1L;

  /** 鍒嗙被ID锛堟柊澧炴椂涓虹┖锛?*/
  private String id;

  /** 鐖跺垎绫籌D */
  @NotNull(message = "鐖跺垎绫籌D涓嶈兘涓虹┖")
  private String parentId;

  /** 鍒嗙被鍚嶇О */
  @NotBlank(message = "鍒嗙被鍚嶇О涓嶈兘涓虹┖")
  private String classifiedName;

  /** 鏍囪瘑 */
  private String identification;

  /** 璇存槑 */
  private String description;

  /**
   * 杞崲涓哄疄浣撳璞?   *
   * @return DevProductSort瀹炰綋
   */
  public IoTProductSort toEntity() {
    IoTProductSort entity = new IoTProductSort();
    entity.setId(this.id);
    entity.setParentId(this.parentId);
    entity.setClassifiedName(this.classifiedName);
    entity.setIdentification(this.identification);
    entity.setDescription(this.description);
    return entity;
  }

  /**
   * 浠庡疄浣撳璞¤浆鎹?   *
   * @param entity 瀹炰綋瀵硅薄
   * @return 褰撳墠BO瀵硅薄
   */
  public IoTProductSortBO fromEntity(IoTProductSort entity) {
    if (entity != null) {
      this.id = entity.getId();
      this.parentId = entity.getParentId();
      this.classifiedName = entity.getClassifiedName();
      this.identification = entity.getIdentification();
      this.description = entity.getDescription();
    }
    return this;
  }
}

