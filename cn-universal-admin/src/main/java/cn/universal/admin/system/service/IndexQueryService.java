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

package cn.universal.admin.system.service;

import cn.universal.persistence.dto.IndexQueryDTO;

/**
 * 棣栭〉缁熻鏈嶅姟
 *
 * @since 2023/8/12 16:51
 */
public interface IndexQueryService {

  /** 鏌ヨ棣栭〉鏁伴噺 */
  IndexQueryDTO queryIndexQty(String creator);
}

