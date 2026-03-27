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

package cn.universal.databridge.mapper;

import cn.universal.databridge.entity.DataBridgeConfig;
import cn.universal.persistence.common.BaseMapper;
import java.util.List;
import org.apache.ibatis.annotations.Param;

/**
 * 鏁版嵁妗ユ帴閰嶇疆Mapper鎺ュ彛
 *
 * @author gitee.com/LiexIoT
 * @version 1.0
 * @since 2025/1/15
 */
public interface DataBridgeConfigMapper extends BaseMapper<DataBridgeConfig> {

    /**
     * 鏍规嵁浜у搧KEY鑾峰彇娲昏穬閰嶇疆
     *
     * @param productKey 浜у搧KEY
     * @return 娲昏穬閰嶇疆鍒楄〃
     */
    List<DataBridgeConfig> selectActiveConfigsByProductKey(@Param("productKey") String productKey);

    /**
     * 鏍规嵁妗ユ帴绫诲瀷鑾峰彇閰嶇疆
     *
     * @param bridgeType 妗ユ帴绫诲瀷
     * @return 閰嶇疆鍒楄〃
     */
    List<DataBridgeConfig> selectConfigsByBridgeType(@Param("bridgeType") String bridgeType);

    /**
     * 鏍规嵁鐩爣璧勬簮ID鑾峰彇閰嶇疆
     *
     * @param targetResourceId 鐩爣璧勬簮ID
     * @return 閰嶇疆鍒楄〃
     */
    List<DataBridgeConfig> selectConfigsByTargetResourceId(@Param("targetResourceId") Long targetResourceId);

    /**
     * 鎵归噺鏇存柊閰嶇疆鐘舵€?     *
     * @param ids 閰嶇疆ID鍒楄〃
     * @param status 鐘舵€?     * @param updateBy 鏇存柊鑰?     * @return 鏇存柊鏁伴噺
     */
    int batchUpdateStatus(@Param("ids") List<Long> ids, @Param("status") Integer status, @Param("updateBy") String updateBy);

    /**
     * 鏍规嵁鍚嶇О鏌ヨ閰嶇疆锛堢敤浜庨噸鍚嶆鏌ワ級
     *
     * @param name 閰嶇疆鍚嶇О
     * @param excludeId 鎺掗櫎鐨処D锛堢敤浜庢洿鏂版椂妫€鏌ワ級
     * @return 閰嶇疆
     */
    DataBridgeConfig selectByName(@Param("name") String name, @Param("excludeId") Long excludeId);

    /**
     * 鏍规嵁鍒涘缓鑰呮煡璇㈤厤缃垪琛?     *
     * @param createBy 鍒涘缓鑰?     * @return 閰嶇疆鍒楄〃
     */
    List<DataBridgeConfig> selectByCreateBy(@Param("createBy") String createBy);
}

