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

package cn.universal.rule.function.inner;

import cn.universal.rule.function.RuleFunction;
import java.util.Locale;
import org.springframework.stereotype.Component;

/**
 * todo @Author gitee.com/LiexIoT
 *
 * @since 2025/12/3 13:58
 */
@Component
public class ToUpperCaseFunction implements RuleFunction {

  @Override
  public String functionName() {
    return "toUpperCase";
  }

  @Override
  public Object executeFunction(Object[] param) {
    return param[0].toString().toUpperCase(Locale.ROOT);
  }
}

