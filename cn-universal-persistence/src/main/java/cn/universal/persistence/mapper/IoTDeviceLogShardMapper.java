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
import cn.universal.persistence.consistent.DeviceShardingRouter;
import cn.universal.persistence.consistent.TableShard;
import cn.universal.persistence.entity.IoTDeviceLog;
import cn.universal.persistence.entity.bo.IoTDeviceLogBO;
import cn.universal.persistence.entity.vo.IoTDeviceLogVO;
import cn.universal.persistence.query.LogQuery;
import java.util.List;
import org.apache.ibatis.annotations.Param;

@TableShard(
    tableNamePrefix = "iot_device_log",
    value = "iotId",
    fieldFlag = true,
    shardStrategy = DeviceShardingRouter.class)
public interface IoTDeviceLogShardMapper extends BaseMapper<IoTDeviceLog> {

  List<IoTDeviceLogVO> queryLogPageV2ByIdList(LogQuery logQuery);

  /** 鍒嗛〉鏌ヨ璁惧鏃ュ織鍒楄〃 */
  List<IoTDeviceLogVO> queryLogPageList(IoTDeviceLogBO bo);

  /** 鍒嗛〉鏌ヨ璁惧鏃ュ織鍒楄〃 */
  List<IoTDeviceLogVO> queryLogPageV2List(LogQuery logQuery);

  /** 鏍规嵁涓婚敭鏌ヨ */
  IoTDeviceLogVO queryLogById(LogQuery logQuery);

  /**
   * 鑾峰彇璁惧浜嬩欢鐨勭粺璁′俊鎭?   *
   * @param event 浜嬩欢id
   * @param iotId 璁惧iotId
   */
  List<String> queryEventTotalByEventAndId(
      @Param("event") String event, @Param("iotId") String iotId);

  void addFunctionLog(IoTDeviceLogBO bo);

  /** 鏌ヨ鏈€鏂板寘鍚潗鏍囩殑绗簩鏉℃棩蹇?*/
  IoTDeviceLog queryCoordinatesLogByIotId(@Param("iotId") String iotId);

  /** 鏌ヨ鏈€鏂板寘鍚潗鏍囩殑绗竴鏉℃棩蹇?*/
  IoTDeviceLog queryLatestCoordinatesLogByIotId(@Param("iotId") String iotId);

  IoTDeviceLog selectOneForCtwing(
      @Param("iotId") String iotId,
      @Param("commandId") String commandId,
      @Param("createTime") Long createTime,
      @Param("commandStatus") Integer commandStatus);

  void updateLogByIdForCtwing(
      @Param("ioTDeviceLog") IoTDeviceLog ioTDeviceLog, @Param("iotId") String iotId);
}

