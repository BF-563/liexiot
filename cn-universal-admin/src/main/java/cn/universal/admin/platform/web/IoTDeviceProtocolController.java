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

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import cn.universal.admin.common.utils.ExcelUtil;
import cn.universal.admin.system.service.IoTDeviceProtocolService;
import cn.universal.admin.system.service.impl.IoTDeviceMessageCodecService;
import cn.universal.common.annotation.Log;
import cn.universal.common.enums.BusinessType;
import cn.universal.common.exception.CodecException;
import cn.universal.common.exception.IoTException;
import cn.universal.ossm.service.ISysOssService;
import cn.universal.persistence.entity.IoTDeviceProtocol;
import cn.universal.persistence.entity.IoTProduct;
import cn.universal.persistence.entity.IoTUser;
import cn.universal.persistence.entity.bo.IoTDeviceProtocolBO;
import cn.universal.persistence.entity.vo.IoTProtocolVO;
import cn.universal.persistence.page.TableDataInfo;
import cn.universal.persistence.query.AjaxResult;
import cn.universal.security.BaseController;
import cn.universal.security.utils.SecurityUtils;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletResponse;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 璁惧鍗忚Controller @Author ruoyi
 *
 * @since 2023-01-06
 */
@RestController
@RequestMapping("/admin/v1/protocol")
public class IoTDeviceProtocolController extends BaseController {

  @Autowired
  private IoTDeviceProtocolService devProtocolService;
  @Resource
  private IoTDeviceMessageCodecService ioTDeviceMessageCodecService;
  @Resource
  private ISysOssService ossService;

  /**
   * 鏌ヨ璁惧鍗忚鍒楄〃
   */
  @GetMapping("/list")
  public TableDataInfo list(IoTDeviceProtocol ioTDeviceProtocol) {
    IoTUser iotUser = loginIoTUnionUser(SecurityUtils.getUnionId());
    startPage();
    List<IoTDeviceProtocol> list =
        devProtocolService.selectDevProtocolList(ioTDeviceProtocol, iotUser);
    return getDataTable(list);
  }

  /**
   * 鏌ヨ璁惧鍗忚鍒楄〃
   */
  @GetMapping("/list/ids")
  public AjaxResult<List<String>> idList(IoTDeviceProtocol ioTDeviceProtocol) {
    IoTUser iotUser = loginIoTUnionUser(SecurityUtils.getUnionId());
    List<IoTDeviceProtocol> list =
        devProtocolService.selectDevProtocolList(ioTDeviceProtocol, iotUser);
    List<String> list1 = list.stream().map(IoTDeviceProtocol::getId).collect(Collectors.toList());
    return AjaxResult.success(list1);
  }

  /**
   * 瀵煎嚭璁惧鍗忚鍒楄〃
   */
  @PostMapping("/export")
  @Log(title = "瀵煎嚭璁惧鍗忚鍒楄〃", businessType = BusinessType.EXPORT)
  public void export(HttpServletResponse response, IoTDeviceProtocol ioTDeviceProtocol) {
    IoTUser iotUser = loginIoTUnionUser(SecurityUtils.getUnionId());
    List<IoTDeviceProtocol> list =
        devProtocolService.selectDevProtocolList(ioTDeviceProtocol, iotUser);
    ExcelUtil<IoTDeviceProtocol> util = new ExcelUtil<IoTDeviceProtocol>(IoTDeviceProtocol.class);
    util.exportExcel(response, list, "璁惧鍗忚鏁版嵁");
  }

  /**
   * 鑾峰彇璁惧鍗忚璇︾粏淇℃伅
   */
  @GetMapping(value = "/{id}")
  public AjaxResult getInfo(@PathVariable("id") String id) {
    if (StrUtil.isBlank(id)) {
      return AjaxResult.error("id is null");
    }
    IoTUser iotUser = loginIoTUnionUser(SecurityUtils.getUnionId());
    IoTDeviceProtocol ioTDeviceProtocol =
        devProtocolService.selectDevProtocolById(
            id, iotUser.isAdmin() ? null : iotUser.getUnionId());
    IoTProtocolVO devProductVO = BeanUtil.toBean(ioTDeviceProtocol, IoTProtocolVO.class);
    JSONObject config = JSONUtil.parseObj(ioTDeviceProtocol.getConfiguration());
    if ("jar".equals(ioTDeviceProtocol.getType())) {
      devProductVO.setFileName(config.getStr("provider"));
      devProductVO.setUrl(config.getStr("location"));
    } else {
      devProductVO.setJscript(config.getStr("location"));
      devProductVO.setNeedBs4Decode(config.getStr("needBs4Decode"));
    }

    return AjaxResult.success(devProductVO);
  }

  /**
   * 鏂板璁惧鍗忚
   */
  @PostMapping
  @Log(title = "鏂板璁惧鍗忚", businessType = BusinessType.INSERT)
  public AjaxResult add(@RequestBody IoTDeviceProtocolBO ioTDeviceProtocolBO) {
    if (devProtocolService.selectDevProtocolById(ioTDeviceProtocolBO.getId(), null) != null) {
      throw new IoTException("璇ヤ骇鍝佸凡瀛樺湪瀵瑰簲鍗忚锛?);
    }
    if (devProtocolService.countByProvider(ioTDeviceProtocolBO.getFileName()) > 0) {
      throw new IoTException("璇ュ寘鍚嶅凡瀛樺湪锛岃淇敼鍚庨噸璇曪紒");
    }
    IoTDeviceProtocol ioTDeviceProtocol =
        BeanUtil.toBean(ioTDeviceProtocolBO, IoTDeviceProtocol.class);
    JSONObject object = new JSONObject();
    if (!"jar".equals(ioTDeviceProtocolBO.getType())) {
      object.set("needBs4Decode", false);
      object.set("location", ioTDeviceProtocolBO.getJscript());
      object.set("provider", ioTDeviceProtocolBO.getId());
    } else {
      ioTDeviceProtocol.setState((byte) 0);
      object.set("provider", ioTDeviceProtocolBO.getFileName());
      object.set("location", ioTDeviceProtocolBO.getUrl());
    }

    ioTDeviceProtocol.setConfiguration(object.toString());
    // 璁剧疆鍒涘缓鏃堕棿
    ioTDeviceProtocol.setCreateTime(new Date());
    return toAjax(devProtocolService.insertDevProtocol(ioTDeviceProtocol));
  }

  /**
   * 淇敼璁惧鍗忚
   */
  @PutMapping
  @Log(title = "淇敼璁惧鍗忚", businessType = BusinessType.UPDATE)
  public AjaxResult edit(@RequestBody IoTDeviceProtocolBO ioTDeviceProtocolBO) {
    IoTUser iotUser = loginIoTUnionUser(SecurityUtils.getUnionId());
    return toAjax(devProtocolService.updateDevProtocol(ioTDeviceProtocolBO, iotUser));
  }

  /**
   * 鍒犻櫎璁惧鍗忚
   */
  @DeleteMapping("/{ids}")
  @Log(title = "鍒犻櫎璁惧鍗忚", businessType = BusinessType.DELETE)
  public AjaxResult remove(@PathVariable String[] ids) {
    IoTDeviceProtocol ioTDeviceProtocol =
        devProtocolService.selectDevProtocolById(
            ids[0], loginIoTUnionUser(SecurityUtils.getUnionId()).getUnionId());
    if (ObjectUtil.isNull(ioTDeviceProtocol)) {
      throw new IoTException("璇ュ崗璁病鏈夋搷浣滄潈闄愶紒");
    }
    return toAjax(devProtocolService.deleteDevProtocolByIds(ids));
  }

  /**
   * 缂栬В鐮佹祴璇?   */
  @PostMapping("/codec")
  public AjaxResult codec(@RequestBody IoTDeviceProtocolBO ioTDeviceProtocolBO) {

    try {
      if (ioTDeviceProtocolBO.getDecode()) {
        return AjaxResult.success(
            ioTDeviceMessageCodecService.decode(
                ioTDeviceProtocolBO.getId(), ioTDeviceProtocolBO.getPayload()));
      } else {
        return AjaxResult.success(
            ioTDeviceMessageCodecService.encode(
                ioTDeviceProtocolBO.getId(), ioTDeviceProtocolBO.getPayload()));
      }
    } catch (CodecException e) {
      return AjaxResult.success(e.getMsg());
    }
  }

  /**
   * 鏌ヨ鏈垱寤哄崗璁殑浜у搧鍒楄〃锛堝綊灞炰汉涓哄綋鍓嶇敤鎴凤級
   *
   * @param searchKey 鎼滅储鍏抽敭璇嶏紙浜у搧鍚嶇О鎴杙roductKey锛屽彲閫夛級
   * @return 浜у搧鍒楄〃
   */
  @GetMapping("/products/without-protocol")
  public AjaxResult<List<IoTProduct>> getProductsWithoutProtocol(
      @RequestParam(value = "searchKey", required = false) String searchKey) {
    IoTUser iotUser = loginIoTUnionUser(SecurityUtils.getUnionId());
    // 鑾峰彇褰撳墠鐢ㄦ埛鐨剈nionId锛屽鏋滄槸绠＄悊鍛樺垯浣跨敤parentUnionId
    String unionId = iotUser.isAdmin() ? iotUser.getParentUnionId() : iotUser.getUnionId();
    if (unionId == null) {
      unionId = iotUser.getUnionId();
    }
    List<IoTProduct> list = devProtocolService.selectProductsWithoutProtocol(unionId, searchKey);
    return AjaxResult.success(list);
  }
}

