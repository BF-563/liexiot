package cn.universal.databridge.plugin.jdbc;

import static org.junit.jupiter.api.Assertions.*;

import java.util.HashMap;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * DefaultJdbcOutPlugin 鏅鸿兘寮曞彿澶勭悊娴嬭瘯
 * 娴嬭瘯鍏煎MySQL鍜孭ostgreSQL鐨勫紩鍙峰鐞嗗姛鑳? *
 * @author gitee.com/LiexIoT
 * @version 1.0
 * @since 2025/1/15
 */
@DisplayName("JDBC鎻掍欢鏅鸿兘寮曞彿澶勭悊娴嬭瘯")
public class DefaultJdbcOutPluginQuoteTest {

  private DefaultJdbcOutPlugin plugin;
  private Map<String, Object> variables;

  @BeforeEach
  void setUp() {
    plugin = new DefaultJdbcOutPlugin();
    
    // 鍑嗗娴嬭瘯鏁版嵁
    Map<String, Object> properties = new HashMap<>();
    properties.put("temperature", 14.3);
    properties.put("illuminationDesc", "bright");
    properties.put("csq", 25);
    
    variables = new HashMap<>();
    variables.put("deviceId", "nex123321");
    variables.put("productKey", "Ru871cfJjhoM");
    variables.put("deviceName", "鏈熸湜鍊奸獙璇?);
    variables.put("iotId", "Ru871cfJjhoMnex123321");
    variables.put("deviceNode", "DEVICE");
    variables.put("messageType", "PROPERTIES");
    variables.put("properties", properties);
  }

  /**
   * 浣跨敤鍙嶅皠璋冪敤鍙椾繚鎶ょ殑processTemplate鏂规硶
   */
  private String processTemplate(String template, Map<String, Object> variables) {
    try {
      java.lang.reflect.Method method = DefaultJdbcOutPlugin.class.getDeclaredMethod(
          "processTemplate", String.class, Map.class);
      method.setAccessible(true);
      return (String) method.invoke(plugin, template, variables);
    } catch (Exception e) {
      throw new RuntimeException("璋冪敤processTemplate鏂规硶澶辫触", e);
    }
  }

  @Test
  @DisplayName("娴嬭瘯鍗犱綅绗﹀湪鍗曞紩鍙峰唴鐨勬儏鍐碉紙MySQL/PostgreSQL鏍囧噯锛?)
  void testPlaceholderInSingleQuotes() {
    // 娴嬭瘯鍦烘櫙锛?#{deviceId}' 搴旇鏇挎崲涓?'nex123321'锛屼笉浜х敓鍙岄噸寮曞彿
    String template = "INSERT INTO device_data(device_id) VALUES('#{deviceId}');";
    String result = processTemplate(template, variables);
    
    System.out.println("妯℃澘: " + template);
    System.out.println("缁撴灉: " + result);
    
    // 搴旇鍙寘鍚竴瀵瑰崟寮曞彿锛屼笉搴旇鏈夊弻閲嶅紩鍙?    assertEquals("INSERT INTO device_data(device_id) VALUES('nex123321');", result);
    assertFalse(result.contains("''"), "涓嶅簲璇ュ寘鍚弻閲嶅崟寮曞彿");
  }

  @Test
  @DisplayName("娴嬭瘯PostgreSQL json_build_object鍦烘櫙")
  void testPostgreSQLJsonBuildObject() {
    // 鐢ㄦ埛鎻愪緵鐨勫疄闄呭満鏅?    String template = 
        "INSERT INTO device_data(device_id, product_key, device_name, iot_id, " +
        "device_node, message_type, properties, raw_data) VALUES(" +
        "'#{deviceId}', '#{productKey}', '#{deviceName}', '#{iotId}', " +
        "'#{deviceNode}', '#{messageType}', '#{properties}', " +
        "json_build_object(" +
        "'csq', #{properties.temperature}, " +
        "'tips', #{properties.illuminationDesc}" +
        ")::TEXT);";
    
    String result = processTemplate(template, variables);
    
    System.out.println("妯℃澘: " + template);
    System.out.println("缁撴灉: " + result);
    
    // 楠岃瘉鍗曞紩鍙峰唴鐨勫崰浣嶇琚纭浛鎹紝涓嶄骇鐢熷弻閲嶅紩鍙?    assertTrue(result.contains("'nex123321'"), "deviceId搴旇琚纭浛鎹?);
    assertTrue(result.contains("'Ru871cfJjhoM'"), "productKey搴旇琚纭浛鎹?);
    assertTrue(result.contains("'鏈熸湜鍊奸獙璇?"), "deviceName搴旇琚纭浛鎹?);
    
    // 楠岃瘉json_build_object涓殑鍗犱綅绗︼紙涓嶅湪寮曞彿鍐咃級琚纭浛鎹?    assertTrue(result.contains("14.3"), "temperature搴旇琚浛鎹负鏁板瓧");
    assertTrue(result.contains("bright"), "illuminationDesc搴旇琚浛鎹?);
    
    // 涓嶅簲璇ユ湁鍙岄噸寮曞彿
    assertFalse(result.contains("''nex123321''"), "涓嶅簲璇ユ湁鍙岄噸鍗曞紩鍙?);
  }

  @Test
  @DisplayName("娴嬭瘯鍗犱綅绗﹀湪鍙屽紩鍙峰唴鐨勬儏鍐碉紙PostgreSQL JSON锛?)
  void testPlaceholderInDoubleQuotes() {
    String template = "SELECT \"#{deviceId}\" as id;";
    String result = processTemplate(template, variables);
    
    System.out.println("妯℃澘: " + template);
    System.out.println("缁撴灉: " + result);
    
    // 搴旇鍙寘鍚竴瀵瑰弻寮曞彿锛屼笉搴旇鏈夊弻閲嶅紩鍙?    assertEquals("SELECT \"nex123321\" as id;", result);
    assertFalse(result.contains("\"\""), "涓嶅簲璇ュ寘鍚弻閲嶅弻寮曞彿");
  }

  @Test
  @DisplayName("娴嬭瘯鍗犱綅绗︿笉鍦ㄥ紩鍙峰唴鐨勬儏鍐?)
  void testPlaceholderNotInQuotes() {
    String template = "SELECT #{deviceId} as id;";
    String result = processTemplate(template, variables);
    
    System.out.println("妯℃澘: " + template);
    System.out.println("缁撴灉: " + result);
    
    // 涓嶅湪寮曞彿鍐呮椂锛屽簲璇ユ坊鍔犲崟寮曞彿
    assertEquals("SELECT 'nex123321' as id;", result);
  }

  @Test
  @DisplayName("娴嬭瘯瀛楃涓插€间腑鍖呭惈鍗曞紩鍙风殑鎯呭喌")
  void testStringWithSingleQuote() {
    variables.put("deviceName", "O'Brien");
    String template = "INSERT INTO device_data(device_name) VALUES('#{deviceName}');";
    String result = processTemplate(template, variables);
    
    System.out.println("妯℃澘: " + template);
    System.out.println("缁撴灉: " + result);
    
    // 鍗曞紩鍙峰簲璇ヨ杞箟涓轰袱涓崟寮曞彿
    assertTrue(result.contains("O''Brien"), "鍗曞紩鍙峰簲璇ヨ杞箟");
    assertEquals("INSERT INTO device_data(device_name) VALUES('O''Brien');", result);
  }

  @Test
  @DisplayName("娴嬭瘯瀛楃涓插€间腑鍖呭惈鍙屽紩鍙风殑鎯呭喌")
  void testStringWithDoubleQuote() {
    variables.put("description", "He said \"Hello\"");
    String template = "SELECT \"#{description}\" as desc;";
    String result = processTemplate(template, variables);
    
    System.out.println("妯℃澘: " + template);
    System.out.println("缁撴灉: " + result);
    
    // 鍙屽紩鍙峰簲璇ヨ杞箟
    assertTrue(result.contains("\\\""), "鍙屽紩鍙峰簲璇ヨ杞箟");
  }

  @Test
  @DisplayName("娴嬭瘯NULL鍊煎鐞?)
  void testNullValue() {
    variables.put("optionalField", null);
    String template = "INSERT INTO device_data(optional_field) VALUES('#{optionalField}');";
    String result = processTemplate(template, variables);
    
    System.out.println("妯℃澘: " + template);
    System.out.println("缁撴灉: " + result);
    
    // NULL鍊煎簲璇ヨ鏇挎崲涓篘ULL鍏抽敭瀛?    assertEquals("INSERT INTO device_data(optional_field) VALUES('NULL');", result);
  }

  @Test
  @DisplayName("娴嬭瘯鏁板瓧鍊煎鐞?)
  void testNumberValue() {
    String template = "INSERT INTO device_data(temperature) VALUES(#{properties.temperature});";
    String result = processTemplate(template, variables);
    
    System.out.println("妯℃澘: " + template);
    System.out.println("缁撴灉: " + result);
    
    // 鏁板瓧鍊间笉鍦ㄥ紩鍙峰唴鏃讹紝搴旇鐩存帴浣跨敤锛屼笉娣诲姞寮曞彿
    assertTrue(result.contains("14.3"), "鏁板瓧鍊煎簲璇ヨ姝ｇ‘鏇挎崲");
    assertFalse(result.contains("'14.3'"), "鏁板瓧鍊间笉搴旇琚紩鍙峰寘鍥?);
  }

  @Test
  @DisplayName("娴嬭瘯鏁板瓧鍊煎湪寮曞彿鍐呯殑鎯呭喌")
  void testNumberInQuotes() {
    String template = "INSERT INTO device_data(temperature) VALUES('#{properties.temperature}');";
    String result = processTemplate(template, variables);
    
    System.out.println("妯℃澘: " + template);
    System.out.println("缁撴灉: " + result);
    
    // 鏁板瓧鍊煎湪寮曞彿鍐呮椂锛屽簲璇ョ洿鎺ユ浛鎹紝涓嶆坊鍔犲紩鍙?    assertEquals("INSERT INTO device_data(temperature) VALUES('14.3');", result);
  }

  @Test
  @DisplayName("娴嬭瘯宓屽灞炴€ц闂?)
  void testNestedPropertyAccess() {
    String template = 
        "INSERT INTO device_data(csq, temp) VALUES(" +
        "'#{properties.csq}', #{properties.temperature});";
    String result = processTemplate(template, variables);
    
    System.out.println("妯℃澘: " + template);
    System.out.println("缁撴灉: " + result);
    
    assertTrue(result.contains("'25'"), "宓屽灞炴€sq搴旇琚纭浛鎹?);
    assertTrue(result.contains("14.3"), "宓屽灞炴€emperature搴旇琚纭浛鎹?);
  }

  @Test
  @DisplayName("娴嬭瘯娣峰悎鍦烘櫙锛氶儴鍒嗗湪寮曞彿鍐咃紝閮ㄥ垎涓嶅湪")
  void testMixedQuotes() {
    String template = 
        "INSERT INTO device_data(device_id, product_key, temperature) VALUES(" +
        "'#{deviceId}', '#{productKey}', #{properties.temperature});";
    String result = processTemplate(template, variables);
    
    System.out.println("妯℃澘: " + template);
    System.out.println("缁撴灉: " + result);
    
    // 鍦ㄥ紩鍙峰唴鐨勫簲璇ュ彧鏇挎崲鍊?    assertTrue(result.contains("'nex123321'"), "寮曞彿鍐呯殑deviceId搴旇琚纭浛鎹?);
    assertTrue(result.contains("'Ru871cfJjhoM'"), "寮曞彿鍐呯殑productKey搴旇琚纭浛鎹?);
    
    // 涓嶅湪寮曞彿鍐呯殑搴旇娣诲姞寮曞彿
    assertTrue(result.contains("'14.3'"), "涓嶅湪寮曞彿鍐呯殑temperature搴旇琚坊鍔犲紩鍙?);
  }

  @Test
  @DisplayName("娴嬭瘯澶嶆潅鐨凱ostgreSQL JSON鍦烘櫙")
  void testComplexPostgreSQLJson() {
    String template = 
        "INSERT INTO device_data(raw_data) VALUES(" +
        "json_build_object(" +
        "'deviceId', '#{deviceId}', " +
        "'temperature', #{properties.temperature}, " +
        "'description', '#{properties.illuminationDesc}'" +
        ")::TEXT);";
    
    String result = processTemplate(template, variables);
    
    System.out.println("妯℃澘: " + template);
    System.out.println("缁撴灉: " + result);
    
    // 楠岃瘉JSON瀛楃涓蹭腑鐨勫崰浣嶇琚纭浛鎹?    assertTrue(result.contains("'nex123321'"), "JSON涓殑deviceId搴旇琚纭浛鎹?);
    assertTrue(result.contains("14.3"), "JSON涓殑temperature搴旇琚纭浛鎹?);
    assertTrue(result.contains("'bright'"), "JSON涓殑description搴旇琚纭浛鎹?);
    
    // 涓嶅簲璇ユ湁鍙岄噸寮曞彿
    assertFalse(result.contains("''nex123321''"), "涓嶅簲璇ユ湁鍙岄噸鍗曞紩鍙?);
  }

  @Test
  @DisplayName("娴嬭瘯甯冨皵鍊煎鐞?)
  void testBooleanValue() {
    variables.put("isActive", true);
    String template = "INSERT INTO device_data(is_active) VALUES(#{isActive});";
    String result = processTemplate(template, variables);
    
    System.out.println("妯℃澘: " + template);
    System.out.println("缁撴灉: " + result);
    
    // 甯冨皵鍊间笉鍦ㄥ紩鍙峰唴鏃讹紝搴旇鐩存帴浣跨敤
    assertTrue(result.contains("true"), "甯冨皵鍊煎簲璇ヨ姝ｇ‘鏇挎崲");
  }

  @Test
  @DisplayName("娴嬭瘯绌哄瓧绗︿覆澶勭悊")
  void testEmptyString() {
    variables.put("emptyField", "");
    String template = "INSERT INTO device_data(empty_field) VALUES('#{emptyField}');";
    String result = processTemplate(template, variables);
    
    System.out.println("妯℃澘: " + template);
    System.out.println("缁撴灉: " + result);
    
    // 绌哄瓧绗︿覆搴旇琚纭鐞?    assertEquals("INSERT INTO device_data(empty_field) VALUES('');", result);
  }

  @Test
  @DisplayName("娴嬭瘯澶氫釜鍗犱綅绗﹀湪鍚屼竴寮曞彿鍐?)
  void testMultiplePlaceholdersInQuotes() {
    // 娉ㄦ剰锛氳繖绉嶆儏鍐靛湪瀹為檯SQL涓笉甯歌锛屼絾娴嬭瘯杈圭晫鎯呭喌
    String template = "SELECT '#{deviceId}_#{productKey}' as combined;";
    String result = processTemplate(template, variables);
    
    System.out.println("妯℃澘: " + template);
    System.out.println("缁撴灉: " + result);
    
    // 涓や釜鍗犱綅绗﹂兘鍦ㄥ悓涓€涓紩鍙峰唴锛屽簲璇ラ兘琚纭浛鎹?    assertTrue(result.contains("nex123321"), "绗竴涓崰浣嶇搴旇琚浛鎹?);
    assertTrue(result.contains("Ru871cfJjhoM"), "绗簩涓崰浣嶇搴旇琚浛鎹?);
  }
}


