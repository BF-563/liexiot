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

package cn.universal.rule.model;

import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Data;

/**
 * todo @Author gitee.com/LiexIoT
 *
 * @since 2025/12/2 9:02
 */
@Data
public class RuleParserResult {

  private List<RuleField> fields;

  private List<String> topics;

  private String condition;

  @Data
  @AllArgsConstructor
  public static class RuleField {

    private String name;
    private String alias;
  }
}

