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

package cn.universal.admin.system.service;

import cn.universal.persistence.entity.admin.SysMenu;
import cn.universal.persistence.entity.admin.TreeSelect;
import cn.universal.persistence.entity.admin.vo.RouterVo;
import java.util.List;
import java.util.Set;

/** 鑿滃崟涓氬姟灞傛帴鍙?*/
public interface ISysMenuService {

  /**
   * 鏍规嵁鐢ㄦ埛鏌ヨ绯荤粺鑿滃崟鍒楄〃
   *
   * @param unionId 鐢ㄦ埛ID
   * @return 鑿滃崟鍒楄〃
   */
  public List<SysMenu> selectMenuList(String unionId);

  /**
   * 鏍规嵁鐢ㄦ埛鏌ヨ绯荤粺鑿滃崟鍒楄〃
   *
   * @param menu 鑿滃崟淇℃伅
   * @param unionId 鐢ㄦ埛unionId
   * @return 鑿滃崟鍒楄〃
   */
  public List<SysMenu> selectMenuList(SysMenu menu, String unionId);

  /**
   * 鏍规嵁鐢ㄦ埛ID鏌ヨ鏉冮檺
   *
   * @param unionId 鐢ㄦ埛unionId
   * @return 鏉冮檺鍒楄〃
   */
  public Set<String> selectMenuPermsByUserId(String unionId);

  /**
   * 鏍规嵁鐢ㄦ埛ID鏌ヨ鑿滃崟鏍戜俊鎭?   *
   * @param unionId 鐢ㄦ埛unionId
   * @return 鑿滃崟鍒楄〃
   */
  public List<SysMenu> selectMenuTreeByUnionId(String unionId);

  /**
   * 鏍规嵁瑙掕壊ID鏌ヨ鑿滃崟鏍戜俊鎭?   *
   * @param roleId 瑙掕壊ID
   * @return 閫変腑鑿滃崟鍒楄〃
   */
  public List<Long> selectMenuListByRoleId(Long roleId);

  /**
   * 鏋勫缓鍓嶇璺敱鎵€闇€瑕佺殑鑿滃崟
   *
   * @param menus 鑿滃崟鍒楄〃
   * @return 璺敱鍒楄〃
   */
  public List<RouterVo> buildMenus(List<SysMenu> menus);

  /**
   * 鏋勫缓鍓嶇鎵€闇€瑕佹爲缁撴瀯
   *
   * @param menus 鑿滃崟鍒楄〃
   * @return 鏍戠粨鏋勫垪琛?   */
  public List<SysMenu> buildMenuTree(List<SysMenu> menus);

  /**
   * 鏋勫缓鍓嶇鎵€闇€瑕佷笅鎷夋爲缁撴瀯
   *
   * @param menus 鑿滃崟鍒楄〃
   * @return 涓嬫媺鏍戠粨鏋勫垪琛?   */
  public List<TreeSelect> buildMenuTreeSelect(List<SysMenu> menus);

  /**
   * 鏍规嵁鑿滃崟ID鏌ヨ淇℃伅
   *
   * @param menuId 鑿滃崟ID
   * @return 鑿滃崟淇℃伅
   */
  public SysMenu selectMenuById(Long menuId);

  /**
   * 鏄惁瀛樺湪鑿滃崟瀛愯妭鐐?   *
   * @param menuId 鑿滃崟ID
   * @return 缁撴灉 true 瀛樺湪 false 涓嶅瓨鍦?   */
  public boolean hasChildByMenuId(Long menuId);

  /**
   * 鏌ヨ鑿滃崟鏄惁瀛樺湪瑙掕壊
   *
   * @param menuId 鑿滃崟ID
   * @return 缁撴灉 true 瀛樺湪 false 涓嶅瓨鍦?   */
  public boolean checkMenuExistRole(Long menuId);

  /**
   * 鏂板淇濆瓨鑿滃崟淇℃伅
   *
   * @param menu 鑿滃崟淇℃伅
   * @return 缁撴灉
   */
  public int insertMenu(SysMenu menu);

  /**
   * 淇敼淇濆瓨鑿滃崟淇℃伅
   *
   * @param menu 鑿滃崟淇℃伅
   * @return 缁撴灉
   */
  public int updateMenu(SysMenu menu);

  /**
   * 鍒犻櫎鑿滃崟绠＄悊淇℃伅
   *
   * @param menuId 鑿滃崟ID
   * @return 缁撴灉
   */
  public int deleteMenuById(Long menuId);

  /**
   * 鏍￠獙鑿滃崟鍚嶇О鏄惁鍞竴
   *
   * @param menu 鑿滃崟淇℃伅
   * @return 缁撴灉
   */
  public String checkMenuNameUnique(SysMenu menu);

  /**
   * 鎵ц鑿滃崟鑴氭湰
   *
   * @param sql 鑿滃崟鑴氭湰
   */
  void execMenuSql(String sql);
}

