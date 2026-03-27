package cn.universal.web.service;

import cn.universal.persistence.entity.IoTProduct;
import cn.universal.persistence.entity.IoTUser;
import cn.universal.persistence.entity.IoTUserApplication;
import java.util.List;

/**
 * EMQX ACL 鏌ヨ鏈嶅姟鎺ュ彛 澶嶇敤鐜版湁鐨勮璇佹煡璇㈤€昏緫
 *
 * @author gitee.com/LiexIoT
 * @version 1.0
 * @since 2025/1/20
 */
public interface EmqxAclQueryService {

  /**
   * 鏍规嵁浜у搧 Key 鏌ヨ浜у搧淇℃伅
   *
   * @param productKey 浜у搧 Key
   * @return 浜у搧淇℃伅
   */
  IoTProduct queryProductByKey(String productKey);

  /**
   * 鏍规嵁搴旂敤 ID 鏌ヨ搴旂敤淇℃伅
   *
   * @param appId 搴旂敤 ID
   * @return 搴旂敤淇℃伅
   */
  IoTUserApplication queryApplicationById(String appId);

  /**
   * 鏍规嵁鐢ㄦ埛鍚嶆煡璇㈢敤鎴蜂俊鎭?   *
   * @param username 鐢ㄦ埛鍚?   * @return 鐢ㄦ埛淇℃伅
   */
  IoTUser queryUserByUsername(String username);

  /**
   * 鏍规嵁 Union ID 鏌ヨ鍏宠仈鐨勫簲鐢ㄥ垪琛?   *
   * @param unionId Union ID
   * @return 搴旂敤鍒楄〃
   */
  List<IoTUserApplication> queryApplicationsByUnionId(String unionId);
}

