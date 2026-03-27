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

package cn.wvp.protocol.config;

import cn.universal.core.protocol.ProtocolModuleInfo;
import org.springframework.stereotype.Component;

/**
 * WVP鍗忚妯″潡淇℃伅
 *
 * @version 2.0
 * @Author gitee.com/LiexIoT
 * @since 2025/1/8
 */
@Component
public class WvpModuleInfo implements ProtocolModuleInfo {

  @Override
  public String getCode() {
    return "wvp";
  }

  @Override
  public String getName() {
    return "WVP鍥芥爣瑙嗛骞冲彴";
  }

  @Override
  public String getVersion() {
    return "2.0";
  }

  @Override
  public String getDescription() {
    return "WVP(Web Video Platform)鍥芥爣瑙嗛骞冲彴鍗忚閫傞厤鍣?;
  }

  @Override
  public ProtocolCategory getCategory() {
    return ProtocolCategory.PLATFORM;
  }

  @Override
  public boolean isManualCreatable() {
    return false;
  }

  @Override
  public String getNotCreatableReason() {
    return "瑙嗛骞冲彴浜у搧閲囩敤鎳掑垱寤虹瓥鐣ワ紝璇峰湪瑙嗛涓績涓嬀閫夎澶囨椂鑷姩鍒涘缓";
  }
}

