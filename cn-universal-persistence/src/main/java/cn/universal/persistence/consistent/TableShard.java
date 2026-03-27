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

package cn.universal.persistence.consistent;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Target(value = {ElementType.TYPE, ElementType.METHOD})
@Retention(RetentionPolicy.RUNTIME)
public @interface TableShard {

  // 琛ㄥ墠缂€鍚?  String tableNamePrefix();

  // 鍊?  String value() default "";

  // 鏄惁鏄瓧娈靛悕锛屽鏋滄槸闇€瑕佽В鏋愯姹傚弬鏁版敼瀛楁鍚嶇殑鍊硷紙榛樿鍚︼級
  boolean fieldFlag() default false;

  // 瀵瑰簲鐨勫垎琛ㄧ瓥鐣ョ被
  Class<? extends ITableShardingStrategy> shardStrategy();
}

