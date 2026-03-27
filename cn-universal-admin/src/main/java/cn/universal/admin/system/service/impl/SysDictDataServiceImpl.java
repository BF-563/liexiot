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

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.util.StrUtil;
import cn.universal.admin.system.service.ISysDictDataService;
import cn.universal.admin.system.service.ISysDictTypeService;
import cn.universal.persistence.entity.admin.SysDictData;
import cn.universal.persistence.entity.admin.vo.SysDictDataVo;
import cn.universal.persistence.entity.admin.vo.SysDictDataVos;
import cn.universal.persistence.mapper.admin.SysDictDataMapper;
import jakarta.annotation.Resource;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import tk.mybatis.mapper.entity.Example;
import tk.mybatis.mapper.entity.Example.Criteria;

/** 瀛楀吀 涓氬姟灞傚鐞?@Author ruoyi */
@Service
public class SysDictDataServiceImpl implements ISysDictDataService {

  @Resource private SysDictDataMapper sysDictDataMapper;

  @Autowired private ISysDictTypeService dictTypeService;

  @Override
  //  @Cacheable(cacheNames = "selectPageDictDataList", unless = "#result == null", keyGenerator =
  // "redisKeyGenerate")
  public List<SysDictData> selectPageDictDataList(SysDictDataVo dictData) {
    return sysDictDataMapper.selectDictData(dictData);
  }

  /**
   * 鏍规嵁鏉′欢鍒嗛〉鏌ヨ瀛楀吀鏁版嵁
   *
   * @param dictData 瀛楀吀鏁版嵁淇℃伅
   * @return 瀛楀吀鏁版嵁闆嗗悎淇℃伅
   */
  @Override
  //  @Cacheable(cacheNames = "selectDictDataList", unless = "#result == null", keyGenerator =
  // "redisKeyGenerate")
  public List<SysDictData> selectDictDataList(SysDictDataVo dictData) {
    return sysDictDataMapper.selectDictData(dictData);
  }

  /**
   * 鏍规嵁瀛楀吀绫诲瀷鍜屽瓧鍏搁敭鍊兼煡璇㈠瓧鍏告暟鎹俊鎭?   *
   * @param dictType 瀛楀吀绫诲瀷
   * @param dictValue 瀛楀吀閿€?   * @return 瀛楀吀鏍囩
   */
  @Override
  @Cacheable(
      cacheNames = "selectDictLabel",
      key = "''+#dictType+':'+#dictValue",
      unless = "#result == null")
  public String selectDictLabel(String dictType, String dictValue) {
    Example ex = new Example(SysDictData.class);
    ex.createCriteria().andEqualTo("dictType", dictType).andEqualTo("dictValue", dictValue);
    SysDictData sysDictData = sysDictDataMapper.selectOneByExample(ex);
    return sysDictData.getDictLabel();
  }

  /**
   * 鏍规嵁瀛楀吀鏁版嵁ID鏌ヨ淇℃伅
   *
   * @param dictCode 瀛楀吀鏁版嵁ID
   * @return 瀛楀吀鏁版嵁
   */
  @Override
  @Cacheable(cacheNames = "selectDictDataById", key = "''+#dictCode", unless = "#result == null")
  public SysDictData selectDictDataById(Long dictCode) {
    return sysDictDataMapper.selectByPrimaryKey(dictCode);
  }

  /**
   * 鎵归噺鍒犻櫎瀛楀吀鏁版嵁淇℃伅
   *
   * @param dictCodes 闇€瑕佸垹闄ょ殑瀛楀吀鏁版嵁ID
   * @return 缁撴灉
   */
  @Override
  @CacheEvict(
      cacheNames = {
        "selectDictDataById",
        "selectDictLabel",
        "selectDictDataByTypes",
        "selectDictDataByType",
        "selectWhitelist",
        "selectDictTypeByType"
      },allEntries = true)
  public void deleteDictDataByIds(Long[] dictCodes) {
    for (Long dictCode : dictCodes) {
      SysDictData data = selectDictDataById(dictCode);
      sysDictDataMapper.deleteByPrimaryKey(dictCode);
      List<SysDictData> dictDatas = sysDictDataMapper.selectDictDataByType(data.getDictType());
    }
  }

  /**
   * 鏂板淇濆瓨瀛楀吀鏁版嵁淇℃伅
   *
   * @param data 瀛楀吀鏁版嵁淇℃伅
   * @return 缁撴灉
   */
  @Override
  @CacheEvict(
      cacheNames = {
        "selectDictDataById",
        "selectDictLabel",
        "selectDictDataByTypes",
        "selectWhitelist",
        "selectDictTypeByType"
      },allEntries = true)
  public int insertDictData(SysDictData data) {
    int row = sysDictDataMapper.insert(data);
    return row;
  }

  /**
   * 淇敼淇濆瓨瀛楀吀鏁版嵁淇℃伅
   *
   * @param data 瀛楀吀鏁版嵁淇℃伅
   * @return 缁撴灉
   */
  @Override
  @CacheEvict(
      cacheNames = {
        "selectDictDataById",
        "selectDictLabel",
        "selectDictDataByTypes",
        "selectDictDataByType",
        "selectWhitelist",
        "selectDictTypeByType"
      },
      allEntries = true)
  public int updateDictData(SysDictData data) {
    int row = sysDictDataMapper.updateByPrimaryKey(data);
    return row;
  }

  /** 鏍规嵁瀛楀吀绫诲瀷鏁扮粍鏌ヨ瀛楀吀鏁版嵁淇℃伅 */
  @Override
  @Cacheable(
      cacheNames = "selectDictDataByTypes",
      unless = "#result == null",
      keyGenerator = "redisKeyGenerate")
  public Map<String, Object> selectDictDataByTypes(String[] dictType) {
    Map<String, Object> data = new HashMap<>();
    for (int i = 0; i < dictType.length; i++) {
      if (!"model_unit".equals(dictType[i])) {
        data.put(dictType[i], dictTypeService.selectDictDataByType(dictType[i]));
      } else {
        List<SysDictData> unitDictData = dictTypeService.selectDictDataByType(dictType[i]);
        List<SysDictDataVos> dataVos = new ArrayList<>();
        for (SysDictData dict : unitDictData) {
          SysDictDataVos dataVo = new SysDictDataVos();
          List<SysDictData> dictData = dictTypeService.selectDictDataByType(dict.getDictLabel());
          dataVo.setId(dict.getDictLabel());
          dataVo.setName(dict.getDictValue());
          if (dictData != null && dictData.size() > 0) {
            dataVo.setArray(dictData);
          }
          dataVos.add(dataVo);
        }
        data.put(dictType[i], dataVos);
      }
    }
    return data;
  }

  /** 鏂板瀛楀吀绫诲瀷(杩涢攢浜哄憳) */
  @Override
  @Cacheable(
      cacheNames = "selectWhitelist",
      keyGenerator = "redisKeyGenerate",
      unless = "#result == null")
  public Set<String> selectWhitelist(List<String> labels) {
    Example ex = new Example(SysDictData.class);
    Criteria criteria = ex.createCriteria().andEqualTo("dictType", "whitelist");
    if (CollectionUtil.isNotEmpty(labels)) {
      criteria.andIn("dictLabel", labels);
    }
    List<SysDictData> sysDictData = sysDictDataMapper.selectByExample(ex);
    Set<String> whitelist = new HashSet<>();
    if (CollectionUtil.isNotEmpty(sysDictData)) {
      sysDictData.stream()
          .filter(s -> StrUtil.isNotBlank(s.getDictValue()))
          .forEach(
              s -> {
                String[] ls = s.getDictValue().split(",");
                for (String v : ls) {
                  whitelist.add(v);
                }
              });
    }
    return whitelist;
  }
}

