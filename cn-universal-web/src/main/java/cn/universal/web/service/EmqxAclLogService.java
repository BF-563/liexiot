package cn.universal.web.service;

/**
 * EMQX ACL 鏃ュ織鏈嶅姟鎺ュ彛 鐢ㄤ簬璁板綍 ACL 妫€鏌ョ粨鏋? *
 * @author gitee.com/LiexIoT
 * @version 1.0
 * @since 2025/1/20
 */
public interface EmqxAclLogService {

  /**
   * 璁板綍 ACL 妫€鏌ョ粨鏋?   *
   * @param username 鐢ㄦ埛鍚?   * @param topic 涓婚
   * @param action 鎿嶄綔绫诲瀷
   * @param clientId 瀹㈡埛绔疘D
   * @param ipAddress IP鍦板潃
   * @param aclType ACL绫诲瀷
   * @param result 妫€鏌ョ粨鏋?   */
  void logAclResult(
      String username,
      String topic,
      String action,
      String clientId,
      String ipAddress,
      String aclType,
      String result);
}

