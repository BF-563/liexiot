package cn.universal.common.utils;

import cn.hutool.core.util.StrUtil;
import java.io.*;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.Validate;
import org.lionsoul.ip2region.xdb.Searcher;

/**
 * IP鍦板潃鍦扮悊浣嶇疆瑙ｆ瀽宸ュ叿绫伙紙鍩轰簬IP2Region澧炲己鐗堬級 浼樺寲鐐癸細瑙ｅ喅鏂囦欢鎹熷潖闂銆佸寮哄閿欐€с€佸畬鍠勭紦瀛樻満鍒? *
 * @author gitee.com/LiexIoT
 */
@Slf4j
public class LocationUtils {

  // IP2Region 鏁版嵁搴撴枃浠跺悕锛堝缓璁娇鐢ㄥ畼缃戞渶鏂扮増锛?  private static final String IP2REGION_FILE_NAME = "ip2region_v4.xdb";
  // 缂撳瓨榛樿杩囨湡鏃堕棿锛?灏忔椂锛?  private static final long CACHE_EXPIRE_MILLIS = TimeUnit.HOURS.toMillis(1);
  // 鏈€澶х紦瀛樻暟閲忥紙闃叉鍐呭瓨婧㈠嚭锛?  private static final int MAX_CACHE_SIZE = 10_000;

  // IP瑙ｆ瀽缁撴灉缂撳瓨锛坴alue涓烘暟缁勶細[鍦扮悊浣嶇疆, 杩囨湡鏃堕棿鎴砞锛?  private static final ConcurrentHashMap<String, Object[]> IP_LOCATION_CACHE =
      new ConcurrentHashMap<>();
  // IP2Region鎼滅储鍣紙volatile淇濊瘉澶氱嚎绋嬪彲瑙佹€э級
  private static volatile Searcher searcher;
  // 鍒濆鍖栭攣锛堥槻姝㈠苟鍙戝垵濮嬪寲瀵艰嚧鐨勮祫婧愮珵浜夛級
  private static final Object INIT_LOCK = new Object();

  static {
    // 绫诲姞杞芥椂鍒濆鍖栦竴娆?    initialize();
  }

  /** 鍒濆鍖朓P2Region锛堝甫鍙岄噸妫€鏌ラ攣锛岄伩鍏嶅苟鍙戦棶棰橈級 */
  private static void initialize() {
    // 宸插垵濮嬪寲鍒欑洿鎺ヨ繑鍥?    if (searcher != null) {
      return;
    }

    synchronized (INIT_LOCK) {
      if (searcher != null) {
        return;
      }

      log.info("寮€濮嬪垵濮嬪寲IP2Region锛屽姞杞芥暟鎹簱鏂囦欢: {}", IP2REGION_FILE_NAME);
      try {
        // 1. 灏濊瘯浠庤祫婧愭枃浠跺姞杞?        byte[] dbBuffer = loadDbFile();
        if (dbBuffer == null || dbBuffer.length == 0) {
          log.error("IP2Region鏁版嵁搴撴枃浠朵负绌烘垨涓嶅瓨鍦紝灏嗕娇鐢ㄧ畝鍗曡В鏋愭ā寮?);
          return;
        }

        // 2. 楠岃瘉鏂囦欢鏈夋晥鎬э紙绠€鍗曟牎楠岋細鏂囦欢澶у皬鑷冲皯1MB锛岄伩鍏嶆槑鏄炬崯鍧忥級
        if (dbBuffer.length < 1024 * 1024) {
          log.error("IP2Region鏁版嵁搴撴枃浠惰繃灏忥紙{} bytes锛夛紝鐤戜技鎹熷潖", dbBuffer.length);
          return;
        }

        // 3. 鍒濆鍖栨悳绱㈠櫒
        searcher = Searcher.newWithBuffer(dbBuffer);
        log.info("IP2Region鍒濆鍖栨垚鍔燂紝鏁版嵁搴撴枃浠跺ぇ灏? {} bytes", dbBuffer.length);

      } catch (Exception e) {
        log.error("IP2Region鍒濆鍖栧け璐ワ紝灏嗕娇鐢ㄧ畝鍗曡В鏋愭ā寮?, e);
        searcher = null;
      }
    }
  }

  /** 鍔犺浇IP2Region鏁版嵁搴撴枃浠讹紙鏀寔璧勬簮鏂囦欢鍜屽閮ㄨ矾寰勶級 */
  private static byte[] loadDbFile() throws IOException {
    // 浼樺厛浠庨」鐩祫婧愮洰褰曞姞杞?    try (InputStream is =
        LocationUtils.class.getClassLoader().getResourceAsStream(IP2REGION_FILE_NAME)) {
      if (is != null) {
        return readInputStreamToBytes(is);
      }
    }

    // 灏濊瘯浠庡閮ㄨ矾寰勫姞杞斤紙鏂逛究瀹瑰櫒閮ㄧ讲鏃舵寕杞芥枃浠讹級
    String externalPath = System.getProperty("ip2region.path", IP2REGION_FILE_NAME);
    if (Files.exists(Paths.get(externalPath))) {
      log.info("浠庡閮ㄨ矾寰勫姞杞絀P2Region鏁版嵁搴? {}", externalPath);
      return Files.readAllBytes(Paths.get(externalPath));
    }

    log.warn("鏈壘鍒癐P2Region鏁版嵁搴撴枃浠? {}锛堣祫婧愮洰褰曞拰澶栭儴璺緞鍧囦笉瀛樺湪锛?, IP2REGION_FILE_NAME);
    return null;
  }

  /** 鍒嗗潡璇诲彇杈撳叆娴侊紙閬垮厤澶ф枃浠朵竴娆℃€у姞杞藉鑷碠OM锛?*/
  private static byte[] readInputStreamToBytes(InputStream is) throws IOException {
    try (ByteArrayOutputStream os = new ByteArrayOutputStream();
        BufferedInputStream bis = new BufferedInputStream(is)) {

      byte[] buffer = new byte[8192];
      int len;
      while ((len = bis.read(buffer)) != -1) {
        os.write(buffer, 0, len);
      }
      return os.toByteArray();
    }
  }

  /**
   * 鏍规嵁IP鍦板潃鑾峰彇鍦扮悊浣嶇疆淇℃伅
   *
   * @param ip IP鍦板潃锛堝183.219.12.163锛?   * @return 鍦扮悊浣嶇疆锛堟牸寮忥細鍥藉 鐪佷唤 鍩庡競锛屽"涓浗 骞夸笢鐪?骞垮窞甯?锛?   */
  public static String getLocationByIp(String ip) {
    // 鏃犳晥IP鐩存帴杩斿洖
    if (isInvalidIp(ip)) {
      return "鏈煡";
    }

    // 妫€鏌ョ紦瀛橈紙杩囨湡鑷姩娓呯悊锛?    Object[] cacheValue = IP_LOCATION_CACHE.get(ip);
    if (cacheValue != null && cacheValue.length == 2) {
      String location = (String) cacheValue[0];
      long expireTime = (long) cacheValue[1];
      if (System.currentTimeMillis() < expireTime) {
        return location; // 缂撳瓨鏈繃鏈?      } else {
        IP_LOCATION_CACHE.remove(ip); // 缂撳瓨杩囨湡锛岀Щ闄?      }
    }

    // 灏濊瘯浣跨敤IP2Region鏌ヨ锛堝け璐ュ垯闄嶇骇锛?    String location;
    try {
      // 纭繚鍒濆鍖栧畬鎴愶紙鑻ヤ箣鍓嶅け璐ワ紝姝ゅ浼氶噸璇曪級
      initialize();
      location = searcher != null ? queryByIp2Region(ip) : queryBySimpleMode(ip);
    } catch (Exception e) {
      log.warn("IP[{}]瑙ｆ瀽澶辫触锛岃嚜鍔ㄩ檷绾у埌绠€鍗曟ā寮?, ip, e);
      location = queryBySimpleMode(ip);
    }

    // 缂撳瓨缁撴灉锛堟帶鍒剁紦瀛樺ぇ灏忥級
    if (IP_LOCATION_CACHE.size() < MAX_CACHE_SIZE) {
      IP_LOCATION_CACHE.put(
          ip, new Object[] {location, System.currentTimeMillis() + CACHE_EXPIRE_MILLIS});
    } else {
      log.debug("IP缂撳瓨宸茶揪鏈€澶у€?{})锛屾殏涓嶇紦瀛樻柊缁撴灉", MAX_CACHE_SIZE);
    }

    return location;
  }

  /** 浣跨敤IP2Region鏌ヨ鍦扮悊浣嶇疆 */
  private static String queryByIp2Region(String ip) {
    try {
      Validate.notNull(searcher, "IP2Region鏈垵濮嬪寲");

      String region = searcher.search(ip);
      if (StrUtil.isBlank(region)) {
        return "鏈煡";
      }

      // 瑙ｆ瀽鏍煎紡锛氬浗瀹秥鐪佷唤|鍩庡競|...锛堣繃婊ゆ棤鏁堝€?0"锛?      String[] parts = region.split("\\|");
      StringBuilder location = new StringBuilder();

      for (int i = 0; i < Math.min(3, parts.length); i++) { // 鍙彇鍓?娈碉紙鍥藉銆佺渷浠姐€佸煄甯傦級
        String part = parts[i].trim();
        if (StrUtil.isNotBlank(part) && !"0".equals(part)) {
          if (location.length() > 0) {
            location.append(" ");
          }
          location.append(part);
        }
      }

      return location.length() > 0 ? location.toString() : "鏈煡";

    } catch (Exception e) {
      // 鑻ュ嚭鐜版暟缁勮秺鐣岀瓑鏂囦欢鎹熷潖鐗瑰緛锛屼富鍔ㄨЕ鍙戦噸鏂板垵濮嬪寲
      if (e.getMessage() != null && e.getMessage().contains("arraycopy")) {
        log.error("IP2Region鏁版嵁搴撴枃浠跺彲鑳芥崯鍧忥紝灏嗗皾璇曢噸鏂板姞杞?, e);
        reset(); // 閲嶇疆鎼滅储鍣紝涓嬫鏌ヨ浼氶噸鏂板垵濮嬪寲
      }
      throw new RuntimeException("IP2Region鏌ヨ寮傚父", e);
    }
  }

  /** 绠€鍗曡В鏋愭ā寮忥紙闄嶇骇鏂规锛?*/
  private static String queryBySimpleMode(String ip) {
    if (isPrivateIp(ip)) {
      return "鍐呯綉IP";
    }
    if (isChineseIp(ip)) {
      return "涓浗";
    }
    return "鏈煡";
  }

  // -------------------- 杈呭姪鏂规硶 --------------------

  /** 鍒ゆ柇IP鏄惁鏃犳晥 */
  private static boolean isInvalidIp(String ip) {
    return StrUtil.isBlank(ip)
        || "unknown".equalsIgnoreCase(ip)
        || "127.0.0.1".equals(ip)
        || "localhost".equalsIgnoreCase(ip);
  }

  /** 鍒ゆ柇鏄惁涓虹鏈塈P锛堝唴缃戯級 */
  private static boolean isPrivateIp(String ip) {
    return ip.startsWith("192.168.")
        || ip.startsWith("10.")
        || ip.matches("^172\\.(1[6-9]|2[0-9]|3[0-1])\\.")
        || "127.0.0.1".equals(ip);
  }

  /** 鍒ゆ柇鏄惁涓轰腑鍥絀P锛堝熀浜嶪P娈电壒寰侊級 */
  private static boolean isChineseIp(String ip) {
    String[] prefixes = {
      "1.", "14.", "27.", "36.", "39.", "42.", "49.", "58.", "59.", "60.", "61.", "101.", "103.",
      "106.", "110.", "111.", "112.", "113.", "114.", "115.", "116.", "117.", "118.", "119.",
      "120.", "121.", "122.", "123.", "124.", "125.", "126.", "171.", "175.", "180.", "182.",
      "183.", "202.", "203.", "210.", "211.", "218.", "219.", "220.", "221.", "222.", "223."
    };
    for (String prefix : prefixes) {
      if (ip.startsWith(prefix)) {
        return true;
      }
    }
    return false;
  }

  // -------------------- 绠＄悊鏂规硶 --------------------

  /** 閲嶇疆IP2Region锛堝己鍒堕噸鏂板垵濮嬪寲锛?*/
  public static void reset() {
    synchronized (INIT_LOCK) {
      if (searcher != null) {
        try {
          searcher.close();
        } catch (IOException e) {
          log.warn("鍏抽棴IP2Region鎼滅储鍣ㄥけ璐?, e);
        }
        searcher = null;
      }
      log.info("IP2Region宸查噸缃紝涓嬫鏌ヨ灏嗛噸鏂板垵濮嬪寲");
    }
  }

  /** 娓呯悊杩囨湡缂撳瓨锛堝彲瀹氭椂璋冪敤锛?*/
  public static void cleanExpiredCache() {
    long now = System.currentTimeMillis();
    int removed = 0;
    for (Map.Entry<String, Object[]> entry : IP_LOCATION_CACHE.entrySet()) {
      if ((long) entry.getValue()[1] < now) {
        IP_LOCATION_CACHE.remove(entry.getKey());
        removed++;
      }
    }
    if (removed > 0) {
      log.debug("娓呯悊杩囨湡IP缂撳瓨锛屽叡绉婚櫎{}鏉¤褰?, removed);
    }
  }

  /** 妫€鏌P2Region鏄惁鍙敤 */
  public static boolean isAvailable() {
    return searcher != null;
  }

  /** 鑾峰彇褰撳墠缂撳瓨澶у皬 */
  public static int getCacheSize() {
    return IP_LOCATION_CACHE.size();
  }

  /** 鍏抽棴璧勬簮锛堢▼搴忛€€鍑烘椂璋冪敤锛?*/
  public static void shutdown() {
    reset();
    IP_LOCATION_CACHE.clear();
    log.info("IP2Region宸ュ叿宸插叧闂紝缂撳瓨宸叉竻鐞?);
  }
}

