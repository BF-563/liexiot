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
import cn.universal.persistence.entity.IoTDeviceShadow;
import java.util.List;
import org.apache.ibatis.annotations.Param;

public interface IoTDeviceShadowMapper extends BaseMapper<IoTDeviceShadow> {

  IoTDeviceShadow getDeviceShadow(String iotId);

  String getShadowMetadata(
      @Param("productKey") String productKey, @Param("deviceId") String deviceId);
      
  /**
   * 鎵归噺鏌ヨ璁惧褰卞瓙
   * @param iotIds 璁惧ID鍒楄〃
   * @return 璁惧褰卞瓙鍒楄〃
   */
  List<IoTDeviceShadow> selectByIotIds(@Param("iotIds") List<String> iotIds);
  
  /**
   * 鎵归噺鎻掑叆璁惧褰卞瓙
   * @param shadows 璁惧褰卞瓙鍒楄〃
   * @return 鎻掑叆鏁伴噺
   */
  int batchInsert(@Param("shadows") List<IoTDeviceShadow> shadows);
  
  /**
   * 鎵归噺鏇存柊璁惧褰卞瓙
   * @param shadows 璁惧褰卞瓙鍒楄〃
   * @return 鏇存柊鏁伴噺
   */
  int batchUpdate(@Param("shadows") List<IoTDeviceShadow> shadows);
}

