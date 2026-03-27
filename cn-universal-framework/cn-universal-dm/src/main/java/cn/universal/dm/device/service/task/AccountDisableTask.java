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

package cn.universal.dm.device.service.task;

import cn.universal.persistence.mapper.IoTUserMapper;
import jakarta.annotation.Resource;
import java.util.concurrent.TimeUnit;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
@Slf4j
public class AccountDisableTask {

  private final String KEY = "job:accountDisable";
  @Resource private StringRedisTemplate stringRedisTemplate;
  @Resource private IoTUserMapper iotUserMapper;

  @Scheduled(cron = "0 20 1 * *  ? ")
  public void doAccountDisable() {
    // 鍒嗗竷寮忛攣,鍙墽琛?娆★紝蹇呴』璁剧疆澶辨晥鏃堕棿
    boolean flag = stringRedisTemplate.opsForValue().setIfAbsent(KEY, "0", 5, TimeUnit.MINUTES);
    if (!flag) {
      return;
    }
    log.info("寮€濮嬫墽琛岃处鍙风鐢ㄦ壂鎻?);
    int rows = iotUserMapper.doAccountDisable();
    log.info("缁撴潫璐﹀彿绂佺敤鎵弿锛屾湰娆＄鐢▄}涓处鍙?, rows);
  }
}

