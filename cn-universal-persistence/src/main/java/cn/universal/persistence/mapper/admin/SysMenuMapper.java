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
import cn.universal.persistence.entity.admin.SysMenu;
import java.util.List;
import org.apache.ibatis.annotations.Param;

/** 鑿滃崟琛?鏁版嵁灞?@Author ruoyi */
// @Mapper
public interface SysMenuMapper extends BaseMapper<SysMenu> {

  /**
   * 鏍规嵁鐢ㄦ埛鎵€鏈夋潈闄?   *
   * @return 鏉冮檺鍒楄〃
   */
  public List<String> selectMenuPerms();

  /** 鎸夋潯浠舵煡璇㈢郴缁熻彍鍗曞垪琛?*/
  public List<SysMenu> selectMenuList(SysMenu menu);

  /**
   * 鏍规嵁鐢ㄦ埛鏌ヨ绯荤粺鑿滃崟鍒楄〃
   *
   * @param menu 鑿滃崟淇℃伅
   * @return 鑿滃崟鍒楄〃
   */
  public List<SysMenu> selectMenuListByUserId(SysMenu menu);

  /**
   * 鏍规嵁鐢ㄦ埛ID鏌ヨ鏉冮檺
   *
   * @param unionId 鐢ㄦ埛unionId
   * @return 鏉冮檺鍒楄〃
   */
  public List<String> selectMenuPermsByUserId(String unionId);

  /**
   * 鏍规嵁鐢ㄦ埛ID鏌ヨ鑿滃崟
   *
   * @return 鑿滃崟鍒楄〃
   */
  public List<SysMenu> selectMenuTreeAll();

  /**
   * 鏍规嵁鐢ㄦ埛ID鏌ヨ鑿滃崟
   *
   * @param unionId 鐢ㄦ埛ID
   * @return 鑿滃崟鍒楄〃
   */
  public List<SysMenu> selectMenuTreeByUnionId(@Param("unionId") String unionId);

  /**
   * 鏍规嵁瑙掕壊ID鏌ヨ鑿滃崟鏍戜俊鎭?   *
   * @param roleId 瑙掕壊ID
   * @param menuCheckStrictly 鑿滃崟鏍戦€夋嫨椤规槸鍚﹀叧鑱旀樉绀?   * @return 閫変腑鑿滃崟鍒楄〃
   */
  public List<Long> selectMenuListByRoleId(
      @Param("roleId") Long roleId, @Param("menuCheckStrictly") boolean menuCheckStrictly);

  /**
   * 鎵ц鑿滃崟鑴氭湰
   *
   * @param sql 鑿滃崟鑴氭湰
   * @return 杩斿洖null
   */
  Integer execMenuSql(@Param("sql") String sql);
}

