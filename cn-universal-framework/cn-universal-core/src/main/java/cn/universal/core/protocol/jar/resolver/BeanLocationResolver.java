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

package cn.universal.core.protocol.jar.resolver;

import cn.hutool.extra.spring.SpringUtil;
import cn.universal.common.exception.CodecException;
import java.io.File;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeansException;

/**
 * Spring Bean Location 瑙ｆ瀽鍣?澶勭悊 location 涓?Spring Bean 鍚嶇О鐨勬儏鍐? *
 * @author gitee.com/LiexIoT
 * @version 1.0
 * @since 2025/11/02
 */
@Slf4j
public class BeanLocationResolver implements LocationResolver {

  @Override
  public boolean supports(String location) {
    if (location == null || location.contains("://")) {
      return false;
    }
    // 鎺掗櫎鏂囦欢璺緞鍜?JAR 鏂囦欢
    if (location.endsWith(".jar")
        || location.startsWith("/")
        || location.startsWith("\\")
        || location.contains(File.separator)) {
      return false;
    }
    // 妫€鏌?Spring 瀹瑰櫒涓槸鍚﹀瓨鍦ㄨ bean
    try {
      return SpringUtil.getBean(location)!=null;
    } catch (Exception e) {
      log.debug("妫€鏌?Bean 鏄惁瀛樺湪鏃跺嚭閿? location={}, error={}", location, e.getMessage());
      return false;
    }
  }

  @Override
  public Object resolve(String location, String provider) throws CodecException {
    try {
      // 浠?Spring 瀹瑰櫒鑾峰彇 Bean
      Object bean = SpringUtil.getBean(location);
      log.info(
          "浠?Spring 瀹瑰櫒鑾峰彇 Bean: location={}, provider={}, beanClass={}",
          location,
          provider,
          bean.getClass().getName());
      return bean;
    } catch (BeansException e) {
      throw new CodecException("鏃犳硶浠?Spring 瀹瑰櫒鑾峰彇 Bean: " + location, e);
    }
  }
}

