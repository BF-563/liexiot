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
import cn.universal.persistence.entity.admin.SysRole;
import com.github.pagehelper.Page;
import io.lettuce.core.dynamic.annotation.Param;
import java.util.List;

/** 瑙掕壊琛?鏁版嵁灞?@Author ruoyi */
// @Mapper
public interface SysRoleMapper extends BaseMapper<SysRole> {

  Page<SysRole> selectPageRoleList(@Param("page") Page<SysRole> page, @Param("role") SysRole role);

  /**
   * 鏍规嵁鏉′欢鍒嗛〉鏌ヨ瑙掕壊鏁版嵁
   *
   * @param role 瑙掕壊淇℃伅
   * @return 瑙掕壊鏁版嵁闆嗗悎淇℃伅
   */
  public List<SysRole> selectRoleList(SysRole role);

  /**
   * 鏍规嵁鐢ㄦ埛ID鏌ヨ瑙掕壊
   *
   * @param unionId 鐢ㄦ埛unionId
   * @return 瑙掕壊鍒楄〃
   */
  public List<SysRole> selectRolePermissionByUnionId(String unionId);

  /**
   * 鏍规嵁鐢ㄦ埛ID鑾峰彇瑙掕壊閫夋嫨妗嗗垪琛?   *
   * @param unionId 鐢ㄦ埛unionId
   * @return 閫変腑瑙掕壊ID鍒楄〃
   */
  public List<Long> selectRoleListByUnionId(String unionId);
}

