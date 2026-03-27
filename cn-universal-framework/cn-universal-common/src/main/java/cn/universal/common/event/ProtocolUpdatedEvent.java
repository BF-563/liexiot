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

package cn.universal.common.event;

import lombok.Getter;
import org.springframework.context.ApplicationEvent;

/**
 * 鍗忚鏇存柊浜嬩欢
 *
 * <p>褰撳崗璁厤缃洿鏂版椂瑙﹀彂锛岀敤浜庨€氱煡鐩稿叧缁勪欢娓呯悊缂撳瓨
 *
 * @author gitee.com/LiexIoT
 * @version 1.0
 * @since 2025/01/20
 */
@Getter
public class ProtocolUpdatedEvent extends ApplicationEvent {

  private final String productKey;
  private final String protocolType;

  /**
   * 鏋勯€犲嚱鏁?   *
   * @param source 浜嬩欢婧?   * @param productKey 浜у搧Key
   * @param protocolType 鍗忚绫诲瀷
   */
  public ProtocolUpdatedEvent(Object source, String productKey, String protocolType) {
    super(source);
    this.productKey = productKey;
    this.protocolType = protocolType;
  }
}

