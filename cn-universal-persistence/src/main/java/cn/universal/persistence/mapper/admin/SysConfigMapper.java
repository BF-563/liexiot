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

import cn.universal.persistence.entity.admin.SysConfig;
import java.util.List;

/** 鍙傛暟閰嶇疆 鏁版嵁灞?@Author ruoyi */
public interface SysConfigMapper {

  /**
   * 鏌ヨ鍙傛暟閰嶇疆淇℃伅
   *
   * @param config 鍙傛暟閰嶇疆淇℃伅
   * @return 鍙傛暟閰嶇疆淇℃伅
   */
  public SysConfig selectConfig(SysConfig config);

  /**
   * 鏌ヨ鍙傛暟閰嶇疆鍒楄〃
   *
   * @param config 鍙傛暟閰嶇疆淇℃伅
   * @return 鍙傛暟閰嶇疆闆嗗悎
   */
  public List<SysConfig> selectConfigList(SysConfig config);

  /**
   * 鏍规嵁閿悕鏌ヨ鍙傛暟閰嶇疆淇℃伅
   *
   * @param configKey 鍙傛暟閿悕
   * @return 鍙傛暟閰嶇疆淇℃伅
   */
  public SysConfig checkConfigKeyUnique(String configKey);

  /**
   * 鏂板鍙傛暟閰嶇疆
   *
   * @param config 鍙傛暟閰嶇疆淇℃伅
   * @return 缁撴灉
   */
  public int insertConfig(SysConfig config);

  /**
   * 淇敼鍙傛暟閰嶇疆
   *
   * @param config 鍙傛暟閰嶇疆淇℃伅
   * @return 缁撴灉
   */
  public int updateConfig(SysConfig config);

  /**
   * 鍒犻櫎鍙傛暟閰嶇疆
   *
   * @param configId 鍙傛暟ID
   * @return 缁撴灉
   */
  public int deleteConfigById(Long configId);

  /**
   * 鎵归噺鍒犻櫎鍙傛暟淇℃伅
   *
   * @param configIds 闇€瑕佸垹闄ょ殑鍙傛暟ID
   * @return 缁撴灉
   */
  public int deleteConfigByIds(Long[] configIds);
}

