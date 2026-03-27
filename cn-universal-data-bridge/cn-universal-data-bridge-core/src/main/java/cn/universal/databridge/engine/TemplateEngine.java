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

package cn.universal.databridge.engine;

import java.util.List;
import java.util.Map;

/**
 * 妯℃澘寮曟搸鎺ュ彛
 *
 * @author gitee.com/LiexIoT
 * @version 1.0
 * @since 2025/1/15
 */
public interface TemplateEngine {

  /** 澶勭悊妯℃澘 */
  String process(String template, Map<String, Object> variables);

  /** 楠岃瘉妯℃澘璇硶 */
  Boolean validateTemplate(String template);

  /** 鑾峰彇鏀寔鐨勬ā鏉跨被鍨?*/
  List<String> getSupportedTypes();
}

