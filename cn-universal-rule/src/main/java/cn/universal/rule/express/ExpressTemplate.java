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

package cn.universal.rule.express;

import cn.universal.rule.function.RuleFunctionTemplate;
import com.ql.util.express.DefaultContext;
import com.ql.util.express.ExpressRunner;
import com.ql.util.express.Operator;
import jakarta.annotation.PostConstruct;
import jakarta.annotation.Resource;
import java.util.Map;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * QLExpress鏂囨湰鎵ц @Author gitee.com/LiexIoT
 *
 * @since 2025/8/25 14:07
 */
@Component
@Slf4j
public class ExpressTemplate {

  private static final ExpressRunner RUNNER = new ExpressRunner();

  @Resource private RuleFunctionTemplate ruleFunctionTemplate;

  @PostConstruct
  public void initFunction() {
    ruleFunctionTemplate
        .getAllFunctions()
        .forEach(
            function ->
                RUNNER.addFunction(
                    function.functionName(),
                    new Operator() {
                      @Override
                      public Object executeInner(Object[] list) {
                        return function.executeFunction(list);
                      }
                    }));
  }

  /**
   * 鎵ц涓€娈垫枃鏈?   *
   * @param express 绋嬪簭鏂囨湰
   * @param context 鎵ц涓婁笅鏂?   * @return Object 鎵ц缁撴灉
   */
  public Object execute(String express, Map<String, Object> context) {
    DefaultContext<String, Object> defaultContext = new DefaultContext<>();
    defaultContext.putAll(context);
    try {
      return RUNNER.execute(express, defaultContext, null, false, false);
    } catch (Exception ignore) {

    }
    return null;
  }

  /**
   * 鎵ц涓€娈垫枃鏈?   *
   * @param express 绋嬪簭鏂囨湰
   * @param context 鎵ц涓婁笅鏂?   * @return Boolean 鎵ц缁撴灉
   */
  public Boolean executeTest(String express, Map<String, Object> context) {
    return (Boolean) execute(express, context);
  }
}

