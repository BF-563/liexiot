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

package cn.universal.jar.driver.demo;

import cn.universal.core.protocol.jar.JarDriverCodecService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * 娴嬭瘯鐢ㄧ殑 JarDriverCodecService Bean 鐢ㄤ簬娴嬭瘯 JarDriverCodecService 鎺ュ彛锛堜笁涓弬鏁帮級鐨勫姞杞藉拰璋冪敤
 *
 * @author gitee.com/LiexIoT
 * @version 1.0
 * @since 2025/11/02
 */
@Service("testJarCodec")
@Slf4j
public class TestJarDriverCodecService implements JarDriverCodecService {

  @Override
  public String productKey() {
    return "testJarCodec";
  }

  @Override
  public String preDecode(String payload, Object context) {
    log.info(
        "TestJarDriverCodecService preDecode called with  payload: {}, context: {}",
        payload,
        context);
    return "preDecode:" + payload;
  }

  @Override
  public String encode(String payload, Object context) {
    log.info(
        "TestJarDriverCodecService encode called with  payload: {}, context: {}", payload, context);
    return "encode:" + payload;
  }

  @Override
  public String decode(String payload, Object context) {
    log.info(
        "TestJarDriverCodecService decode called with  payload: {}, context: {}", payload, context);
    return "decode:" + payload;
  }
}

