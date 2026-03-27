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

package cn.universal.ossm.mapper;

import cn.universal.ossm.entity.SysOss;
import cn.universal.persistence.common.BaseMapper;
import java.util.Collection;
import java.util.List;

/** 鏂囦欢涓婁紶 鏁版嵁灞?@Author Lion Li */
public interface SysOssMapper extends BaseMapper<SysOss> {

  List<SysOss> listByIds(Collection<Long> ids);

  List<SysOss> listByUrls(String[] urls);

  int removeByIds(Collection<Long> ids);

  int removeByUrls(String[] ids);
}

