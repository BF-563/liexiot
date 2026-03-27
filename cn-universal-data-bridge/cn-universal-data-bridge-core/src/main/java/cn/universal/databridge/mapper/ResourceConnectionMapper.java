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

import cn.universal.databridge.entity.ResourceConnection;
import cn.universal.persistence.common.BaseMapper;
import java.util.List;
import org.apache.ibatis.annotations.Param;

/**
 * 璧勬簮杩炴帴Mapper鎺ュ彛
 *
 * @author gitee.com/LiexIoT
 * @version 1.0
 * @since 2025/1/15
 */
public interface ResourceConnectionMapper extends BaseMapper<ResourceConnection> {

    /**
     * 鏍规嵁璧勬簮绫诲瀷鑾峰彇娲昏穬杩炴帴
     *
     * @param type 璧勬簮绫诲瀷
     * @return 娲昏穬杩炴帴鍒楄〃
     */
    List<ResourceConnection> selectActiveConnectionsByType(@Param("type") String type);

    /**
     * 鏍规嵁涓绘満鍜岀鍙ｆ煡璇㈣繛鎺?     *
     * @param host 涓绘満鍦板潃
     * @param port 绔彛鍙?     * @param excludeId 鎺掗櫎鐨処D锛堢敤浜庢洿鏂版椂妫€鏌ワ級
     * @return 杩炴帴
     */
    ResourceConnection selectByHostAndPort(@Param("host") String host, @Param("port") Integer port, @Param("excludeId") Long excludeId);

    /**
     * 鏍规嵁鍚嶇О鏌ヨ杩炴帴锛堢敤浜庨噸鍚嶆鏌ワ級
     *
     * @param name 杩炴帴鍚嶇О
     * @param excludeId 鎺掗櫎鐨処D锛堢敤浜庢洿鏂版椂妫€鏌ワ級
     * @return 杩炴帴
     */
    ResourceConnection selectByName(@Param("name") String name, @Param("excludeId") Long excludeId);

    /**
     * 鎵归噺鏇存柊杩炴帴鐘舵€?     *
     * @param ids 杩炴帴ID鍒楄〃
     * @param status 鐘舵€?     * @param updateBy 鏇存柊鑰?     * @return 鏇存柊鏁伴噺
     */
    int batchUpdateStatus(@Param("ids") List<Long> ids, @Param("status") Integer status, @Param("updateBy") String updateBy);

    /**
     * 娴嬭瘯杩炴帴鍙敤鎬э紙閫氳繃鏌ヨ绯荤粺琛級
     *
     * @param id 杩炴帴ID
     * @return 鏄惁鍙敤
     */
    int testConnection(@Param("id") Long id);
}

