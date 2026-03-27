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

package cn.universal.admin.platform.web;

import cn.hutool.json.JSONUtil;
import cn.universal.admin.platform.service.IIoTProductService;
import cn.universal.common.annotation.Log;
import cn.universal.common.enums.BusinessType;
import cn.universal.common.exception.IoTException;
import cn.universal.persistence.entity.IoTUser;
import cn.universal.persistence.entity.dto.ProductExportPackageDTO;
import cn.universal.persistence.query.AjaxResult;
import cn.universal.persistence.query.IoTProductQuery;
import cn.universal.security.BaseController;
import cn.universal.security.utils.SecurityUtils;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletResponse;
import java.util.List;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

/**
 * 浜у搧瀵煎叆瀵煎嚭鎺у埗鍣? * 涓撻棬澶勭悊浜у搧鐨勫畬鏁村鍑哄鍏ュ姛鑳? * 
 * @author LiexIoT
 * @since 2025-10-27
 */
@Slf4j
@Tag(name = "浜у搧瀵煎叆瀵煎嚭绠＄悊", description = "浜у搧瀹屾暣閰嶇疆鐨勫鍏ュ鍑烘帴鍙?)
@RestController
@RequestMapping("/admin/v1/product/transfer")
public class ProductImportExportController extends BaseController {

  @Autowired private IIoTProductService devProductService;

  /**
   * 瀵煎嚭浜у搧瀹屾暣鍖?   * 鍖呭惈浜у搧鍩烘湰淇℃伅銆佽澶囧崗璁€佺綉缁滈厤缃€佺墿妯″瀷绛夋墍鏈夐厤缃?   * 瀵煎嚭鍚庡彲鐩存帴鍦ㄥ叾浠栫幆澧冨鍏ヤ娇鐢紝鏃犻渶棰濆閰嶇疆
   */
  @PostMapping("/export")
  @Operation(summary = "瀵煎嚭浜у搧瀹屾暣鍖?, description = "瀵煎嚭浜у搧鍙婂叾鍏宠仈鐨勫崗璁€佺綉缁滈厤缃€佺墿妯″瀷绛夊畬鏁翠俊鎭?)
  @Log(title = "浜у搧瀹屾暣鍖呭鍑?, businessType = BusinessType.EXPORT)
  public void exportProductPackages(HttpServletResponse response, IoTProductQuery query) {
    try {
      // 鑾峰彇褰撳墠鐢ㄦ埛淇℃伅
      IoTUser iotUser = loginIoTUnionUser(SecurityUtils.getUnionId());
      
      // 鏉冮檺鎺у埗锛氶潪绠＄悊鍛樺彧鑳藉鍑鸿嚜宸卞垱寤虹殑浜у搧
      query.setSelf(!iotUser.isAdmin());
      if (query.isSelf()) {
        query.setCreatorId(iotUser.getUnionId());
      }
      if (query.isHasDevice()) {
        query.setCreatorId(iotUser.getUnionId());
      }

      // 鎵ц瀵煎嚭
      List<ProductExportPackageDTO> packageList = devProductService.exportProductPackages(query);

      // 璁剧疆鍝嶅簲澶?      response.setContentType("application/json");
      response.setCharacterEncoding("utf-8");
      
      // 鐢熸垚鏂囦欢鍚嶏細浜у搧瀵煎嚭鍖卂鏃堕棿鎴?json
      String fileName = String.format("product_packages_%d.json", System.currentTimeMillis());
      response.setHeader("Content-Disposition", "attachment; filename=" + fileName);
      
      // 缂撳瓨鎺у埗
      response.setHeader("Cache-Control", "no-cache, no-store, must-revalidate");
      response.setHeader("Pragma", "no-cache");
      response.setHeader("Expires", "0");
      response.setHeader("X-Content-Type-Options", "nosniff");
      response.setHeader("X-Download-Options", "noopen");
      response.setHeader("Content-Encoding", "identity");

      // 杞崲涓篔SON骞跺啓鍏ュ搷搴?      String jsonData = JSONUtil.toJsonPrettyStr(packageList);
      byte[] bytes = jsonData.getBytes("UTF-8");
      response.setContentLength(bytes.length);

      try (java.io.OutputStream out = response.getOutputStream()) {
        out.write(bytes);
        out.flush();
      }
      
      log.info("浜у搧瀵煎嚭鎴愬姛: 鐢ㄦ埛={}, 瀵煎嚭鏁伴噺={}", iotUser.getUnionId(), packageList.size());
    } catch (Exception e) {
      log.error("浜у搧瀵煎嚭澶辫触", e);
      throw new IoTException("瀵煎嚭澶辫触锛? + e.getMessage());
    }
  }

  /**
   * 瀵煎叆浜у搧瀹屾暣鍖?   * 鏀寔瀵煎叆瀹屾暣鐨勪骇鍝侀厤缃紝鍖呮嫭鍗忚銆佺綉缁溿€佺墿妯″瀷绛?   * 鑷姩澶勭悊ProductKey鍐茬獊銆佸崗璁緷璧栫瓑闂
   */
  @PostMapping("/import")
  @Operation(summary = "瀵煎叆浜у搧瀹屾暣鍖?, description = "瀵煎叆浜у搧瀹屾暣閰嶇疆鍖咃紝鑷姩澶勭悊鎵€鏈変緷璧栧叧绯?)
  @Log(title = "浜у搧瀹屾暣鍖呭鍏?, businessType = BusinessType.IMPORT)
  @Transactional(rollbackFor = Exception.class)
  public AjaxResult<Void> importProductPackages(MultipartFile file) {
    try {
      // 鑾峰彇褰撳墠鐢ㄦ埛ID
      String unionId = loginIoTUnionUser(SecurityUtils.getUnionId()).getUnionId();
      
      // 璇诲彇涓婁紶鐨凧SON鏂囦欢
      String jsonContent = new String(file.getBytes(), "UTF-8");

      // 瑙ｆ瀽涓轰骇鍝佸寘鍒楄〃
      List<ProductExportPackageDTO> packages =
          JSONUtil.toList(jsonContent, ProductExportPackageDTO.class);

      if (packages == null || packages.isEmpty()) {
        return AjaxResult.error("瀵煎叆鏂囦欢涓虹┖鎴栨牸寮忎笉姝ｇ‘");
      }

      // 鎵ц瀵煎叆
      String result = devProductService.importProductPackages(packages, unionId);
      
      log.info("浜у搧瀵煎叆瀹屾垚: 鐢ㄦ埛={}, 瀵煎叆鏁伴噺={}", unionId, packages.size());
      return AjaxResult.success(result);
    } catch (Exception e) {
      log.error("浜у搧瀵煎叆澶辫触", e);
      return AjaxResult.error("瀵煎叆澶辫触锛? + e.getMessage());
    }
  }
}

