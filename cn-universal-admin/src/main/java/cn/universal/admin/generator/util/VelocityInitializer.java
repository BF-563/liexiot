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

package cn.universal.admin.generator.util;

import java.util.Properties;
import org.apache.velocity.app.Velocity;

/** VelocityEngine宸ュ巶 @Author ruoyi */
public class VelocityInitializer {

  /** 鍒濆鍖杤m鏂规硶 */
  public static void initVelocity() {
    Properties p = new Properties();
    try {
      // 鍔犺浇classpath鐩綍涓嬬殑vm鏂囦欢
      p.setProperty(
          "resource.loader.file.class",
          "org.apache.velocity.runtime.resource.loader.ClasspathResourceLoader");
      // 瀹氫箟瀛楃闆?      p.setProperty(Velocity.INPUT_ENCODING, "utf-8");
      // 鍒濆鍖朧elocity寮曟搸锛屾寚瀹氶厤缃甈roperties
      Velocity.init(p);
    } catch (Exception e) {
      throw new RuntimeException(e);
    }
  }
}

