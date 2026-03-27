/*
 *
 * Copyright (c) 2025, LiexIoT. All Rights Reserved.
 *
 * @Description: SQL妯℃澘澶勭悊鍣? * @Author: gitee.com/LiexIoT
 * @Email: wo8335224@gmail.com
 * @Wechat: outlookFil
 *
 */

package cn.universal.databridge.util;

import cn.hutool.json.JSONUtil;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import lombok.extern.slf4j.Slf4j;

/**
 * SQL妯℃澘澶勭悊鍣? * 鏅鸿兘澶勭悊SQL妯℃澘涓殑鍙橀噺鏇挎崲锛岄伩鍏嶅紩鍙峰啿绐? *
 * @author gitee.com/LiexIoT
 * @version 1.0
 * @since 2025/1/15
 */
@Slf4j
public class SqlTemplateProcessor {

    /**
     * 澶勭悊SQL妯℃澘锛屾櫤鑳藉鐞嗗紩鍙峰啿绐?     *
     * @param template SQL妯℃澘
     * @param variables 鍙橀噺鏄犲皠
     * @return 澶勭悊鍚庣殑SQL
     */
    public static String processTemplate(String template, Map<String, Object> variables) {
        if (template == null || template.trim().isEmpty()) {
            return "";
        }

        // 浣跨敤姝ｅ垯琛ㄨ揪寮忓尮閰嶆墍鏈?#{...} 鍗犱綅绗?        Pattern pattern = Pattern.compile("#\\{([a-zA-Z0-9_.]+)\\}");
        Matcher matcher = pattern.matcher(template);
        
        StringBuffer result = new StringBuffer();
        
        while (matcher.find()) {
            String paramPath = matcher.group(1);
            Object value = getNestedValue(variables, paramPath);
            String replacement = convertToSqlValue(value, template, matcher.start());
            matcher.appendReplacement(result, Matcher.quoteReplacement(replacement));
        }
        matcher.appendTail(result);
        
        return result.toString();
    }

    /**
     * 鏅鸿兘杞崲涓篠QL鍊硷紝鏍规嵁涓婁笅鏂囬€夋嫨鍚堥€傜殑寮曞彿
     *
     * @param value 瑕佽浆鎹㈢殑鍊?     * @param template 瀹屾暣妯℃澘
     * @param position 褰撳墠浣嶇疆
     * @return SQL瀹夊叏鏍煎紡鐨勫瓧绗︿覆
     */
    private static String convertToSqlValue(Object value, String template, int position) {
        if (value == null) {
            return "NULL";
        }

        // 妫€鏌ヤ笂涓嬫枃锛屽垽鏂槸鍚﹀湪JSON瀛楃涓蹭腑
        boolean inJsonContext = isInJsonContext(template, position);
        
        if (inJsonContext) {
            // 鍦↗SON涓婁笅鏂囦腑锛屼娇鐢ㄥ弻寮曞彿
            return convertToJsonValue(value);
        } else {
            // 鍦ㄦ櫘閫歋QL涓婁笅鏂囦腑锛屼娇鐢ㄥ崟寮曞彿
            return SqlValueConverter.convertToSqlValue(value);
        }
    }

    /**
     * 妫€鏌ュ綋鍓嶄綅缃槸鍚﹀湪JSON瀛楃涓蹭笂涓嬫枃涓?     *
     * @param template 妯℃澘
     * @param position 浣嶇疆
     * @return 鏄惁鍦↗SON涓婁笅鏂囦腑
     */
    private static boolean isInJsonContext(String template, int position) {
        // 鍚戝墠鏌ユ壘鏈€杩戠殑寮曞彿
        int singleQuotePos = template.lastIndexOf("'", position);
        int doubleQuotePos = template.lastIndexOf("\"", position);
        
        // 濡傛灉鏈€杩戠殑鏄弻寮曞彿锛岃鏄庡湪JSON涓婁笅鏂囦腑
        if (doubleQuotePos > singleQuotePos) {
            return true;
        }
        
        // 妫€鏌ユ槸鍚﹀湪JSON瀵硅薄涓紙鍖呭惈澶ф嫭鍙凤級
        String beforePosition = template.substring(0, position);
        int lastOpenBrace = beforePosition.lastIndexOf("{");
        int lastCloseBrace = beforePosition.lastIndexOf("}");
        
        // 濡傛灉鏈€杩戠殑澶ф嫭鍙锋槸寮€鎷彿锛岃鏄庡湪JSON瀵硅薄涓?        if (lastOpenBrace > lastCloseBrace) {
            return true;
        }
        
        return false;
    }

    /**
     * 杞崲涓篔SON鍊?     *
     * @param value 瑕佽浆鎹㈢殑鍊?     * @return JSON鏍煎紡鐨勫瓧绗︿覆
     */
    private static String convertToJsonValue(Object value) {
        if (value == null) {
            return "null";
        }
        
        if (value instanceof String) {
            // 瀛楃涓诧細杞箟鍙屽紩鍙?            String strValue = (String) value;
            return "\"" + strValue.replace("\"", "\\\"") + "\"";
        } else if (value instanceof Number || value instanceof Boolean) {
            // 鏁板瓧鍜屽竷灏旂被鍨嬬洿鎺ヨ浆鎹?            return value.toString();
        } else {
            // 鍏朵粬绫诲瀷锛氳浆涓篔SON瀛楃涓?            return JSONUtil.toJsonStr(value);
        }
    }

    /**
     * 鑾峰彇宓屽灞炴€у€?     *
     * @param variables 鍙橀噺鏄犲皠
     * @param path 灞炴€ц矾寰?     * @return 灞炴€у€?     */
    @SuppressWarnings("unchecked")
    private static Object getNestedValue(Map<String, Object> variables, String path) {
        if (path == null || path.trim().isEmpty()) {
            return null;
        }

        String[] keys = path.split("\\.");
        Object current = variables;

        for (String key : keys) {
            if (current == null) {
                return null;
            }

            if (current instanceof Map) {
                current = ((Map<String, Object>) current).get(key);
            } else {
                return null;
            }
        }

        return current;
    }
}

