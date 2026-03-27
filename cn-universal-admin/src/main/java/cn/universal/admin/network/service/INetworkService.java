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

package cn.universal.admin.network.service;

import cn.universal.common.domain.R;
import cn.universal.persistence.entity.IoTDevice;
import cn.universal.persistence.entity.Network;
import cn.universal.persistence.entity.bo.IoTDeviceBO;
import cn.universal.persistence.entity.bo.NetworkBO;
import cn.universal.persistence.entity.vo.NetworkVO;
import cn.universal.persistence.query.NetworkQuery;
import java.util.List;

/**
 * 缃戠粶缁勪欢Service鎺ュ彛
 *
 * @author gitee.com/LiexIoT
 * @version 1.0
 * @since 2025/1/20
 */
public interface INetworkService {

  boolean del(String productKey);

  List<NetworkVO> selectNetworkList(NetworkBO bo);

  List<IoTDevice> queryMileSightList(NetworkBO bo);

  R insertDevInstance(IoTDeviceBO devInstancebo);

  R deleteDevInstanceByIds(String[] ids);

  /**
   * 鏌ヨ缃戠粶缁勪欢鍒楄〃
   *
   * @param query 鏌ヨ鏉′欢
   * @return 鍒嗛〉缁撴灉
   */
  List<NetworkBO> selectNetworkList(NetworkQuery query);

  /**
   * 鏍规嵁ID鏌ヨ缃戠粶缁勪欢
   *
   * @param id 缃戠粶缁勪欢ID
   * @return 缃戠粶缁勪欢
   */
  NetworkVO selectNetworkById(Integer id);

  /**
   * 鏂板缃戠粶缁勪欢
   *
   * @param network 缃戠粶缁勪欢
   * @return 缁撴灉
   */
  int insertNetwork(Network network);

  /**
   * 淇敼缃戠粶缁勪欢
   *
   * @param network 缃戠粶缁勪欢
   * @return 缁撴灉
   */
  int updateNetwork(Network network);

  /**
   * 鍒犻櫎缃戠粶缁勪欢
   *
   * @param id 缃戠粶缁勪欢ID
   * @return 缁撴灉
   */
  int deleteNetworkById(Integer id);

  /**
   * 鎵归噺鍒犻櫎缃戠粶缁勪欢
   *
   * @param ids 缃戠粶缁勪欢ID鏁扮粍
   * @return 缁撴灉
   */
  int deleteNetworkByIds(Integer[] ids);

  /**
   * 鍚姩缃戠粶缁勪欢
   *
   * @param id 缃戠粶缁勪欢ID
   * @return 缁撴灉
   */
  int startNetwork(Integer id);

  /**
   * 鍋滄缃戠粶缁勪欢
   *
   * @param id 缃戠粶缁勪欢ID
   * @return 缁撴灉
   */
  int stopNetwork(Integer id);

  /**
   * 閲嶅惎缃戠粶缁勪欢
   *
   * @param id 缃戠粶缁勪欢ID
   * @return 缁撴灉
   */
  int restartNetwork(Integer id);

  /**
   * 鑾峰彇缃戠粶绫诲瀷鍒楄〃
   *
   * @return 缃戠粶绫诲瀷鍒楄〃
   */
  List<String> getNetworkTypes();

  /**
   * 楠岃瘉缃戠粶缁勪欢閰嶇疆
   *
   * @param network 缃戠粶缁勪欢
   * @return 楠岃瘉缁撴灉
   */
  boolean validateNetworkConfig(Network network);

  /**
   * 鏍规嵁ID鏌ヨ璁惧
   *
   * @param id 璁惧ID
   * @return 璁惧
   */
  IoTDevice getDeviceById(String id);
}

