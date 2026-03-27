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

package cn.universal.admin.system.oss;

import cn.hutool.core.convert.Convert;
import cn.hutool.http.HttpUtil;
import cn.universal.common.exception.IoTException;
import cn.universal.common.utils.FileUtils;
import cn.universal.ossm.entity.SysOss;
import cn.universal.ossm.entity.bo.SysOssBo;
import cn.universal.ossm.service.ISysOssService;
import cn.universal.persistence.page.TableDataInfo;
import cn.universal.persistence.query.AjaxResult;
import cn.universal.security.BaseController;
import cn.universal.security.utils.SecurityUtils;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.constraints.NotEmpty;
import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.util.CollectionUtils;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

/** 鏂囦欢涓婁紶 鎺у埗灞?@Author Lion Li */
@Validated
@Tag(name = "OSS浜戝瓨鍌ㄦ帶鍒跺櫒", description = "OSS浜戝瓨鍌ㄧ鐞?)
@RestController
@RequestMapping("/admin/system/oss")
public class SysOssController extends BaseController {

  @Resource private ISysOssService iSysOssService;

  @Value("${codec.path:cn-universal}")
  private String prePath;

  /** 鏌ヨOSS浜戝瓨鍌ㄥ垪琛?*/
  @Operation(summary = "鏌ヨOSS浜戝瓨鍌ㄥ垪琛?)
  @GetMapping("/list")
  public TableDataInfo list(@Validated SysOssBo bo) {
    startPage();
    return getDataTable(iSysOssService.queryPageList(bo));
  }

  /** 涓婁紶OSS浜戝瓨鍌?*/
  @Operation(summary = "涓婁紶OSS浜戝瓨鍌?)
  @PostMapping("/upload")
  public AjaxResult<Map<String, String>> upload(
      @Parameter(name = "file", description = "鏂囦欢", required = true) @RequestPart("file")
          MultipartFile file) {
    if (file.isEmpty()) {
      throw new IoTException("涓婁紶鏂囦欢涓嶈兘涓虹┖");
    }
    List<SysOss> sysOsses =
        iSysOssService.queryPageList(
            SysOssBo.builder().originalName(prePath + file.getOriginalFilename()).build());
    String unionId = loginIoTUnionUser(SecurityUtils.getUnionId()).getUnionId();
    if (!CollectionUtils.isEmpty(sysOsses)) {
      // 杩囨护鍑轰笉鏄嚜宸卞垱寤虹殑鍚屽悕鏂囦欢
      List<SysOss> existOss =
          sysOsses.stream()
              .filter(sysOss -> !unionId.equals(sysOss.getCreateBy()))
              .collect(Collectors.toList());
      if (!CollectionUtils.isEmpty(existOss)) {
        throw new IoTException("宸插瓨鍦ㄥ悓鍚嶆枃浠讹紒璇蜂慨鏀瑰悗閲嶈瘯锛?);
      }
    }
    //    String unionId = SecurityUtils.getUnionId();
    SysOss oss = iSysOssService.upload(file, unionId);
    Map<String, String> map = new HashMap<>(2);
    map.put("url", oss.getUrl());
    String name = oss.getOriginalName();
    map.put("fileName", name.substring(name.lastIndexOf('/') + 1, name.lastIndexOf(".")));
    return AjaxResult.success(map);
  }

  @Operation(summary = "涓嬭浇OSS浜戝瓨鍌?)
  @GetMapping("/download/{ossId}")
  public void download(@PathVariable Long ossId, HttpServletResponse response) throws IOException {
    SysOss sysOss = iSysOssService.getById(ossId);
    if (sysOss == null) {
      throw new IoTException("鏂囦欢鏁版嵁涓嶅瓨鍦?");
    }
    response.reset();
    response.addHeader("Access-Control-Allow-Origin", "*");
    response.addHeader("Access-Control-Expose-Headers", "Content-Disposition");
    FileUtils.setAttachmentResponseHeader(
        response, URLEncoder.encode(sysOss.getOriginalName(), StandardCharsets.UTF_8.toString()));
    response.setContentType(MediaType.APPLICATION_OCTET_STREAM_VALUE + "; charset=UTF-8");
    long data = HttpUtil.download(sysOss.getUrl(), response.getOutputStream(), false);
    response.setContentLength(Convert.toInt(data));
  }

  /** 鍒犻櫎OSS浜戝瓨鍌?*/
  @Operation(summary = "鍒犻櫎OSS浜戝瓨鍌?)
  @DeleteMapping("/{ossIds}")
  public AjaxResult<Void> remove(@NotEmpty(message = "涓婚敭涓嶈兘涓虹┖") @PathVariable Long[] ossIds) {
    return toAjax(iSysOssService.deleteWithValidByIds(Arrays.asList(ossIds), true) ? 1 : 0);
  }
}

