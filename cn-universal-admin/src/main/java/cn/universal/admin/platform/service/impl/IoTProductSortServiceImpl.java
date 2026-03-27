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

package cn.universal.admin.platform.service.impl;

import cn.hutool.core.util.StrUtil;
import cn.universal.admin.platform.service.IIoTProductSortService;
import cn.universal.persistence.entity.IoTProductSort;
import cn.universal.persistence.entity.bo.RuleModelBO.IoTProductSortBO;
import cn.universal.persistence.mapper.IoTProductSortMapper;
import cn.universal.security.utils.SecurityUtils;
import jakarta.annotation.Resource;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 浜у搧鍒嗙被Service涓氬姟灞傚鐞?@Author gitee.com/LiexIoT
 *
 * @since 2025-12-29
 */
@Slf4j
@Service
public class IoTProductSortServiceImpl implements IIoTProductSortService {

  @Resource private IoTProductSortMapper ioTProductSortMapper;

  /**
   * 鏌ヨ浜у搧鍒嗙被
   *
   * @param id 浜у搧鍒嗙被涓婚敭
   * @return 浜у搧鍒嗙被
   */
  @Override
  public IoTProductSort selectDevProductSortById(String id) {
    if (StrUtil.isBlank(id)) {
      log.warn("鏌ヨ浜у搧鍒嗙被鏃禝D涓虹┖");
      return null;
    }
    return ioTProductSortMapper.selectDevProductSortById(id);
  }

  /**
   * 鏌ヨ浜у搧鍒嗙被鍒楄〃
   *
   * @param ioTProductSort 浜у搧鍒嗙被鏌ヨ鏉′欢
   * @return 浜у搧鍒嗙被鍒楄〃
   */
  @Override
  public List<IoTProductSort> selectDevProductSortList(IoTProductSort ioTProductSort) {
    return ioTProductSortMapper.selectDevProductSortList(ioTProductSort);
  }

  /**
   * 鏂板浜у搧鍒嗙被
   *
   * @param ioTProductSort 浜у搧鍒嗙被
   * @return 缁撴灉
   */
  @Override
  @Transactional(rollbackFor = Exception.class)
  public int insertDevProductSort(IoTProductSort ioTProductSort) {
    // 鍙傛暟楠岃瘉
    if (ioTProductSort == null) {
      throw new IllegalArgumentException("浜у搧鍒嗙被淇℃伅涓嶈兘涓虹┖");
    }
    if (StrUtil.isBlank(ioTProductSort.getClassifiedName())) {
      throw new IllegalArgumentException("鍒嗙被鍚嶇О涓嶈兘涓虹┖");
    }
    if (StrUtil.isBlank(ioTProductSort.getParentId())) {
      throw new IllegalArgumentException("鐖跺垎绫籌D涓嶈兘涓虹┖");
    }

    // 妫€鏌ュ垎绫诲悕绉版槸鍚﹂噸澶?    if (isClassNameExists(ioTProductSort.getClassifiedName(), ioTProductSort.getParentId(), null)) {
      throw new IllegalArgumentException("鍚岀骇鍒嗙被涓嬪凡瀛樺湪鐩稿悓鍚嶇О鐨勫垎绫?);
    }

    // 鐢熸垚鍒嗙被ID
    String newId = generateProductSortId(ioTProductSort.getParentId());
    ioTProductSort.setId(newId);

    // 璁剧疆榛樿鍊?    ioTProductSort.setHasChild(0);
    ioTProductSort.setCreateTime(new Date());
    ioTProductSort.setCreateBy(SecurityUtils.getUnionId());

    // 鎻掑叆鏂板垎绫?    int result = ioTProductSortMapper.insertDevProductSort(ioTProductSort);

    // 鏇存柊鐖跺垎绫荤殑hasChild鐘舵€?    updateParentHasChildStatus(ioTProductSort.getParentId());

    log.info(
        "鏂板浜у搧鍒嗙被鎴愬姛: id={}, name={}, parentId={}",
        newId,
        ioTProductSort.getClassifiedName(),
        ioTProductSort.getParentId());

    return result;
  }

  /**
   * 淇敼浜у搧鍒嗙被
   *
   * @param ioTProductSort 浜у搧鍒嗙被
   * @return 缁撴灉
   */
  @Override
  @Transactional(rollbackFor = Exception.class)
  public int updateDevProductSort(IoTProductSort ioTProductSort) {
    // 鍙傛暟楠岃瘉
    if (ioTProductSort == null || StrUtil.isBlank(ioTProductSort.getId())) {
      throw new IllegalArgumentException("浜у搧鍒嗙被ID涓嶈兘涓虹┖");
    }
    if (StrUtil.isBlank(ioTProductSort.getClassifiedName())) {
      throw new IllegalArgumentException("鍒嗙被鍚嶇О涓嶈兘涓虹┖");
    }

    // 妫€鏌ュ垎绫绘槸鍚﹀瓨鍦?    IoTProductSort existingSort =
        ioTProductSortMapper.selectDevProductSortById(ioTProductSort.getId());
    if (existingSort == null) {
      throw new IllegalArgumentException("瑕佷慨鏀圭殑浜у搧鍒嗙被涓嶅瓨鍦?);
    }

    // 妫€鏌ュ垎绫诲悕绉版槸鍚﹂噸澶嶏紙鎺掗櫎鑷繁锛?    if (isClassNameExists(
        ioTProductSort.getClassifiedName(), existingSort.getParentId(), ioTProductSort.getId())) {
      throw new IllegalArgumentException("鍚岀骇鍒嗙被涓嬪凡瀛樺湪鐩稿悓鍚嶇О鐨勫垎绫?);
    }

    // 涓嶅厑璁镐慨鏀圭埗鍒嗙被锛堥伩鍏嶅鏉傜殑鏍戠粨鏋勫彉鏇达級
    if (!existingSort.getParentId().equals(ioTProductSort.getParentId())) {
      throw new IllegalArgumentException("涓嶅厑璁镐慨鏀瑰垎绫荤殑鐖剁骇鍏崇郴");
    }

    // 鏇存柊鍒嗙被淇℃伅
    int result = ioTProductSortMapper.updateDevProductSort(ioTProductSort);

    log.info(
        "淇敼浜у搧鍒嗙被鎴愬姛: id={}, name={}", ioTProductSort.getId(), ioTProductSort.getClassifiedName());

    return result;
  }

  /**
   * 鎵归噺鍒犻櫎浜у搧鍒嗙被
   *
   * @param ids 闇€瑕佸垹闄ょ殑浜у搧鍒嗙被涓婚敭鏁扮粍
   * @return 缁撴灉
   */
  @Override
  @Transactional(rollbackFor = Exception.class)
  @CacheEvict(
      cacheNames = {"iot_all_dev_product_list", "iot_dev_product_list"},
      allEntries = true)
  public int deleteDevProductSortByIds(String[] ids) {
    if (ids == null || ids.length == 0) {
      throw new IllegalArgumentException("鍒犻櫎鐨勪骇鍝佸垎绫籌D涓嶈兘涓虹┖");
    }

    int totalDeleted = 0;
    for (String id : ids) {
      if (StrUtil.isNotBlank(id)) {
        totalDeleted += deleteDevProductSortById(id);
      }
    }

    log.info("鎵归噺鍒犻櫎浜у搧鍒嗙被瀹屾垚: 鍒犻櫎鏁伴噺={}", totalDeleted);
    return totalDeleted;
  }

  /**
   * 鍒犻櫎浜у搧鍒嗙被淇℃伅
   *
   * @param id 浜у搧鍒嗙被涓婚敭
   * @return 缁撴灉
   */
  @Override
  @Transactional(rollbackFor = Exception.class)
  public int deleteDevProductSortById(String id) {
    if (StrUtil.isBlank(id)) {
      throw new IllegalArgumentException("鍒犻櫎鐨勪骇鍝佸垎绫籌D涓嶈兘涓虹┖");
    }

    // 妫€鏌ュ垎绫绘槸鍚﹀瓨鍦?    IoTProductSort ioTProductSort = ioTProductSortMapper.selectDevProductSortById(id);
    if (ioTProductSort == null) {
      throw new IllegalArgumentException("瑕佸垹闄ょ殑浜у搧鍒嗙被涓嶅瓨鍦?);
    }

    // 妫€鏌ユ槸鍚︽湁瀛愬垎绫?    List<IoTProductSort> children = ioTProductSortMapper.getListByParentId(id);
    if (!children.isEmpty()) {
      throw new IllegalArgumentException("璇ュ垎绫讳笅杩樻湁瀛愬垎绫伙紝璇峰厛鍒犻櫎瀛愬垎绫?);
    }

    // 鍒犻櫎鍒嗙被
    int result = ioTProductSortMapper.deleteDevProductSortById(id);

    // 鏇存柊鐖跺垎绫荤殑hasChild鐘舵€?    updateParentHasChildStatus(ioTProductSort.getParentId());

    log.info("鍒犻櫎浜у搧鍒嗙被鎴愬姛: id={}, name={}", id, ioTProductSort.getClassifiedName());

    return result;
  }

  /**
   * 鏋勫缓鍓嶇鎵€闇€瑕佹爲缁撴瀯
   *
   * @param ioTProductSortList 鑿滃崟鍒楄〃
   * @return 鏍戠粨鏋勫垪琛?   */
  @Override
  public List<IoTProductSort> buildProductSortTree(List<IoTProductSort> ioTProductSortList) {
    if (ioTProductSortList == null || ioTProductSortList.isEmpty()) {
      return new ArrayList<>();
    }

    // 鏋勫缓ID鏄犲皠
    List<String> allIds =
        ioTProductSortList.stream().map(IoTProductSort::getId).collect(Collectors.toList());

    // 鎵惧嚭鏍硅妭鐐?    List<IoTProductSort> rootNodes =
        ioTProductSortList.stream()
            .filter(sort -> !allIds.contains(sort.getParentId()) || "0".equals(sort.getParentId()))
            .collect(Collectors.toList());

    // 閫掑綊鏋勫缓鏍戠粨鏋?    for (IoTProductSort rootNode : rootNodes) {
      buildTreeRecursively(ioTProductSortList, rootNode);
    }

    return rootNodes.isEmpty() ? ioTProductSortList : rootNodes;
  }

  /**
   * 鐢熸垚浜у搧鍒嗙被ID
   *
   * @param parentId 鐖跺垎绫籌D
   * @return 鏂扮殑鍒嗙被ID
   */
  private String generateProductSortId(String parentId) {
    List<IoTProductSort> siblings = ioTProductSortMapper.getListByParentId(parentId);
    if ("0".equals(parentId)) {
      parentId = StrUtil.EMPTY;
    }
    if (siblings.isEmpty()) {
      // 濡傛灉鏄涓€涓瓙鍒嗙被锛屼娇鐢ㄧ埗ID + 100
      return parentId + "100";
    } else {
      // 鎵惧埌鏈€澶х殑ID骞跺姞1
      long maxId =
          siblings.stream()
              .mapToLong(
                  sort -> {
                    try {
                      return Long.parseLong(sort.getId());
                    } catch (NumberFormatException e) {
                      return 0L;
                    }
                  })
              .max()
              .orElse(0L);

      return String.valueOf(maxId + 1);
    }
  }

  /**
   * 妫€鏌ュ悓绾у垎绫讳笅鏄惁瀛樺湪鐩稿悓鍚嶇О
   *
   * @param className 鍒嗙被鍚嶇О
   * @param parentId 鐖跺垎绫籌D
   * @param excludeId 鎺掗櫎鐨勫垎绫籌D锛堢敤浜庢洿鏂版椂鎺掗櫎鑷繁锛?   * @return 鏄惁瀛樺湪
   */
  private boolean isClassNameExists(String className, String parentId, String excludeId) {
    List<IoTProductSort> siblings = ioTProductSortMapper.getListByParentId(parentId);

    return siblings.stream()
        .anyMatch(
            sort -> className.equals(sort.getClassifiedName()) && !sort.getId().equals(excludeId));
  }

  /**
   * 鏇存柊鐖跺垎绫荤殑hasChild鐘舵€?   *
   * @param parentId 鐖跺垎绫籌D
   */
  private void updateParentHasChildStatus(String parentId) {
    if ("0".equals(parentId)) {
      return; // 鏍瑰垎绫讳笉闇€瑕佹洿鏂?    }

    IoTProductSort parent = ioTProductSortMapper.selectDevProductSortById(parentId);
    if (parent != null) {
      List<IoTProductSort> children = ioTProductSortMapper.getListByParentId(parentId);
      int hasChild = children.isEmpty() ? 0 : 1;

      if (parent.getHasChild() != hasChild) {
        parent.setHasChild(hasChild);
        ioTProductSortMapper.updateDevProductSort(parent);
      }
    }
  }

  /**
   * 閫掑綊鏋勫缓鏍戠粨鏋?   *
   * @param allNodes 鎵€鏈夎妭鐐?   * @param currentNode 褰撳墠鑺傜偣
   */
  private void buildTreeRecursively(List<IoTProductSort> allNodes, IoTProductSort currentNode) {
    List<IoTProductSort> children =
        allNodes.stream()
            .filter(node -> currentNode.getId().equals(node.getParentId()))
            .collect(Collectors.toList());

    if (!children.isEmpty()) {
      currentNode.setChildren(children);
      // 閫掑綊澶勭悊瀛愯妭鐐?      for (IoTProductSort child : children) {
        buildTreeRecursively(allNodes, child);
      }
    }
  }

  // ==================== 鏂板鐨凚O鏂规硶瀹炵幇 ====================

  /**
   * 鏂板浜у搧鍒嗙被锛堜娇鐢˙O锛?   *
   * @param bo 浜у搧鍒嗙被涓氬姟瀵硅薄
   * @return 缁撴灉
   */
  @Override
  public int insertDevProductSort(IoTProductSortBO bo) {
    if (bo == null) {
      throw new IllegalArgumentException("浜у搧鍒嗙被淇℃伅涓嶈兘涓虹┖");
    }

    // 澶勭悊parentId锛屽墠绔彲鑳戒紶鍏ユ暟瀛?锛岄渶瑕佽浆鎹负瀛楃涓?0"
    if ("0".equals(String.valueOf(bo.getParentId()))) {
      bo.setParentId("0");
    }

    IoTProductSort entity = bo.toEntity();
    return insertDevProductSort(entity);
  }

  /**
   * 淇敼浜у搧鍒嗙被锛堜娇鐢˙O锛?   *
   * @param bo 浜у搧鍒嗙被涓氬姟瀵硅薄
   * @return 缁撴灉
   */
  @Override
  public int updateDevProductSort(IoTProductSortBO bo) {
    if (bo == null) {
      throw new IllegalArgumentException("浜у搧鍒嗙被淇℃伅涓嶈兘涓虹┖");
    }

    // 澶勭悊parentId锛屽墠绔彲鑳戒紶鍏ユ暟瀛?锛岄渶瑕佽浆鎹负瀛楃涓?0"
    if ("0".equals(String.valueOf(bo.getParentId()))) {
      bo.setParentId("0");
    }

    IoTProductSort entity = bo.toEntity();
    return updateDevProductSort(entity);
  }

  /**
   * 鑾峰彇浜у搧鍒嗙被鏍戠粨鏋?   *
   * @return 鏍戠粨鏋勫垪琛?   */
  @Override
  public List<IoTProductSort> getProductSortTree() {
    // 鏌ヨ鎵€鏈夊垎绫?    List<IoTProductSort> allSorts =
        ioTProductSortMapper.selectDevProductSortList(new IoTProductSort());
    // 鏋勫缓鏍戠粨鏋?    return buildProductSortTree(allSorts);
  }
}

