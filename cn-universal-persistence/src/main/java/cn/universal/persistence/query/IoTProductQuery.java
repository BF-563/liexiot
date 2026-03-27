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

package cn.universal.persistence.query;

import cn.hutool.core.util.StrUtil;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

/**
 * @author gitee.com/LiexIoT
 * @version 1.0
 * @since 2025/11/15
 */
@EqualsAndHashCode(callSuper = true)
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class IoTProductQuery extends BasePage {

  private Long id;
  private String productId;
  private String productKey;
  private String networkUnionId;
  private String classifiedName;
  private String companyNo;
  private String messageProtocol;
  private String describe;
  private String storePolicy;
  private String gwProductKey;
  private String thirdPlatform;
  private String deviceNode;
  private String creatorId;
  private String name;
  private String transportProtocol;
  private Integer state;
  private String createTime;
  private String classifiedId;
  private String tags;

  public String[] getTags() {
    if (StrUtil.isNotBlank(tags)) {
      return tags.split(",");
    }
    return null;
  }

  /** 瀛樺湪璁惧 */
  private boolean hasDevice;

  /** 鏄惁鑷湁 */
  private boolean self;
}

