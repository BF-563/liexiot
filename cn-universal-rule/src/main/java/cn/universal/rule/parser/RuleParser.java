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
import java.util.List;

/**
 * 瑙勫垯瑙ｆ瀽鍣?@Author gitee.com/LiexIoT
 *
 * @since 2025/12/3 9:07
 */
public interface RuleParser {

  /**
   * 瑙ｆ瀽鎸囧畾鏍煎紡鐨勬ā鍨嬪瓧绗︿负瑙勫垯妯″瀷
   *
   * @param format 妯″瀷鏍煎紡
   * @param modelDefineString 瀛楃妯″瀷
   * @return 瑙勫垯妯″瀷
   */
  RuleParserResult parse(ParserFormat format, String modelDefineString);

  /**
   * @return 鍏ㄩ儴鏀寔鐨勬ā鍨嬫牸寮?   */
  List<ParserFormat> getAllSupportFormat();
}

