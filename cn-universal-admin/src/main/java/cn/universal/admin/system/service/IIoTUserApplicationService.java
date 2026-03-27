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

package cn.universal.admin.system.service;

import cn.universal.persistence.entity.IoTUser;
import cn.universal.persistence.entity.IoTUserApplication;
import cn.universal.persistence.entity.vo.IoTUserApplicationVO;
import java.util.List;

/**
 * 鐢ㄦ埛搴旂敤淇℃伅Service鎺ュ彛
 *
 * @since 2025-12-30
 */
public interface IIoTUserApplicationService {

  /** 鍚仠鐢?*/
  boolean EnDisableIoTUser(String unionId, boolean isEnable);

  String selectApplicationName(String applicationId);

  /** 鏌ヨ鐢ㄦ埛搴旂敤淇℃伅 */
  IoTUserApplication selectIotUserApplicationById(String appUniqueId);

  /** 鏌ヨ鐢ㄦ埛搴旂敤淇℃伅鍒楄〃 */
  List<IoTUserApplicationVO> selectIotUserApplicationList(
      IoTUserApplication iotUserApplication, IoTUser iotUser);

  /** 鏂板鐢ㄦ埛搴旂敤淇℃伅 */
  int insertIotAppUser(IoTUserApplication iotUserApplication);

  /**
   * 淇敼鐢ㄦ埛搴旂敤淇℃伅
   *
   * @param iotUserApplication 鐢ㄦ埛搴旂敤淇℃伅
   * @return 缁撴灉
   */
  int updateIotUserApplication(IoTUserApplication iotUserApplication);

  /**
   * 鎵归噺鍒犻櫎鐢ㄦ埛搴旂敤淇℃伅
   *
   * @param appUniqueId 闇€瑕佸垹闄ょ殑鏁版嵁ID
   * @return 缁撴灉
   */
  int deleteIotUserApplicationByIds(String[] appUniqueId);

  /** 鏍规嵁涓婚敭鎵归噺鏌ヨ */
  List<IoTUserApplication> selectIotUserApplicationByIds(String[] appUniqueId);

  /**
   * 鍒犻櫎鐢ㄦ埛搴旂敤淇℃伅淇℃伅
   *
   * @param appUniqueId 鐢ㄦ埛搴旂敤淇℃伅ID
   * @return 缁撴灉
   */
  int deleteIotUserApplicationById(String appUniqueId);

  List<IoTUserApplicationVO> selectApplicationList(IoTUserApplication application, IoTUser iotUser);

  boolean enableOrDisablePushCfg(String appUniqueId, String pushType, boolean isEnable);

  /**
   * 閲嶇疆搴旂敤瀵嗛挜骞跺悓姝ユ洿鏂癕QTT閰嶇疆
   *
   * @param appUniqueId 搴旂敤鍞竴鏍囪瘑
   * @param unionId 鐢ㄦ埛鍞竴鏍囪瘑
   * @return 鏄惁鎴愬姛
   */
  boolean resetAppSecretAndSyncMqtt(String appUniqueId, String unionId);
}

