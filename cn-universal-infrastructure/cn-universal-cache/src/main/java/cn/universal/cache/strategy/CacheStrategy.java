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

package cn.universal.cache.strategy;

/**
 * 缂撳瓨绛栫暐鏋氫妇
 *
 * @author gitee.com/LiexIoT
 * @version 1.0
 * @since 2025/1/20
 */
public enum CacheStrategy {

  /** 鐩村啓绛栫暐锛氬悓姝ュ啓鍏ユ墍鏈夌紦瀛樼骇鍒?浼樼偣锛氫竴鑷存€ф渶濂?缂虹偣锛氬啓鍏ユ€ц兘杈冧綆 */
  WRITE_THROUGH,

  /** 鍥炲啓绛栫暐锛氬紓姝ュ啓鍏2缂撳瓨 浼樼偣锛氬啓鍏ユ€ц兘鏈€濂?缂虹偣锛氬彲鑳藉瓨鍦ㄧ煭鏆傜殑鏁版嵁涓嶄竴鑷?*/
  WRITE_BEHIND,

  /** 缁曞啓绛栫暐锛氬彧鍐橪2缂撳瓨锛孡1閫氳繃璇诲彇鍥炲～ 浼樼偣锛氬唴瀛樺弸濂斤紝閫傚悎璇诲鍐欏皯鐨勫満鏅?缂虹偣锛氶娆¤鍙栭渶瑕佸洖濉獿1 */
  WRITE_AROUND
}

