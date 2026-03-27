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
import cn.universal.persistence.entity.admin.vo.SysDictDataVo;
import java.util.List;
import java.util.Map;
import java.util.Set;

/** 瀛楀吀鏁版嵁涓氬姟灞傛帴鍙?*/
public interface ISysDictDataService {

  List<SysDictData> selectPageDictDataList(SysDictDataVo dictData);

  /**
   * 鏍规嵁鏉′欢鍒嗛〉鏌ヨ瀛楀吀鏁版嵁
   *
   * @param dictData 瀛楀吀鏁版嵁淇℃伅
   * @return 瀛楀吀鏁版嵁闆嗗悎淇℃伅
   */
  public List<SysDictData> selectDictDataList(SysDictDataVo dictData);

  /**
   * 鏍规嵁瀛楀吀绫诲瀷鍜屽瓧鍏搁敭鍊兼煡璇㈠瓧鍏告暟鎹俊鎭?   *
   * @param dictType 瀛楀吀绫诲瀷
   * @param dictValue 瀛楀吀閿€?   * @return 瀛楀吀鏍囩
   */
  public String selectDictLabel(String dictType, String dictValue);

  /**
   * 鏍规嵁瀛楀吀鏁版嵁ID鏌ヨ淇℃伅
   *
   * @param dictCode 瀛楀吀鏁版嵁ID
   * @return 瀛楀吀鏁版嵁
   */
  public SysDictData selectDictDataById(Long dictCode);

  /**
   * 鎵归噺鍒犻櫎瀛楀吀鏁版嵁淇℃伅
   *
   * @param dictCodes 闇€瑕佸垹闄ょ殑瀛楀吀鏁版嵁ID
   * @return 缁撴灉
   */
  public void deleteDictDataByIds(Long[] dictCodes);

  /**
   * 鏂板淇濆瓨瀛楀吀鏁版嵁淇℃伅
   *
   * @param dictData 瀛楀吀鏁版嵁淇℃伅
   * @return 缁撴灉
   */
  public int insertDictData(SysDictData dictData);

  /**
   * 淇敼淇濆瓨瀛楀吀鏁版嵁淇℃伅
   *
   * @param dictData 瀛楀吀鏁版嵁淇℃伅
   * @return 缁撴灉
   */
  public int updateDictData(SysDictData dictData);

  /**
   * 鏍规嵁瀛楀吀绫诲瀷鏁扮粍鏌ヨ瀛楀吀鏁版嵁淇℃伅
   *
   * @param dictType
   * @return
   */
  Map<String, Object> selectDictDataByTypes(String[] dictType);


  /**
   * 鏍规嵁label鏍囩锛屾煡鎵剧櫧鍚嶅崟
   *
   * @param labels
   * @return
   */
  public Set<String> selectWhitelist(List<String> labels);
}

