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

package cn.universal.persistence.mapper;

import cn.universal.persistence.common.BaseMapper;
import cn.universal.persistence.entity.IoTUserApplication;
import cn.universal.persistence.entity.vo.IoTUserApplicationVO;
import java.util.List;

/**
 * 鐢ㄦ埛搴旂敤淇℃伅Mapper鎺ュ彛
 *
 * @since 2025-12-30
 */
public interface IoTUserApplicationMapper extends BaseMapper<IoTUserApplication> {

  /**
   * 鏌ヨ鐢ㄦ埛搴旂敤淇℃伅
   *
   * @param appUniqueId 鐢ㄦ埛搴旂敤淇℃伅ID
   * @return 鐢ㄦ埛搴旂敤淇℃伅
   */
  IoTUserApplication selectIotUserApplicationById(String appUniqueId);

  /**
   * 鏌ヨ鐢ㄦ埛搴旂敤淇℃伅
   *
   * @param appid 鐢ㄦ埛搴旂敤淇℃伅ID
   * @return 鐢ㄦ埛搴旂敤淇℃伅
   */
  IoTUserApplication selectIotUserApplicationByAppId(String appid);

  List<IoTUserApplication> selectIotUserApplicationByUnionId(String unionId);

  /**
   * 鏌ヨ鐢ㄦ埛搴旂敤淇℃伅鍒楄〃
   *
   * @param iotUserApplication 鐢ㄦ埛搴旂敤淇℃伅
   * @return 鐢ㄦ埛搴旂敤淇℃伅闆嗗悎
   */
  List<IoTUserApplicationVO> selectIotUserApplicationList(IoTUserApplication iotUserApplication);

  /**
   * 鏂板鐢ㄦ埛搴旂敤淇℃伅
   *
   * @param iotUserApplication 鐢ㄦ埛搴旂敤淇℃伅
   * @return 缁撴灉
   */
  int insertIotUserApplication(IoTUserApplication iotUserApplication);

  /**
   * 淇敼鐢ㄦ埛搴旂敤淇℃伅
   *
   * @param iotUserApplication 鐢ㄦ埛搴旂敤淇℃伅
   * @return 缁撴灉
   */
  int updateIotUserApplication(IoTUserApplication iotUserApplication);

  /**
   * 鍒犻櫎鐢ㄦ埛搴旂敤淇℃伅
   *
   * @param appUniqueId 鐢ㄦ埛搴旂敤淇℃伅ID
   * @return 缁撴灉
   */
  int deleteIotUserApplicationById(String appUniqueId);

  /**
   * 鎵归噺鍒犻櫎鐢ㄦ埛搴旂敤淇℃伅
   *
   * @param appUniqueId 闇€瑕佸垹闄ょ殑鏁版嵁ID
   * @return 缁撴灉
   */
  int deleteIotUserApplicationByIds(String[] appUniqueId);

  /**
   * 缁熻鎷ユ湁mq鍦板潃鐨勫簲鐢ㄦ暟閲?   *
   * @param unionId 鐢ㄦ埛鍞竴鏍囪瘑
   * @return 缁撴灉
   */
  int countMqtt(String unionId);

  List<IoTUserApplicationVO> selectApplicationList(IoTUserApplication application);
}

