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

package cn.universal.plugins.protocolapi.extend;

import cn.hutool.core.collection.CollUtil;
import cn.universal.core.engine.reflection.JavaReflection;
import java.util.Map;
import org.springframework.context.ApplicationContext;
import org.springframework.context.ApplicationContextAware;
import org.springframework.stereotype.Component;

@Component
public class FunctionRegistrar implements ApplicationContextAware {

  @Override
  public void setApplicationContext(ApplicationContext context) {
    Map<String, IdeMagicFunction> beansOfType = context.getBeansOfType(IdeMagicFunction.class);
    if (CollUtil.isNotEmpty(beansOfType)) {
      beansOfType.forEach((key, value) -> JavaReflection.registerFunction(value));
    }
  }
}

