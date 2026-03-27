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

import cn.universal.persistence.entity.admin.SysConfig;
import java.util.List;

/** 鍙傛暟閰嶇疆鏈嶅姟灞傛帴鍙?*/
public interface ISysConfigService {

  /**
   * 鏌ヨ鍙傛暟閰嶇疆淇℃伅
   *
   * @param configId 鍙傛暟閰嶇疆ID
   * @return 鍙傛暟閰嶇疆淇℃伅
   */
  public SysConfig selectConfigById(Long configId);

  /**
   * 鏍规嵁閿悕鏌ヨ鍙傛暟閰嶇疆淇℃伅
   *
   * @param configKey 鍙傛暟閿悕
   * @return 鍙傛暟閿€?   */
  public String selectConfigByKey(String configKey);

  /**
   * 鑾峰彇楠岃瘉鐮佸紑鍏?   *
   * @return true寮€鍚紝false鍏抽棴
   */
  public boolean selectCaptchaOnOff();

  /**
   * 鏌ヨ鍙傛暟閰嶇疆鍒楄〃
   *
   * @param config 鍙傛暟閰嶇疆淇℃伅
   * @return 鍙傛暟閰嶇疆闆嗗悎
   */
  public List<SysConfig> selectConfigList(SysConfig config);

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
   * 鎵归噺鍒犻櫎鍙傛暟淇℃伅
   *
   * @param configIds 闇€瑕佸垹闄ょ殑鍙傛暟ID
   * @return 缁撴灉
   */
  public void deleteConfigByIds(Long[] configIds);

  /** 鍔犺浇鍙傛暟缂撳瓨鏁版嵁 */
  public void loadingConfigCache();

  /** 娓呯┖鍙傛暟缂撳瓨鏁版嵁 */
  public void clearConfigCache();

  /** 閲嶇疆鍙傛暟缂撳瓨鏁版嵁 */
  public void resetConfigCache();

  /**
   * 鏍￠獙鍙傛暟閿悕鏄惁鍞竴
   *
   * @param config 鍙傛暟淇℃伅
   * @return 缁撴灉
   */
  public String checkConfigKeyUnique(SysConfig config);
}

