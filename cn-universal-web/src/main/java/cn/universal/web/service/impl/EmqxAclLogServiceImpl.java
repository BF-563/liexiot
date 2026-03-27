package cn.universal.web.service.impl;

import cn.universal.web.service.EmqxAclLogService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * EMQX ACL 鏃ュ織鏈嶅姟瀹炵幇绫?璁板綍 ACL 妫€鏌ョ粨鏋滃埌鏃ュ織
 *
 * @author gitee.com/LiexIoT
 * @version 1.0
 * @since 2025/1/20
 */
@Slf4j
@Service
public class EmqxAclLogServiceImpl implements EmqxAclLogService {

  @Override
  public void logAclResult(
      String username,
      String topic,
      String action,
      String clientId,
      String ipAddress,
      String aclType,
      String result) {
    log.info(
        "EMQX ACL 妫€鏌ョ粨鏋?- 鐢ㄦ埛鍚? {}, 涓婚: {}, 鎿嶄綔: {}, 瀹㈡埛绔疘D: {}, IP鍦板潃: {}, ACL绫诲瀷: {}, 缁撴灉: {}",
        username,
        topic,
        action,
        clientId,
        ipAddress,
        aclType,
        result);

    // TODO: 鍙互鍦ㄨ繖閲屾坊鍔犳暟鎹簱鏃ュ織璁板綍閫昏緫
    // 渚嬪璁板綍鍒颁笓闂ㄧ殑 ACL 鏃ュ織琛ㄤ腑锛岀敤浜庡璁″拰鍒嗘瀽
  }
}

