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

package cn.universal.persistence.mapper.admin;

import cn.universal.persistence.common.BaseMapper;
import cn.universal.persistence.entity.admin.SysDictData;
import cn.universal.persistence.entity.admin.vo.SysDictDataVo;
import java.util.List;
import org.apache.ibatis.annotations.Param;

/** 瀛楀吀琛?鏁版嵁灞?@Author ruoyi */
public interface SysDictDataMapper extends BaseMapper<SysDictData> {

  List<SysDictData> selectDictData(SysDictDataVo sysDictData);

  List<SysDictData> selectDictDataByType(@Param("dictType") String dictType);
}

