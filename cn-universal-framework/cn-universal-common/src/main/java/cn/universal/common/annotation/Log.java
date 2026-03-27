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

package cn.universal.common.annotation;

import cn.universal.common.enums.BusinessType;
import cn.universal.common.enums.OperatorType;
import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/** 鑷畾涔夋搷浣滄棩蹇楄褰曟敞瑙?*/
@Target({ElementType.PARAMETER, ElementType.METHOD})
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface Log {

  /** 妯″潡 */
  public String title() default "";

  /** 鍔熻兘 */
  public BusinessType businessType() default BusinessType.OTHER;

  /** 鎿嶄綔浜虹被鍒?*/
  public OperatorType operatorType() default OperatorType.MANAGE;

  /** 鏄惁淇濆瓨璇锋眰鐨勫弬鏁?*/
  public boolean isSaveRequestData() default true;
}

