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
import cn.universal.persistence.entity.IoTDeviceGroup;
import cn.universal.persistence.entity.vo.IoTDeviceGroupVO;
import java.util.List;
import org.apache.ibatis.annotations.Param;

/**
 * 璁惧鍒嗙粍Mapper鎺ュ彛
 *
 * @since 2025-12-30
 */
public interface IoTDeviceGroupMapper extends BaseMapper<IoTDeviceGroup> {

  /**
   * 鏌ヨ璁惧鍒嗙粍
   *
   * @param id 璁惧鍒嗙粍ID
   * @return 璁惧鍒嗙粍
   */
  IoTDeviceGroup selectDevGroupById(Long id);

  /**
   * 鏌ヨ璁惧鍒嗙粍鍒楄〃
   *
   * @param admin 鎿嶄綔鑰?   * @return
   */
  List<IoTDeviceGroupVO> selectDevGroupList(String admin);

  /**
   * 鏂板璁惧鍒嗙粍
   *
   * @param ioTDeviceGroup 璁惧鍒嗙粍
   * @return 缁撴灉
   */
  int insertDevGroup(IoTDeviceGroup ioTDeviceGroup);

  /**
   * 淇敼璁惧鍒嗙粍
   *
   * @param ioTDeviceGroup 璁惧鍒嗙粍
   * @return 缁撴灉
   */
  int updateDevGroup(IoTDeviceGroup ioTDeviceGroup);

  /**
   * 鍒犻櫎璁惧鍒嗙粍
   *
   * @param id 璁惧鍒嗙粍ID
   * @return 缁撴灉
   */
  int deleteDevGroupById(Long id);

  /**
   * 鏍规嵁鍒嗙粍id鑾峰彇瀛愯妭鐐逛釜鏁?   *
   * @param id 璁惧鍒嗙粍ID
   * @return 缁撴灉
   */
  int queryChildrenCountById(Long id);

  /**
   * 鏍规嵁璁惧id鏌ヨ璁惧鏄惁缁戝畾杩欎釜璐﹀彿涓嬶紝10涓互涓婂垎缁?   *
   * @param iotId
   * @return
   */
  int queryDevCountBindGroup(@Param("iotId") String iotId, @Param("admin") String admin);
}

