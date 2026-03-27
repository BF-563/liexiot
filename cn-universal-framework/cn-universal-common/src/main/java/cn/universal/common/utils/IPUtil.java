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

package cn.universal.common.utils;

import java.util.Set;

public class IPUtil {

  /**
   * 鏍规嵁IP,鍙婂彲鐢↖p鍒楄〃鏉ュ垽鏂璱p鏄惁鍖呭惈鍦ㄧ櫧鍚嶅崟涔嬩腑
   *
   * @param ip
   * @param ipList
   * @return
   */
  public static boolean checkIPWhitelist(String ip, Set<String> ipList) {
    if (ipList.isEmpty() || ipList.contains(ip)) {
      return true;
    }
    for (String allow : ipList) {
      if (allow.indexOf("-") > -1) { // 澶勭悊 绫讳技 192.168.0.0-192.168.2.1
        String[] tempAllow = allow.split("-");
        String[] from = tempAllow[0].split("\\.");
        String[] end = tempAllow[1].split("\\.");
        String[] tag = ip.split("\\.");
        boolean check = true;
        for (int i = 0; i < 4; i++) { // 瀵笽P浠庡乏鍒板彸杩涜閫愭鍖归厤
          int s = Integer.valueOf(from[i]);
          int t = Integer.valueOf(tag[i]);
          int e = Integer.valueOf(end[i]);
          if (!(s <= t && t <= e)) {
            check = false;
            break;
          }
        }
        if (check) {
          return true;
        }
      } else if (allow.contains("/")) { // 澶勭悊 缃戞 xxx.xxx.xxx./24
        int splitIndex = allow.indexOf("/");
        // 鍙栧嚭瀛愮綉娈?        String ipSegment = allow.substring(0, splitIndex); // 192.168.3.0
        // 瀛愮綉鏁?        String netmask = allow.substring(splitIndex + 1); // 24
        // ip 杞簩杩涘埗
        long ipLong = ipToLong(ip);
        // 瀛愮綉浜岃繘鍒?        long maskLong = (2L << 32 - 1) - (2L << Integer.valueOf(32 - Integer.valueOf(netmask)) - 1);
        // ip涓庡拰瀛愮綉鐩镐笌 寰楀埌 缃戠粶鍦板潃
        String calcSegment = longToIP(ipLong & maskLong);
        // 濡傛灉璁＄畻寰楀嚭缃戠粶鍦板潃鍜屽簱涓綉缁滃湴鍧€鐩稿悓 鍒欏悎娉?        if (ipSegment.equals(calcSegment)) {
          return true;
        }
      }
    }
    return false;
  }

  private static long ipToLong(String strIP) {
    long[] ip = new long[4];
    // 鍏堟壘鍒癐P鍦板潃瀛楃涓蹭腑.鐨勪綅缃?    int position1 = strIP.indexOf(".");
    int position2 = strIP.indexOf(".", position1 + 1);
    int position3 = strIP.indexOf(".", position2 + 1);
    // 灏嗘瘡涓?涔嬮棿鐨勫瓧绗︿覆杞崲鎴愭暣鍨?    ip[0] = Long.parseLong(strIP.substring(0, position1));
    ip[1] = Long.parseLong(strIP.substring(position1 + 1, position2));
    ip[2] = Long.parseLong(strIP.substring(position2 + 1, position3));
    ip[3] = Long.parseLong(strIP.substring(position3 + 1));
    return (ip[0] << 24) + (ip[1] << 16) + (ip[2] << 8) + ip[3];
  }

  // 灏?0杩涘埗鏁存暟褰㈠紡杞崲鎴?27.0.0.1褰㈠紡鐨処P鍦板潃
  private static String longToIP(long longIP) {
    StringBuilder sb = new StringBuilder("");
    // 鐩存帴鍙崇Щ24浣?    sb.append(String.valueOf(longIP >>> 24));
    sb.append(".");
    // 灏嗛珮8浣嶇疆0锛岀劧鍚庡彸绉?6浣?    sb.append(String.valueOf((longIP & 0x00FFFFFF) >>> 16));
    sb.append(".");
    sb.append(String.valueOf((longIP & 0x0000FFFF) >>> 8));
    sb.append(".");
    sb.append(String.valueOf(longIP & 0x000000FF));
    return sb.toString();
  }
}

