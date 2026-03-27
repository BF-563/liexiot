package cn.universal.web.service;

import cn.universal.web.dto.EmqxAclRequest;
import cn.universal.web.dto.EmqxAclResponse;

/**
 * EMQX ACL 鎺堟潈鏈嶅姟鎺ュ彛 鐢ㄤ簬妫€鏌ュ鎴风鐨勫彂甯?璁㈤槄鏉冮檺
 *
 * @author gitee.com/LiexIoT
 * @version 1.0
 * @since 2025/1/20
 */
public interface EmqxAclService {

  /**
   * 妫€鏌ュ鎴风 ACL 鏉冮檺
   *
   * @param request ACL 璇锋眰
   * @return ACL 鍝嶅簲
   */
  EmqxAclResponse checkAcl(EmqxAclRequest request);
}

