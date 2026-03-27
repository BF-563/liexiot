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
import cn.universal.persistence.consistent.DeviceMetaShardingRouter;
import cn.universal.persistence.consistent.TableShard;
import cn.universal.persistence.entity.IoTDeviceLogMetadata;
import cn.universal.persistence.entity.vo.IoTDeviceLogMetadataVO;
import cn.universal.persistence.query.LogQuery;
import java.util.List;
import org.apache.ibatis.annotations.Param;

@TableShard(
    tableNamePrefix = "iot_device_log_metadata",
    value = "iotId",
    fieldFlag = true,
    shardStrategy = DeviceMetaShardingRouter.class)
public interface IoTDeviceLogMetadataShardMapper extends BaseMapper<IoTDeviceLogMetadata> {

  /**
   * 鑾峰彇灞炴€ф渶澶х殑鏉℃暟
   *
   * @param iotId
   * @param maxStorage
   * @param property
   * @return
   */
  Integer getTopPropertiesRecord(
      @Param("iotId") String iotId,
      @Param("maxStorage") int maxStorage,
      @Param("property") String property);

  /**
   * 鍒犻櫎灞炴€ф渶澶х殑鏉℃暟
   *
   * @param iotId iotId
   * @param topId 寰呭垹闄ょ殑璧峰id
   * @return 褰卞搷鏉℃暟
   */
  int deleteTopPropertiesRecord(
      @Param("iotId") String iotId,
      @Param("topId") Integer topId,
      @Param("property") String property);

  /**
   * 鑾峰彇浜嬩欢鏈€澶х殑鏉℃暟
   *
   * @param iotId
   * @param maxStorage
   * @param event
   * @return
   */
  Integer getTopEventRecord(
      @Param("iotId") String iotId,
      @Param("maxStorage") int maxStorage,
      @Param("event") String event);

  /**
   * 鍒犻櫎灞炴€ф渶澶х殑鏉℃暟
   *
   * @param iotId iotId
   * @param topId 寰呭垹闄ょ殑璧峰id
   * @return 褰卞搷鏉℃暟
   */
  int deleteTopEventRecord(
      @Param("iotId") String iotId, @Param("topId") Integer topId, @Param("event") String event);

  List<IoTDeviceLogMetadataVO> selectLogMetaList(LogQuery logQuery);

  /**
   * 鑾峰彇璁惧浜嬩欢鐨勭粺璁′俊鎭?   *
   * @param event 浜嬩欢id
   * @param iotId 璁惧iotId
   */
  List<String> queryEventTotalByEventAndId(
      @Param("event") String event, @Param("iotId") String iotId);
}

