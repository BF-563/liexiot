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

package cn.universal.web.protocol;

import org.springframework.stereotype.Service;

/**
 * 娴嬭瘯鐢ㄧ殑缂栬В鐮佹湇鍔?Bean
 * 鐢ㄤ簬娴嬭瘯 Spring Bean 绫诲瀷鐨勫姞杞藉拰璋冪敤
 *
 * @author gitee.com/LiexIoT
 * @version 1.0
 * @since 2025/11/02
 */
@Service("testCodecService")
public class TestCodecService {

  /**
   * 瑙ｇ爜鏂规硶
   *
   * @param payload 鍘熷鏁版嵁
   * @return 瑙ｇ爜鍚庣殑鏁版嵁
   */
  public String decode(String payload) {
    return "decoded:" + payload;
  }

  /**
   * 缂栫爜鏂规硶
   *
   * @param payload 鍘熷鏁版嵁
   * @return 缂栫爜鍚庣殑鏁版嵁
   */
  public String encode(String payload) {
    return "encoded:" + payload;
  }

  /**
   * 棰勮В鐮佹柟娉?   *
   * @param payload 鍘熷鏁版嵁
   * @return 棰勮В鐮佸悗鐨勬暟鎹?   */
  public String preDecode(String payload) {
    return "preDecoded:" + payload;
  }

  /**
   * IoT鍒扮涓夋柟杞崲
   *
   * @param payload 鍘熷鏁版嵁
   * @return 杞崲鍚庣殑鏁版嵁
   */
  public String iotToYour(String payload) {
    return "iotToYour:" + payload;
  }

  /**
   * 绗笁鏂瑰埌IoT杞崲
   *
   * @param payload 鍘熷鏁版嵁
   * @return 杞崲鍚庣殑鏁版嵁
   */
  public String yourToIot(String payload) {
    return "yourToIot:" + payload;
  }
}


