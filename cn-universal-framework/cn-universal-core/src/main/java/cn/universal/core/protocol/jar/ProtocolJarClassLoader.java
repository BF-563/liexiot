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

package cn.universal.core.protocol.jar;

import java.io.IOException;
import java.net.URL;
import java.net.URLClassLoader;

/**
 * 鍗忚jar绫诲姞杞藉櫒
 *
 * @author gitee.com/LiexIoT
 * @version 1.0
 * @since 2025/8/9 19:23
 */
public class ProtocolJarClassLoader extends URLClassLoader {

  private final URL[] urls;

  public ProtocolJarClassLoader(URL[] urls, ClassLoader parent) {
    super(urls, parent);
    this.urls = urls;
  }

  @Override
  public void close() throws IOException {
    super.close();
  }

  public URL[] getUrls() {
    return this.urls;
  }
}

