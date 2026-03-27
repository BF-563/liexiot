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

package cn.universal.plugins.protocolapi.extend;

import cn.hutool.core.codec.Base64;
import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.convert.Convert;
import cn.hutool.core.date.DateTime;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.net.URLDecoder;
import cn.hutool.core.text.StrBuilder;
import cn.hutool.core.util.CharsetUtil;
import cn.hutool.core.util.HexUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.http.HttpUtil;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import cn.universal.common.constant.IoTConstant;
import cn.universal.core.engine.annotation.Comment;
import cn.universal.core.engine.annotation.Function;
import cn.universal.core.engine.functions.DateExtension;
import jakarta.annotation.Resource;
import java.io.UnsupportedEncodingException;
import java.net.URLEncoder;
import java.nio.charset.Charset;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Stream;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

/**
 * 灏佽瀹氫箟鐨勮剼鏈? *
 * @author gitee.com/LiexIoT
 * @version 1.0
 * @since 2023/5/23
 */
@Component
public class UnivFunctions implements IdeMagicFunction {

  private final String url = "http://apilocate.amap.com/position?";
  // 鍦板潃閫嗙紪鐮?  private static final String reUrl = "https://restapi.amap.com/v3/geocode/regeo?";
  private static final String key = "f404bbd3dc312d7c0e1ed4c4a1472f5f";
  private final String imei = "86";
  private static final double X_PI = 3.14159265358979324 * 3000.0 / 180.0;
  private static final double PI = 3.14159265358979324;

  private static final double a = 6378245.0;

  private static final double EE = 0.00669342162296594323;
  private AtomicLong currentSerialNumber = new AtomicLong(1L);
  @Resource private StringRedisTemplate stringRedisTemplate;

  @Function
  @Comment("鍩轰簬CSQ淇″彿寮哄害璇勪及")
  public String csq(@Comment(name = "csq", value = "淇″彿寮哄害鎸囩ず鍊?0-31)") Integer csq) {
    // 鍙傛暟鏈夋晥鎬ф牎楠?    if (csq == null || csq < 0 || csq > 31) {
      return "鍙傛暟寮傚父";
    }
    if (csq == 99) {
      return "淇￠亾鏃犳晥"; // 鐗规畩閿欒鐮佸鐞?    }
    // CSQ杞琑SSI锛堝弬鑰冪綉椤?涓瑿SQ涓嶳SSI鐨勬崲绠楀叧绯伙級
    double rssi = csq * 2 - 113; // 鍏紡锛歊SSI = CSQ*2 - 113

    // 淇″彿绛夌骇鍒掑垎锛堢患鍚堢綉椤?涓浗绉诲姩鏍囧噯涓庣綉椤?琛屼笟瀹炶返锛?    if (rssi > -65) {
      return "鏋佸ソ";
    }
    if (rssi > -75) {
      return "濂?;
    }
    if (rssi > -85) {
      return "涓?;
    }
    if (rssi > -95) {
      return "宸?;
    }
    return "鏋佸樊";
  }

  @Function
  @Comment("鍩轰簬RSRP鍜孲NR鐨勪俊鍙峰己搴﹁瘎浼?)
  public String rsrpSnr(
      @Comment(name = "rsrp", value = "鍙傝€冧俊鍙锋帴鏀跺姛鐜?dBm)") Double rsrp,
      @Comment(name = "snr", value = "淇″櫔姣?鍙兘涓?0鍊嶅€奸渶杞崲)") Double snr) {
    // 鍙傛暟鏈夋晥鎬ф牎楠岋紙缃戦〉6鏍囧噯鑼冨洿锛?    if (rsrp == null || snr == null) {
      return "鍙傛暟缂哄け";
    }
    if (rsrp > -40 || rsrp < -140) {
      return "RSRP瓒呴檺";
    }
    if (snr < 0) {
      return "SNR寮傚父";
    }
    // 澶勭悊SNR鏀惧ぇ鍊嶆暟锛堝妯″潡杩斿洖30琛ㄧず瀹為檯鍊?dB锛?    double realSnr = snr >= 100 ? snr / 10.0 : snr;
    // RSRP绛夌骇鍒ゆ柇锛堢綉椤?鏍囧噯锛?    String rsrpLevel = "鏋佸樊";
    if (rsrp > -85) {
      rsrpLevel = "鏋佸ソ";
    } else if (rsrp >= -95) {
      rsrpLevel = "濂?;
    } else if (rsrp >= -105) {
      rsrpLevel = "涓?;
    } else if (rsrp >= -115) {
      rsrpLevel = "宸?;
    }
    // SNR绛夌骇鍒ゆ柇锛堢綉椤?鏍囧噯锛?    String snrLevel = "鏋佸樊";
    if (realSnr > 25) {
      snrLevel = "鏋佸ソ";
    } else if (realSnr >= 16) {
      snrLevel = "濂?;
    } else if (realSnr >= 11) {
      snrLevel = "涓?;
    } else if (realSnr >= 3) {
      snrLevel = "宸?;
    }
    return Stream.of(rsrpLevel, snrLevel)
        .min(
            Comparator.comparingInt(
                level -> {
                  // 鎵嬪姩鏋勫缓绛夌骇浼樺厛绾ф槧灏勶紙缃戦〉1銆佺綉椤?瀹炵幇鎬濊矾锛?                  Map<String, Integer> priorityMap = new HashMap<>();
                  priorityMap.put("鏋佸ソ", 5);
                  priorityMap.put("濂?, 4);
                  priorityMap.put("涓?, 3);
                  priorityMap.put("宸?, 2);
                  priorityMap.put("鏋佸樊", 1);
                  return priorityMap.get(level);
                }))
        .orElse("鏈煡");
  }

  @Comment("鑾峰彇鎸囧畾key鐨勭紦瀛?)
  @Function
  public String redisOfValue(@Comment(name = "key", value = "鐩爣瀵硅薄") String key) {
    // 鍥哄畾鍓嶇紑 magicRedisSign:
    key = IoTConstant.MAGIC_REDIS_SIGN + key;
    String value = stringRedisTemplate.opsForValue().get(key);
    return value;
  }

  @Comment("璁剧疆鎸囧畾key鐨勭紦瀛?)
  @Function
  public Boolean redisOfValueSet(
      @Comment(name = "key", value = "鐩爣瀵硅薄") String key,
      @Comment(name = "value", value = "鐩爣瀵硅薄") String value) {
    // 鍥哄畾鍓嶇紑 magicRedisSign:
    key = IoTConstant.MAGIC_REDIS_SIGN + key;
    stringRedisTemplate.opsForValue().set(key, value, 5, TimeUnit.MINUTES);
    return true;
  }

  @Comment("鑾峰彇閫氱敤娴佹按鍙?)
  @Function
  public String randomSign() {
    long nextSerialNumber = currentSerialNumber.incrementAndGet();
    if (nextSerialNumber > 0xFFFFL) {
      currentSerialNumber.set(1L);
      nextSerialNumber = currentSerialNumber.incrementAndGet();
    }
    return String.valueOf(nextSerialNumber);
  }

  @Comment("base64瑙ｇ爜")
  @Function
  public String base64Decode(@Comment(name = "value", value = "鐩爣瀵硅薄") String payload) {
    return Base64.decodeStr(payload);
  }

  @Comment("base64缂栫爜")
  @Function
  public String base64Encode(@Comment(name = "value", value = "鐩爣瀵硅薄") String payload) {
    return Base64.encode(payload);
  }

  @Comment("鍒ゆ柇鏄惁鏄痡son瀛楃涓?)
  @Function
  public Boolean isJson(@Comment(name = "value", value = "鐩爣瀵硅薄") String payload) {
    try {
      return JSONUtil.isTypeJSON(payload);
    } catch (Exception e) {
      return false;
    }
  }

  @Comment("鍒ゆ柇鏄惁鏄痡son鏁扮粍")
  @Function
  public Boolean isJsonArray(@Comment(name = "value", value = "鐩爣瀵硅薄") String payload) {
    try {
      return JSONUtil.isTypeJSON(payload);
    } catch (Exception e) {
      return false;
    }
  }

  @Comment("杞琂SON瀵硅薄")
  @Function
  public Object toJson(@Comment(name = "value", value = "鐩爣瀵硅薄") Object payload) {
    if (payload == null) {
      return null;
    }
    // 宸叉槸JSON瀵硅薄鎴朚ap锛岀洿鎺ヨ繑鍥?    if (payload instanceof JSONObject || payload instanceof Map) {
      return payload;
    }
    // 瀛楃涓插垯灏濊瘯瑙ｆ瀽涓篔SON瀵硅薄
    if (payload instanceof String) {
      String s = (String) payload;
      if (JSONUtil.isTypeJSON(s)) {
        return JSONUtil.parseObj(s);
      }
    }
    return payload;
  }

  @Comment("瀛楃涓茶浆JSON鏁扮粍")
  @Function
  public Object toJsonArray(@Comment(name = "value", value = "鐩爣瀵硅薄") Object payload) {
    if (payload == null) {
      return null;
    }
    // 宸叉槸JSON鏁扮粍鎴朙ist锛岀洿鎺ヨ繑鍥?    if (payload instanceof cn.hutool.json.JSONArray || payload instanceof List) {
      return payload;
    }
    // 瀛楃涓插垯灏濊瘯瑙ｆ瀽涓篔SON鏁扮粍
    if (payload instanceof String) {
      String s = (String) payload;
      if (JSONUtil.isTypeJSONArray(s)) {
        return JSONUtil.parseArray(s);
      }
    }
    return payload;
  }

  @Comment("JSON杞瓧绗︿覆")
  @Function
  public String toJsonString(@Comment(name = "value", value = "鐩爣瀵硅薄") Object payload) {
    if (JSONUtil.isTypeJSON(payload + "")) {
      return JSONUtil.toJsonStr(payload);
    }
    return payload + "";
  }

  @Comment("JSON鏁扮粍杞瓧绗︿覆")
  @Function
  public String jsonArrayToStr(@Comment(name = "value", value = "鐩爣瀵硅薄") Object payload) {
    if (JSONUtil.isTypeJSONArray(payload + "")) {
      return JSONUtil.toJsonStr(payload);
    }
    return payload + "";
  }

  @Comment("base64杞?6杩涘埗")
  @Function
  public String base64ToHex(@Comment(name = "value", value = "鐩爣瀵硅薄") String payload) {
    return Convert.toHex(Base64.decode(payload));
  }

  @Comment("16杩涘埗杞琤ase64")
  @Function
  public String hexToBase64(@Comment(name = "value", value = "鐩爣瀵硅薄") String payload) {
    if (StrUtil.isBlank(payload)) {
      return "";
    }
    int len = payload.length();
    byte[] data = new byte[len / 2];
    for (int i = 0; i < len; i += 2) {
      data[i / 2] =
          (byte)
              ((Character.digit(payload.charAt(i), 16) << 4)
                  + Character.digit(payload.charAt(i + 1), 16));
    }
    return Base64.encode(data);
  }

  @Comment("鍒ゆ柇瀛楃涓蹭负绌?)
  @Function
  public boolean isEmpty(@Comment(name = "value", value = "鐩爣瀵硅薄") String value) {
    return StrUtil.isEmpty(value);
  }

  @Function
  @Comment("鏃ユ湡鏍煎紡鍖?)
  public String date_format(
      @Comment(name = "target", value = "鐩爣鏃ユ湡") String dateStr,
      @Comment(name = "pattern", value = "鏍煎紡") String pattern) {
    return dateStr == null ? null : DateExtension.format(DateUtil.parse(dateStr), pattern);
  }

  @Function
  @Comment("鏃堕棿鎴宠浆鏃ユ湡")
  public DateTime timestampToDate(@Comment(name = "target", value = "鏃堕棿鎴?) String dateStr) {
    return dateStr == null ? null : DateUtil.date(Long.parseLong(dateStr));
  }

  @Function
  @Comment("瀛楃涓插弽杞?)
  public String reverse(@Comment(name = "target", value = "鍙傛暟") String str) {
    return StrUtil.reverse(str);
  }

  @Function
  @Comment("瀛楃涓茶浆Ascii")
  public String stringToAscii(@Comment(name = "target", value = "瀛楃涓?) String value) {
    StringBuffer sbu = new StringBuffer();
    char[] chars = value.toCharArray();
    for (int i = 0; i < chars.length; i++) {
      if (i != chars.length - 1) {
        sbu.append((int) chars[i]).append(",");
      } else {
        sbu.append((int) chars[i]);
      }
    }
    return sbu.toString();
  }

  @Function
  @Comment("Ascii杞瓧绗︿覆")
  public String asciiToString(@Comment(name = "target", value = "瀛楃涓?) String value) {
    StringBuffer sbu = new StringBuffer();
    String[] chars = value.split(",");
    for (int i = 0; i < chars.length; i++) {
      sbu.append((char) Integer.parseInt(chars[i]));
    }
    return sbu.toString();
  }

  @Function
  @Comment("Ascii杞瓧绗︿覆")
  public String convertAsciiToStr(@Comment(name = "target", value = "瀛楃涓?) String value) {
    byte[] bytes = new byte[value.length() / 2];
    for (int i = 0; i < bytes.length; i++) {
      int index = i * 2;
      int j = Integer.parseInt(value.substring(index, index + 2), 16);
      bytes[i] = (byte) j;
    }
    String str = new String(bytes);
    return str;
  }

  @Function
  @Comment("瀛楃涓茶浆utf-8")
  public String stringToUTF8(@Comment(name = "target", value = "瀛楃涓?) String str)
      throws UnsupportedEncodingException {
    if (StrUtil.isEmpty(str)) {
      return str;
    }
    return URLEncoder.encode(str, "UTF-8");
  }

  @Function
  @Comment("URL瑙ｇ爜")
  public String urlDecode(@Comment(name = "target", value = "瀛楃涓?) String str) {
    if (StrUtil.isEmpty(str)) {
      return str;
    }
    return URLDecoder.decode(str, CharsetUtil.CHARSET_UTF_8);
  }

  @Function
  @Comment("wifi鏌ヨ鍧愭爣")
  public String locateByWifi(@Comment(name = "target", value = "瀛楃涓插垪琛?) List<String> wifis) {
    // 楂樺痉鍧愭爣鏌ヨ
    String queryUrl =
        url
            + "accesstype=1&imei="
            + imei
            + "&macs="
            + String.join("|", wifis)
            + "&output=json&key="
            + key;
    JSONObject obj = new JSONObject();
    String lng = "";
    String lat = "";
    try {
      if (CollectionUtil.isNotEmpty(wifis)) {
        String result = JSONUtil.parseObj(HttpUtil.get(queryUrl, 5000)).getStr("result");
        if (StrUtil.isNotEmpty(result)) {
          JSONObject jsonObject = JSONUtil.parseObj(result);
          String[] finalLocation = jsonObject.getStr("location").split(",");
          lng = finalLocation[0];
          lat = finalLocation[1];
          obj.set("location", jsonObject.getStr("desc"));
        }
      }
    } catch (Exception e) {
      e.printStackTrace();
    } finally {
      obj.set("lng", lng);
      obj.set("lat", lat);
    }
    return JSONUtil.toJsonStr(obj);
  }

  @Function
  @Comment("鍩虹珯鏌ヨ鍧愭爣")
  public String locateByLbs(
      @Comment(name = "target", value = "鏄惁鏄疌DMA鍗?) Boolean isCDMA,
      @Comment(name = "target", value = "瀛楃涓插垪琛?) List<String> lbs) {
    JSONObject obj = new JSONObject();
    String lng = "";
    String lat = "";
    if (CollectionUtil.isEmpty(lbs)) {
      return JSONUtil.toJsonStr(obj);
    }
    // 460,00,22572,11037,-60|460,00,22572,21845,-70|460,00,22572,21037,-70
    String bts = lbs.get(0);
    lbs.remove(0);
    String nearbts = String.join("|", lbs);
    // 楂樺痉鍧愭爣鏌ヨ
    String queryUrl =
        url
            + "accesstype=0&imei="
            + imei
            + "&cdma="
            + (isCDMA ? "1" : "0")
            + "&bts="
            + bts
            + "&nearbts="
            + nearbts
            + "&output=json&key="
            + key;
    try {
      String result = JSONUtil.parseObj(HttpUtil.get(queryUrl, 5000)).getStr("result");
      if (StrUtil.isNotEmpty(result)) {
        JSONObject jsonObject = JSONUtil.parseObj(result);
        String[] finalLocation = jsonObject.getStr("location").split(",");
        lng = finalLocation[0];
        lat = finalLocation[1];
        obj.set("location", jsonObject.getStr("desc"));
      }

    } catch (Exception e) {
      e.printStackTrace();
    } finally {
      obj.set("lng", lng);
      obj.set("lat", lat);
    }
    return JSONUtil.toJsonStr(obj);
  }

  // 鍏ュ弬缁忓害鍦ㄥ墠绾害鍦ㄥ悗锛岄€楀彿鍒嗛殧
  @Function
  @Comment("鍧愭爣杞湴鍧€")
  public static String coordinateToAddr(
      @Comment(name = "target", value = "瀛楃涓?) String coordinate) {
    JSONObject obj = new JSONObject();
    // 楂樺痉鍧愭爣鏌ヨ
    String queryUrl =
        reUrl + "location=" + coordinate + "&extensions=service&radius=100&output=json&key=" + key;
    try {
      String result = JSONUtil.parseObj(HttpUtil.get(queryUrl, 5000)).getStr("regeocode");
      if (StrUtil.isNotEmpty(result)) {
        JSONObject jsonObject = JSONUtil.parseObj(result);
        String address = jsonObject.getStr("formatted_address");
        return address;
      }
    } catch (Exception e) {
      e.printStackTrace();
    }
    return null;
  }

  /***
   * CRC姣忎釜瀛楄妭寮傛垨
   * @param str
   * @return
   */
  @Function
  @Comment("CRC姣忎釜瀛楄妭寮傛垨")
  public String checkCRCTwoDigit(@Comment(name = "target", value = "瀛楃涓?) String str) {
    if (str == null || str.length() % 2 != 0) {
      return null;
    }
    Integer result = Integer.parseInt(str.substring(0, 2), 16);
    for (int i = 2; i < str.length() - 1; i += 2) {
      Integer c1 = Integer.parseInt(str.substring(i, i + 2), 16);
      result = (result ^ c1);
    }
    return Integer.toHexString(result);
  }

  @Function
  @Comment("瀛楃涓茶浆unicode")
  public static String stringToUnicode(@Comment(name = "target", value = "瀛楃涓?) String str) {
    if (StrUtil.isEmpty(str)) {
      return str;
    }
    final int len = str.length();
    final StrBuilder unicode = StrBuilder.create(str.length() * 6);
    char c;
    for (int i = 0; i < len; i++) {
      c = str.charAt(i);
      unicode.append(HexUtil.toUnicodeHex(c)); // 褰㈠ \ue696锛屽垰濂藉崰6涓瓧绗?    }
    return unicode.toString();
  }

  @Function
  @Comment("鍗佸叚杩涘埗杞珿B2312缂栫爜姹夊瓧")
  public String hexToGB2312(@Comment(name = "target", value = "瀛楃涓?) String hexStr) {
    if (StrUtil.isBlank(hexStr)) {
      return hexStr;
    }
    byte[] a = HexUtil.decodeHex(hexStr);
    return new String(a, Charset.forName("GB2312")).trim();
  }

  @Function
  @Comment("GB2312缂栫爜姹夊瓧杞崄鍏繘鍒?)
  public String gb2312ToHex(@Comment(name = "target", value = "瀛楃涓?) String str)
      throws UnsupportedEncodingException {
    if (StrUtil.isEmpty(str)) {
      return str;
    }
    return URLEncoder.encode(str, "GB2312").replaceAll("%", "");
  }

  /***
   * CRC鏍￠獙
   * @param crc
   * @return
   */
  @Function
  @Comment("CRC鏍￠獙")
  public String checkCRC(@Comment(name = "target", value = "瀛楃涓?) String crc) {
    if (crc.length() % 2 != 0) {
      return null;
    }
    int sum = 0;
    for (int i = 0; i < crc.length(); i += 2) {
      sum += Integer.parseInt(crc.substring(i, i + 2), 16);
    }
    String var = String.format("%02X", sum & 0xFF);
    return var;
  }

  /***
   * CRC-CCITT(0xFFFF) 鏍￠獙
   */
  @Function
  @Comment("CRC-CCITT(0xFFFF) 鏍￠獙")
  public static String checkCRCCCITT(@Comment(name = "target", value = "瀛楃涓?) String crc) {
    if (StrUtil.isBlank(crc)) {
      return null;
    }
    byte[] test = HexUtil.decodeHex(crc);
    int v = getCRC(test);
    return String.format("%04X", v & 0xFFFF);
  }

  /** 瀛楃涓叉瘡涓や綅鍊掕浆 */
  @Function
  @Comment("瀛楃涓叉瘡涓や綅鍊掕浆")
  public String reverseTwoDigit(@Comment(name = "target", value = "瀛楃涓?) String str) {
    String newInput = str.replaceAll("(.{2})", "$1,");
    List<String> inputList = Arrays.asList(newInput.split(","));
    Collections.reverse(inputList);
    return String.join("", inputList);
  }

  /** int寮鸿浆float */
  @Function
  @Comment("int寮鸿浆float")
  public Float intToFloat(@Comment(name = "target", value = "瀛楃涓?) Integer number) {
    if (number == null) {
      return null;
    }
    return Float.intBitsToFloat(number);
  }

  /** long寮鸿浆double */
  @Function
  @Comment("long寮鸿浆double")
  public Double longToDouble(@Comment(name = "target", value = "瀛楃涓?) Long number) {
    if (number == null) {
      return null;
    }
    return Double.longBitsToDouble(number);
  }

  /** 鍦扮悆鍧愭爣绯昏浆鐏槦鍧愭爣绯?*/
  @Function
  @Comment("鍦扮悆鍧愭爣绯昏浆鐏槦鍧愭爣绯?)
  public String wgs84ToGcj02(@Comment(name = "target", value = "瀛楃涓?) String coordinate) {
    JSONObject obj = new JSONObject();
    String lng = "";
    String lat = "";
    if (coordinate == null || !coordinate.contains(",")) {
      return JSONUtil.toJsonStr(obj);
    }
    double wgLon = Double.parseDouble(coordinate.split(",")[0]);
    double wgLat = Double.parseDouble(coordinate.split(",")[1]);
    double[] c = transform(wgLon, wgLat);
    obj.set("lng", String.format("%.6f", c[0]));
    obj.set("lat", String.format("%.6f", c[1]));

    return JSONUtil.toJsonStr(obj);
  }

  /** 鐏槦鍧愭爣绯昏浆鍦扮悆鍧愭爣绯?*/
  @Function
  @Comment("鐏槦鍧愭爣绯昏浆鍦扮悆鍧愭爣绯?)
  public String gcj02ToWgs84(@Comment(name = "target", value = "瀛楃涓?) String coordinate) {
    JSONObject obj = new JSONObject();
    if (coordinate == null || !coordinate.contains(",")) {
      return JSONUtil.toJsonStr(obj);
    }
    double wgLon = Double.parseDouble(coordinate.split(",")[0]);
    double wgLat = Double.parseDouble(coordinate.split(",")[1]);
    Map<String, Double> map = delta(wgLat, wgLon);
    double lat = map.get("lat");
    double lon = map.get("lon");
    obj.set("lng", String.format("%.6f", wgLon - lon));
    obj.set("lat", String.format("%.6f", wgLat - lat));
    return JSONUtil.toJsonStr(obj);
  }

  /** 杞﹁締 鍗佸叚杩涘埗杞腑鏂噂bk 鍐呴儴bytebuf涓浆 */
  @Function
  @Comment("杞﹁締 鍗佸叚杩涘埗杞腑鏂噂bk  鍐呴儴bytebuf涓浆")
  public String hexToGBK(@Comment(name = "target", value = "瀛楃涓?) String str) {
    if (StrUtil.isBlank(str)) {
      return null;
    }
    byte[] a = HexUtil.decodeHex(str);
    return new String(a, Charset.forName("gbk")).trim();
  }

  /** 杞﹁締 涓枃gbk杞崄鍏繘鍒?鍐呴儴bytebuf涓浆 */
  @Function
  @Comment("杞﹁締 涓枃gbk杞崄鍏繘鍒? 鍐呴儴bytebuf涓浆")
  public String GBKToHex(@Comment(name = "target", value = "瀛楃涓?) String str) {
    if (StrUtil.isBlank(str)) {
      return null;
    }
    byte[] bytes = str.getBytes(Charset.forName("GBK"));
    return HexUtil.encodeHexStr(bytes);
  }

  public static double[] transform(double wgLon, double wgLat) {
    double[] result = new double[2];

    if (outOfChina(wgLon, wgLat)) {
      result[0] = wgLon;
      result[1] = wgLat;
      return result;
    }
    double dLat = transformLat(wgLon - 105.0, wgLat - 35.0);
    double dLon = transformLon(wgLon - 105.0, wgLat - 35.0);
    double radLat = wgLat / 180.0 * PI;
    double magic = Math.sin(radLat);
    magic = 1 - EE * magic * magic;
    double sqrtMagic = Math.sqrt(magic);
    dLat = (dLat * 180.0) / ((a * (1 - EE)) / (magic * sqrtMagic) * PI);
    dLon = (dLon * 180.0) / (a / sqrtMagic * Math.cos(radLat) * PI);
    result[0] = wgLon + dLon;
    result[1] = wgLat + dLat;
    return result;
  }

  private static double transformLon(double x, double y) {
    double ret = 300.0 + x + 2.0 * y + 0.1 * x * x + 0.1 * x * y + 0.1 * Math.sqrt(Math.abs(x));
    ret += (20.0 * Math.sin(6.0 * x * PI) + 20.0 * Math.sin(2.0 * x * PI)) * 2.0 / 3.0;
    ret += (20.0 * Math.sin(x * PI) + 40.0 * Math.sin(x / 3.0 * PI)) * 2.0 / 3.0;
    ret += (150.0 * Math.sin(x / 12.0 * PI) + 300.0 * Math.sin(x / 30.0 * PI)) * 2.0 / 3.0;
    return ret;
  }

  private static double transformLat(double x, double y) {
    double ret =
        -100.0 + 2.0 * x + 3.0 * y + 0.2 * y * y + 0.1 * x * y + 0.2 * Math.sqrt(Math.abs(x));
    ret += (20.0 * Math.sin(6.0 * x * PI) + 20.0 * Math.sin(2.0 * x * PI)) * 2.0 / 3.0;
    ret += (20.0 * Math.sin(y * PI) + 40.0 * Math.sin(y / 3.0 * PI)) * 2.0 / 3.0;
    ret += (160.0 * Math.sin(y / 12.0 * PI) + 320 * Math.sin(y * PI / 30.0)) * 2.0 / 3.0;
    return ret;
  }

  private static Map delta(double lat, double lon) {
    double dLat = transformLat(lon - 105.0, lat - 35.0);
    double dLon = transformLon(lon - 105.0, lat - 35.0);
    double radLat = lat / 180.0 * PI;
    double magic = Math.sin(radLat);
    magic = 1 - EE * magic * magic;
    double sqrtMagic = Math.sqrt(magic);
    dLat = (dLat * 180.0) / ((a * (1 - EE)) / (magic * sqrtMagic) * PI);
    dLon = (dLon * 180.0) / (a / sqrtMagic * Math.cos(radLat) * PI);

    Map<String, Double> map = new HashMap<>();
    map.put("lat", dLat);
    map.put("lon", dLon);
    return map;
  }

  private static boolean outOfChina(double lon, double lat) {
    if ((lon < 72.004 || lon > 137.8347) && (lat < 0.8293 || lat > 55.8271)) {
      return true;
    } else {
      return false;
    }
  }

  public static int getCRC(byte[] bytes) {
    int crc = 0xFFFF;
    int polynomial = 0x1021;
    for (byte b : bytes) {
      for (int i = 0; i < 8; i++) {
        boolean bit = ((b >> (7 - i) & 1) == 1);
        boolean c15 = ((crc >> 15 & 1) == 1);
        crc <<= 1;
        if (c15 ^ bit) {
          crc ^= polynomial;
        }
      }
    }
    crc &= 0xFFFF;
    return crc;
  }

  // =====================
  // CRC 宸ュ叿锛氬懡鍚嶇粺涓€浠?crc_ 鍓嶇紑
  // =====================

  @Function
  @Comment("CRC-CS鏍￠獙鍊硷紙閫愬瓧鑺傛眰鍜屼綆8浣嶏紝涓や綅澶у啓HEX锛?)
  public String crc_cs(@Comment(name = "target", value = "鍗佸叚杩涘埗瀛楃涓?) String hex) {
    return checkCRC(hex);
  }

  @Function
  @Comment("CRC-CS鏍￠獙楠岃瘉锛堝拷鐣ュぇ灏忓啓锛?)
  public Boolean crc_csVerify(
      @Comment(name = "data", value = "鍗佸叚杩涘埗瀛楃涓?) String hex,
      @Comment(name = "cs", value = "鏈熸湜CS锛屼袱浣岺EX") String expectedCs) {
    if (StrUtil.isBlank(hex) || StrUtil.isBlank(expectedCs)) {
      return false;
    }
    String calc = checkCRC(hex);
    return StrUtil.equalsIgnoreCase(calc, expectedCs);
  }

  @Function
  @Comment("CRC-CCITT(0xFFFF) 鏍￠獙鍊硷紙鍥涗綅澶у啓HEX锛?)
  public String crc_ccitt16(@Comment(name = "target", value = "鍗佸叚杩涘埗瀛楃涓?) String hex) {
    return checkCRCCCITT(hex);
  }

  @Function
  @Comment("CRC-CCITT(0xFFFF) 鏍￠獙楠岃瘉锛堝拷鐣ュぇ灏忓啓锛?)
  public Boolean crc_ccitt16Verify(
      @Comment(name = "data", value = "鍗佸叚杩涘埗瀛楃涓?) String hex,
      @Comment(name = "crc", value = "鏈熸湜CRC锛屽洓浣岺EX") String expectedCrc) {
    if (StrUtil.isBlank(hex) || StrUtil.isBlank(expectedCrc)) {
      return false;
    }
    String calc = checkCRCCCITT(hex);
    return StrUtil.equalsIgnoreCase(calc, expectedCrc);
  }
}

