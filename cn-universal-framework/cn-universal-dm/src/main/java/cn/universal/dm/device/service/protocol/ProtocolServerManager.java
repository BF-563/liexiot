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

package cn.universal.dm.device.service.protocol;

/**
 * 鍗忚鏈嶅姟鍣ㄧ鐞嗗櫒鎺ュ彛
 *
 * <p>鐢ㄤ簬绠＄悊鍗忚鏈嶅姟鍣ㄧ殑鐢熷懡鍛ㄦ湡锛屽寘鎷惎鍔ㄣ€佸仠姝€侀噸鍚瓑鎿嶄綔
 *
 * @author gitee.com/LiexIoT
 * @version 1.0
 * @since 2025/1/9
 */
public interface ProtocolServerManager {

  /**
   * 鑾峰彇鏈嶅姟鍣ㄥ疄渚?   *
   * @param productKey 浜у搧Key
   * @return 鏈嶅姟鍣ㄥ疄渚嬶紝濡傛灉涓嶅瓨鍦ㄥ垯杩斿洖null
   */
  Object getServerInstance(String productKey);

  /**
   * 妫€鏌ユ湇鍔″櫒鏄惁瀛樻椿
   *
   * @param serverInstance 鏈嶅姟鍣ㄥ疄渚?   * @return 鏄惁瀛樻椿
   */
  boolean isAlive(Object serverInstance);
}

