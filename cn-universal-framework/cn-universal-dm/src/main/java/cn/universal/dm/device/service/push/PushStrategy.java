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

package cn.universal.dm.device.service.push;

import cn.universal.dm.device.entity.IoTPushResult;
import cn.universal.persistence.base.BaseUPRequest;

/**
 * 鎺ㄩ€佺瓥鐣ユ帴鍙? *
 * @author gitee.com/LiexIoT
 * @version 1.0
 * @since 2025/1/9
 */
public interface PushStrategy {

  /**
   * 鎵ц鎺ㄩ€?   *
   * @param request 涓婅璇锋眰
   * @param messageJson 娑堟伅JSON瀛楃涓?   */
  IoTPushResult execute(BaseUPRequest request, String messageJson);

  /**
   * 鏄惁鏀寔璇ユ帹閫佺被鍨?   *
   * @return 鏄惁鏀寔
   */
  boolean isSupported();
}

