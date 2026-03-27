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

import cn.universal.common.constant.IoTConstant;
import com.github.pagehelper.Page;
import io.swagger.v3.oas.annotations.media.Schema;
import java.io.Serializable;
import java.util.List;
import lombok.Data;
import org.slf4j.MDC;

/**
 * @Author gitee.com/LiexIoT
 *
 * @since 2018骞?2鏈?7鏃?涓婂崍11:38
 */
@Data
@Schema(description = "鍒嗛〉缁熶竴瀵硅薄")
public class PageRet<T> implements Serializable {

  @Schema(description = "閿欒缂栫爜 姝ｅ父杩斿洖0")
  private Integer code;

  @Schema(description = "澶勭悊缁撴灉淇℃伅")
  private String msg;

  @Schema(description = "杩斿洖缁撴灉")
  private List<T> data;

  @Schema(description = "椤电爜锛屼粠1寮€濮?)
  private int page;

  @Schema(description = "椤甸潰澶у皬")
  private int size;

  @Schema(description = "鎬绘暟")
  private long total;

  @Schema(description = "鎬婚〉鏁?)
  private int pages;

  @Schema(description = "璇锋眰Id")
  private String requestId;

  public static final Integer SUCCESS = 0;
  public static final Integer ERROR = 500;
  public static final String ERROR_MSG = "error";
  public static final String SUCCESS_MSG = "success";

  private PageRet(Page<T> page) {
    this.code = SUCCESS;
    this.msg = SUCCESS_MSG;
    this.page = page.getPageNum();
    this.size = page.getPageSize();
    this.total = page.getTotal();
    this.pages = page.getPages();
    this.data = page.getResult();
    this.requestId = MDC.get(IoTConstant.TRACE_ID);
  }

  private PageRet(List<T> data, String msg, Integer code) {
    this.code = code;
    this.msg = msg;
    this.data = data;
    this.requestId = MDC.get(IoTConstant.TRACE_ID);
  }

  public PageRet(List<T> data, int page, int size, long total, int pages) {
    this.code = SUCCESS;
    this.msg = SUCCESS_MSG;
    this.data = data;
    this.page = page;
    this.size = size;
    this.total = total;
    this.pages = pages;
    this.requestId = MDC.get(IoTConstant.TRACE_ID);
  }

  public static <T> PageRet<T> ok(Page<T> page) {
    return new PageRet<>(page);
  }

  public static <T> PageRet<T> ok(PageBean<T> page) {
    return new PageRet<>(
        page.getList(),
        page.getCurrPage(),
        page.getPageSize(),
        page.getTotalCount(),
        page.getTotalPage());
  }

  public PageRet(PageBean<T> page) {
    this.code = SUCCESS;
    this.msg = SUCCESS_MSG;
    this.page = page.getCurrPage();
    this.size = page.getPageSize();
    this.total = page.getTotalCount();
    this.pages = page.getTotalPage();
    this.data = page.getList();
    this.requestId = MDC.get(IoTConstant.TRACE_ID);
  }

  //  public static <T> PageRet<T> error(List<T> data){
  //    return new PageRet<>(data,ERROR_MSG,ERROR);
  //  }
  //  public static <T> PageRet<T> error(){
  //    return new PageRet<>(null,ERROR_MSG,ERROR);
  //  }
  //  public static <T> PageRet<T> success(List<T> data){
  //    return new PageRet<>(data,SUCCESS_MSG,SUCCESS);
  //  }
  //  public static <T> PageRet<T> success(){
  //    return new PageRet<>(null,SUCCESS_MSG,SUCCESS);
  //  }
  //  public static <T> PageRet<T> toAjax(int rows){
  //    if(rows>0)return success();
  //    else return error();
  //  }

}

