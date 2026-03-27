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
package cn.universal.web.service;

import cn.universal.persistence.entity.IoTProduct;
import cn.universal.persistence.entity.IoTUser;
import cn.universal.persistence.entity.IoTUserApplication;
import java.util.List;

/**
 * EMQX 璁よ瘉鏌ヨ鏈嶅姟鎺ュ彛 鐢ㄤ簬鏌ヨ璁よ瘉鐩稿叧鐨勬暟鎹簱淇℃伅
 *
 * @author gitee.com/LiexIoT
 * @version 1.0
 * @since 2025/1/20
 */
public interface EmqxAuthQueryService {

  /**
   * 鏍规嵁浜у搧Key鏌ヨ浜у搧淇℃伅
   *
   * @param productKey 浜у搧Key
   * @return 浜у搧淇℃伅
   */
  IoTProduct queryProductByKey(String productKey);

  /**
   * 鏍规嵁搴旂敤ID鏌ヨ搴旂敤淇℃伅
   *
   * @param appId 搴旂敤ID
   * @return 搴旂敤淇℃伅
   */
  IoTUserApplication queryApplicationById(String appId);

  /**
   * 鏍规嵁鐢ㄦ埛鍚嶆煡璇㈢敤鎴蜂俊鎭?   *
   * @param username 鐢ㄦ埛鍚?   * @return 鐢ㄦ埛淇℃伅
   */
  IoTUser queryUserByUsername(String username);

  /**
   * 鏍规嵁unionId鏌ヨ鍏宠仈鐨勫簲鐢ㄥ垪琛?   *
   * @param unionId 鑱斿悎ID
   * @return 搴旂敤鍒楄〃
   */
  List<IoTUserApplication> queryApplicationsByUnionId(String unionId);
}

