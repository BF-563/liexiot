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

package cn.universal.databridge.engine;

import cn.hutool.core.map.MapUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONUtil;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * 绠€鍗曟ā鏉垮紩鎿庡疄鐜? *
 * @author gitee.com/LiexIoT
 * @version 1.0
 * @since 2025/1/15
 */
@Component
@Slf4j
public class SimpleTemplateEngine implements TemplateEngine {

  @Override
  public String process(String template, Map<String, Object> variables) {
    if (StrUtil.isBlank(template) || MapUtil.isEmpty(variables)) {
      return template;
    }

    String result = template;

    // 鏇挎崲 {variable} 鏍煎紡鐨勫彉閲?    for (Map.Entry<String, Object> entry : variables.entrySet()) {
      String placeholder = "{" + entry.getKey() + "}";
      String value = entry.getValue() != null ? entry.getValue().toString() : "";
      result = result.replace(placeholder, value);
    }

    // 澶勭悊JSON鏍煎紡鐨勫睘鎬?    if (result.contains("{properties}")) {
      String propertiesJson = buildPropertiesJson(variables);
      result = result.replace("{properties}", propertiesJson);
    }

    return result;
  }

  /** 鏋勫缓灞炴€SON */
  private String buildPropertiesJson(Map<String, Object> variables) {
    Map<String, Object> properties = new HashMap<>();

    variables.entrySet().stream()
        .filter(entry -> entry.getKey().startsWith("property_"))
        .forEach(
            entry -> {
              String key = entry.getKey().substring("property_".length());
              properties.put(key, entry.getValue());
            });

    return JSONUtil.toJsonStr(properties);
  }

  @Override
  public Boolean validateTemplate(String template) {
    if (StrUtil.isBlank(template)) {
      return false;
    }

    try {
      // 妫€鏌ユā鏉胯娉?      Pattern pattern = Pattern.compile("\\{[^}]+\\}");
      Matcher matcher = pattern.matcher(template);

      while (matcher.find()) {
        String placeholder = matcher.group();
        // 杩欓噷鍙互娣诲姞鏇村鏉傜殑楠岃瘉閫昏緫
      }

      return true;
    } catch (Exception e) {
      return false;
    }
  }

  @Override
  public List<String> getSupportedTypes() {
    return List.of("SQL", "JSON", "TEXT");
  }
}

