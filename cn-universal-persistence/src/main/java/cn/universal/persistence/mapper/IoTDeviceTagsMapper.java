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
import cn.universal.persistence.entity.IoTDeviceTags;
import java.util.List;

public interface IoTDeviceTagsMapper extends BaseMapper<IoTDeviceTags> {

  /**
   * 鏍规嵁鍒嗙粍id鏌ヨ璁惧id闆嗗悎
   *
   * @param groupId
   * @return
   */
  int selectDevIds(String groupId);

  int deleteByValueId(String groupId);

  IoTDeviceTags getOne(String iotId);

  List<String> selectDevGroupName(String iotId);
}

