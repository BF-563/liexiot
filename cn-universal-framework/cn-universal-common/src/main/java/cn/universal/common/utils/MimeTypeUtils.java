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

package cn.universal.common.utils;

/** 濯掍綋绫诲瀷宸ュ叿绫?@Author ruoyi */
public class MimeTypeUtils {

  public static final String IMAGE_PNG = "image/png";

  public static final String IMAGE_JPG = "image/jpg";

  public static final String IMAGE_JPEG = "image/jpeg";

  public static final String IMAGE_BMP = "image/bmp";

  public static final String IMAGE_GIF = "image/gif";

  public static final String[] IMAGE_EXTENSION = {"bmp", "gif", "jpg", "jpeg", "png"};

  public static final String[] FLASH_EXTENSION = {"swf", "flv"};

  public static final String[] MEDIA_EXTENSION = {
    "swf", "flv", "mp3", "wav", "wma", "wmv", "mid", "avi", "mpg", "asf", "rm", "rmvb"
  };

  public static final String[] VIDEO_EXTENSION = {"mp4", "avi", "rmvb"};

  public static final String[] DEFAULT_ALLOWED_EXTENSION = {
    // 鍥剧墖
    "bmp",
    "gif",
    "jpg",
    "jpeg",
    "png",
    // word excel powerpoint
    "doc",
    "docx",
    "xls",
    "xlsx",
    "ppt",
    "pptx",
    "html",
    "htm",
    "txt",
    // 鍘嬬缉鏂囦欢
    "rar",
    "zip",
    "gz",
    "bz2",
    // 瑙嗛鏍煎紡
    "mp4",
    "avi",
    "rmvb",
    // pdf
    "pdf"
  };

  public static String getExtension(String prefix) {
    switch (prefix) {
      case IMAGE_PNG:
        return "png";
      case IMAGE_JPG:
        return "jpg";
      case IMAGE_JPEG:
        return "jpeg";
      case IMAGE_BMP:
        return "bmp";
      case IMAGE_GIF:
        return "gif";
      default:
        return "";
    }
  }
}

