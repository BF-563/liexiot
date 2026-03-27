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

package cn.universal.common.exception;

import java.util.Arrays;
import org.apache.commons.fileupload.FileUploadException;

/** 鏂囦欢涓婁紶 璇紓甯哥被 @Author ruoyi */
public class InvalidExtensionException extends FileUploadException {

  private static final long serialVersionUID = 1L;

  private String[] allowedExtension;
  private String extension;
  private String filename;

  public InvalidExtensionException(String[] allowedExtension, String extension, String filename) {
    super(
        "filename : ["
            + filename
            + "], extension : ["
            + extension
            + "], allowed extension : ["
            + Arrays.toString(allowedExtension)
            + "]");
    this.allowedExtension = allowedExtension;
    this.extension = extension;
    this.filename = filename;
  }

  public String[] getAllowedExtension() {
    return allowedExtension;
  }

  public String getExtension() {
    return extension;
  }

  public String getFilename() {
    return filename;
  }

  public static class InvalidImageExtensionException extends InvalidExtensionException {

    private static final long serialVersionUID = 1L;

    public InvalidImageExtensionException(
        String[] allowedExtension, String extension, String filename) {
      super(allowedExtension, extension, filename);
    }
  }

  public static class InvalidFlashExtensionException extends InvalidExtensionException {

    private static final long serialVersionUID = 1L;

    public InvalidFlashExtensionException(
        String[] allowedExtension, String extension, String filename) {
      super(allowedExtension, extension, filename);
    }
  }

  public static class InvalidMediaExtensionException extends InvalidExtensionException {

    private static final long serialVersionUID = 1L;

    public InvalidMediaExtensionException(
        String[] allowedExtension, String extension, String filename) {
      super(allowedExtension, extension, filename);
    }
  }

  public static class InvalidVideoExtensionException extends InvalidExtensionException {

    private static final long serialVersionUID = 1L;

    public InvalidVideoExtensionException(
        String[] allowedExtension, String extension, String filename) {
      super(allowedExtension, extension, filename);
    }
  }
}

