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

package cn.universal.admin.common.utils;

import cn.universal.common.config.UnivUPloadConfig;
import cn.universal.common.constant.Constants;
import cn.universal.common.utils.StringUtils;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.FileInputStream;
import java.io.InputStream;
import java.net.URL;
import java.net.URLConnection;
import java.util.Arrays;
import org.apache.poi.util.IOUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/** 鍥剧墖宸ュ叿绫?*/
public class ImageUtils {

  private static final Logger log = LoggerFactory.getLogger(ImageUtils.class);

  public static byte[] getImage(String imagePath) {
    InputStream is = getFile(imagePath);
    try {
      return IOUtils.toByteArray(is);
    } catch (Exception e) {
      log.error("鍔犺浇寮傚父", e);
      return null;
    } finally {
      IOUtils.closeQuietly(is);
    }
  }

  public static InputStream getFile(String imagePath) {
    try {
      byte[] result = readFile(imagePath);
      result = Arrays.copyOf(result, result.length);
      return new ByteArrayInputStream(result);
    } catch (Exception e) {
      log.error("鍥剧墖寮傚父", e);
    }
    return null;
  }

  /**
   * 璇诲彇鏂囦欢涓哄瓧鑺傛暟鎹?   *
   * @param url 鍦板潃
   * @return 瀛楄妭鏁版嵁
   */
  public static byte[] readFile(String url) {
    InputStream in = null;
    ByteArrayOutputStream baos = null;
    try {
      if (url.startsWith("http")) {
        // 缃戠粶鍦板潃
        URL urlObj = new URL(url);
        URLConnection urlConnection = urlObj.openConnection();
        urlConnection.setConnectTimeout(30 * 1000);
        urlConnection.setReadTimeout(60 * 1000);
        urlConnection.setDoInput(true);
        in = urlConnection.getInputStream();
      } else {
        // 鏈満鍦板潃
        String localPath = UnivUPloadConfig.getProfile();
        String downloadPath =
            localPath + StringUtils.substringAfter(url, Constants.RESOURCE_PREFIX);
        in = new FileInputStream(downloadPath);
      }
      return IOUtils.toByteArray(in);
    } catch (Exception e) {
      log.error("鑾峰彇鏂囦欢璺緞寮傚父", e);
      return null;
    } finally {
      IOUtils.closeQuietly(in);
      IOUtils.closeQuietly(baos);
    }
  }
}

