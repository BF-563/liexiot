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

package cn.universal.admin.system.service.impl;

import cn.hutool.core.lang.Validator;
import cn.hutool.core.util.StrUtil;
import cn.universal.admin.system.service.ISysMenuService;
import cn.universal.common.constant.Constants;
import cn.universal.common.constant.IoTUserConstants;
import cn.universal.persistence.entity.IoTUser;
import cn.universal.persistence.entity.admin.SysMenu;
import cn.universal.persistence.entity.admin.SysRole;
import cn.universal.persistence.entity.admin.SysRoleMenu;
import cn.universal.persistence.entity.admin.TreeSelect;
import cn.universal.persistence.entity.admin.vo.MetaVo;
import cn.universal.persistence.entity.admin.vo.RouterVo;
import cn.universal.persistence.mapper.admin.SysMenuMapper;
import cn.universal.persistence.mapper.admin.SysRoleMapper;
import cn.universal.persistence.mapper.admin.SysRoleMenuMapper;
import cn.universal.security.service.IoTUserService;
import jakarta.annotation.Resource;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.LinkedList;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

/** 鑿滃崟 涓氬姟灞傚鐞?@Author ruoyi */
@Service
public class SysMenuServiceImpl implements ISysMenuService {

  public static final String PREMISSION_STRING = "perms[\"{0}\"]";

  @Resource private SysRoleMapper roleMapper;

  @Resource private SysRoleMenuMapper roleMenuMapper;
  @Resource private SysMenuMapper menuMapper;
  @Resource private IoTUserService ioTUserService;

  /**
   * 鏍规嵁鐢ㄦ埛鏌ヨ绯荤粺鑿滃崟鍒楄〃
   *
   * @param unionId 鐢ㄦ埛unionId
   * @return 鑿滃崟鍒楄〃
   */
  @Override
  public List<SysMenu> selectMenuList(String unionId) {
    return selectMenuList(new SysMenu(), unionId);
  }

  /**
   * 鏌ヨ绯荤粺鑿滃崟鍒楄〃
   *
   * @param menu 鑿滃崟淇℃伅
   * @return 鑿滃崟鍒楄〃
   */
  @Override
  @Transactional
  public List<SysMenu> selectMenuList(SysMenu menu, String unionId) {
    List<SysMenu> menuList = null;
    // 绠＄悊鍛樻樉绀烘墍鏈夎彍鍗曚俊鎭?    IoTUser iotUser = ioTUserService.selectUserByUnionId(unionId);
    if (iotUser.isAdmin()) {
      menuList = menuMapper.selectMenuList(menu);
    } else {
      menu.getParams().put("unionId", unionId);
      menuList = menuMapper.selectMenuListByUserId(menu);
    }
    return menuList;
  }

  /**
   * 鏍规嵁鐢ㄦ埛ID鏌ヨ鏉冮檺
   *
   * @param unionId 鐢ㄦ埛unionId
   * @return 鏉冮檺鍒楄〃
   */
  @Override
  public Set<String> selectMenuPermsByUserId(String unionId) {
    List<String> perms = menuMapper.selectMenuPermsByUserId(unionId);
    Set<String> permsSet = new HashSet<>();
    for (String perm : perms) {
      if (Validator.isNotEmpty(perm)) {
        permsSet.addAll(Arrays.asList(perm.trim().split(",")));
      }
    }
    return permsSet;
  }

  @Override
  public List<SysMenu> selectMenuTreeByUnionId(String unionId) {
    List<SysMenu> menus = null;
    IoTUser iotUser = ioTUserService.selectUserByUnionId(unionId);
    if (iotUser.isAdmin()) {
      menus = menuMapper.selectMenuTreeAll();
    } else {
      menus = menuMapper.selectMenuTreeByUnionId(unionId);
    }
    return getChildPerms(menus, 0);
  }

  /**
   * 鏍规嵁瑙掕壊ID鏌ヨ鑿滃崟鏍戜俊鎭?   *
   * @param roleId 瑙掕壊ID
   * @return 閫変腑鑿滃崟鍒楄〃
   */
  @Override
  public List<Long> selectMenuListByRoleId(Long roleId) {
    SysRole role = roleMapper.selectByPrimaryKey(roleId);
    return menuMapper.selectMenuListByRoleId(roleId, role.getMenuCheckStrictly());
  }

  /**
   * 鏋勫缓鍓嶇璺敱鎵€闇€瑕佺殑鑿滃崟
   *
   * @param menus 鑿滃崟鍒楄〃
   * @return 璺敱鍒楄〃
   */
  @Override
  public List<RouterVo> buildMenus(List<SysMenu> menus) {
    List<RouterVo> routers = new LinkedList<RouterVo>();
    for (SysMenu menu : menus) {
      RouterVo router = new RouterVo();
      router.setHidden("1".equals(menu.getVisible()));
      router.setName(getRouteName(menu));
      router.setPath(getRouterPath(menu));
      router.setComponent(getComponent(menu));
      router.setMeta(
          new MetaVo(
              menu.getMenuName(),
              menu.getIcon(),
              StrUtil.equals("1", menu.getIsCache()),
              menu.getPath()));
      List<SysMenu> cMenus = menu.getChildren();
      if (!cMenus.isEmpty() && IoTUserConstants.TYPE_DIR.equals(menu.getMenuType())) {
        router.setAlwaysShow(true);
        router.setRedirect("noRedirect");
        router.setChildren(buildMenus(cMenus));
      } else if (isMenuFrame(menu)) {
        router.setMeta(null);
        List<RouterVo> childrenList = new ArrayList<RouterVo>();
        RouterVo children = new RouterVo();
        children.setPath(menu.getPath());
        children.setComponent(menu.getComponent());
        children.setName(StrUtil.upperFirst(menu.getPath()));
        children.setMeta(
            new MetaVo(
                menu.getMenuName(),
                menu.getIcon(),
                StrUtil.equals("1", menu.getIsCache()),
                menu.getPath()));
        childrenList.add(children);
        router.setChildren(childrenList);
      } else if (menu.getParentId().intValue() == 0 && isInnerLink(menu)) {
        router.setMeta(new MetaVo(menu.getMenuName(), menu.getIcon()));
        router.setPath("/inner");
        List<RouterVo> childrenList = new ArrayList<RouterVo>();
        RouterVo children = new RouterVo();
        String routerPath = StringUtils.replace(menu.getPath(), Constants.HTTP, "");
        routerPath = StringUtils.replace(routerPath, Constants.HTTPS, "");
        children.setPath(routerPath);
        children.setComponent(IoTUserConstants.INNER_LINK);
        children.setName(StrUtil.upperFirst(routerPath));
        children.setMeta(new MetaVo(menu.getMenuName(), menu.getIcon(), menu.getPath()));
        childrenList.add(children);
        router.setChildren(childrenList);
      }
      routers.add(router);
    }
    return routers;
  }

  /**
   * 鏋勫缓鍓嶇鎵€闇€瑕佹爲缁撴瀯
   *
   * @param menus 鑿滃崟鍒楄〃
   * @return 鏍戠粨鏋勫垪琛?   */
  @Override
  public List<SysMenu> buildMenuTree(List<SysMenu> menus) {
    List<SysMenu> returnList = new ArrayList<SysMenu>();
    List<Long> tempList = new ArrayList<Long>();
    for (SysMenu dept : menus) {
      tempList.add(dept.getMenuId());
    }
    for (SysMenu menu : menus) {
      // 濡傛灉鏄《绾ц妭鐐? 閬嶅巻璇ョ埗鑺傜偣鐨勬墍鏈夊瓙鑺傜偣
      if (!tempList.contains(menu.getParentId())) {
        recursionFn(menus, menu);
        returnList.add(menu);
      }
    }
    if (returnList.isEmpty()) {
      returnList = menus;
    }
    return returnList;
  }

  /**
   * 鏋勫缓鍓嶇鎵€闇€瑕佷笅鎷夋爲缁撴瀯
   *
   * @param menus 鑿滃崟鍒楄〃
   * @return 涓嬫媺鏍戠粨鏋勫垪琛?   */
  @Override
  public List<TreeSelect> buildMenuTreeSelect(List<SysMenu> menus) {
    List<SysMenu> menuTrees = buildMenuTree(menus);
    return menuTrees.stream().map(TreeSelect::new).collect(Collectors.toList());
  }

  /**
   * 鏍规嵁鑿滃崟ID鏌ヨ淇℃伅
   *
   * @param menuId 鑿滃崟ID
   * @return 鑿滃崟淇℃伅
   */
  @Override
  public SysMenu selectMenuById(Long menuId) {
    return menuMapper.selectByPrimaryKey(menuId);
  }

  /**
   * 鏄惁瀛樺湪鑿滃崟瀛愯妭鐐?   *
   * @param menuId 鑿滃崟ID
   * @return 缁撴灉
   */
  @Override
  public boolean hasChildByMenuId(Long menuId) {
    int result = menuMapper.selectCount(SysMenu.builder().parentId(menuId).build());
    return result > 0;
  }

  /**
   * 鏌ヨ鑿滃崟浣跨敤鏁伴噺
   *
   * @param menuId 鑿滃崟ID
   * @return 缁撴灉
   */
  @Override
  public boolean checkMenuExistRole(Long menuId) {
    int result = roleMenuMapper.selectCount(SysRoleMenu.builder().menuId(menuId).build());
    return result > 0;
  }

  /**
   * 鏂板淇濆瓨鑿滃崟淇℃伅
   *
   * @param menu 鑿滃崟淇℃伅
   * @return 缁撴灉
   */
  @Override
  public int insertMenu(SysMenu menu) {
    return menuMapper.insert(menu);
  }

  /**
   * 淇敼淇濆瓨鑿滃崟淇℃伅
   *
   * @param menu 鑿滃崟淇℃伅
   * @return 缁撴灉
   */
  @Override
  public int updateMenu(SysMenu menu) {
    return menuMapper.updateByPrimaryKey(menu);
  }

  /**
   * 鍒犻櫎鑿滃崟绠＄悊淇℃伅
   *
   * @param menuId 鑿滃崟ID
   * @return 缁撴灉
   */
  @Override
  public int deleteMenuById(Long menuId) {
    return menuMapper.deleteByPrimaryKey(menuId);
  }

  /**
   * 鏍￠獙鑿滃崟鍚嶇О鏄惁鍞竴
   *
   * @param menu 鑿滃崟淇℃伅
   * @return 缁撴灉
   */
  @Override
  public String checkMenuNameUnique(SysMenu menu) {
    Long menuId = Validator.isNull(menu.getMenuId()) ? -1L : menu.getMenuId();
    List<SysMenu> info =
        menuMapper.selectMenuList(
            SysMenu.builder().menuName(menu.getMenuName()).parentId(menu.getParentId()).build());
    if (!CollectionUtils.isEmpty(info)
        && info.get(0).getMenuId().longValue() != menuId.longValue()) {
      return IoTUserConstants.NOT_UNIQUE;
    }
    return IoTUserConstants.UNIQUE;
  }

  /**
   * 鑾峰彇璺敱鍚嶇О
   *
   * @param menu 鑿滃崟淇℃伅
   * @return 璺敱鍚嶇О
   */
  public String getRouteName(SysMenu menu) {
    String routerName = StrUtil.upperFirst(menu.getPath());
    // 闈炲閾惧苟涓旀槸涓€绾х洰褰曪紙绫诲瀷涓虹洰褰曪級
    if (isMenuFrame(menu)) {
      routerName = StrUtil.EMPTY;
    }
    return routerName;
  }

  /**
   * 鑾峰彇璺敱鍦板潃
   *
   * @param menu 鑿滃崟淇℃伅
   * @return 璺敱鍦板潃
   */
  public String getRouterPath(SysMenu menu) {
    String routerPath = menu.getPath();
    // 鍐呴摼鎵撳紑澶栫綉鏂瑰紡
    if (menu.getParentId().intValue() != 0 && isInnerLink(menu)) {
      routerPath = StringUtils.replace(routerPath, Constants.HTTP, "");
      routerPath = StringUtils.replace(routerPath, Constants.HTTPS, "");
    }
    // 闈炲閾惧苟涓旀槸涓€绾х洰褰曪紙绫诲瀷涓虹洰褰曪級
    if (0 == menu.getParentId().intValue()
        && IoTUserConstants.TYPE_DIR.equals(menu.getMenuType())
        && IoTUserConstants.NO_FRAME.equals(menu.getIsFrame())) {
      routerPath = "/" + menu.getPath();
    }
    // 闈炲閾惧苟涓旀槸涓€绾х洰褰曪紙绫诲瀷涓鸿彍鍗曪級
    else if (isMenuFrame(menu)) {
      routerPath = "/";
    }
    return routerPath;
  }

  /**
   * 鑾峰彇缁勪欢淇℃伅
   *
   * @param menu 鑿滃崟淇℃伅
   * @return 缁勪欢淇℃伅
   */
  public String getComponent(SysMenu menu) {
    String component = IoTUserConstants.LAYOUT;
    if (StrUtil.isNotEmpty(menu.getComponent()) && !isMenuFrame(menu)) {
      component = menu.getComponent();
    } else if (StrUtil.isEmpty(menu.getComponent())
        && menu.getParentId().intValue() != 0
        && isInnerLink(menu)) {
      component = IoTUserConstants.INNER_LINK;
    } else if (StrUtil.isEmpty(menu.getComponent()) && isParentView(menu)) {
      component = IoTUserConstants.PARENT_VIEW;
    }
    return component;
  }

  /**
   * 鏄惁涓鸿彍鍗曞唴閮ㄨ烦杞?   *
   * @param menu 鑿滃崟淇℃伅
   * @return 缁撴灉
   */
  public boolean isMenuFrame(SysMenu menu) {
    return menu.getParentId().intValue() == 0
        && IoTUserConstants.TYPE_MENU.equals(menu.getMenuType())
        && menu.getIsFrame().equals(IoTUserConstants.NO_FRAME);
  }

  /**
   * 鏄惁涓哄唴閾剧粍浠?   *
   * @param menu 鑿滃崟淇℃伅
   * @return 缁撴灉
   */
  public boolean isInnerLink(SysMenu menu) {
    return menu.getIsFrame().equals(IoTUserConstants.NO_FRAME) && Validator.isUrl(menu.getPath());
  }

  /**
   * 鏄惁涓簆arent_view缁勪欢
   *
   * @param menu 鑿滃崟淇℃伅
   * @return 缁撴灉
   */
  public boolean isParentView(SysMenu menu) {
    return menu.getParentId().intValue() != 0
        && IoTUserConstants.TYPE_DIR.equals(menu.getMenuType());
  }

  /**
   * 鏍规嵁鐖惰妭鐐圭殑ID鑾峰彇鎵€鏈夊瓙鑺傜偣
   *
   * @param list 鍒嗙被琛?   * @param parentId 浼犲叆鐨勭埗鑺傜偣ID
   * @return String
   */
  public List<SysMenu> getChildPerms(List<SysMenu> list, int parentId) {
    List<SysMenu> returnList = new ArrayList<SysMenu>();
    for (SysMenu t : list) {
      // 涓€銆佹牴鎹紶鍏ョ殑鏌愪釜鐖惰妭鐐笽D,閬嶅巻璇ョ埗鑺傜偣鐨勬墍鏈夊瓙鑺傜偣
      if (t.getParentId() == parentId) {
        recursionFn(list, t);
        returnList.add(t);
      }
    }
    return returnList;
  }

  /** 閫掑綊鍒楄〃 */
  private void recursionFn(List<SysMenu> list, SysMenu t) {
    // 寰楀埌瀛愯妭鐐瑰垪琛?    List<SysMenu> childList = getChildList(list, t);
    t.setChildren(childList);
    for (SysMenu tChild : childList) {
      if (hasChild(list, tChild)) {
        recursionFn(list, tChild);
      }
    }
  }

  /** 寰楀埌瀛愯妭鐐瑰垪琛?*/
  private List<SysMenu> getChildList(List<SysMenu> list, SysMenu t) {
    List<SysMenu> tlist = new ArrayList<SysMenu>();
    for (SysMenu n : list) {
      if (n.getParentId().longValue() == t.getMenuId().longValue()) {
        tlist.add(n);
      }
    }
    return tlist;
  }

  /** 鍒ゆ柇鏄惁鏈夊瓙鑺傜偣 */
  private boolean hasChild(List<SysMenu> list, SysMenu t) {
    return getChildList(list, t).size() > 0;
  }

  /**
   * 鎵ц鑿滃崟鑴氭湰
   *
   * @param sql 鑿滃崟鑴氭湰
   */
  @Override
  public void execMenuSql(String sql) {
    menuMapper.execMenuSql(sql);
  }
}

