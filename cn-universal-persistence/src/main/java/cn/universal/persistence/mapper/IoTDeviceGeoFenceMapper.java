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
import cn.universal.persistence.entity.IoTDeviceGeoFence;
import cn.universal.persistence.entity.vo.IoTDeviceGeoFenceVO;
import java.util.List;
import org.apache.ibatis.annotations.Param;

/**
 * 璁惧鍥存爮琛?@Author gitee.com/LiexIoT
 *
 * @since 2023/8/5 8:54
 */
public interface IoTDeviceGeoFenceMapper extends BaseMapper<IoTDeviceGeoFence> {

  List<IoTDeviceGeoFence> selectByIotId(
      @Param("iotId") String iotId, @Param("appUnionId") String appUnionId);

  List<IoTDeviceGeoFenceVO> selectList(
      @Param("ioTDeviceGeoFence") IoTDeviceGeoFence ioTDeviceGeoFence);

  int updateFence(@Param("ioTDeviceGeoFence") IoTDeviceGeoFence ioTDeviceGeoFence);
}

