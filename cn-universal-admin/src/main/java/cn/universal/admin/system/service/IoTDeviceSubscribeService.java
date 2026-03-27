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

import cn.universal.admin.common.service.BaseService;
import cn.universal.common.domain.R;
import cn.universal.persistence.entity.IoTDeviceSubscribe;
import java.util.List;

/** 璁惧璁㈤槄 */
public interface IoTDeviceSubscribeService extends BaseService {

  List<IoTDeviceSubscribe> selectDevSubscribeList(IoTDeviceSubscribe sub);

  IoTDeviceSubscribe selectDevInstanceById(String id);

  R updateDevSubscribe(IoTDeviceSubscribe sub);

  R insertDevSubscribe(IoTDeviceSubscribe sub);

  R deleteDevSubscribe(String productKey, String iotId, Long[] ids);
}

