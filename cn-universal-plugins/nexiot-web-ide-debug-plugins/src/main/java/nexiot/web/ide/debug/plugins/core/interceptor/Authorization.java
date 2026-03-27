package liexiot.web.ide.debug.plugins.core.interceptor;

/**
 * 閴存潈绫诲瀷鏋氫妇
 *
 * @author mxd
 */
public enum Authorization {
  /** 鏃犲疄闄呮剰涔?*/
  NONE,
  /** 鎵ц淇濆瓨鍔ㄤ綔 */
  SAVE,
  /** 鎵ц鏌ョ湅璇︽儏銆佸垪琛ㄥ姩浣?*/
  VIEW,
  /** 鎵ц鍒犻櫎鍔ㄤ綔 */
  DELETE,
  /** 鎵ц瀵煎嚭鍔ㄤ綔 */
  DOWNLOAD,
  /** 鎵ц涓婁紶鍔ㄤ綔 */
  UPLOAD,
  /** 鎵ц鎺ㄩ€佸姩浣?*/
  PUSH,
  /** 閿佸畾鍔ㄤ綔 */
  LOCK,
  /** 瑙ｉ攣鍔ㄤ綔 */
  UNLOCK,
  /** 閲嶆柊鍔犺浇 */
  RELOAD
}

