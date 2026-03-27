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

package cn.universal.dm.device.service.sub.processor;

import cn.hutool.core.collection.CollUtil;
import cn.universal.dm.device.service.IoTUPPushAdapter;
import cn.universal.dm.device.service.sub.context.SubDeviceRequest;
import cn.universal.persistence.base.BaseUPRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * 瀛愯澶囨秷鎭帹閫? *
 * @version 2.0
 * @since 2025/10/20
 */
@Slf4j
@Component
public class SubDevicePushUPProcessor extends IoTUPPushAdapter<BaseUPRequest> implements SubDeviceMessageProcessor {

    @Override
    public String getName() {
        return "MQTT娑堟伅鎺ㄩ€佸鐞嗗櫒";
    }

    @Override
    public String getDescription() {
        return "MQTT娑堟伅鎺ㄩ€佸鐞嗗櫒";
    }

    @Override
    public int getOrder() {
        return 999;
    }

    @Override
    public boolean supports(SubDeviceRequest request) {
        //瀛愯澶囨帹閫侊紝鏆傛椂涓嶅垽鏂紝鐩存帴寰€涓婃姏
        return true;
    }

    @Override
    public ProcessorResult process(SubDeviceRequest request) {
        try {
            log.debug("[{}] 寮€濮嬪瓙璁惧娑堟伅澶勭悊锛岃澶? {}", getName(), request.getDeviceId());
            if (CollUtil.isNotEmpty(request.getUpRequestList())) {
                doUp(request.getUpRequestList());
            }
            // 4. 鏇存柊澶勭悊闃舵
            request.setStage(SubDeviceRequest.ProcessingStage.COMPLETED);
            log.debug("[{}] 瀛愯澶囨秷鎭帹閫佸鐞嗗畬鎴愶紝璁惧: {}", getName(), request.getDeviceId());
            return ProcessorResult.STOP; // 澶勭悊瀹屾垚锛屽仠姝㈠悗缁鐞?        } catch (Exception e) {
            log.error("[{}] 瀛愯澶囨秷鎭帹閫佸鐞嗗紓甯革紝璁惧: {}, 寮傚父: ", getName(), request.getDeviceId(), e);
            return ProcessorResult.ERROR;
        }
    }
}

