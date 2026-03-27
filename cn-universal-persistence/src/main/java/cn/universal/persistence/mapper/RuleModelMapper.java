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

import cn.universal.persistence.common.BaseMapper;
import cn.universal.persistence.entity.RuleModel;
import cn.universal.persistence.entity.bo.RuleModelBO;
import cn.universal.persistence.entity.vo.RuleModelVO;
import java.util.List;
import org.apache.ibatis.annotations.Param;

/**
 * 瑙勫垯妯″瀷Mapper @Author gitee.com/LiexIoT
 *
 * @since 2023/1/13 14:31
 */
public interface RuleModelMapper extends BaseMapper<RuleModel> {

  /**
   * 鏌ヨ璁惧鐩稿叧鐨勮鍒欐ā鍨?   *
   * @param ruleModelBo
   * @return
   */
  List<RuleModel> selectRuleByBo(@Param("bo") RuleModelBO ruleModelBo);

  /**
   * 鏌ヨ瑙勫垯妯″瀷
   *
   * @param ruleModelBo
   * @return
   */
  List<RuleModelVO> selectRuleListByBo(@Param("bo") RuleModelBO ruleModelBo);
}

