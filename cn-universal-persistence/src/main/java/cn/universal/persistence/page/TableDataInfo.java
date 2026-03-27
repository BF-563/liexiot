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

import io.swagger.v3.oas.annotations.media.Schema;
import java.io.Serializable;
import java.util.List;
import lombok.Data;

/** 琛ㄦ牸鍒嗛〉鏁版嵁瀵硅薄 @Author ruoyi */
@Schema(description = "鍒嗛〉鍝嶅簲瀵硅薄")
@Data
public class TableDataInfo<T> implements Serializable {

  private static final long serialVersionUID = 1L;

  /** 鎬昏褰曟暟 */
  @Schema(description = "鎬昏褰曟暟")
  private int total;

  /** 鍒楄〃鏁版嵁 */
  @Schema(description = "鍒楄〃鏁版嵁")
  private List<T> rows;

  /** 娑堟伅鐘舵€佺爜 */
  @Schema(description = "娑堟伅鐘舵€佺爜")
  private int code;

  /** 娑堟伅鍐呭 */
  @Schema(description = "娑堟伅鍐呭")
  private String msg;

  /** 琛ㄦ牸鏁版嵁瀵硅薄 */
  public TableDataInfo() {}

  /**
   * 鍒嗛〉
   *
   * @param list 鍒楄〃鏁版嵁
   * @param total 鎬昏褰曟暟
   */
  public TableDataInfo(List<T> list, int total) {
    this.rows = list;
    this.total = total;
  }
}

