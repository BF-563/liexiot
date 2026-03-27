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

import cn.universal.persistence.entity.admin.SysDictData;
import cn.universal.persistence.entity.admin.SysDictType;
import java.util.List;

/** 瀛楀吀绫诲瀷涓氬姟灞傛帴鍙?*/
public interface ISysDictTypeService {

  List<SysDictType> selectPageDictTypeList(SysDictType dictType);

  /**
   * 鏍规嵁鏉′欢鍒嗛〉鏌ヨ瀛楀吀绫诲瀷
   *
   * @param dictType 瀛楀吀绫诲瀷淇℃伅
   * @return 瀛楀吀绫诲瀷闆嗗悎淇℃伅
   */
  public List<SysDictType> selectDictTypeList(SysDictType dictType);

  /**
   * 鏍规嵁鎵€鏈夊瓧鍏哥被鍨?   *
   * @return 瀛楀吀绫诲瀷闆嗗悎淇℃伅
   */
  public List<SysDictType> selectDictTypeAll();

  /**
   * 鏍规嵁瀛楀吀绫诲瀷鏌ヨ瀛楀吀鏁版嵁
   *
   * @param dictType 瀛楀吀绫诲瀷
   * @return 瀛楀吀鏁版嵁闆嗗悎淇℃伅
   */
  public List<SysDictData> selectDictDataByType(String dictType);

  /**
   * 鏍规嵁瀛楀吀绫诲瀷ID鏌ヨ淇℃伅
   *
   * @param dictId 瀛楀吀绫诲瀷ID
   * @return 瀛楀吀绫诲瀷
   */
  public SysDictType selectDictTypeById(Long dictId);

  /**
   * 鏍规嵁瀛楀吀绫诲瀷鏌ヨ淇℃伅
   *
   * @param dictType 瀛楀吀绫诲瀷
   * @return 瀛楀吀绫诲瀷
   */
  public SysDictType selectDictTypeByType(String dictType);

  /**
   * 鎵归噺鍒犻櫎瀛楀吀淇℃伅
   *
   * @param dictIds 闇€瑕佸垹闄ょ殑瀛楀吀ID
   * @return 缁撴灉
   */
  public void deleteDictTypeByIds(Long[] dictIds);

  /** 鍔犺浇瀛楀吀缂撳瓨鏁版嵁 */
  public void loadingDictCache();

  /** 娓呯┖瀛楀吀缂撳瓨鏁版嵁 */
  public void clearDictCache();

  /** 閲嶇疆瀛楀吀缂撳瓨鏁版嵁 */
  public void resetDictCache();

  /**
   * 鏂板淇濆瓨瀛楀吀绫诲瀷淇℃伅
   *
   * @param dictType 瀛楀吀绫诲瀷淇℃伅
   * @return 缁撴灉
   */
  public int insertDictType(SysDictType dictType);

  /**
   * 淇敼淇濆瓨瀛楀吀绫诲瀷淇℃伅
   *
   * @param dictType 瀛楀吀绫诲瀷淇℃伅
   * @return 缁撴灉
   */
  public int updateDictType(SysDictType dictType);

  /**
   * 鏍￠獙瀛楀吀绫诲瀷绉版槸鍚﹀敮涓€
   *
   * @param dictType 瀛楀吀绫诲瀷
   * @return 缁撴灉
   */
  public String checkDictTypeUnique(SysDictType dictType);
}

