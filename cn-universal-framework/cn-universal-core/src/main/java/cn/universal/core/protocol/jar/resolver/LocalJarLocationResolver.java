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

import cn.universal.common.exception.CodecException;
import cn.universal.core.protocol.jar.ProtocolJarClassLoader;
import java.io.File;
import java.net.MalformedURLException;
import java.net.URISyntaxException;
import java.net.URL;
import lombok.extern.slf4j.Slf4j;

/**
 * 鏈湴 JAR Location 瑙ｆ瀽鍣? * 澶勭悊 location 涓烘湰鍦?JAR 鏂囦欢璺緞鐨勬儏鍐? *
 * @author gitee.com/LiexIoT
 * @version 1.0
 * @since 2025/11/02
 */
@Slf4j
public class LocalJarLocationResolver implements LocationResolver {

    @Override
    public boolean supports(String location) {
        if (location == null) {
            return false;
        }
        // 鍒ゆ柇鏄惁涓烘湰鍦版枃浠惰矾寰?        return location.endsWith(".jar") ||
               location.startsWith("/") ||
               location.startsWith("\\") ||
               location.contains(File.separator);
    }

    @Override
    public Object resolve(String location, String provider) throws CodecException {
        // 1. 妫€鏌ユ枃浠舵槸鍚﹀瓨鍦?        File jarFile = new File(location);
        if (!jarFile.exists()) {
            throw new CodecException("JAR 鏂囦欢涓嶅瓨鍦? " + location);
        }

        // 2. 鍒涘缓 URL
        URL url;
        try {
            if (!location.contains("://")) {
                url = jarFile.toURI().toURL();
            } else {
                url = new java.net.URI("jar:" + location + "!/").toURL();
            }
        } catch (MalformedURLException | URISyntaxException e) {
            throw new CodecException("鏃犳晥鐨?JAR URL: " + location, e);
        }

        // 3. 鍒涘缓 ClassLoader 骞跺姞杞界被
        ProtocolJarClassLoader loader = createClassLoader(url);
        try {
            Class<?> clazz = Class.forName(provider, true, loader);
            Object instance = clazz.getDeclaredConstructor().newInstance();
            log.info("鎴愬姛鍔犺浇 JAR 绫? provider={}, location={}, class={}",
                    provider, location, clazz.getName());
            return instance;
        } catch (Exception e) {
            throw new CodecException("鏃犳硶瀹炰緥鍖栫被: " + provider + ", location: " + location, e);
        }
    }

    /**
     * 鍒涘缓 ClassLoader
     *
     * @param url JAR URL
     * @return ClassLoader
     */
    private ProtocolJarClassLoader createClassLoader(URL url) {
        return new ProtocolJarClassLoader(new URL[]{url},
                                         this.getClass().getClassLoader());
    }
}


