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

package cn.universal.dm.device.service.plugin;

/**
 * 閫氱敤娑堟伅澶勭悊鍣ㄩ《灞傛帴鍙? *
 * <p>瀹氫箟鎵€鏈夋秷鎭鐞嗗櫒鐨勫熀纭€濂戠害锛屼笉鍚屾ā鍧楁牴鎹嚜宸辩殑闇€姹傚疄鐜板叿浣撶殑澶勭悊閫昏緫 閬垮厤鍦ㄩ《灞傛帴鍙ｄ腑瀹氫箟杩囧鍏蜂綋鏂规硶锛屼繚鎸佹帴鍙ｇ殑绠€娲佹€у拰閫氱敤鎬? *
 * @version 2.0 @Author gitee.com/LiexIoT
 * @since 2025/01/20
 */
public interface BaseMessageProcessor extends MessageProcessor {

  /**
   * 澶勭悊鍣ㄥ悕绉?   *
   * @return 澶勭悊鍣ㄧ殑鍙鍚嶇О
   */
  String getName();

  /**
   * 鎵ц椤哄簭 鏁板瓧瓒婂皬瓒婂厛鎵ц
   *
   * @return 鎵ц椤哄簭
   */
  int getOrder();

  /**
   * 澶勭悊鍣ㄦ弿杩帮紙鍙€夛級
   *
   * @return 澶勭悊鍣ㄧ殑璇︾粏鎻忚堪
   */
  default String getDescription() {
    return getName();
  }

  /**
   * 澶勭悊鍣ㄤ紭鍏堢骇锛堝彲閫夛級 褰搊rder鐩稿悓鏃讹紝鎸塸riority鎺掑簭
   *
   * @return 浼樺厛绾?   */
  default int getPriority() {
    return 0;
  }

  /**
   * 鏄惁鍚敤姝ゅ鐞嗗櫒
   *
   * @return true琛ㄧず鍚敤锛宖alse琛ㄧず绂佺敤
   */
  default boolean isEnabled() {
    return true;
  }

  /**
   * 鑾峰彇澶勭悊鍣ㄧ増鏈俊鎭紙鍙€夛級
   *
   * @return 鐗堟湰淇℃伅锛岄粯璁よ繑鍥?1.0"
   */
  default String getVersion() {
    return "1.0";
  }

  /**
   * 鑾峰彇澶勭悊鍣ㄧ被鍨嬫爣璇嗭紙鍙€夛級 鐢ㄤ簬鍒嗙粍鍜岀鐞嗗鐞嗗櫒
   *
   * @return 澶勭悊鍣ㄧ被鍨嬶紝榛樿杩斿洖"GENERIC"
   */
  default String getType() {
    return "GENERIC";
  }

  /**
   * 鑾峰彇澶勭悊鍣ㄤ綔鑰呬俊鎭紙鍙€夛級
   *
   * @return 浣滆€呬俊鎭紝榛樿杩斿洖绌哄瓧绗︿覆
   */
  default String getAuthor() {
    return "";
  }

  /**
   * 妫€鏌ュ鐞嗗櫒鏄惁鏀寔寮傛鎵ц锛堝彲閫夛級
   *
   * @return true琛ㄧず鏀寔寮傛锛宖alse琛ㄧず鍚屾锛岄粯璁や负false
   */
  default boolean isAsyncSupported() {
    return false;
  }

  /**
   * 鑾峰彇澶勭悊鍣ㄨ秴鏃舵椂闂达紙姣锛夛紙鍙€夛級
   *
   * @return 瓒呮椂鏃堕棿锛岄粯璁や负30绉?   */
  default long getTimeoutMillis() {
    return 30000L;
  }

  /**
   * 鑾峰彇澶勭悊鍣ㄧ殑鏈€澶ч噸璇曟鏁帮紙鍙€夛級
   *
   * @return 鏈€澶ч噸璇曟鏁帮紝榛樿涓?锛堜笉閲嶈瘯锛?   */
  default int getMaxRetryCount() {
    return 0;
  }

  /** 澶勭悊鍣ㄥ垵濮嬪寲鏂规硶锛堝彲閫夛級 鍦ㄥ鐞嗗櫒琚姞杞芥椂璋冪敤 */
  default void initialize() {
    // 榛樿涓嶅仛浠讳綍鎿嶄綔
  }

  /** 澶勭悊鍣ㄩ攢姣佹柟娉曪紙鍙€夛級 鍦ㄥ鐞嗗櫒琚嵏杞芥椂璋冪敤 */
  default void destroy() {
    // 榛樿涓嶅仛浠讳綍鎿嶄綔
  }

  /**
   * 鍋ュ悍妫€鏌ユ柟娉曪紙鍙€夛級
   *
   * @return true琛ㄧず鍋ュ悍锛宖alse琛ㄧず涓嶅仴搴凤紝榛樿涓簍rue
   */
  default boolean isHealthy() {
    return true;
  }

  /**
   * 鑾峰彇澶勭悊鍣ㄧ粺璁′俊鎭紙鍙€夛級
   *
   * @return 缁熻淇℃伅鐨勫瓧绗︿覆琛ㄧず锛岄粯璁よ繑鍥炵┖瀛楃涓?   */
  default String getStatistics() {
    return "";
  }
}

