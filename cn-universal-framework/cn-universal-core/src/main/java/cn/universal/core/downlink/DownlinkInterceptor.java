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

package cn.universal.core.downlink;

/**
 * 涓嬭鎷︽埅鍣ㄦ帴鍙? * 鎵€鏈変笅琛屾嫤鎴櫒閮介渶瑕佸疄鐜版鎺ュ彛
 *
 * @version 1.0
 * @since 2025/10/24
 */
public interface DownlinkInterceptor {

  /**
   * 鎷︽埅鍣ㄥ悕绉帮紙鐢ㄤ簬鏃ュ織鍜岃皟璇曪級
   *
   * @return 鎷︽埅鍣ㄥ悕绉?   */
  String getName();

  /**
   * 鎵ц椤哄簭锛堟暟瀛楄秺灏忚秺鍏堟墽琛岋級
   * 寤鸿锛?   * - 0-100: 绯荤粺绾ф嫤鎴櫒锛堥壌鏉冦€侀檺娴佺瓑锛?   * - 100-500: 涓氬姟绾ф嫤鎴櫒锛堟暟鎹鐞嗐€佺紪瑙ｇ爜绛夛級
   * - 500-1000: 杈呭姪绾ф嫤鎴櫒锛堟棩蹇椼€佺洃鎺х瓑锛?   *
   * @return 鎵ц椤哄簭
   */
  int getOrder();

  /**
   * 鏄惁鍚敤姝ゆ嫤鎴櫒
   * 鍙€氳繃閰嶇疆鍔ㄦ€佹帶鍒舵嫤鎴櫒鐨勫惎鐢ㄧ姸鎬?   *
   * @return true-鍚敤锛宖alse-绂佺敤
   */
  default boolean isEnabled() {
    return true;
  }

  /**
   * 鎷︽埅鍣ㄦ墽琛岄樁娈?   *
   * @return 鎵ц闃舵
   */
  InterceptorPhase getPhase();

  /**
   * 鏄惁鏀寔褰撳墠涓婁笅鏂?   * 鍙牴鎹崗璁被鍨嬨€佷骇鍝佺被鍨嬬瓑鏉′欢鍒ゆ柇鏄惁闇€瑕佹墽琛屾鎷︽埅鍣?   *
   * @param context 涓嬭涓婁笅鏂?   * @return true-鏀寔锛宖alse-涓嶆敮鎸?   */
  default boolean supports(DownlinkContext<?> context) {
    return true;
  }

  /**
   * 鍓嶇疆澶勭悊锛堝湪涓绘祦绋嬩箣鍓嶆墽琛岋級
   * 姝ゆ柟娉曞湪鎷︽埅鍣ㄩ摼涓寜order椤哄簭鎵ц
   *
   * @param context 涓嬭涓婁笅鏂?   * @return true-缁х画鎵ц鍚庣画鎷︽埅鍣ㄥ拰涓绘祦绋嬶紝false-涓柇鎵ц
   * @throws Exception 澶勭悊寮傚父
   */
  boolean preHandle(DownlinkContext<?> context) throws Exception;

  /**
   * 鍚庣疆澶勭悊锛堝湪涓绘祦绋嬩箣鍚庢墽琛岋級
   * 姝ゆ柟娉曞湪鎷︽埅鍣ㄩ摼涓寜order椤哄簭鎵ц
   * 娉ㄦ剰锛氬嵆浣縫reHandle杩斿洖false锛宲ostHandle涔熶笉浼氳璋冪敤
   *
   * @param context 涓嬭涓婁笅鏂?   * @throws Exception 澶勭悊寮傚父
   */
  void postHandle(DownlinkContext<?> context) throws Exception;

  /**
   * 瀹屾垚澶勭悊锛堟棤璁烘垚鍔熷け璐ラ兘浼氭墽琛岋級
   * 姝ゆ柟娉曞湪鎷︽埅鍣ㄩ摼涓寜order鍊掑簭鎵ц锛堢被浼糵inally鍧楋級
   * 鍙敤浜庤祫婧愭竻鐞嗐€佸紓甯稿鐞嗙瓑
   *
   * @param context 涓嬭涓婁笅鏂?   * @param ex 鎵ц杩囩▼涓殑寮傚父锛堝鏋滄湁锛?   */
  default void afterCompletion(DownlinkContext<?> context, Exception ex) {
    // 榛樿涓嶅仛浠讳綍澶勭悊
  }
}

