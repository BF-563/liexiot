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

package cn.universal.persistence.page;

import cn.universal.common.utils.ServletUtils;

/** 琛ㄦ牸鏁版嵁澶勭悊 @Author ruoyi */
public class TableSupport {

  /** 褰撳墠璁板綍璧峰绱㈠紩 */
  public static final String PAGE_NUM = "pageNum";

  /** 姣忛〉鏄剧ず璁板綍鏁?*/
  public static final String PAGE_SIZE = "pageSize";

  /** 鎺掑簭鍒?*/
  public static final String ORDER_BY_COLUMN = "orderByColumn";

  /** 鎺掑簭鐨勬柟鍚?"desc" 鎴栬€?"asc". */
  public static final String IS_ASC = "isAsc";

  /** 鍒嗛〉鍙傛暟鍚堢悊鍖?*/
  public static final String REASONABLE = "reasonable";

  /** 灏佽鍒嗛〉瀵硅薄 */
  public static PageDomain getPageDomain() {
    PageDomain pageDomain = new PageDomain();
    pageDomain.setPageNum(ServletUtils.getParameterToInt(PAGE_NUM));
    pageDomain.setPageSize(ServletUtils.getParameterToInt(PAGE_SIZE));
    pageDomain.setOrderByColumn(ServletUtils.getParameter(ORDER_BY_COLUMN));
    pageDomain.setIsAsc(ServletUtils.getParameter(IS_ASC));
    pageDomain.setReasonable(ServletUtils.getParameterToBool(REASONABLE));
    return pageDomain;
  }

  public static PageDomain buildPageRequest() {
    return getPageDomain();
  }
}

