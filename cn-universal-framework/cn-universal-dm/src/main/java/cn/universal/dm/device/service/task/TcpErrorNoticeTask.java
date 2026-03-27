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

import cn.universal.common.constant.IoTConstant;
import cn.universal.common.utils.DingTalkUtil;
import jakarta.annotation.Resource;
import java.util.Iterator;
import java.util.Map;
import java.util.Map.Entry;
import java.util.concurrent.TimeUnit;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
@Slf4j
public class TcpErrorNoticeTask {

  @Resource private StringRedisTemplate stringRedisTemplate;
  private final String KEY = "tcpErrorNoticeTask";

  @Scheduled(cron = "0 55 8 * *  ? ")
  public void doTcpErrorNotice() {
    // 鍒嗗竷寮忛攣,鍙墽琛?娆★紝蹇呴』璁剧疆澶辨晥鏃堕棿
    boolean flag = stringRedisTemplate.opsForValue().setIfAbsent(KEY, "0", 5, TimeUnit.MINUTES);
    if (!flag) {
      return;
    }
    log.info("寮€濮嬫墽琛宼cp杩炴帴閿欒娆℃暟閫氱煡");
    Map<Object, Object> entries =
        stringRedisTemplate.opsForHash().entries(IoTConstant.TCP_ERROR_MONITOR);
    String msg = "tcp寮傚父杩炴帴鏁扮粺璁?\n";
    Iterator<Entry<Object, Object>> iterable = entries.entrySet().iterator();
    if (!iterable.hasNext()) {
      log.info("缁撴潫tcp杩炴帴閿欒娆℃暟閫氱煡");
      return;
    }
    while (iterable.hasNext()) {
      Map.Entry<Object, Object> entry = iterable.next();
      String host = entry.getKey().toString();
      Integer num = Integer.parseInt(entry.getValue().toString());
      msg = msg + String.format("ip=[ %s ]杩涘叆榛戝悕鍗曞悗閲嶅杩炴帴[ %d ]娆?, host, num) + "\n";
    }
    DingTalkUtil.send(msg);
    stringRedisTemplate.delete(IoTConstant.TCP_ERROR_MONITOR);
    log.info("缁撴潫tcp杩炴帴閿欒娆℃暟閫氱煡");
  }
}

