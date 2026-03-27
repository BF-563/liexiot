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
import cn.universal.persistence.entity.IoTDeviceLogMetadata;
import cn.universal.persistence.entity.vo.IoTDeviceLogMetadataVO;
import cn.universal.persistence.query.LogQuery;
import java.util.List;
import org.apache.ibatis.annotations.Param;

public interface IoTDeviceLogMetadataMapper extends BaseMapper<IoTDeviceLogMetadata> {

  /**
   * 鍒犻櫎灞炴€ф渶澶х殑鏉℃暟
   *
   * @param iotId iotId
   * @param maxStorage 鏈€澶у瓨鍌ㄦ潯鏁?   * @return 褰卞搷鏉℃暟
   */
  int deleteTopPropertiesRecord(
      @Param("iotId") String iotId,
      @Param("maxStorage") int maxStorage,
      @Param("property") String property);

  /**
   * 鍒犻櫎灞炴€ф渶澶х殑鏉℃暟
   *
   * @param iotId iotId
   * @param maxStorage 鏈€澶у瓨鍌ㄦ潯鏁?   * @return 褰卞搷鏉℃暟
   */
  int deleteTopEventRecord(
      @Param("iotId") String iotId,
      @Param("maxStorage") int maxStorage,
      @Param("event") String event);

  List<IoTDeviceLogMetadataVO> selectLogMetaList(LogQuery logQuery);

  /**
   * 鑾峰彇璁惧浜嬩欢鐨勭粺璁′俊鎭?   *
   * @param event 浜嬩欢id
   * @param iotId 璁惧iotId
   */
  List<String> queryEventTotalByEventAndId(
      @Param("event") String event, @Param("iotId") String iotId);

  Long queryLogMetaIdByTime(@Param("tablesIndex") int tablesIndex, @Param("time") Long time);

  int deleteLogMetaById(@Param("tablesIndex") int tablesIndex, @Param("id") Long id);

  int deleteLogMetaByTask(
      @Param("tablesIndex") int tablesIndex,
      @Param("productKey") String productKey,
      @Param("id") Long id);

  Long queryLogMetaIdByProductKeyAndTime(
      @Param("tablesIndex") int tablesIndex,
      @Param("productKey") String productKey,
      @Param("time") Long time);
}

