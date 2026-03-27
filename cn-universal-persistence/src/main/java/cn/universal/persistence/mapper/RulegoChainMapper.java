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

import cn.universal.persistence.entity.RulegoChain;
import cn.universal.persistence.entity.bo.RulegoChainBO;
import cn.universal.persistence.entity.vo.RulegoChainVO;
import java.util.List;
import org.apache.ibatis.annotations.Param;
import tk.mybatis.mapper.common.Mapper;

/**
 * rulego瑙勫垯閾綧apper鎺ュ彛
 *
 * @author gitee.com/LiexIoT
 * @since 2025/01/15
 */
public interface RulegoChainMapper extends Mapper<RulegoChain> {

  /**
   * 鏍规嵁鏉′欢鏌ヨ瑙勫垯閾惧垪琛?   *
   * @param bo 鏌ヨ鏉′欢
   * @return 瑙勫垯閾惧垪琛?   */
  List<RulegoChainVO> selectRulegoChainListByBo(@Param("bo") RulegoChainBO bo);

  /**
   * 鏍规嵁rulegoId鏌ヨ瑙勫垯閾?   *
   * @param rulegoId rulego瑙勫垯閾綢D
   * @return 瑙勫垯閾句俊鎭?   */
  RulegoChain selectByRulegoId(@Param("rulegoId") String rulegoId);

  /**
   * 鏍规嵁鍒涘缓浜烘煡璇㈣鍒欓摼鍒楄〃
   *
   * @param creatorId 鍒涘缓浜篒D
   * @return 瑙勫垯閾惧垪琛?   */
  List<RulegoChain> selectByCreatorId(@Param("creatorId") String creatorId);

  /**
   * 鏇存柊DSL鍐呭
   *
   * @param rulegoId rulego瑙勫垯閾綢D
   * @param dslContent DSL鍐呭
   * @return 鏇存柊琛屾暟
   */
  int updateDslContent(@Param("rulegoId") String rulegoId, @Param("dslContent") String dslContent);
}

