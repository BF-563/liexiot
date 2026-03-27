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

import cn.hutool.core.io.IoUtil;
import cn.hutool.core.util.IdUtil;
import cn.universal.common.config.UnivUPloadConfig;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.io.UnsupportedEncodingException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import org.apache.commons.lang3.ArrayUtils;

/** 鏂囦欢澶勭悊宸ュ叿绫?@Author ruoyi */
public class FileUtils {

  public static String FILENAME_PATTERN = "[a-zA-Z0-9_\\-\\|\\.\\u4e00-\\u9fa5]+";

  /**
   * 杈撳嚭鎸囧畾鏂囦欢鐨刡yte鏁扮粍
   *
   * @param filePath 鏂囦欢璺緞
   * @param os 杈撳嚭娴?   * @return
   */
  public static void writeBytes(String filePath, OutputStream os) throws IOException {
    FileInputStream fis = null;
    try {
      File file = new File(filePath);
      if (!file.exists()) {
        throw new FileNotFoundException(filePath);
      }
      fis = new FileInputStream(file);
      byte[] b = new byte[1024];
      int length;
      while ((length = fis.read(b)) > 0) {
        os.write(b, 0, length);
      }
    } catch (IOException e) {
      throw e;
    } finally {
      IoUtil.close(os);
      IoUtil.close(fis);
    }
  }

  /**
   * 鍐欐暟鎹埌鏂囦欢涓?   *
   * @param data 鏁版嵁
   * @return 鐩爣鏂囦欢
   * @throws IOException IO寮傚父
   */
  public static String writeImportBytes(byte[] data) throws IOException {
    return writeBytes(data, UnivUPloadConfig.getImportPath());
  }

  /**
   * 鍐欐暟鎹埌鏂囦欢涓?   *
   * @param data 鏁版嵁
   * @param uploadDir 鐩爣鏂囦欢
   * @return 鐩爣鏂囦欢
   * @throws IOException IO寮傚父
   */
  public static String writeBytes(byte[] data, String uploadDir) throws IOException {
    FileOutputStream fos = null;
    String pathName = "";
    try {
      String extension = getFileExtendName(data);
      pathName = DateUtils.datePath() + "/" + IdUtil.fastUUID() + "." + extension;
      File file = FileUploadUtils.getAbsoluteFile(uploadDir, pathName);
      fos = new FileOutputStream(file);
      fos.write(data);
    } finally {
      IoUtil.close(fos);
    }
    return FileUploadUtils.getPathFileName(uploadDir, pathName);
  }

  /**
   * 鍒犻櫎鏂囦欢
   *
   * @param filePath 鏂囦欢
   * @return
   */
  public static boolean deleteFile(String filePath) {
    boolean flag = false;
    File file = new File(filePath);
    // 璺緞涓烘枃浠朵笖涓嶄负绌哄垯杩涜鍒犻櫎
    if (file.isFile() && file.exists()) {
      file.delete();
      flag = true;
    }
    return flag;
  }

  /**
   * 鏂囦欢鍚嶇О楠岃瘉
   *
   * @param filename 鏂囦欢鍚嶇О
   * @return true 姝ｅ父 false 闈炴硶
   */
  public static boolean isValidFilename(String filename) {
    return filename.matches(FILENAME_PATTERN);
  }

  /**
   * 妫€鏌ユ枃浠舵槸鍚﹀彲涓嬭浇
   *
   * @param resource 闇€瑕佷笅杞界殑鏂囦欢
   * @return true 姝ｅ父 false 闈炴硶
   */
  public static boolean checkAllowDownload(String resource) {
    // 绂佹鐩綍涓婅烦绾у埆
    if (StringUtils.contains(resource, "..")) {
      return false;
    }

    // 妫€鏌ュ厑璁镐笅杞界殑鏂囦欢瑙勫垯
    if (ArrayUtils.contains(
        MimeTypeUtils.DEFAULT_ALLOWED_EXTENSION, FileTypeUtils.getFileType(resource))) {
      return true;
    }

    // 涓嶅湪鍏佽涓嬭浇鐨勬枃浠惰鍒?    return false;
  }

  /**
   * 涓嬭浇鏂囦欢鍚嶉噸鏂扮紪鐮?   *
   * @param request 璇锋眰瀵硅薄
   * @param fileName 鏂囦欢鍚?   * @return 缂栫爜鍚庣殑鏂囦欢鍚?   */
  public static String setFileDownloadHeader(HttpServletRequest request, String fileName)
      throws UnsupportedEncodingException {
    final String agent = request.getHeader("USER-AGENT");
    String filename = fileName;
    if (agent.contains("MSIE")) {
      // IE娴忚鍣?      filename = URLEncoder.encode(filename, "utf-8");
      filename = filename.replace("+", " ");
    } else if (agent.contains("Firefox")) {
      // 鐏嫄娴忚鍣?      filename = new String(fileName.getBytes(), "ISO8859-1");
    } else if (agent.contains("Chrome")) {
      // google娴忚鍣?      filename = URLEncoder.encode(filename, "utf-8");
    } else {
      // 鍏跺畠娴忚鍣?      filename = URLEncoder.encode(filename, "utf-8");
    }
    return filename;
  }

  /**
   * 涓嬭浇鏂囦欢鍚嶉噸鏂扮紪鐮?   *
   * @param response 鍝嶅簲瀵硅薄
   * @param realFileName 鐪熷疄鏂囦欢鍚?   * @return
   */
  public static void setAttachmentResponseHeader(HttpServletResponse response, String realFileName)
      throws UnsupportedEncodingException {
    String percentEncodedFileName = percentEncode(realFileName);

    StringBuilder contentDispositionValue = new StringBuilder();
    contentDispositionValue
        .append("attachment; filename=")
        .append(percentEncodedFileName)
        .append(";")
        .append("filename*=")
        .append("utf-8''")
        .append(percentEncodedFileName);

    response.addHeader("Access-Control-Allow-Origin", "*");
    response.addHeader("Access-Control-Expose-Headers", "Content-Disposition,download-filename");
    response.setHeader("Content-disposition", contentDispositionValue.toString());
    response.setHeader("download-filename", percentEncodedFileName);
  }

  /**
   * 鐧惧垎鍙风紪鐮佸伐鍏锋柟娉?   *
   * @param s 闇€瑕佺櫨鍒嗗彿缂栫爜鐨勫瓧绗︿覆
   * @return 鐧惧垎鍙风紪鐮佸悗鐨勫瓧绗︿覆
   */
  public static String percentEncode(String s) throws UnsupportedEncodingException {
    String encode = URLEncoder.encode(s, StandardCharsets.UTF_8.toString());
    return encode.replaceAll("\\+", "%20");
  }

  /**
   * 鑾峰彇鍥惧儚鍚庣紑
   *
   * @param photoByte 鍥惧儚鏁版嵁
   * @return 鍚庣紑鍚?   */
  public static String getFileExtendName(byte[] photoByte) {
    String strFileExtendName = "jpg";
    if ((photoByte[0] == 71)
        && (photoByte[1] == 73)
        && (photoByte[2] == 70)
        && (photoByte[3] == 56)
        && ((photoByte[4] == 55) || (photoByte[4] == 57))
        && (photoByte[5] == 97)) {
      strFileExtendName = "gif";
    } else if ((photoByte[6] == 74)
        && (photoByte[7] == 70)
        && (photoByte[8] == 73)
        && (photoByte[9] == 70)) {
      strFileExtendName = "jpg";
    } else if ((photoByte[0] == 66) && (photoByte[1] == 77)) {
      strFileExtendName = "bmp";
    } else if ((photoByte[1] == 80) && (photoByte[2] == 78) && (photoByte[3] == 71)) {
      strFileExtendName = "png";
    }
    return strFileExtendName;
  }
}

