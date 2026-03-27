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

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.lang.Validator;
import cn.universal.admin.common.utils.DictUtils;
import cn.universal.admin.system.service.ISysDictTypeService;
import cn.universal.common.constant.IoTUserConstants;
import cn.universal.common.exception.IoTException;
import cn.universal.persistence.entity.admin.SysDictData;
import cn.universal.persistence.entity.admin.SysDictType;
import cn.universal.persistence.mapper.admin.SysDictDataMapper;
import cn.universal.persistence.mapper.admin.SysDictTypeMapper;
import jakarta.annotation.Resource;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.context.ApplicationListener;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;
import tk.mybatis.mapper.entity.Example;

/** 瀛楀吀 涓氬姟灞傚鐞?@Author ruoyi */
@Service
public class SysDictTypeServiceImpl
    implements ISysDictTypeService, ApplicationListener<ApplicationReadyEvent> {

  @Resource private SysDictDataMapper dictDataMapper;
  @Resource private SysDictTypeMapper dictTypeMapper;

  /** 椤圭洰鍚姩鏃讹紝鍒濆鍖栧瓧鍏稿埌缂撳瓨 */
  @Override
  public void onApplicationEvent(ApplicationReadyEvent event) {
    //    loadingDictCache();
  }

  @Override
  //  @Cacheable(cacheNames = "selectPageDictTypeList", unless = "#result == null", keyGenerator =
  // "redisKeyGenerate")
  public List<SysDictType> selectPageDictTypeList(SysDictType dictType) {
    return dictTypeMapper.selectDictTypeList(dictType);
  }

  /**
   * 鏍规嵁鏉′欢鍒嗛〉鏌ヨ瀛楀吀绫诲瀷
   *
   * @param dictType 瀛楀吀绫诲瀷淇℃伅
   * @return 瀛楀吀绫诲瀷闆嗗悎淇℃伅
   */
  @Override
  //  @Cacheable(cacheNames = "selectDictTypeList", unless = "#result == null", keyGenerator =
  // "redisKeyGenerate")
  public List<SysDictType> selectDictTypeList(SysDictType dictType) {
    Map<String, Object> params = dictType.getParams();
    return dictTypeMapper.selectDictTypeList(dictType);
  }

  /**
   * 鏍规嵁鎵€鏈夊瓧鍏哥被鍨?   *
   * @return 瀛楀吀绫诲瀷闆嗗悎淇℃伅
   */
  @Override
  @Cacheable(
      cacheNames = "selectDictTypeAll",
      unless = "#result == null",
      keyGenerator = "redisKeyGenerate")
  public List<SysDictType> selectDictTypeAll() {
    return dictTypeMapper.selectAll();
  }

  /**
   * 鏍规嵁瀛楀吀绫诲瀷鏌ヨ瀛楀吀鏁版嵁
   *
   * @param dictType 瀛楀吀绫诲瀷
   * @return 瀛楀吀鏁版嵁闆嗗悎淇℃伅
   */
  @Override
  @Cacheable(cacheNames = "selectDictDataByType", key = "''+#dictType", unless = "#result == null")
  public List<SysDictData> selectDictDataByType(String dictType) {
    List<SysDictData> dictDatas = dictDataMapper.selectDictDataByType(dictType);
    if (CollUtil.isNotEmpty(dictDatas)) {
      return dictDatas;
    }
    return null;
  }

  /**
   * 鏍规嵁瀛楀吀绫诲瀷ID鏌ヨ淇℃伅
   *
   * @param dictId 瀛楀吀绫诲瀷ID
   * @return 瀛楀吀绫诲瀷
   */
  @Override
  @Cacheable(cacheNames = "selectDictTypeById", key = "''+#dictId", unless = "#result == null")
  public SysDictType selectDictTypeById(Long dictId) {
    return dictTypeMapper.selectByPrimaryKey(dictId);
  }

  /**
   * 鏍规嵁瀛楀吀绫诲瀷鏌ヨ淇℃伅
   *
   * @param dictType 瀛楀吀绫诲瀷
   * @return 瀛楀吀绫诲瀷
   */
  @Override
  @Cacheable(cacheNames = "selectDictTypeByType", key = "''+#dictType", unless = "#result == null")
  public SysDictType selectDictTypeByType(String dictType) {
    Example ex = new Example(SysDictType.class);
    ex.createCriteria().andEqualTo("dictType", dictType);
    return dictTypeMapper.selectOneByExample(ex);
  }

  /**
   * 鎵归噺鍒犻櫎瀛楀吀绫诲瀷淇℃伅
   *
   * @param dictIds 闇€瑕佸垹闄ょ殑瀛楀吀ID
   * @return 缁撴灉
   */
  @Override
  @CacheEvict(
      cacheNames = {
        "selectDictTypeList",
        "selectDictTypeAll",
        "selectDictDataByType",
        "selectDictTypeById",
        "selectDictTypeByType",
        "selectPageDictTypeList"
      },allEntries = true)
  public void deleteDictTypeByIds(Long[] dictIds) {
    for (Long dictId : dictIds) {
      SysDictType dictType = selectDictTypeById(dictId);
      Example ex = new Example(SysDictData.class);
      ex.createCriteria().andEqualTo("dictType", dictType.getDictType());
      if (dictDataMapper.selectCountByExample(ex) > 0) {
        throw new IoTException(String.format("%1$s宸插垎閰?涓嶈兘鍒犻櫎", dictType.getDictName()));
      }
      DictUtils.removeDictCache(dictType.getDictType());
    }
    List<Long> ids = Arrays.asList(dictIds);
    String ids1 = ids.stream().map(Object::toString).collect(Collectors.joining(","));
    dictTypeMapper.deleteByIds(ids1);
  }

  /** 鍔犺浇瀛楀吀缂撳瓨鏁版嵁 */
  @Override
  public void loadingDictCache() {
    List<SysDictType> dictTypeList = selectDictTypeAll();
    for (SysDictType dictType : dictTypeList) {
      dictDataMapper.selectDictDataByType(dictType.getDictType());
    }
  }

  /** 娓呯┖瀛楀吀缂撳瓨鏁版嵁 */
  @Override
  @CacheEvict(
      cacheNames = {
        "selectDictTypeList",
        "selectDictTypeAll",
        "selectDictDataByType",
        "selectDictTypeById",
        "selectDictTypeByType",
        "selectPageDictTypeList"
      },allEntries = true)
  public void clearDictCache() {}

  /** 閲嶇疆瀛楀吀缂撳瓨鏁版嵁 */
  @Override
  @CacheEvict(
      cacheNames = {
        "selectDictTypeList",
        "selectDictTypeAll",
        "selectDictDataByType",
        "selectDictTypeById",
        "selectDictTypeByType",
        "selectPageDictTypeList"
      },allEntries = true)
  public void resetDictCache() {}

  /**
   * 鏂板淇濆瓨瀛楀吀绫诲瀷淇℃伅
   *
   * @param dict 瀛楀吀绫诲瀷淇℃伅
   * @return 缁撴灉
   */
  @Override
  @CacheEvict(
      cacheNames = {
        "selectDictTypeList",
        "selectDictTypeAll",
        "selectDictDataByType",
        "selectDictTypeById",
        "selectDictTypeByType",
        "selectPageDictTypeList"
      },allEntries = true)
  public int insertDictType(SysDictType dict) {
    int row = dictTypeMapper.insert(dict);
    return row;
  }

  /**
   * 淇敼淇濆瓨瀛楀吀绫诲瀷淇℃伅
   *
   * @param dict 瀛楀吀绫诲瀷淇℃伅
   * @return 缁撴灉
   */
  @Override
  @Transactional
  @CacheEvict(
      cacheNames = {
        "selectDictTypeList",
        "selectDictTypeAll",
        "selectDictDataByType",
        "selectDictTypeById",
        "selectDictTypeByType",
        "selectPageDictTypeList"
      },allEntries = true)
  public int updateDictType(SysDictType dict) {
    SysDictType oldDict = dictTypeMapper.selectByPrimaryKey(dict.getDictId());
    Example ex = new Example(SysDictData.class);
    ex.createCriteria().andEqualTo("dictType", oldDict.getDictType());
    SysDictData sysDictData = new SysDictData();
    sysDictData.setDictType(dict.getDictType());
    dictDataMapper.updateByExampleSelective(sysDictData, ex);
    int row = dictTypeMapper.updateByPrimaryKey(dict);
    return row;
  }

  /**
   * 鏍￠獙瀛楀吀绫诲瀷绉版槸鍚﹀敮涓€
   *
   * @param dict 瀛楀吀绫诲瀷
   * @return 缁撴灉
   */
  @Override
  @Cacheable(
      cacheNames = "checkDictTypeUnique",
      unless = "#result == null",
      keyGenerator = "redisKeyGenerate")
  public String checkDictTypeUnique(SysDictType dict) {
    Long dictId = Validator.isNull(dict.getDictId()) ? -1L : dict.getDictId();
    Example ex = new Example(SysDictType.class);
    ex.createCriteria().andEqualTo("dictType", dict.getDictType());
    List<SysDictType> dictTypes = dictTypeMapper.selectByExample(ex);
    if (!CollectionUtils.isEmpty(dictTypes)
        && dictTypes.get(0).getDictId().longValue() != dictId.longValue()) {
      return IoTUserConstants.NOT_UNIQUE;
    }
    return IoTUserConstants.UNIQUE;
  }
}

