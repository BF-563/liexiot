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

package cn.universal.common.utils;

import java.io.PrintWriter;
import java.io.StringWriter;

/** 鎹曡幏鎶ラ敊鏃ュ織澶勭悊宸ュ叿绫?*/
public class ErrorUtil {

  /** Exception鍑洪敊鐨勬爤淇℃伅杞垚瀛楃涓?鐢ㄤ簬鎵撳嵃鍒版棩蹇椾腑 */
  public static String errorInfoToString(Throwable e) {
    // try-with-resource璇硶绯?澶勭悊鏈哄埗
    try (StringWriter sw = new StringWriter();
        PrintWriter pw = new PrintWriter(sw)) {
      e.printStackTrace(pw);
      pw.flush();
      sw.flush();
      return sw.toString();
    } catch (Exception ignored) {
      throw new RuntimeException(ignored.getMessage(), ignored);
    }
  }
}

