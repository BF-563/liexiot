package cn.universal.web.tcp;

import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import cn.universal.core.engine.extend.HexFunctions;
import cn.universal.core.engine.extend.ModbusFunctions;
import cn.universal.core.engine.extend.ProtocolFunctions;
import cn.universal.core.engine.extend.UnivFunctions;
import java.util.Set;
import lombok.extern.slf4j.Slf4j;
import org.junit.Assert;
import org.junit.jupiter.api.Test;

/**
 * @author gitee.com/LiexIoT
 * @version 1.0
 * @since 2025/9/8 13:34
 */
@Slf4j
public class TasTest {
  @Test
  public void hex_map() {
    String str="""
    {
       "deviceName": "0qNNL1gp1e1",
       "id": "540",
       "method": "thing.event.property.post",
       "params": {
          "length": {
             "time": 1765007805000,
             "value": 1.61903
          }
       },
       "productKey": "LAyxDaDCqEz",
       "version": "1.0"
    }
    """;
    JSONObject json= JSONUtil.parseObj(str);
     Set<String> strings = json.keySet();
  }
  @Test
  public void hex_address() {
    String coord = "120.166389,30.218244";
    UnivFunctions univFunctions = new UnivFunctions();
    String str = univFunctions.coordinateToAddr(coord);
    System.out.println(str);
    String news = univFunctions.wgs84ToGcj02(coord);
    System.out.println(news);
    String newsAddr = univFunctions.coordinateToAddr(news);
    System.out.println(newsAddr);
  }

  @Test
  public void test_hex_pad() {
    HexFunctions hexFunctions = new HexFunctions();
    // hex_padLeft 瑕佹眰杈撳叆蹇呴』鏄伓鏁伴暱搴︾殑鍗佸叚杩涘埗瀛楃涓诧紙姣?浣?1瀛楄妭锛?    // "1" 闀垮害涓?锛堝鏁帮級锛屼細杩斿洖null
    // 搴旇浣跨敤 "01" 鎴栦娇鐢?hex_even 鏂规硶鍏堣ˉ榻?    System.out.println("鏂规硶1 - 鐩存帴浼犲叆鍋舵暟闀垮害:");
    System.out.println(hexFunctions.hex_padLeft("01", 2, "0")); // 杈撳嚭: 0001

    System.out.println("鏂规硶2 - 鍏堣ˉ榻愬埌鍋舵暟闀垮害:");
    String evenHex = hexFunctions.hex_even("1"); // 鑷姩琛ラ綈涓?"01"
    System.out.println(hexFunctions.hex_padLeft(evenHex, 2, "0")); // 杈撳嚭: 0001
  }

  @Test
  public void testModbusTCP() {
    ModbusFunctions modbus = new ModbusFunctions();
    System.out.println(modbus.isModbusTcp(" 02031003A8EC7EFFFFEF77C1415DFF"));
    System.out.println(modbus.isModbusRtu(" 02031003A8EC7EFFFFEF77C1415DFF"));
  }

  /**
   * Test Modbus address parsing functionality Tests various input formats: String (decimal/hex),
   * Number, null, edge cases
   */
  @Test
  public void test_modbus_addrParse() {
    ModbusFunctions modbus = new ModbusFunctions();

    // Test 1: Null input - should return default "01"
    String result1 = modbus.modbus_addr(null);
    Assert.assertEquals("Null input should return default '01'", "01", result1);
    System.out.println("Test 1 - Null input: " + result1);

    // Test 2: String decimal input "9" - should return "09"
    String result2 = modbus.modbus_addr("9");
    Assert.assertEquals("String '9' should return '09'", "09", result2);
    System.out.println("Test 2 - String '9': " + result2);

    // Test 3: String hex input "FF" - should return "FF" (255 decimal)
    String result3 = modbus.modbus_addr("FF");
    Assert.assertEquals("String 'FF' should return 'FF'", "FF", result3);
    System.out.println("Test 3 - String 'FF': " + result3);

    // Test 4: String with prefix "0x09" - should return "09"
    String result4 = modbus.modbus_addr("0x09");
    Assert.assertEquals("String '0x09' should return '09'", "09", result4);
    System.out.println("Test 4 - String '0x09': " + result4);

    // Test 5: Number input (Integer 15) - should return "0F"
    String result5 = modbus.modbus_addr(15);
    Assert.assertEquals("Integer 15 should return '0F'", "0F", result5);
    System.out.println("Test 5 - Integer 15: " + result5);

    // Test 6: Number input (Integer 255) - should return "FF"
    String result6 = modbus.modbus_addr(255);
    Assert.assertEquals("Integer 255 should return 'FF'", "FF", result6);
    System.out.println("Test 6 - Integer 255: " + result6);

    // Test 7: Number input (Integer 0) - should return "00"
    String result7 = modbus.modbus_addr(0);
    Assert.assertEquals("Integer 0 should return '00'", "00", result7);
    System.out.println("Test 7 - Integer 0: " + result7);

    // Test 8: String with lowercase hex "1a" - should return "1A"
    String result8 = modbus.modbus_addr("1a");
    Assert.assertEquals("String '1a' should return '1A'", "1A", result8);
    System.out.println("Test 8 - String '1a': " + result8);

    // Test 9: String with spaces " 2B " - should return "2B"
    String result9 = modbus.modbus_addr(" 2B ");
    Assert.assertEquals("String ' 2B ' should return '2B'", "2B", result9);
    System.out.println("Test 9 - String ' 2B ': " + result9);

    // Test 10: Edge case - Invalid input (out of range 256)
    try {
      modbus.modbus_addr(256);
      Assert.fail("Should throw IllegalArgumentException for address > 255");
    } catch (IllegalArgumentException e) {
      System.out.println(
          "Test 10 - Out of range (256): Exception caught as expected - " + e.getMessage());
      Assert.assertTrue(
          "Exception message should mention valid range", e.getMessage().contains("0-255"));
    }

    // Test 11: Edge case - Invalid input (negative number)
    try {
      modbus.modbus_addr(-1);
      Assert.fail("Should throw IllegalArgumentException for negative address");
    } catch (IllegalArgumentException e) {
      System.out.println(
          "Test 11 - Negative number (-1): Exception caught as expected - " + e.getMessage());
      Assert.assertTrue(
          "Exception message should mention valid range", e.getMessage().contains("0-255"));
    }

    // Test 12: Edge case - Invalid string (non-hex characters)
    try {
      modbus.modbus_addr("XYZ");
      Assert.fail("Should throw IllegalArgumentException for non-hex string");
    } catch (IllegalArgumentException e) {
      System.out.println(
          "Test 12 - Invalid string 'XYZ': Exception caught as expected - " + e.getMessage());
      Assert.assertTrue(
          "Exception message should mention parsing failure",
          e.getMessage().contains("瑙ｆ瀽澶辫触") || e.getMessage().contains("鏍煎紡闈炴硶"));
    }

    String last = modbus.modbus_addr(9);
    Assert.assertEquals("Integer '9' should return '09'", "09", last);

    System.out.println("\n鉁?All Modbus address parsing tests passed!");
  }

  @Test
  public void test_len_csount() {
    ProtocolFunctions protocol = new ProtocolFunctions();
    ModbusFunctions modbus = new ModbusFunctions();
    String s = modbus.modbus_crc16("090600C20041"); // 绾?    String x = modbus.modbus_crc16("090600C20060"); // 鍏抽棴
    System.out.println(s);
    System.out.println(x);
    // 鏌ヨ鍏夌姸鎬?    String ststusStr = "090300700000";
    String status = modbus.modbus_crc16(ststusStr); // 鍏抽棴
    System.out.println(ststusStr + status);
    //
  }

  @Test
  public void test_len_count() {
    ProtocolFunctions protocol = new ProtocolFunctions();
    ModbusFunctions modbus = new ModbusFunctions();
    String s = modbus.modbus_crc16("020300000008");
    System.out.println(s);
  }

  @Test
  public void test_hex_decToBcd() {
    HexFunctions hex = new HexFunctions();
    ProtocolFunctions protocol = new ProtocolFunctions();
    System.out.println(hex.hex_decToBcd("0.96", 4, 1));
    System.out.println(hex.hex_decToBcd("0.96", 4, 2));
    System.out.println(hex.hex_decToBcd("0.96", 4, 3));
  }

  @Test
  public void setRemote4GServerAddr() {
    //    1.15 鏇存敼 IP
    //    1)鍔熻兘锛氭洿鏀?4G 杩炴帴鐨?IP 鍦板潃鍜岀鍙ｃ€?    //    2)鎸囦护锛?8 16 02 22 + IP + 0xFF + 绔彛,闀垮害闇€瑕佽嚜宸辫绠?    //    3)鏍煎紡濡備笅锛?    //    68 A0 ... A5 68 A0 NN 4B 49 35 55 IP FF PORT CS 16
    String prefix = "68250707EA8DDA" + "68A0";
    // 鎸囦护缂栧彿
    String cmdSn = "4B493555";
    HexFunctions hex = new HexFunctions();
    ProtocolFunctions protocol = new ProtocolFunctions();
    //    String dot="32";
    String host = hex.hex_add33(hex.hex_fromAscii("tcp.liexiot.cc"));
    String port = hex.hex_add33(hex.hex_fromAscii("19999"));
    String dot = hex.hex_add33("FF");
    // 鏁版嵁鍖?    String dataHex = host + dot + port;
    // CS鏍￠獙鐮?    // 鏁版嵁鍖洪暱搴?    String len = hex.hex_645MakeLen(cmdSn + host + dot + port);
    String concat = prefix + len + cmdSn + host + dot + port;
    String cs = protocol.cs_check(concat, 256);
    String last = prefix + len + cmdSn + dataHex + cs + "16";
    System.out.println(last);
  }

  /** 浜嬩欢-蹇冭烦 */
  @Test
  public void hex_padLeft() {
    HexFunctions hex = new HexFunctions();
    int num = 1;
    System.out.println(hex.hex_add33(hex.hex_fromDecScaledLE(num + "", 2, 4)));

    System.out.println(hex.hex_fromIntLE(num, 4));
    System.out.println(hex.hex_add33(hex.hex_fromIntLE(num, 4)));
  }

  /** 浜嬩欢-蹇冭烦 */
  @Test
  public void hex_fromDecScaledLE() {
    HexFunctions hex = new HexFunctions();
    int num = 1;
    System.out.println(hex.hex_fromDecScaledLE(num + "", 2, 4));
    System.out.println(hex.hex_add33(hex.hex_fromDecScaledLE(num + "", 2, 4)));

    System.out.println(hex.hex_fromIntLE(num, 4));
    System.out.println(hex.hex_add33(hex.hex_fromIntLE(num, 4)));
  }

  /** 浜嬩欢-蹇冭烦 */
  @Test
  public void test() {
    String hex = "68250707ea8dda68aa04aaaaaa020216";
    Assert.assertTrue(check645CS(hex));
  }

  /** 浜嬩欢-寮€鍚痟ttp蹇冭烦 */
  @Test
  public void calCs() {
    String hex = "68250707ea8dda 68a0043335c433";
    String s = calcCS(hex);
    System.out.println(s);
    Assert.assertNotNull(s);
  }

  /** 鎸囦护-鏌ヨ鏁版嵁 */
  @Test
  public void fun_query_data() {
    String hex = "68 250707ea8dda 68 a0 04 33 35 c4 33";
    String s = calcCS(hex);
    System.out.println(s);
    Assert.assertNotNull(s);
  }

  /**
   * 鏍￠獙 645 鎶ユ枃 CS 鏄惁姝ｇ‘
   *
   * @param hex 瀹屾暣鎶ユ枃锛堝甫 68...16锛夛紝绌烘牸鎴栨棤绌烘牸鍧囧彲
   * @return true-鏍￠獙閫氳繃 false-澶辫触
   */
  public static boolean check645CS(String hex) {
    hex = hex.replaceAll("\\s+", ""); // 鍘荤┖鏍?    if (hex.length() < 4 || !hex.startsWith("68") || !hex.endsWith("16")) {
      return false; // 闀垮害鎴栧抚澶村熬闈炴硶
    }
    byte[] frame = hexStringToBytes(hex); // 杞瓧鑺傛暟缁?    int sum = 0;
    // 绱姞 [0, 鍊掓暟绗?瀛楄妭]
    int len = frame.length;
    for (int i = 0; i < frame.length - 2; i++) {
      sum += frame[i] & 0xFF;
      System.out.println(sum);
    }
    int csCalc = sum & 0xFF;
    int csRecv = frame[frame.length - 2] & 0xFF; // 鍊掓暟绗簩瀛楄妭鏄疌S
    return csCalc == csRecv;
  }

  /* ------ 宸ュ叿鏂规硶 ------ */
  private static byte[] hexStringToBytes(String hex) {
    int len = hex.length();
    byte[] out = new byte[len >> 1];
    for (int i = 0; i < len; i += 2) {
      out[i >> 1] = (byte) Integer.parseInt(hex.substring(i, i + 2), 16);
    }
    return out;
  }

  /**
   * 璁＄畻CS鏍￠獙浣嶏紙鍗忚1-9锛氬墠搴忔墍鏈夋暟鎹箣鍜屽256鍙栦綑锛?   *
   * @param hexStr 16杩涘埗瀛楃涓诧紙涓嶅惈缁撴潫绗?6锛?   * @return 2浣?6杩涘埗鏍￠獙浣嶏紙濡?A銆丗F锛?   */
  /**
   * 璁＄畻CS鏍￠獙浣嶏紙鍗忚1-9锛氬墠搴忔墍鏈夋暟鎹箣鍜屽256鍙栦綑锛?   *
   * @param hexStr 16杩涘埗瀛楃涓诧紙涓嶅惈缁撴潫绗?6锛屽彲鍚墠鍚?涓棿绌烘牸锛?   * @return 2浣?6杩涘埗鏍￠獙浣嶏紙濡?A銆丗F锛?   */
  public static String calcCS(String hexStr) {
    // 鏂板锛氬叏閲忓幓闄ゅ瓧绗︿覆涓墍鏈夌┖鏍硷紙鍓嶅悗銆佷腑闂寸殑绌烘牸鍧囨竻闄わ級
    String cleanHexStr = StrUtil.isEmpty(hexStr) ? "" : StrUtil.removeAll(hexStr, " ");

    // 1. 鍩虹鏍￠獙锛氬鐞嗗悗瀛楃涓蹭笉鑳戒负绌?    if (StrUtil.isEmpty(cleanHexStr)) {
      throw new IllegalArgumentException("CS璁＄畻杈撳叆瀛楃涓蹭笉鑳戒负绌猴紙鍚┖鏍兼椂宸茶嚜鍔ㄦ竻闄わ紝浠嶄负绌猴級");
    }

    // 2. 鍩虹鏍￠獙锛氬鐞嗗悗瀛楃涓查暱搴﹀繀椤讳负鍋舵暟锛?6杩涘埗姣?浣嶄唬琛?瀛楄妭锛?    if (cleanHexStr.length() % 2 != 0) {
      throw new IllegalArgumentException(
          StrUtil.format("CS璁＄畻杈撳叆瀛楃涓插鐞嗗悗闀垮害涓嶆槸鍋舵暟锛氬師杈撳叆={}锛屽鐞嗗悗={}", hexStr, cleanHexStr));
    }

    // 3. 鎸夊崗璁?-9璁＄畻锛氱疮鍔犳墍鏈夊瓧鑺傚€?    long sum = 0;
    for (int i = 0; i < cleanHexStr.length(); i += 2) {
      // 鎴彇姣?浣?6杩涘埗锛岃浆鎴?0杩涘埗鏁板€肩疮鍔?      String twoDigit = cleanHexStr.substring(i, i + 2);
      sum += Integer.parseInt(twoDigit, 16);
    }

    // 4. 鍙栦綆8浣嶏紙瀵?56鍙栦綑锛夛紝琛ュ墠瀵奸浂涓?浣?6杩涘埗锛堢鍚堝崗璁牸寮忚姹傦級
    return String.format("%02X", sum & 0xFF);
  }

  /**
   * 鏋勫缓甯уご锛堝崗璁?-3锛?8 + 鐢佃〃鍦板潃 + 68 + 鎺у埗鐮侊級
   *
   * @param meterNo 鐢佃〃琛ㄥ彿锛?2浣?6杩涘埗锛岀墿妯″瀷input蹇呬紶锛?   * @param controlCode 鎺у埗鐮侊紙濡侫0銆丄2锛屽崗璁?-10/1-107瀹氫箟锛?   * @return 甯уご16杩涘埗瀛楃涓诧紙濡?8250707EA8DDA68A0锛?   */
  public static String buildFrameHeader(String meterNo, String controlCode) {
    // 鏍￠獙鐢佃〃琛ㄥ彿鏍煎紡锛?2浣?6杩涘埗锛?    if (StrUtil.isEmpty(meterNo) || meterNo.length() != 12) {
      log.error("甯уご鏋勫缓澶辫触锛氱數琛ㄨ〃鍙凤紙meterNo锛夊繀椤讳负12浣?6杩涘埗锛屽綋鍓嶏細{}", meterNo);
      throw new IllegalArgumentException("鐢佃〃琛ㄥ彿鏍煎紡閿欒锛氬繀椤?2浣?6杩涘埗");
    }
    // 鏍￠獙鎺у埗鐮侊紙2浣?6杩涘埗锛?    if (StrUtil.isEmpty(controlCode) || controlCode.length() != 2) {
      log.error("甯уご鏋勫缓澶辫触锛氭帶鍒剁爜锛坈ontrolCode锛夊繀椤讳负2浣?6杩涘埗锛屽綋鍓嶏細{}", controlCode);
      throw new IllegalArgumentException("鎺у埗鐮佹牸寮忛敊璇細蹇呴』2浣?6杩涘埗");
    }
    // 鎷兼帴甯уご锛?8 + 鐢佃〃鍦板潃 + 68 + 鎺у埗鐮?    return StrUtil.format("68{}68{}", meterNo, controlCode);
  }

  /**
   * 鏁板€艰浆鍗忚鍙嶅啓16杩涘埗锛堝崗璁?-151锛歑X.XXXXXX鏍煎紡锛岄渶鍙嶅啓瀛楄妭锛?   *
   * @param value 鏁板€硷紙濡傝喘鐢甸噺10.0銆佺數鍘?40.0锛?   * @param digit 灏忔暟浣嶆暟锛?=鐢甸噺锛?=鐢靛帇锛?=鐢垫祦锛?=浣欓闃堝€硷級
   * @return 8浣嶅弽鍐?6杩涘埗瀛楃涓诧紙4瀛楄妭锛屽00002710鍙嶅啓鍚庝负10270000锛?   */
  public static String valueToReverseHex(double value, int digit) {
    if (digit < 0 || digit > 10) {
      throw new IllegalArgumentException("灏忔暟浣嶆暟锛坉igit锛夊繀椤诲湪0-10涔嬮棿锛? + digit);
    }
    // 璁＄畻鍊嶆暟锛堥伩鍏峂ath.pow绮惧害涓㈠け锛岀敤long绫诲瀷锛?    long multiplier = (long) Math.pow(10, digit);
    // 杞暣鏁帮紙淇濈暀鎸囧畾灏忔暟浣嶏紝鍥涜垗浜斿叆锛?    long intValue = Math.round(value * multiplier);
    // 杞?浣?6杩涘埗瀛楃涓诧紙涓嶈冻琛ュ墠瀵奸浂锛?    String hexStr = String.format("%08X", intValue);
    // 鍙嶅啓瀛楄妭锛堣皟鐢╮everseStr鏂规硶锛?    return reverseStr(hexStr);
  }

  /**
   * 澶у皬绔浆鎹紙姣?浣?6杩涘埗鍙嶈浆锛屽12345678鈫?8563412锛?   *
   * @param data 16杩涘埗瀛楃涓诧紙闀垮害闇€涓哄伓鏁帮級
   * @return 鍙嶈浆鍚庣殑16杩涘埗瀛楃涓?   */
  public static String reverseStr(String data) {
    if (StrUtil.isEmpty(data)) {
      return "";
    }
    if (data.length() % 2 != 0) {
      log.error("澶у皬绔浆鎹㈠け璐ワ細杈撳叆瀛楃涓查暱搴︿笉鏄伓鏁帮紝褰撳墠锛歿}", data);
      throw new IllegalArgumentException("澶у皬绔浆鎹㈣緭鍏ュ繀椤讳负鍋舵暟闀垮害鐨?6杩涘埗瀛楃涓?);
    }
    StringBuilder rData = new StringBuilder();
    int seq = data.length();
    // 浠庢湯灏惧紑濮嬶紝姣?浣嶆埅鍙栨嫾鎺?    while (seq > 0) {
      rData.append(data.substring(seq - 2, seq));
      seq -= 2;
    }
    return rData.toString();
  }

  /**
   * 鏁版嵁杞崲锛氬€掕浆+鍑?x33锛堥€傞厤A0鎺у埗鐮佹暟鎹锛屾帴鏀剁澶勭悊锛?   *
   * @param str 16杩涘埗瀛楃涓诧紙A0鎺у埗鐮佹暟鎹锛?   * @return 澶勭悊鍚庣殑16杩涘埗瀛楃涓诧紙鍙嶅啓+鍑?3鍚庯級
   */
  public static String transform(String str) {
    if (StrUtil.isEmpty(str)) {
      return "";
    }
    if (str.length() % 2 != 0) {
      log.error("鏁版嵁杞崲锛坱ransform锛夊け璐ワ細杈撳叆闀垮害涓嶆槸鍋舵暟锛屽綋鍓嶏細{}", str);
      throw new IllegalArgumentException("transform杈撳叆蹇呴』涓哄伓鏁伴暱搴︾殑16杩涘埗瀛楃涓?);
    }
    // 1. 鍏堝弽鍐欏瓧鑺?    String reversedStr = reverseStr(str);
    StringBuilder result = new StringBuilder();
    int i = 0;
    // 2. 姣?浣嶅鐞嗭細33鈫?0锛屽叾浠栧噺0x33锛堣ˉ鐮佸鐞嗭級
    while (i < reversedStr.length()) {
      String twoDigit = reversedStr.substring(i, i + 2);
      if ("33".equals(twoDigit)) {
        result.append("00");
      } else {
        int value = Integer.parseInt(twoDigit, 16) - 0x33;
        // 琛ョ爜澶勭悊锛氱‘淇濈粨鏋滀负姝ｏ紙灏忎簬0鍒欏姞256锛?        if (value < 0) {
          value += 256;
        }
        result.append(String.format("%02X", value));
      }
      i += 2;
    }
    return result.toString();
  }

  /**
   * 鏁版嵁杞崲锛氬姞0x33锛堥€傞厤A0/A2鎺у埗鐮佹暟鎹锛屽彂閫佺澶勭悊锛?   *
   * @param strData 16杩涘埗瀛楃涓诧紙鍘熷鏁版嵁娈碉級
   * @return 鍔?3鍚庣殑16杩涘埗瀛楃涓?   */
  public static String dataplus(String strData) {
    if (StrUtil.isEmpty(strData)) {
      return "";
    }
    if (strData.length() % 2 != 0) {
      log.error("鏁版嵁杞崲锛坉ataplus锛夊け璐ワ細杈撳叆闀垮害涓嶆槸鍋舵暟锛屽綋鍓嶏細{}", strData);
      throw new IllegalArgumentException("dataplus杈撳叆蹇呴』涓哄伓鏁伴暱搴︾殑16杩涘埗瀛楃涓?);
    }
    StringBuilder sData = new StringBuilder();
    int i = 0;
    // 姣?浣嶅姞0x33锛屼笌0xFF鎸変綅涓庣‘淇濅负瀛楄妭鑼冨洿
    while (i < strData.length()) {
      String twoDigit = strData.substring(i, i + 2);
      int pData = (Integer.parseInt(twoDigit, 16) + 0x33) & 0xFF;
      sData.append(String.format("%02X", pData));
      i += 2;
    }
    return sData.toString();
  }
}

