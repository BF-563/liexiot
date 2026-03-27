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
import cn.universal.persistence.entity.IoTDeviceRuleLog;
import cn.universal.persistence.entity.vo.SceneLinkageLogVO;
import java.util.List;
import org.apache.ibatis.annotations.Param;

public interface IoTDeviceRuleLogMapper extends BaseMapper<IoTDeviceRuleLog> {

  /**
   * 鍏宠仈鏌ヨ鍦烘櫙鑱斿姩鎵ц鏃ュ織
   *
   * @param cName 鍦烘櫙鍚嶇О
   * @param cStatus 鎵ц鐘舵€?   * @param cId 涓氬姟ID
   * @param cType 涓氬姟绫诲瀷
   * @param triggerType 瑙﹀彂绫诲瀷
   * @param createBy 鍒涘缓鑰?   * @param createTimeStart 鍒涘缓鏃堕棿寮€濮?   * @param createTimeEnd 鍒涘缓鏃堕棿缁撴潫
   * @return 鏌ヨ缁撴灉
   */
  List<SceneLinkageLogVO> selectSceneLinkageLogs(
      @Param("cName") String cName,
      @Param("cStatus") Byte cStatus,
      @Param("cId") String cId,
      @Param("cType") Byte cType,
      @Param("triggerType") String triggerType,
      @Param("createBy") String createBy,
      @Param("createTimeStart") String createTimeStart,
      @Param("createTimeEnd") String createTimeEnd);
}

