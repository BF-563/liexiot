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

package cn.universal.rule.rulego.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * rulego瑙勫垯閾句俊鎭? *
 * @author gitee.com/LiexIoT
 * @since 2025/01/15
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class RulegoChainInfo {

  /** 瑙勫垯閾綢D */
  private String id;

  /** 瑙勫垯閾惧悕绉?*/
  private String name;

  private boolean root;

  /** 瑙勫垯閾炬弿杩?*/
  private String description;

  /** 瑙勫垯閾剧姸鎬?*/
  private String status;

  /** 瑙勫垯閾綝SL */
  private String dsl;

  /** 鍒涘缓鏃堕棿 */
  private String createTime;

  /** 鏇存柊鏃堕棿 */
  private String updateTime;
}

