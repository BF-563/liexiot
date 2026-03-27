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

package cn.universal.databridge.entity;

import java.io.Serializable;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 鎻掍欢淇℃伅
 *
 * @author gitee.com/LiexIoT
 * @version 1.0
 * @since 2025/1/15
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PluginInfo implements Serializable {

  private static final long serialVersionUID = 1L;

  /** 鎻掍欢鍚嶇О */
  private String name;

  /** 鎻掍欢鐗堟湰 */
  private String version;

  /** 鎻掍欢鎻忚堪 */
  private String description;

  /** 鎻掍欢浣滆€?*/
  private String author;

  /** 鎻掍欢绫诲瀷 */
  private String pluginType;

  /** 鏀寔鐨勮祫婧愮被鍨?*/
  private List<String> supportedResourceTypes;

  /** 鏁版嵁娴佸悜 - INPUT: 浠呰緭鍏? OUTPUT: 浠呰緭鍑? BIDIRECTIONAL: 鍙屽悜 */
  private DataDirection dataDirection;

  /** 鎻掍欢鍒嗙被 - 鐢ㄤ簬鍓嶇鍒嗙粍鏄剧ず */
  private String category;

  /** 鍥炬爣鍚嶇О - 鐢ㄤ簬鍓嶇鏄剧ず */
  private String icon;

  /** 鏄惁鍚敤 */
  @Builder.Default private Boolean enabled = true;

  /** 鏁版嵁娴佸悜鏋氫妇 */
  public enum DataDirection {
    /** 浠呮暟鎹緭鍏ワ紙浠庡閮ㄧ郴缁熸媺鍙栨暟鎹級 */
    INPUT("INPUT", "鏁版嵁杈撳叆"),

    /** 浠呮暟鎹緭鍑猴紙鍚戝閮ㄧ郴缁熸帹閫佹暟鎹級 */
    OUTPUT("OUTPUT", "鏁版嵁杈撳嚭"),

    /** 鍙屽悜娴佽浆锛堟棦鍙緭鍏ヤ篃鍙緭鍑猴級 */
    BIDIRECTIONAL("BIDIRECTIONAL", "鍙屽悜娴佽浆");

    private final String code;
    private final String description;

    DataDirection(String code, String description) {
      this.code = code;
      this.description = description;
    }

    public String getCode() {
      return code;
    }

    public String getDescription() {
      return description;
    }
  }
}

