package liexiot.web.ide.debug.plugins.core.config;

/** 娑堟伅绫诲瀷 */
public enum MessageType {
  /* S -> C message */
  /* 鏃ュ織娑堟伅 */
  LOG,
  /* 澶氫釜鏃ュ織娑堟伅 */
  LOGS,
  /* 杩涘叆鏂偣 */
  BREAKPOINT,
  /* 璇锋眰鎺ュ彛鍙戠敓寮傚父 */
  EXCEPTION,
  /* 鐧诲綍缁撴灉 */
  LOGIN_RESPONSE,
  /* 鍒锋柊token */
  REFRESH_TOKEN,
  /* 閫氱煡瀹㈡埛绔紝鏈夌敤鎴蜂笂绾?*/
  USER_LOGIN,
  /* 閫氱煡瀹㈡埛绔紝鏈夌敤鎴蜂笅绾?*/
  USER_LOGOUT,
  /* 閫氱煡瀹㈡埛绔紝褰撳墠鏈哄櫒鍦ㄧ嚎浜烘暟 */
  ONLINE_USERS,
  /* 閫氱煡瀹㈡埛绔紝浠栦汉杩涘叆鏂囦欢*/
  INTO_FILE_ID,
  /* ping */
  PING,

  /* C -> S message */
  /* 璁剧疆鏂偣 */
  SET_BREAKPOINT,
  /* 鎭㈠鏂偣 */
  RESUME_BREAKPOINT,
  /* 鐧诲綍 */
  LOGIN,
  /* 璁剧疆褰撳墠鎵€鍦ㄦ枃浠?*/
  SET_FILE_ID,
  /* PONG */
  PONG,

  /* S <-> S -> C message*/
  /* 鑾峰彇褰撳墠鍦ㄧ嚎鐢ㄦ埛 */
  SEND_ONLINE
}

