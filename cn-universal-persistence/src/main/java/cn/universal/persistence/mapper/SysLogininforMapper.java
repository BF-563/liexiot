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
import cn.universal.persistence.entity.SysLogininfor;
import java.util.List;

/** 绯荤粺璁块棶鏃ュ織鎯呭喌淇℃伅 鏁版嵁灞?@Author ruoyi */
public interface SysLogininforMapper extends BaseMapper<SysLogininfor> {

  List<SysLogininfor> selectList(SysLogininfor sysLogininfor);
}

