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

package cn.universal.persistence.dto;

import java.util.HashMap;
import java.util.Map;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author gitee.com/LiexIoT
 * @version 1.0
 * @since 2023/4/27
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class LogStorePolicyDTO {
  @Builder.Default private Map<String, StorePolicy> properties = new HashMap<String, StorePolicy>();
  @Builder.Default private Map<String, StorePolicy> event = new HashMap<String, StorePolicy>();

  @Data
  @AllArgsConstructor
  @NoArgsConstructor
  public static class StorePolicy {

    /** 灞炴€ц嫳鏂囧悕 */
    private String id;

    /** 鏈€澶у瓨鍌ㄦ潯鏁?*/
    private int maxStorage;
  }
}

