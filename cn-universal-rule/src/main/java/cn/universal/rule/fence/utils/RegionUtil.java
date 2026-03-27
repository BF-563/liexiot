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

package cn.universal.rule.fence.utils;

import java.awt.geom.Point2D;
import java.awt.geom.Point2D.Double;
import java.util.ArrayList;
import java.util.List;

/**
 * todo @Author gitee.com/LiexIoT
 *
 * @since 2023/8/8 9:56
 */
public class RegionUtil {

  private static double EARTH_RADIUS = 6378137;

  // private static double EARTH_SEA = 1.852;娴烽噷

  private static double rad(double d) {
    return d * Math.PI / 180.0;
  }

  /**
   * 鍒ゆ柇鏄惁鍦ㄥ杈瑰舰鍖哄煙鍐?   *
   * @param pointLon 瑕佸垽鏂殑鐐圭殑妯潗鏍?缁忓害
   * @param pointLat 瑕佸垽鏂殑鐐圭殑绾靛潗鏍?缁村害
   * @param lon 鍖哄煙鍚勯《鐐圭殑妯潗鏍囨暟缁?   * @param lat 鍖哄煙鍚勯《鐐圭殑绾靛潗鏍囨暟缁?   * @return
   */
  public static boolean isInPolygon(double pointLon, double pointLat, double[] lon, double[] lat) {
    // 灏嗚鍒ゆ柇鐨勬í绾靛潗鏍囩粍鎴愪竴涓偣
    Point2D.Double point = new Point2D.Double(pointLon, pointLat);
    // 灏嗗尯鍩熷悇椤剁偣鐨勬í绾靛潗鏍囨斁鍒颁竴涓偣闆嗗悎閲岄潰
    List<Point2D.Double> pointList = new ArrayList<Double>();
    double x = 0.0, y = 0.0;
    for (int i = 0; i < lon.length; i++) {
      x = lon[i];
      y = lat[i];
      Point2D.Double polygonPoint = new Point2D.Double(x, y);
      pointList.add(polygonPoint);
    }
    return check(point, pointList);
  }

  /**
   * @param point 瑕佸垽鏂殑鐐圭殑妯旱鍧愭爣
   * @param polygon 缁勬垚鐨勯《鐐瑰潗鏍囬泦鍚?   * @return
   */
  private static boolean check(Point2D.Double point, List<Point2D.Double> polygon) {
    java.awt.geom.GeneralPath peneralPath = new java.awt.geom.GeneralPath();

    Point2D.Double first = polygon.get(0);
    // 閫氳繃绉诲姩鍒版寚瀹氬潗鏍囷紙浠ュ弻绮惧害鎸囧畾锛夛紝灏嗕竴涓偣娣诲姞鍒拌矾寰勪腑
    peneralPath.moveTo(first.x, first.y);
    polygon.remove(0);
    for (Point2D.Double d : polygon) {
      // 閫氳繃缁樺埗涓€鏉′粠褰撳墠鍧愭爣鍒版柊鎸囧畾鍧愭爣锛堜互鍙岀簿搴︽寚瀹氾級鐨勭洿绾匡紝灏嗕竴涓偣娣诲姞鍒拌矾寰勪腑銆?      peneralPath.lineTo(d.x, d.y);
    }
    // 灏嗗嚑浣曞杈瑰舰灏侀棴
    peneralPath.lineTo(first.x, first.y);
    peneralPath.closePath();
    // 娴嬭瘯鎸囧畾鐨?Point2D 鏄惁鍦?Shape 鐨勮竟鐣屽唴銆?    return peneralPath.contains(point);
  }

  /**
   * 閫氳繃缁忕含搴﹁幏鍙栬窛绂?鍗曚綅锛氱背)
   *
   * @param lat1 绾害1
   * @param lng1 缁忓害1
   * @param lat2 绾害2
   * @param lng2 缁忓害2
   * @return 璺濈
   */
  public static double getDistance(double lat1, double lng1, double lat2, double lng2) {
    double radLat1 = rad(lat1);
    double radLat2 = rad(lat2);
    double a = radLat1 - radLat2;
    double b = rad(lng1) - rad(lng2);
    double s =
        2
            * Math.asin(
                Math.sqrt(
                    Math.pow(Math.sin(a / 2), 2)
                        + Math.cos(radLat1) * Math.cos(radLat2) * Math.pow(Math.sin(b / 2), 2)));
    s = s * EARTH_RADIUS;
    s = Math.round(s * 10000d) / 10000d;
    // double len=s/EARTH_SEA;
    // s = s / 1000;
    return s;
  }

  /**
   * @param lng1 缁忓害
   * @param lng2 缁忓害
   * @param lat1 绾害
   * @param lat2 绾害
   * @param radius 鍒ゆ柇涓€涓偣鏄惁鍦ㄥ渾褰㈠尯鍩熷唴,姣旇緝鍧愭爣鐐逛笌鍦嗗績鐨勮窛绂绘槸鍚﹀皬浜庡崐寰?   */
  public static boolean isInCircle(
      double lng1, double lat1, double lng2, double lat2, double radius) {
    double distance = getDistance(lat1, lng1, lat2, lng2);
    if (distance > radius) {
      return false;
    } else {
      return true;
    }
  }
}

