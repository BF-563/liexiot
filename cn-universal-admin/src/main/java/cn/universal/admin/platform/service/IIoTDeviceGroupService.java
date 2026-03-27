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

package cn.universal.admin.platform.service;

import cn.universal.persistence.entity.IoTDevice;
import cn.universal.persistence.entity.bo.IoTDeviceGroupBO;
import cn.universal.persistence.entity.vo.IoTDeviceGroupVO;
import cn.universal.persistence.query.AjaxResult;
import java.util.List;

/**
 * 璁惧鍒嗙粍Service鎺ュ彛
 *
 * @since 2025-12-30
 */
public interface IIoTDeviceGroupService {

  /**
   * 鏌ヨ璁惧鍒嗙粍
   *
   * @param id 璁惧鍒嗙粍ID
   * @return 璁惧鍒嗙粍
   */
  IoTDeviceGroupVO selectDevGroupById(Long id);

  /**
   * 鏌ヨ璁惧鍒嗙粍鍒楄〃
   *
   * @return 璁惧鍒嗙粍闆嗗悎
   */
  List<IoTDeviceGroupVO> selectDevGroupList();

  /**
   * 鏂板璁惧鍒嗙粍
   *
   * @param devGroup 璁惧鍒嗙粍
   * @return 缁撴灉
   */
  AjaxResult<Void> insertDevGroup(IoTDeviceGroupBO devGroup);

  /**
   * 淇敼璁惧鍒嗙粍
   *
   * @param devGroup 璁惧鍒嗙粍
   * @return 缁撴灉
   */
  int updateDevGroup(IoTDeviceGroupBO devGroup);

  /**
   * 鍒犻櫎璁惧鍒嗙粍淇℃伅
   *
   * @param id 璁惧鍒嗙粍ID
   * @return 缁撴灉
   */
  AjaxResult<Void> deleteDevGroupById(Long id);

  AjaxResult<Void> bindDevToGroup(IoTDeviceGroupBO devGroup);

  List<IoTDevice> selectDevInstanceListByGroupId(String groupId);

  AjaxResult<Void> unBindDevByGroupId(String groupId, String[] devId);
}

