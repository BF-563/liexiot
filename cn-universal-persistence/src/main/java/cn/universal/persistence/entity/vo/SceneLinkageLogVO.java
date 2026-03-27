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

package cn.universal.persistence.entity.vo;

import java.util.Date;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 鍦烘櫙鑱斿姩鏃ュ織VO
 * @Author gitee.com/LiexIoT
 * @since 2025-01-01
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class SceneLinkageLogVO {

    /** 鏃ュ織ID */
    private Long id;

    /** 涓氬姟ID */
    private String cId;

    /** 涓氬姟鍚嶇О */
    private String cName;

    /** 鎵ц鐘舵€?*/
    private Byte cStatus;

    /** 涓氬姟绫诲瀷 */
    private Byte cType;

    /** 鍒涘缓鏃堕棿 */
    private Date createTime;

    /** 鏇存柊鏃堕棿 */
    private Date updateTime;

    /** 鍒涘缓鑰?*/
    private String createBy;

    /** 鍐呭 */
    private String content;

    /** 璁惧鍏冩暟鎹?*/
    private String cDeviceMeta;

    /** 鍦烘櫙鍚嶇О */
    private String sceneName;

    /** 瑙﹀彂鏉′欢 */
    private String touch;

    /** 瑙﹀彂鏉′欢JSON */
    private String triggerCondition;

    /** 鎵ц鍔ㄤ綔JSON */
    private String execAction;

    /** 鍦烘櫙鐘舵€?*/
    private Integer sceneStatus;

    /** 瑙﹀彂绫诲瀷 */
    private String triggerType;
}

