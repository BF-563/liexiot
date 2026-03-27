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

import java.lang.management.ManagementFactory;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import org.apache.commons.lang3.time.DateFormatUtils;

/** 鏃堕棿宸ュ叿绫?@Author ruoyi */
public class DateUtils extends org.apache.commons.lang3.time.DateUtils {

  public static String YYYY = "yyyy";

  public static String YYYY_MM = "yyyy-MM";

  public static String YYYY_MM_DD = "yyyy-MM-dd";

  public static String YYYYMMDDHHMMSS = "yyyyMMddHHmmss";

  public static String YYYY_MM_DD_HH_MM_SS = "yyyy-MM-dd HH:mm:ss";

  private static String[] parsePatterns = {
    "yyyy-MM-dd", "yyyy-MM-dd HH:mm:ss", "yyyy-MM-dd HH:mm", "yyyy-MM",
    "yyyy/MM/dd", "yyyy/MM/dd HH:mm:ss", "yyyy/MM/dd HH:mm", "yyyy/MM",
    "yyyy.MM.dd", "yyyy.MM.dd HH:mm:ss", "yyyy.MM.dd HH:mm", "yyyy.MM"
  };

  /**
   * 鑾峰彇褰撳墠Date鍨嬫棩鏈?   *
   * @return Date() 褰撳墠鏃ユ湡
   */
  public static Date getNowDate() {
    return new Date();
  }

  /**
   * 鑾峰彇褰撳墠鏃ユ湡, 榛樿鏍煎紡涓簓yyy-MM-dd
   *
   * @return String
   */
  public static String getDate() {
    return dateTimeNow(YYYY_MM_DD);
  }

  public static final String getTime() {
    return dateTimeNow(YYYY_MM_DD_HH_MM_SS);
  }

  public static final String dateTimeNow() {
    return dateTimeNow(YYYYMMDDHHMMSS);
  }

  public static final String dateTimeNow(final String format) {
    return parseDateToStr(format, new Date());
  }

  public static final String dateTime(final Date date) {
    return parseDateToStr(YYYY_MM_DD, date);
  }

  public static final String parseDateToStr(final String format, final Date date) {
    return new SimpleDateFormat(format).format(date);
  }

  public static final Date dateTime(final String format, final String ts) {
    try {
      return new SimpleDateFormat(format).parse(ts);
    } catch (ParseException e) {
      throw new RuntimeException(e);
    }
  }

  /** 鏃ユ湡璺緞 鍗冲勾/鏈?鏃?濡?018/08/08 */
  public static final String datePath() {
    Date now = new Date();
    return DateFormatUtils.format(now, "yyyy/MM/dd");
  }

  /** 鏃ユ湡璺緞 鍗冲勾/鏈?鏃?濡?0180808 */
  public static final String dateTime() {
    Date now = new Date();
    return DateFormatUtils.format(now, "yyyyMMdd");
  }

  /** 鏃ユ湡鍨嬪瓧绗︿覆杞寲涓烘棩鏈?鏍煎紡 */
  public static Date parseDate(Object str) {
    if (str == null) {
      return null;
    }
    try {
      return DateUtils.parseDate(str.toString(), parsePatterns);
    } catch (ParseException e) {
      return null;
    }
  }

  /** 鑾峰彇鏈嶅姟鍣ㄥ惎鍔ㄦ椂闂?*/
  public static Date getServerStartDate() {
    long time = ManagementFactory.getRuntimeMXBean().getStartTime();
    return new Date(time);
  }

  /** 璁＄畻涓や釜鏃堕棿宸?*/
  public static String getDatePoor(Date endDate, Date nowDate) {
    long nd = 1000 * 24 * 60 * 60;
    long nh = 1000 * 60 * 60;
    long nm = 1000 * 60;
    // long ns = 1000;
    // 鑾峰緱涓や釜鏃堕棿鐨勬绉掓椂闂村樊寮?    long diff = endDate.getTime() - nowDate.getTime();
    // 璁＄畻宸灏戝ぉ
    long day = diff / nd;
    // 璁＄畻宸灏戝皬鏃?    long hour = diff % nd / nh;
    // 璁＄畻宸灏戝垎閽?    long min = diff % nd % nh / nm;
    // 璁＄畻宸灏戠//杈撳嚭缁撴灉
    // long sec = diff % nd % nh % nm / ns;
    return day + "澶? + hour + "灏忔椂" + min + "鍒嗛挓";
  }
}

