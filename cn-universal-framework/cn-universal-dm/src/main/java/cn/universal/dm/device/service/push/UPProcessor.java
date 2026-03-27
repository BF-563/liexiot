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

package cn.universal.dm.device.service.push;

import cn.universal.dm.device.entity.IoTPushResult;
import cn.universal.persistence.base.BaseUPRequest;
import java.util.List;

/**
 * 涓婅娑堟伅澶勭悊鍣ㄦ帴鍙ｏ紝鐢ㄤ簬鎻掍欢鍖栨墿灞? *
 * @author gitee.com/LiexIoT
 * @version 1.0
 * @since 2025/1/9
 */
public interface UPProcessor<T extends BaseUPRequest> {

  /**
   * 澶勭悊鍣ㄥ悕绉?   *
   * @return 澶勭悊鍣ㄥ悕绉?   */
  String getName();

  /**
   * 澶勭悊鍣ㄦ弿杩?   *
   * @return 澶勭悊鍣ㄦ弿杩?   */
  String getDescription();

  /**
   * 澶勭悊鍣ㄤ紭鍏堢骇锛屾暟瀛楄秺灏忎紭鍏堢骇瓒婇珮
   *
   * @return 浼樺厛绾?   */
  int getOrder();

  /**
   * 鎺ㄩ€佸墠澶勭悊
   *
   * @param upRequests 涓婅璇锋眰鍒楄〃
   * @return 澶勭悊鍚庣殑璇锋眰鍒楄〃
   */
  default List<T> beforePush(List<T> upRequests) {
    return upRequests;
  }

  /**
   * 鎺ㄩ€佸悗澶勭悊锛堝甫鎺ㄩ€佺粨鏋滐級
   *
   * @param upRequests 涓婅璇锋眰鍒楄〃
   * @param pushResults 鎺ㄩ€佺粨鏋滃垪琛?   */
  default void afterPush(List<T> upRequests, List<IoTPushResult> pushResults) {
    // 榛樿绌哄疄鐜?  }

  /**
   * 鏄惁鏀寔澶勭悊鎸囧畾绫诲瀷鐨勮姹?   *
   * @param request 璇锋眰瀵硅薄
   * @return 鏄惁鏀寔
   */
  default boolean supports(T request) {
    return true;
  }
}

