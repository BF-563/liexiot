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

package cn.universal.admin.system.web;

import cn.universal.admin.system.service.IndexQueryService;
import cn.universal.persistence.dto.IndexQueryDTO;
import cn.universal.persistence.query.AjaxResult;
import cn.universal.security.BaseController;
import cn.universal.security.utils.SecurityUtils;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 棣栭〉鏁版嵁鎺ュ彛
 *
 * @since 2023/8/12 16:51
 */
@RestController
@Tag(name = "棣栭〉overview", description = "棣栭〉overview")
@RequestMapping("admin/index")
@Slf4j
public class IndexController extends BaseController {

  @Resource private IndexQueryService indexQueryService;

  @Operation(summary = "overview缁熻")
  @GetMapping("/overview")
  public AjaxResult<IndexQueryDTO> index() {
    boolean admin = loginIoTUnionUser(SecurityUtils.getUnionId()).isAdmin();
    IndexQueryDTO qtyDTO =
        indexQueryService.queryIndexQty(admin ? null : SecurityUtils.getUnionId());
    return AjaxResult.success(qtyDTO);
  }
}

