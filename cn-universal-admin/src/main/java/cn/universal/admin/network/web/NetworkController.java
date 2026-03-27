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

package cn.universal.admin.network.web;

import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import cn.universal.admin.network.service.INetworkService;
import cn.universal.common.annotation.Log;
import cn.universal.common.domain.R;
import cn.universal.common.enums.BusinessType;
import cn.universal.common.exception.IoTException;
import cn.universal.persistence.entity.IoTDevice;
import cn.universal.persistence.entity.IoTUser;
import cn.universal.persistence.entity.Network;
import cn.universal.persistence.entity.bo.IoTDeviceBO;
import cn.universal.persistence.entity.bo.NetworkBO;
import cn.universal.persistence.entity.vo.NetworkVO;
import cn.universal.persistence.page.TableDataInfo;
import cn.universal.persistence.query.AjaxResult;
import cn.universal.persistence.query.NetworkQuery;
import cn.universal.security.BaseController;
import cn.universal.security.utils.SecurityUtils;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Controller
 *
 * @author gitee.com/LiexIoT
 * @version 1.0
 * @since 2025/1/20
 */
@Slf4j
@RestController
@Tag(name = "缃戠粶绠＄悊", description = "缃戠粶绠＄悊")
@RequestMapping("/admin/network")
public class NetworkController extends BaseController {

  @Autowired private INetworkService networkService;

  /** 鏌ヨ鍒楄〃 */
  @GetMapping("/list")
  public TableDataInfo list(NetworkQuery query) {
    try {
      IoTUser iotUser = loginIoTUnionUser(SecurityUtils.getUnionId());
      if (iotUser != null && !iotUser.isAdmin()) {
        query.setCreateUser(iotUser.getUnionId());
      }
      List<NetworkBO> list = networkService.selectNetworkList(query);
      return getDataTable(list);
    } catch (Exception e) {
      log.error("鏌ヨ鍒楄〃澶辫触", e);
      throw new IoTException("鏌ヨ鍒楄〃澶辫触: " + e.getMessage());
    }
  }

  /** 鏍规嵁ID鏌ヨ */
  @GetMapping("/{id}")
  public AjaxResult getInfo(@PathVariable Integer id) {
    try {
      String createUser = SecurityUtils.getUnionId();
      IoTUser iotUser = loginIoTUnionUser(SecurityUtils.getUnionId());
      NetworkVO network = networkService.selectNetworkById(id);
      if (network == null) {
        return AjaxResult.error("涓嶅瓨鍦?);
      }
      // 鏍￠獙鐢ㄦ埛鏉冮檺
      if (!createUser.equals(network.getCreateUser()) && !iotUser.isAdmin()) {
        return AjaxResult.error("鏃犳潈闄愯闂");
      }
      return AjaxResult.success(network);
    } catch (Exception e) {
      log.error("鏌ヨ澶辫触", e);
      return AjaxResult.error("鏌ヨ澶辫触: " + e.getMessage());
    }
  }

  /** 鏂板 */
  @PostMapping
  @Log(title = "鏂板缃戠粶", businessType = BusinessType.INSERT)
  public AjaxResult add(@RequestBody Network network) {
    try {
      // 璁剧疆鍒涘缓鐢ㄦ埛
      network.setCreateUser(SecurityUtils.getUnionId());
      int result = networkService.insertNetwork(network);
      if (result > 0) {
        return AjaxResult.success("鏂板鎴愬姛");
      } else {
        return AjaxResult.error("鏂板澶辫触");
      }
    } catch (Exception e) {
      log.error("鏂板澶辫触", e);
      return AjaxResult.error("鏂板澶辫触: " + e.getMessage());
    }
  }

  /** 淇敼 */
  @PutMapping
  @Log(title = "淇敼缃戠粶", businessType = BusinessType.UPDATE)
  public AjaxResult edit(@RequestBody Network network) {
    try {
      // 鏍￠獙鐢ㄦ埛鏉冮檺
      IoTUser iotUser = loginIoTUnionUser(SecurityUtils.getUnionId());

      NetworkVO existingNetwork = networkService.selectNetworkById(network.getId());
      if (existingNetwork == null) {
        return AjaxResult.error("涓嶅瓨鍦?);
      }
      String createUser = SecurityUtils.getUnionId();
      if (!createUser.equals(existingNetwork.getCreateUser()) && !iotUser.isAdmin()) {
        return AjaxResult.error("鏃犳潈闄愪慨鏀硅");
      }

      int result = networkService.updateNetwork(network);
      if (result > 0) {
        return AjaxResult.success("淇敼鎴愬姛");
      } else {
        return AjaxResult.error("淇敼澶辫触");
      }
    } catch (Exception e) {
      log.error("淇敼澶辫触", e);
      return AjaxResult.error("鎿嶄綔澶辫触" + e.getMessage());
    }
  }

  /** 鍒犻櫎 */
  @DeleteMapping("/{id}")
  @Log(title = "鍒犻櫎缃戠粶", businessType = BusinessType.DELETE)
  public AjaxResult remove(@PathVariable Integer id) {
    try {
      IoTUser iotUser = loginIoTUnionUser(SecurityUtils.getUnionId());

      // 鏍￠獙鐢ㄦ埛鏉冮檺
      NetworkVO network = networkService.selectNetworkById(id);
      if (network == null) {
        return AjaxResult.error("涓嶅瓨鍦?);
      }
      String createUser = SecurityUtils.getUnionId();
      if (!createUser.equals(network.getCreateUser()) && !iotUser.isAdmin()) {
        return AjaxResult.error("鏃犳潈闄愬垹闄よ");
      }

      int result = networkService.deleteNetworkById(id);
      if (result > 0) {
        return AjaxResult.success("鍒犻櫎鎴愬姛");
      } else {
        return AjaxResult.error("鍒犻櫎澶辫触");
      }
    } catch (Exception e) {
      log.error("鍒犻櫎澶辫触", e);
      return AjaxResult.error("鍒犻櫎澶辫触: " + e.getMessage());
    }
  }

  /** 鎵归噺鍒犻櫎 */
  @DeleteMapping("/batch/{ids}")
  @Log(title = "鎵归噺鍒犻櫎缃戠粶", businessType = BusinessType.DELETE)
  public AjaxResult removeBatch(@PathVariable Integer[] ids) {
    try {
      IoTUser iotUser = loginIoTUnionUser(SecurityUtils.getUnionId());

      // 鏍￠獙鐢ㄦ埛鏉冮檺
      String createUser = SecurityUtils.getUnionId();
      for (Integer id : ids) {
        NetworkVO network = networkService.selectNetworkById(id);
        if (network == null) {
          return AjaxResult.error("涓嶅瓨鍦? " + id);
        }
        if (!createUser.equals(network.getCreateUser()) && !iotUser.isAdmin()) {
          return AjaxResult.error("鏃犳潈闄愬垹闄? " + id);
        }
      }

      int result = networkService.deleteNetworkByIds(ids);
      if (result > 0) {
        return AjaxResult.success("鎵归噺鍒犻櫎鎴愬姛");
      } else {
        return AjaxResult.error("鎵归噺鍒犻櫎澶辫触");
      }
    } catch (Exception e) {
      log.error("鎵归噺鍒犻櫎澶辫触", e);
      return AjaxResult.error("鎵归噺鍒犻櫎澶辫触: " + e.getMessage());
    }
  }

  /** 鍚姩 */
  @PostMapping("/start/{id}")
  @Log(title = "鍚姩缃戠粶", businessType = BusinessType.UPDATE)
  public AjaxResult start(@PathVariable Integer id) {
    try {
      IoTUser iotUser = loginIoTUnionUser(SecurityUtils.getUnionId());

      // 鏍￠獙鐢ㄦ埛鏉冮檺
      NetworkVO network = networkService.selectNetworkById(id);
      if (network == null) {
        return AjaxResult.error("涓嶅瓨鍦?);
      }
      String createUser = SecurityUtils.getUnionId();
      if (!createUser.equals(network.getCreateUser()) && !iotUser.isAdmin()) {
        return AjaxResult.error("鏃犳潈闄愭搷浣滆");
      }

      int result = networkService.startNetwork(id);
      if (result > 0) {
        return AjaxResult.success("鍚姩鎴愬姛");
      } else {
        return AjaxResult.error("鍚姩澶辫触");
      }
    } catch (Exception e) {
      log.error("鍚姩澶辫触", e);
      return AjaxResult.error("鍚姩澶辫触: " + e.getMessage());
    }
  }

  /** 鍋滄 */
  @PostMapping("/stop/{id}")
  @Log(title = "鍋滄缃戠粶", businessType = BusinessType.UPDATE)
  public AjaxResult stop(@PathVariable Integer id) {
    try {
      IoTUser iotUser = loginIoTUnionUser(SecurityUtils.getUnionId());

      // 鏍￠獙鐢ㄦ埛鏉冮檺
      NetworkVO network = networkService.selectNetworkById(id);
      if (network == null) {
        return AjaxResult.error("涓嶅瓨鍦?);
      }
      String createUser = SecurityUtils.getUnionId();
      if (!createUser.equals(network.getCreateUser()) && !iotUser.isAdmin()) {
        return AjaxResult.error("鏃犳潈闄愭搷浣滆");
      }

      int result = networkService.stopNetwork(id);
      if (result > 0) {
        return AjaxResult.success("鎿嶄綔鎴愬姛");
      } else {
        return AjaxResult.error("鎿嶄綔澶辫触");
      }
    } catch (Exception e) {
      log.error("鎿嶄綔澶辫触", e);
      return AjaxResult.error("鎿嶄綔澶辫触: " + e.getMessage());
    }
  }

  /** 閲嶅惎 */
  @PostMapping("/restart/{id}")
  @Log(title = "閲嶅惎缃戠粶", businessType = BusinessType.UPDATE)
  public AjaxResult restart(@PathVariable Integer id) {
    try {
      IoTUser iotUser = loginIoTUnionUser(SecurityUtils.getUnionId());

      // 鏍￠獙鐢ㄦ埛鏉冮檺
      NetworkVO network = networkService.selectNetworkById(id);
      if (network == null) {
        return AjaxResult.error("涓嶅瓨鍦?);
      }
      String createUser = SecurityUtils.getUnionId();
      if (!createUser.equals(network.getCreateUser()) && !iotUser.isAdmin()) {
        return AjaxResult.error("鏃犳潈闄愭搷浣滆");
      }

      int result = networkService.restartNetwork(id);
      if (result > 0) {
        return AjaxResult.success("閲嶅惎鎴愬姛");
      } else {
        return AjaxResult.error("閲嶅惎澶辫触");
      }
    } catch (Exception e) {
      log.error("閲嶅惎澶辫触", e);
      return AjaxResult.error("閲嶅惎澶辫触: " + e.getMessage());
    }
  }

  /** 鑾峰彇缃戠粶绫诲瀷鍒楄〃 */
  @GetMapping("/types")
  public AjaxResult getNetworkTypes() {
    try {
      List<String> types = networkService.getNetworkTypes();
      return AjaxResult.success(types);
    } catch (Exception e) {
      log.error("鑾峰彇缃戠粶绫诲瀷鍒楄〃澶辫触", e);
      return AjaxResult.error("鑾峰彇缃戠粶绫诲瀷鍒楄〃澶辫触: " + e.getMessage());
    }
  }

  /** 楠岃瘉閰嶇疆 */
  @PostMapping("/validate")
  public AjaxResult validateConfig(@RequestBody Network network) {
    try {
      // 璁剧疆鍒涘缓鐢ㄦ埛
      network.setCreateUser(SecurityUtils.getUnionId());
      boolean isValid = networkService.validateNetworkConfig(network);
      if (isValid) {
        return AjaxResult.success("閰嶇疆楠岃瘉閫氳繃");
      } else {
        return AjaxResult.error("閰嶇疆楠岃瘉澶辫触");
      }
    } catch (Exception e) {
      log.error("楠岃瘉閰嶇疆澶辫触", e);
      return AjaxResult.error("楠岃瘉閰嶇疆澶辫触: " + e.getMessage());
    }
  }

  @Resource private INetworkService iNetworkService;

  /** 鏌ヨ缃戠粶鍒楄〃 */
  @GetMapping("/v1/list")
  public TableDataInfo list(NetworkBO bo) {
    startPage();
    // 璁剧疆鐢ㄦ埛鏉冮檺杩囨护
    bo.setCreateUser(SecurityUtils.getUnionId());
    List<NetworkVO> list = iNetworkService.selectNetworkList(bo);
    return getDataTable(list);
  }

  /** 鏌ヨ缁戝畾鎸囧畾鏄熺旱缃戝叧鐨勮澶?*/
  @GetMapping("/xz/gateway/list")
  public TableDataInfo queryMileSightList(NetworkBO bo) {
    startPage();
    // 璁剧疆鐢ㄦ埛鏉冮檺杩囨护
    bo.setCreateUser(SecurityUtils.getUnionId());
    List<IoTDevice> list = iNetworkService.queryMileSightList(bo);
    return getDataTable(list);
  }

  /** 鏂板璁惧 */
  @PostMapping("/xz/gateway/add")
  @Log(title = "鏂板璁惧", businessType = BusinessType.INSERT)
  public R add(@RequestBody IoTDeviceBO devInstancebo) {
    // 璁剧疆鍒涘缓鐢ㄦ埛
    devInstancebo.setCreatorId(SecurityUtils.getUnionId());
    R result = iNetworkService.insertDevInstance(devInstancebo);
    JSONObject jsonObject = JSONUtil.parseObj(result);
    String code = jsonObject.getStr("code");
    String msg = jsonObject.getStr("msg");
    if ("0".equals(code)) {
      return R.ok();
    } else {
      return R.error(msg);
    }
  }

  /** 鍒犻櫎璁惧 */
  @DeleteMapping("/xz/gateway/{ids}")
  @Log(title = "鍒犻櫎璁惧", businessType = BusinessType.DELETE)
  public R remove(@PathVariable String[] ids) {
    // 鏍￠獙鐢ㄦ埛鏉冮檺
    String currentUser = SecurityUtils.getUnionId();
    for (String id : ids) {
      IoTDevice device = iNetworkService.getDeviceById(id);
      if (device == null) {
        return R.error("璁惧涓嶅瓨鍦? " + id);
      }
      if (!currentUser.equals(device.getCreatorId())) {
        return R.error("鏃犳潈闄愬垹闄よ澶? " + id);
      }
    }
    R result = iNetworkService.deleteDevInstanceByIds(ids);
    JSONObject jsonObject = JSONUtil.parseObj(result);
    String code = jsonObject.getStr("code");
    String msg = jsonObject.getStr("msg");
    if ("0".equals(code)) {
      return R.ok();
    } else {
      return R.error(msg);
    }
  }

  @GetMapping("/reload/tcpclient/{applicationId}")
  public R reloadTcpClient(@PathVariable("applicationId") String applicationId) {
    // 鏍￠獙鐢ㄦ埛鏉冮檺 - 闇€瑕佹牴鎹產pplicationId鑾峰彇鐩稿叧鐨勪俊鎭繘琛屾潈闄愭牎楠?    // 杩欓噷鍙兘闇€瑕侀澶栫殑涓氬姟閫昏緫鏉ュ疄鐜版潈闄愭牎楠?    return R.ok();
  }

  /** 鑾峰彇鐘舵€?*/
  @GetMapping("/status/{id}")
  public AjaxResult getStatus(@PathVariable Integer id) {
    try {
      NetworkVO network = networkService.selectNetworkById(id);
      if (network == null) {
        return AjaxResult.error("涓嶅瓨鍦?);
      }

      // 鏍￠獙鐢ㄦ埛鏉冮檺
      String createUser = SecurityUtils.getUnionId();
      if (!createUser.equals(network.getCreateUser())) {
        return AjaxResult.error("鏃犳潈闄愭煡鐪嬭鐘舵€?);
      }

      // 鏋勫缓鐘舵€佷俊鎭?      Map<String, Object> status = new HashMap<>();
      status.put("id", network.getId());
      status.put("name", network.getName());
      status.put("type", network.getType());
      status.put("typeName", network.getTypeName());
      status.put("state", network.getState());
      status.put("stateName", network.getStateName());
      status.put("productKey", network.getProductKey());
      status.put("unionId", network.getUnionId());
      status.put("createDate", network.getCreateDate());
      status.put("createUser", network.getCreateUser());

      return AjaxResult.success(status);
    } catch (Exception e) {
      log.error("鑾峰彇鐘舵€佸け璐?, e);
      return AjaxResult.error("鑾峰彇鐘舵€佸け璐? " + e.getMessage());
    }
  }

  /** 鑾峰彇鎵€鏈夌姸鎬?*/
  @GetMapping("/status")
  public AjaxResult getAllStatus() {
    try {
      NetworkQuery query = new NetworkQuery();
      query.setPageNum(1);
      query.setPageSize(1000); // 鑾峰彇鎵€鏈?      // 璁剧疆鐢ㄦ埛鏉冮檺杩囨护
      query.setCreateUser(SecurityUtils.getUnionId());

      List<NetworkBO> networks = networkService.selectNetworkList(query);

      List<Map<String, Object>> statusList = new ArrayList<>();
      for (NetworkBO network : networks) {
        Map<String, Object> status = new HashMap<>();
        status.put("id", network.getId());
        status.put("name", network.getName());
        status.put("type", network.getType());
        status.put("state", network.getState());
        status.put("productKey", network.getProductKey());
        status.put("unionId", network.getUnionId());
        statusList.add(status);
      }

      Map<String, Object> result = new HashMap<>();
      result.put("total", statusList.size());
      result.put("networks", statusList);

      return AjaxResult.success(result);
    } catch (Exception e) {
      log.error("鑾峰彇鎵€鏈夌姸鎬佸け璐?, e);
      return AjaxResult.error("鑾峰彇鎵€鏈夌姸鎬佸け璐? " + e.getMessage());
    }
  }
}

