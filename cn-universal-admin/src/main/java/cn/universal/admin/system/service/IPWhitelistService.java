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

package cn.universal.admin.system.service;

import cn.universal.common.utils.IPUtil;
import jakarta.annotation.Resource;
import java.util.List;
import java.util.Set;
import java.util.concurrent.TimeUnit;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

/**
 * 鐧藉悕鍗曟湇鍔? *
 * @version 1.0
 * @since 2023/8/11
 */
@Component
public class IPWhitelistService {

  private static final String REDIS_WHITE_KEY = "whitelist";

  @Value("${whitelist.enable:true}")
  private boolean whiteEnable;

  @Resource private ISysDictDataService iSysDictDataService;
  @Resource private StringRedisTemplate stringRedisTemplate;

  public boolean isWhitelisted(List<String> whitelistKeys, String ipAddress) {
    if (!whiteEnable) {
      return Boolean.TRUE;
    }
    boolean exist = stringRedisTemplate.hasKey(REDIS_WHITE_KEY + ":" + ipAddress);
    if (exist) {
      return Boolean.TRUE;
    }
    Set<String> ipLists = iSysDictDataService.selectWhitelist(whitelistKeys);
    boolean perMit = IPUtil.checkIPWhitelist(ipAddress, ipLists);
    if (perMit) {
      stringRedisTemplate
          .opsForValue()
          .set(REDIS_WHITE_KEY + ":" + ipAddress, "1", 1, TimeUnit.HOURS);
      return Boolean.TRUE;
    } else {
      return Boolean.FALSE;
    }
  }
}

