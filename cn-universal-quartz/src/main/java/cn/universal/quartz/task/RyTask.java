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

package cn.universal.quartz.task;

import cn.hutool.core.util.StrUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/** 瀹氭椂浠诲姟璋冨害娴嬭瘯 @Author ruoyi */
@Component("ryTask")
@Slf4j
public class RyTask {

  public void ryMultipleParams(String s, Boolean b, Long l, Double d, Integer i) {
    log.info(StrUtil.format("鎵ц澶氬弬鏂规硶锛?瀛楃涓茬被鍨媨}锛屽竷灏旂被鍨媨}锛岄暱鏁村瀷{}锛屾诞鐐瑰瀷{}锛屾暣褰}", s, b, l, d, i));
  }

  public void ryParams(String params) {
    log.info("鎵ц鏈夊弬鏂规硶锛? + params);
  }

  public void ryNoParams() {
    log.info("鎵ц鏃犲弬鏂规硶");
  }
}

