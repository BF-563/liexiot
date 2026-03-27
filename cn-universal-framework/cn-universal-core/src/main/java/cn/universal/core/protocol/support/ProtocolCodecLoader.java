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

package cn.universal.core.protocol.support;

import cn.universal.common.exception.CodecException;

/**
 * 鍗忚缂栬В鐮佹敮鎸? *
 * @author gitee.com/LiexIoT
 * @version 1.0
 * @since 2025/8/9 19:06
 */
public interface ProtocolCodecLoader {

  /**
   * 鍗忚鍏ㄨ矾寰勫寘鍚?   *
   * @return
   */
  String getProviderType();

  /**
   * 鏍规嵁鍏ㄨ矾寰勫寘鍚嶅姞杞絡ar鍖呮彃浠?   *
   * @param definition
   * @return
   */
  default void load(ProtocolSupportDefinition definition) throws CodecException {}
}

