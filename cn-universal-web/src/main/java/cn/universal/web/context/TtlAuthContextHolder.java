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

package cn.universal.web.context;

import com.alibaba.ttl.TransmittableThreadLocal;

public class TtlAuthContextHolder {

  private TransmittableThreadLocal threadLocal = new TransmittableThreadLocal();
  private static final TtlAuthContextHolder instance = new TtlAuthContextHolder();

  private TtlAuthContextHolder() {}

  public static TtlAuthContextHolder getInstance() {
    return instance;
  }

  public void setContext(Object t) {
    this.threadLocal.set(t);
  }

  public String getContext() {
    return (String) this.threadLocal.get();
  }

  public void clear() {
    this.threadLocal.remove();
  }
}

