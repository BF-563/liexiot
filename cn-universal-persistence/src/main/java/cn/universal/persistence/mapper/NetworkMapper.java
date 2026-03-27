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

package cn.universal.persistence.mapper;

import cn.universal.persistence.common.BaseMapper;
import cn.universal.persistence.entity.Network;
import cn.universal.persistence.entity.bo.NetworkBO;
import cn.universal.persistence.entity.vo.NetworkVO;
import cn.universal.persistence.query.NetworkQuery;
import java.util.List;
import org.apache.ibatis.annotations.Param;

/**
 * 缃戠粶缁勪欢Mapper鎺ュ彛
 *
 * @author gitee.com/LiexIoT
 * @version 1.0
 * @since 2025/1/20
 */
public interface NetworkMapper extends BaseMapper<Network> {

  int selectNetWorkByPort(@Param("port") Integer port, @Param("productKey") String productKey);

  /**
   * 鏍规嵁绔彛鏌ヨTCP缃戠粶缁勪欢锛堟帓闄ゆ寚瀹欼D锛?   *
   * @param port 绔彛
   * @param excludeId 鎺掗櫎鐨勭綉缁滅粍浠禝D
   * @return 缃戠粶缁勪欢鍒楄〃
   */
  List<Network> selectTcpNetworkByPort(
      @Param("port") Integer port, @Param("excludeId") Integer excludeId);

  /**
   * 鏍规嵁涓绘満鍜岀敤鎴峰悕鏌ヨMQTT缃戠粶缁勪欢锛堟帓闄ゆ寚瀹欼D锛?   *
   * @param host 涓绘満鍦板潃
   * @param username 鐢ㄦ埛鍚?   * @param excludeId 鎺掗櫎鐨勭綉缁滅粍浠禝D
   * @return 缃戠粶缁勪欢鍒楄〃
   */
  List<Network> selectMqttNetworkByHostAndUsername(
      @Param("host") String host,
      @Param("username") String username,
      @Param("excludeId") Integer excludeId);

  List<NetworkVO> selectNetworkListV1(@Param("bo") NetworkBO bo);

  NetworkVO selectById(@Param("id") Long id);

  /**
   * 鏌ヨ缃戠粶缁勪欢鍒楄〃
   *
   * @param query 鏌ヨ鏉′欢
   * @return 缃戠粶缁勪欢鍒楄〃
   */
  List<NetworkBO> selectNetworkList(NetworkQuery query);

  /**
   * 鏌ヨ缃戠粶缁勪欢鎬绘暟
   *
   * @param query 鏌ヨ鏉′欢
   * @return 鎬绘暟
   */
  int selectNetworkCount(NetworkQuery query);

  /**
   * 鏍规嵁ID鏌ヨ缃戠粶缁勪欢
   *
   * @param id 缃戠粶缁勪欢ID
   * @return 缃戠粶缁勪欢
   */
  Network selectNetworkById(@Param("id") Integer id);

  /**
   * 鏍规嵁绫诲瀷鍜屽敮涓€鏍囪瘑鏌ヨ缃戠粶缁勪欢
   *
   * @param type 绫诲瀷
   * @param unionId 鍞竴鏍囪瘑
   * @return 缃戠粶缁勪欢
   */
  Network selectNetworkByTypeAndUnionId(
      @Param("type") String type, @Param("unionId") String unionId);

  /**
   * 鏂板缃戠粶缁勪欢
   *
   * @param network 缃戠粶缁勪欢
   * @return 褰卞搷琛屾暟
   */
  int insertNetwork(Network network);

  /**
   * 淇敼缃戠粶缁勪欢
   *
   * @param network 缃戠粶缁勪欢
   * @return 褰卞搷琛屾暟
   */
  int updateNetwork(Network network);

  /**
   * 鍒犻櫎缃戠粶缁勪欢
   *
   * @param id 缃戠粶缁勪欢ID
   * @return 褰卞搷琛屾暟
   */
  int deleteNetworkById(@Param("id") Integer id);

  /**
   * 鎵归噺鍒犻櫎缃戠粶缁勪欢
   *
   * @param ids 缃戠粶缁勪欢ID鏁扮粍
   * @return 褰卞搷琛屾暟
   */
  int deleteNetworkByIds(@Param("ids") Integer[] ids);

  /**
   * 鏇存柊缃戠粶缁勪欢鐘舵€?   *
   * @param id 缃戠粶缁勪欢ID
   * @param state 鐘舵€?   * @return 褰卞搷琛屾暟
   */
  int updateNetworkState(@Param("id") Integer id, @Param("state") Boolean state);

  /**
   * 鏍规嵁绔彛鏌ヨTCP缃戠粶缁勪欢鏁伴噺锛堟帓闄ゆ寚瀹欼D锛?   *
   * @param port 绔彛
   * @param excludeId 鎺掗櫎鐨勭綉缁滅粍浠禝D
   * @return 鏁伴噺
   */
  int selectTcpNetworkByPortCount(
      @Param("port") Integer port, @Param("excludeId") Integer excludeId);

  /**
   * 鏍规嵁鍞竴鏍囪瘑鏌ヨ缃戠粶缁勪欢
   *
   * @param unionId 鍞竴鏍囪瘑
   * @return 缃戠粶缁勪欢鍒楄〃
   */
  List<Network> selectByUnionId(@Param("unionId") String unionId);
}

