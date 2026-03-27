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
package cn.universal.persistence.message;

import cn.universal.persistence.base.BaseDownRequest;
import cn.universal.persistence.base.BaseUPRequest;

/**
 * 娑堟伅閫傞厤鍣ㄥ悕绉帮紝鐢ㄤ簬鏈夌壒瀹氶渶姹傜殑鎯呭喌
 *
 * <p>鐢ㄥ涓嶅ぇ
 */
public interface IoTMessageAdapter {

  /**
   * @return 閫傞厤鍣ㄥ悕绉?   */
  String name();

  /** 鏍煎紡鍖栦笂琛屾秷鎭?*/
  String formatUpMessage(BaseUPRequest upRequest);

  /** 鏍煎紡鍖栦笅琛屾秷鎭?*/
  String formatDownMessage(BaseDownRequest downRequest);
}

