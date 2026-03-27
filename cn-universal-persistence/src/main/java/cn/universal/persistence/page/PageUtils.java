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

import cn.universal.common.utils.StringUtils;
import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;
import java.util.List;

/** 鍒嗛〉宸ュ叿绫?*/
public class PageUtils extends PageHelper {

  /** 璁剧疆璇锋眰鍒嗛〉鏁版嵁 */
  public static void startPage() {
    PageDomain pageDomain = TableSupport.buildPageRequest();
    Integer pageNum = pageDomain.getPageNum();
    Integer pageSize = pageDomain.getPageSize();
    if (StringUtils.isNotNull(pageNum) && StringUtils.isNotNull(pageSize)) {
      String orderBy = pageDomain.getOrderBy();
      startPage(pageNum, pageSize, orderBy);
    }
  }

  /** 灏佽鍒嗛〉鏁版嵁 */
  public static <T> TableDataInfo<T> getDataTable(List<T> list) {
    TableDataInfo<T> rspData = new TableDataInfo<>();
    rspData.setCode(0);
    rspData.setRows(list);
    rspData.setMsg("鏌ヨ鎴愬姛");
    if (list instanceof Page) {
      rspData.setTotal((int) ((Page<?>) list).getTotal());
    } else {
      rspData.setTotal(list.size());
    }
    return rspData;
  }
}

