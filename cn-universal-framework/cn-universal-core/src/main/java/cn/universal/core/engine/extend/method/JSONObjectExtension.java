package cn.universal.core.engine.extend.method;

import cn.hutool.json.JSONObject;
import cn.universal.core.engine.annotation.Comment;
import cn.universal.core.engine.extend.IdeMagicFunction;
import cn.universal.core.engine.functions.ExtensionMethod;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import org.springframework.stereotype.Component;

/**
 * Hutool JSONObject 绫诲瀷杞崲
 *
 * @author LiexIoT
 * @version 1.0
 * @since 2025/12/8 16:57
 */
@Component
public class JSONObjectExtension implements ExtensionMethod, IdeMagicFunction {

  @Override
  public Class<?> support() {
    return JSONObject.class;
  }

  /**
   * 蹇呴』鏄痯ublic static 淇グ,鍙傛暟鑷冲皯鏈変竴涓?涓旂涓€涓弬鏁板繀椤讳负support鏂规硶杩斿洖鐨勭被鍨?   *
   * <p>浠ュ皢瀛楃涓茶浆涓篿nt涓轰緥: 鏈€缁堣皟鐢ㄦ椂浣跨敤stringValue.toInt()璋冪敤
   *
   * <p>璇ユ柟娉曠涓€涓弬鏁颁細鑷姩琚紶鍏?鎵€浠ヨ皟鐢ㄦ椂鏃犻渶浼犲叆
   */
  @Comment("灏咼SONObject鐨勭洿鎺ュ瓙鑺傜偣杞负Map<key, JSONObject>")
  public static Map<String, Object> toMap(JSONObject object) {
    Map<String, Object> map = new LinkedHashMap<>();
    if (object == null) {
      return map;
    }

    object.forEach(
        (k, v) -> {
          if (k == null) {
            return;
          }

          map.put(k, v);
        });
    return map;
  }

  @Comment("鑾峰彇鎸囧畾key鐨勫€硷紝鑻ヤ笉瀛樺湪杩斿洖榛樿鍊?)
  public static Object getOr(JSONObject object, String key, Object defaultValue) {
    if (object == null || key == null) {
      return defaultValue;
    }
    return object.getOrDefault(key, defaultValue);
  }

  @Comment("鑾峰彇瀛楃涓诧紝缂虹渷杩斿洖绌轰覆")
  public static String getStr(JSONObject object, String key) {
    return object == null ? "" : Objects.toString(object.getStr(key), "");
  }

  @Comment("鑾峰彇闀挎暣鍨嬶紝缂虹渷杩斿洖0")
  public static Long getLong(JSONObject object, String key) {
    return object == null ? 0L : object.getLong(key, 0L);
  }

  @Comment("鑾峰彇鍙岀簿搴︼紝缂虹渷杩斿洖0.0")
  public static Double getDouble(JSONObject object, String key) {
    return object == null ? 0.0 : object.getDouble(key, 0.0);
  }

  @Comment("鑾峰彇甯冨皵锛岀己鐪佽繑鍥瀎alse")
  public static Boolean getBool(JSONObject object, String key) {
    return object == null ? Boolean.FALSE : object.getBool(key, Boolean.FALSE);
  }

  @Comment("鎸夎矾寰勮幏鍙栧祵濂楀€? path鏀寔a.b.c")
  public static Object getByPath(JSONObject object, String path) {
    if (object == null || path == null || path.isEmpty()) {
      return null;
    }
    String[] parts = path.split("\\.");
    Object current = object;
    for (String part : parts) {
      if (!(current instanceof JSONObject json) || part.isEmpty()) {
        return null;
      }
      current = json.get(part);
    }
    return current;
  }
}

