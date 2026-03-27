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
import cn.universal.persistence.entity.IoTDeviceFunctionTask;
import cn.universal.persistence.entity.bo.IoTDeviceFunctionHistoryBO;
import cn.universal.persistence.entity.bo.IoTDeviceFunctionTaskBO;
import cn.universal.persistence.entity.vo.IoTDeviceFunctionHistoryVO;
import cn.universal.persistence.entity.vo.IoTDeviceFunctionTaskVO;
import java.util.List;
import org.apache.ibatis.annotations.Param;

/**
 * 璁惧鍔熻兘涓嬪彂浠诲姟Mapper鎺ュ彛
 *
 * @since 2025-12-30
 */
public interface IoTDeviceFunctionTaskMapper extends BaseMapper<IoTDeviceFunctionTask> {

  List<IoTDeviceFunctionTaskVO> selectTaskList(
      @Param("bo") IoTDeviceFunctionTaskBO bo, @Param("unionId") String unionId);

  List<IoTDeviceFunctionHistoryVO> queryFunctionListByTaskId(
      @Param("bo") IoTDeviceFunctionHistoryBO bo, @Param("unionId") String unionId);

  int retryTask(@Param("id") Long taskId);

  IoTDeviceFunctionTask selectOneTask(@Param("bo") IoTDeviceFunctionTask bo);
}

