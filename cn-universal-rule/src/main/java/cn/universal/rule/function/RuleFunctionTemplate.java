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

package cn.universal.rule.function;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.springframework.stereotype.Component;

/**
 * todo @Author gitee.com/LiexIoT
 *
 * @since 2025/12/3 13:47
 */
@Component
public class RuleFunctionTemplate {

  private final Map<String, RuleFunction> ruleFunctionMap;

  public RuleFunctionTemplate(List<RuleFunction> functions) {
    this.ruleFunctionMap =
        functions.stream()
            .collect(Collectors.toMap(RuleFunction::functionName, Function.identity()));
  }

  public Object executeFunction(String functionName, Object[] params) {
    return Optional.ofNullable(ruleFunctionMap.get(functionName))
        .map(fun -> fun.executeFunction(params))
        .orElseThrow(() -> new UnsupportedOperationException("涓嶆敮鎸佺殑鍑芥暟:" + functionName));
  }

  public List<RuleFunction> getAllFunctions() {
    return new ArrayList<>(ruleFunctionMap.values());
  }
}

