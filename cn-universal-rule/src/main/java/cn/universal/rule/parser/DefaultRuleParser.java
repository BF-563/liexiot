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

package cn.universal.rule.parser;

import cn.universal.rule.enums.ParserFormat;
import cn.universal.rule.model.RuleParserResult;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.springframework.stereotype.Component;

/**
 * 榛樿瑙勫垯瑙ｆ瀽鍣?@Author gitee.com/LiexIoT
 *
 * @since 2025/12/3 9:07
 */
@Component
public class DefaultRuleParser implements RuleParser {

  private final Map<ParserFormat, RuleModelParserStrategy> strategyMap;

  public DefaultRuleParser(List<RuleModelParserStrategy> strategies) {
    strategyMap =
        strategies.stream()
            .collect(Collectors.toMap(RuleModelParserStrategy::getFormat, Function.identity()));
  }

  @Override
  public RuleParserResult parse(ParserFormat format, String modelDefineString) {
    return Optional.ofNullable(strategyMap.get(format))
        .map(strategy -> strategy.parse(modelDefineString))
        .orElseThrow(() -> new UnsupportedOperationException("涓嶆敮鎸佺殑妯″瀷鏍煎紡:" + format));
  }

  @Override
  public List<ParserFormat> getAllSupportFormat() {
    return new ArrayList<>(strategyMap.keySet());
  }
}

