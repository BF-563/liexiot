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

package cn.universal.persistence.query;

import java.util.List;

/** 鍒嗛〉宸ュ叿绫?@Title: @Description: @Author:鍒樺埄娴?@Since:2018骞?鏈?6鏃?*/
public class PageBean<T> extends DataTransferObject {

  private static final long serialVersionUID = 1L;
  // 鎬昏褰曟暟
  private Long totalCount;
  // 姣忛〉璁板綍鏁?  private int pageSize;
  // 鎬婚〉鏁?  private int totalPage;
  // 褰撳墠椤垫暟
  private int currPage;
  // 鍒楄〃鏁版嵁
  private List<T> list;

  public PageBean() {}

  /**
   * 鍒嗛〉
   *
   * @param list 鍒楄〃鏁版嵁
   * @param totalCount 鎬昏褰曟暟
   * @param pageSize 姣忛〉璁板綍鏁?   * @param currPage 褰撳墠椤垫暟
   */
  public PageBean(List<T> list, Long totalCount, int pageSize, int currPage) {
    this.list = list;
    this.totalCount = totalCount;
    this.pageSize = pageSize;
    this.currPage = currPage;
    this.totalPage = (int) Math.ceil((double) totalCount / pageSize);
  }

  public Long getTotalCount() {
    return totalCount;
  }

  public void setTotalCount(Long totalCount) {
    this.totalCount = totalCount;
  }

  public int getPageSize() {
    return pageSize;
  }

  public void setPageSize(int pageSize) {
    this.pageSize = pageSize;
  }

  public int getTotalPage() {
    return totalPage;
  }

  public void setTotalPage(int totalPage) {
    this.totalPage = totalPage;
  }

  public int getCurrPage() {
    return currPage;
  }

  public void setCurrPage(int currPage) {
    this.currPage = currPage;
  }

  public List<T> getList() {
    return list;
  }

  public void setList(List<T> list) {
    this.list = list;
  }
}

