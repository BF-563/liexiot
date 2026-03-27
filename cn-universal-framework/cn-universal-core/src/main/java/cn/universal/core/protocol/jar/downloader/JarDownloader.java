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

package cn.universal.core.protocol.jar.downloader;

import cn.hutool.core.util.StrUtil;
import cn.hutool.crypto.digest.DigestUtil;
import cn.hutool.http.HttpUtil;
import cn.universal.common.exception.CodecException;
import java.io.File;
import lombok.extern.slf4j.Slf4j;

/**
 * 杩滅▼ JAR 涓嬭浇鍣? * 璐熻矗涓嬭浇杩滅▼ JAR 鏂囦欢鍒版湰鍦扮紦瀛? *
 * @author gitee.com/LiexIoT
 * @version 1.0
 * @since 2025/11/02
 */
@Slf4j
public class JarDownloader {

    private static final String JAR_CACHE_DIR = System.getProperty("java.io.tmpdir") +
                                                 File.separator + "liexiot-jar-cache";

    /**
     * 涓嬭浇杩滅▼ JAR 鏂囦欢
     *
     * @param remoteUrl 杩滅▼ URL
     * @return 鏈湴鏂囦欢璺緞
     * @throws CodecException 涓嬭浇澶辫触鏃舵姏鍑哄紓甯?     */
    public String download(String remoteUrl) throws CodecException {
        try {
            // 1. 鍒涘缓缂撳瓨鐩綍
            File cacheDir = new File(JAR_CACHE_DIR);
            if (!cacheDir.exists()) {
                boolean created = cacheDir.mkdirs();
                if (!created) {
                    throw new CodecException("鏃犳硶鍒涘缓 JAR 缂撳瓨鐩綍: " + JAR_CACHE_DIR);
                }
                log.info("鍒涘缓 JAR 缂撳瓨鐩綍: {}", JAR_CACHE_DIR);
            }

            // 2. 鐢熸垚鏈湴鏂囦欢鍚嶏紙浣跨敤 URL 鐨?MD5 浣滀负鏂囦欢鍚嶏紝閬垮厤閲嶅涓嬭浇锛?            String fileName = generateFileName(remoteUrl);
            File localFile = new File(cacheDir, fileName);

            // 3. 妫€鏌ユ枃浠舵槸鍚﹀凡瀛樺湪
            if (localFile.exists() && localFile.length() > 0) {
                log.info("浣跨敤缂撳瓨鐨?JAR 鏂囦欢: {}", localFile.getAbsolutePath());
                return localFile.getAbsolutePath();
            }

            // 4. 涓嬭浇鏂囦欢
            log.info("寮€濮嬩笅杞借繙绋?JAR: {}", remoteUrl);
            long size = HttpUtil.downloadFile(remoteUrl, localFile);
            if (size <= 0) {
                throw new CodecException("涓嬭浇鐨?JAR 鏂囦欢澶у皬涓?0: " + remoteUrl);
            }
            log.info("JAR 涓嬭浇瀹屾垚: {}, 澶у皬: {} bytes", localFile.getAbsolutePath(), size);

            return localFile.getAbsolutePath();
        } catch (Exception e) {
            if (e instanceof CodecException) {
                throw e;
            }
            throw new CodecException("涓嬭浇杩滅▼ JAR 澶辫触: " + remoteUrl + ", error: " + e.getMessage(), e);
        }
    }

    /**
     * 鐢熸垚鏂囦欢鍚嶏紙浣跨敤 URL 鐨?MD5 鍊硷級
     *
     * @param url 杩滅▼ URL
     * @return 鏂囦欢鍚?     */
    private String generateFileName(String url) {
        String md5 = DigestUtil.md5Hex(url);
        // 灏濊瘯浠?URL 涓彁鍙栧師濮嬫枃浠跺悕
        String originalName = extractFileName(url);
        if (StrUtil.isNotBlank(originalName) && originalName.endsWith(".jar")) {
            return md5 + "_" + originalName;
        }
        return md5 + ".jar";
    }

    /**
     * 浠?URL 涓彁鍙栨枃浠跺悕
     *
     * @param url URL
     * @return 鏂囦欢鍚?     */
    private String extractFileName(String url) {
        try {
            int lastSlash = url.lastIndexOf('/');
            if (lastSlash >= 0 && lastSlash < url.length() - 1) {
                String fileName = url.substring(lastSlash + 1);
                // 绉婚櫎鏌ヨ鍙傛暟
                int queryIndex = fileName.indexOf('?');
                if (queryIndex > 0) {
                    fileName = fileName.substring(0, queryIndex);
                }
                return fileName;
            }
        } catch (Exception e) {
            log.debug("鎻愬彇鏂囦欢鍚嶅け璐? url={}, error={}", url, e.getMessage());
        }
        return null;
    }
}


