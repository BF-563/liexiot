package liexiot.web.ide.debug.plugins.core.interceptor;

import liexiot.web.ide.debug.plugins.core.context.MagicUser;
import liexiot.web.ide.debug.plugins.core.exception.MagicLoginException;
import liexiot.web.ide.debug.plugins.core.model.Group;
import liexiot.web.ide.debug.plugins.core.model.MagicEntity;
import liexiot.web.ide.debug.plugins.core.servlet.MagicHttpServletRequest;

/**
 * UI鏉冮檺鎷︽埅鍣? *
 * @author mxd
 */
public interface AuthorizationInterceptor {

  /**
   * 鏄惁闇€瑕佺櫥褰?   *
   * @return true 闇€瑕佺櫥褰曪紝 false 涓嶉渶瑕佺櫥褰?   */
  default boolean requireLogin() {
    return false;
  }

  /**
   * 鏍规嵁Token鑾峰彇User瀵硅薄
   *
   * @param token token鍊?   * @return 鐧诲綍鎴愬姛鍚庤繑鍥濵agicUser瀵硅薄
   * @throws MagicLoginException 鐧诲綍澶辫触鎶涘嚭
   */
  default MagicUser getUserByToken(String token) throws MagicLoginException {
    return null;
  }

  /**
   * 鏍规嵁鐢ㄦ埛鍚嶏紝瀵嗙爜鐧诲綍
   *
   * @param username 鐢ㄦ埛鍚?   * @param password 瀵嗙爜
   * @return 鐧诲綍鎴愬姛鍚庤繑鍥濵agicUser瀵硅薄
   * @throws MagicLoginException 鐧诲綍澶辫触鎶涘嚭
   */
  default MagicUser login(String username, String password) throws MagicLoginException {
    return null;
  }

  /**
   * 閫€鍑虹櫥褰?   *
   * @param token token鍊?   */
  default void logout(String token) {}

  /**
   * 鏄惁鎷ユ湁椤甸潰鎸夐挳鐨勬潈闄?   *
   * @param magicUser 鐧诲綍鐨勭敤鎴峰璞?   * @param request HttpServletRequest
   * @param authorization 閴存潈鏂规硶
   * @return true 鏈夋潈闄愯闂紝 false 鏃犳潈闄愯闂?   */
  default boolean allowVisit(
      MagicUser magicUser, MagicHttpServletRequest request, Authorization authorization) {
    return true;
  }

  /**
   * 鏄惁鎷ユ湁瀵硅鎺ュ彛鐨勫鍒犳敼鏉冮檺
   *
   * @param magicUser 鐧诲綍鐨勭敤鎴峰璞?   * @param request HttpServletRequest
   * @param authorization 閴存潈鏂规硶
   * @param entity 鎺ュ彛銆佸嚱鏁般€佹暟鎹簮淇℃伅
   * @return true 鏈夋潈闄愯闂紝 false 鏃犳潈闄愯闂?   */
  default boolean allowVisit(
      MagicUser magicUser,
      MagicHttpServletRequest request,
      Authorization authorization,
      MagicEntity entity) {
    return allowVisit(magicUser, request, authorization);
  }

  /**
   * 鏄惁鎷ユ湁瀵硅鍒嗙粍鐨勫鍒犳敼鏉冮檺
   *
   * @param magicUser 鐧诲綍鐨勭敤鎴峰璞?   * @param request HttpServletRequest
   * @param authorization 閴存潈鏂规硶
   * @param group 鍒嗙粍淇℃伅
   * @return true 鏈夋潈闄愯闂紝 false 鏃犳潈闄愯闂?   */
  default boolean allowVisit(
      MagicUser magicUser,
      MagicHttpServletRequest request,
      Authorization authorization,
      Group group) {
    return allowVisit(magicUser, request, authorization);
  }

  /**
   * 鍒锋柊 token, 閲嶆柊璧嬪€煎璞″唴鐨則oken鍜宼imeout
   *
   * @param user
   * @return
   */
  default void refreshToken(MagicUser user) {}
}

