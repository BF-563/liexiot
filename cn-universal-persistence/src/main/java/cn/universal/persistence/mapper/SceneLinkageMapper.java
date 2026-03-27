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
import cn.universal.persistence.entity.SceneLinkage;
import java.util.List;
import org.apache.ibatis.annotations.Param;

/**
 * 鍦烘櫙鑱斿姩Mapper鎺ュ彛 @Author gitee.com/LiexIoT
 *
 * @since 2023-03-01
 */
public interface SceneLinkageMapper extends BaseMapper<SceneLinkage> {

    List<SceneLinkage> selectTriggerByDevId(String deviceId);

    List<SceneLinkage> selectTriggerByType(String deviceId);

    /**
     * 鏌ヨ鍦烘櫙鑱斿姩
     *
     * @param id 鍦烘櫙鑱斿姩ID
     * @return 鍦烘櫙鑱斿姩
     */
    SceneLinkage selectSceneLinkageById(Long id);

    int checkSelf(@Param("id") Long id, @Param("unionId") String unionId);

    /**
     * 鏌ヨ鍦烘櫙鑱斿姩鍒楄〃
     *
     * @param sceneLinkage 鍦烘櫙鑱斿姩
     * @return 鍦烘櫙鑱斿姩闆嗗悎
     */
    List<SceneLinkage> selectSceneLinkageList(SceneLinkage sceneLinkage);

    /**
     * 鏌ヨ鍦烘櫙鑱斿姩鍒楄〃
     */
    List<SceneLinkage> selectSceneLinkageListByProductKeyAndDeviceId(@Param("productKey") String productKey, @Param("deviceId") String deviceId);

    /**
     * 鏂板鍦烘櫙鑱斿姩
     *
     * @param sceneLinkage 鍦烘櫙鑱斿姩
     * @return 缁撴灉
     */
    int insertSceneLinkage(SceneLinkage sceneLinkage);

    /**
     * 淇敼鍦烘櫙鑱斿姩
     *
     * @param sceneLinkage 鍦烘櫙鑱斿姩
     * @return 缁撴灉
     */
    int updateSceneLinkage(SceneLinkage sceneLinkage);

    /**
     * 鍒犻櫎鍦烘櫙鑱斿姩
     *
     * @param id 鍦烘櫙鑱斿姩ID
     * @return 缁撴灉
     */
    int deleteSceneLinkageById(Long id);

    /**
     * 鎵归噺鍒犻櫎鍦烘櫙鑱斿姩
     *
     * @param ids 闇€瑕佸垹闄ょ殑鏁版嵁ID
     * @return 缁撴灉
     */
    int deleteSceneLinkageByIds(Long[] ids);
}

