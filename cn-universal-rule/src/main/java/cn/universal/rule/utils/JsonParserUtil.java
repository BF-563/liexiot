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

package cn.universal.rule.utils;

import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import java.util.stream.Stream;
import org.springframework.expression.Expression;
import org.springframework.expression.ExpressionParser;
import org.springframework.expression.spel.standard.SpelExpressionParser;

/**
 * json瑙ｆ瀽宸ュ叿绫?@Author gitee.com/LiexIoT
 *
 * @since 2025/11/30 10:43
 */
public class JsonParserUtil {

  private static final ExpressionParser EXPRESSION_PARSER = new SpelExpressionParser();

  /**
   * 鑾峰彇鎸囧畾json鑺傜偣鏁版嵁
   *
   * @param json json鏁版嵁
   * @param key 鑾峰彇鏁版嵁key
   * @param clazz 鑾峰彇鏁版嵁绫诲瀷
   * @return T 鏁版嵁
   */
  public static <T> T getValue(JSONObject json, String key, Class<T> clazz) {
    String str =
        Stream.of(key.split("\\."))
            .map(a -> String.format("['%s']", a))
            .reduce("", (a, b) -> a + b);
    Expression expression = EXPRESSION_PARSER.parseExpression(str);
    return expression.getValue(json, clazz);
  }

  /**
   * 鑾峰彇鎸囧畾json鑺傜偣鏁版嵁
   *
   * @param json json鏁版嵁
   * @param key 鑾峰彇鏁版嵁key
   * @param clazz 鑾峰彇鏁版嵁绫诲瀷
   * @return T 鏁版嵁
   */
  public static <T> T getValue(String json, String key, Class<T> clazz) {
    return getValue(JSONUtil.parseObj(json), key, clazz);
  }

  /**
   * 鑾峰彇鎸囧畾json鑺傜偣鏁版嵁
   *
   * @param json json鏁版嵁
   * @param key 鑾峰彇鏁版嵁key
   * @return 鏁版嵁
   */
  public static Object getValue(JSONObject json, String key) {
    try {
      return getValue(
          JSONUtil.parseObj(json), key.replaceAll("\"", "").replace("'", ""), Object.class);
    } catch (Exception e) {
      return null;
    }
  }

  public static void main(String[] args) {
    JSONObject set =
        new JSONObject().set("a", new JSONObject().set("b", new JSONObject().set("c", "2")));
    Integer value = getValue(set, "a.b.c", Integer.class);
    System.out.println(value);
  }
}

