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

package cn.universal.common.config;

import cn.hutool.core.util.StrUtil;
import cn.hutool.crypto.digest.MD5;
import cn.hutool.json.JSONUtil;
import java.lang.reflect.Method;
import org.springframework.cache.interceptor.KeyGenerator;
import org.springframework.stereotype.Component;

@Component("redisKeyGenerate")
public class RedisKeyGenerate implements KeyGenerator {

  @Override
  public Object generate(Object target, Method method, Object... params) {
    // 鐢熸垚鍙傛暟鍝堝笇鍊?    String paramsHash = generateParamsHash(params);
    return target.getClass().getSimpleName() + "::" + paramsHash;
  }

  private String generateParamsHash(Object... params) {
    if (params == null || params.length == 0) {
      return StrUtil.EMPTY;
    }
    // 浣跨敤MD5鎴朣HA256鐢熸垚鐭搱甯?    return MD5.create().digestHex16(JSONUtil.toJsonStr(params));
  }
}

