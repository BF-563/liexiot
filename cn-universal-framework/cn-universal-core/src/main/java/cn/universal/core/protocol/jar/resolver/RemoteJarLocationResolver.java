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
import cn.universal.core.protocol.jar.downloader.JarDownloader;
import lombok.extern.slf4j.Slf4j;

/**
 * 杩滅▼ JAR Location 瑙ｆ瀽鍣? * 澶勭悊 location 涓鸿繙绋?JAR URL 鐨勬儏鍐? *
 * @author gitee.com/LiexIoT
 * @version 1.0
 * @since 2025/11/02
 */
@Slf4j
public class RemoteJarLocationResolver implements LocationResolver {

    private final JarDownloader jarDownloader = new JarDownloader();

    @Override
    public boolean supports(String location) {
        if (location == null) {
            return false;
        }
        // 鍒ゆ柇鏄惁涓鸿繙绋?JAR URL
        return (location.startsWith("http://") || location.startsWith("https://"))
               && location.endsWith(".jar");
    }

    @Override
    public Object resolve(String location, String provider) throws CodecException {
        // 1. 涓嬭浇杩滅▼ JAR
        String localPath = jarDownloader.download(location);

        // 2. 浣跨敤鏈湴 JAR 瑙ｆ瀽鍣ㄥ鐞?        LocalJarLocationResolver localResolver = new LocalJarLocationResolver();
        return localResolver.resolve(localPath, provider);
    }
}


