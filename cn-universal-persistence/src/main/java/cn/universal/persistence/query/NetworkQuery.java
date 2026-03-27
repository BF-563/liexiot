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

import java.util.List;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 缃戠粶缁勪欢鏌ヨ瀵硅薄
 *
 * @author gitee.com/LiexIoT
 * @version 1.0
 * @since 2025/1/20
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class NetworkQuery extends BasePage {

  /** 缃戠粶绫诲瀷锛堝崟涓被鍨嬶級 */
  private String type;

  /** 缃戠粶绫诲瀷鍒楄〃锛堝涓被鍨嬶級 */
  private List<String> types;

  /** 缃戠粶缁勪欢鍚嶇О */
  private String name;

  /** 浜у搧Key */
  private String productKey;

  /** 鐘舵€?*/
  private Boolean state;

  /** 鍞竴鏍囪瘑 */
  private String unionId;

  /** 鍒涘缓鐢ㄦ埛 */
  private String createUser;
}

