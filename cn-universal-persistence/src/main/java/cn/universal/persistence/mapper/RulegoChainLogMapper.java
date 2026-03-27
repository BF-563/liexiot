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

package cn.universal.persistence.mapper;

import cn.universal.persistence.entity.RulegoChainLog;
import java.util.List;
import org.apache.ibatis.annotations.Param;
import tk.mybatis.mapper.common.Mapper;

/**
 * rulego瑙勫垯閾炬墽琛屾棩蹇桵apper鎺ュ彛
 *
 * @author gitee.com/LiexIoT
 * @since 2025/01/15
 */
public interface RulegoChainLogMapper extends Mapper<RulegoChainLog> {

  /**
   * 鏍规嵁rulegoId鏌ヨ鎵ц鏃ュ織
   *
   * @param rulegoId rulego瑙勫垯閾綢D
   * @param limit 闄愬埗鏉℃暟
   * @return 鎵ц鏃ュ織鍒楄〃
   */
  List<RulegoChainLog> selectByRulegoId(
      @Param("rulegoId") String rulegoId, @Param("limit") Integer limit);

  /**
   * 鏍规嵁鎵цID鏌ヨ鏃ュ織
   *
   * @param executionId 鎵цID
   * @return 鎵ц鏃ュ織
   */
  RulegoChainLog selectByExecutionId(@Param("executionId") String executionId);
}

