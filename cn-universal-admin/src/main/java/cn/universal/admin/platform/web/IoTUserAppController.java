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

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.util.IdUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.RandomUtil;
import cn.hutool.http.Header;
import cn.hutool.http.HttpRequest;
import cn.hutool.http.HttpResponse;
import cn.hutool.http.HttpUtil;
import cn.hutool.json.JSONUtil;
import cn.universal.admin.common.utils.ExcelUtil;
import cn.universal.admin.platform.service.IIoTDeviceService;
import cn.universal.admin.system.service.IIoTUserApplicationService;
import cn.universal.admin.system.service.IOAuthClientDetailsService;
import cn.universal.common.annotation.Log;
import cn.universal.common.enums.BusinessType;
import cn.universal.common.exception.IoTException;
import cn.universal.persistence.base.BaseUPRequest;
import cn.universal.persistence.entity.IoTUser;
import cn.universal.persistence.entity.IoTUserApplication;
import cn.universal.persistence.entity.OAuth2ClientDetails;
import cn.universal.persistence.entity.vo.IoTDeviceCountVO;
import cn.universal.persistence.entity.vo.IoTUserApplicationVO;
import cn.universal.persistence.mapper.IoTUserApplicationMapper;
import cn.universal.persistence.page.TableDataInfo;
import cn.universal.persistence.query.AjaxResult;
import cn.universal.security.BaseController;
import cn.universal.security.service.IoTUserService;
import cn.universal.security.utils.SecurityUtils;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletResponse;
import java.util.Comparator;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 鐢ㄦ埛搴旂敤淇℃伅绠＄悊鎺у埗鍣? *
 * @since 2025-12-30
 */
@RestController
@Tag(name = "鐢ㄦ埛搴旂敤淇℃伅绠＄悊", description = "鐢ㄦ埛搴旂敤淇℃伅绠＄悊")
@RequestMapping("/admin/v1/apply")
@Slf4j
public class IoTUserAppController extends BaseController {

  @Autowired private IIoTUserApplicationService iotUserApplicationService;
  @Resource private IoTUserApplicationMapper iotUserApplicationMapper;
  @Resource private IOAuthClientDetailsService oauthClientDetailsService;
  @Resource private IIoTDeviceService iIotDeviceService;
  @Resource private IoTUserService ioTUserService;

  /** 鏌ヨ鐢ㄦ埛搴旂敤淇℃伅鍒楄〃 */
  @Operation(summary = "鏌ヨ鐢ㄦ埛搴旂敤淇℃伅鍒楄〃")
  @GetMapping("/list")
  public TableDataInfo list(IoTUserApplication iotUserApplication) {
    IoTUser iotUser = loginIoTUnionUser(SecurityUtils.getUnionId());
    startPage();
    List<IoTUserApplicationVO> list =
        iotUserApplicationService.selectIotUserApplicationList(iotUserApplication, iotUser);
    List<IoTDeviceCountVO> map = iIotDeviceService.countDevByApplication(null);
    Map<String, String> map1 =
        map.stream()
            .collect(
                Collectors.toMap(IoTDeviceCountVO::getApplication, IoTDeviceCountVO::getDevNum));
    list.forEach(
        applicationVo -> {
          applicationVo.setDevNum(
              map1.get(applicationVo.getAppUniqueId()) != null
                  ? Integer.parseInt(map1.get(applicationVo.getAppUniqueId()))
                  : 0);
        });
    // 鎸夎澶囨暟閲忛檷搴忔帓搴?    List<IoTUserApplicationVO> sort =
        CollectionUtil.sort(list, Comparator.comparing(IoTUserApplicationVO::getDevNum).reversed());
    return getDataTable(sort);
  }

  /** 瀵煎嚭鐢ㄦ埛搴旂敤淇℃伅鍒楄〃 */
  @Operation(summary = "瀵煎嚭鐢ㄦ埛搴旂敤淇℃伅鍒楄〃")
  @PostMapping("/export")
  @Log(title = "瀵煎嚭鐢ㄦ埛搴旂敤淇℃伅鍒楄〃", businessType = BusinessType.EXPORT)
  public void export(HttpServletResponse response, IoTUserApplication iotUserApplication) {
    IoTUser iotUser = loginIoTUnionUser(SecurityUtils.getUnionId());
    iotUserApplication.setUnionId(
        ioTUserService.selectUserByUnionId(SecurityUtils.getUnionId()).isAdmin()
            ? null
            : SecurityUtils.getUnionId());
    List<IoTUserApplicationVO> list =
        iotUserApplicationService.selectIotUserApplicationList(iotUserApplication, iotUser);
    List<IoTDeviceCountVO> map = iIotDeviceService.countDevByApplication(null);
    Map<String, String> map1 =
        map.stream()
            .collect(
                Collectors.toMap(IoTDeviceCountVO::getApplication, IoTDeviceCountVO::getDevNum));
    list.forEach(
        applicationVo -> {
          applicationVo.setDevNum(
              map1.get(applicationVo.getAppUniqueId()) != null
                  ? Integer.parseInt(map1.get(applicationVo.getAppUniqueId()))
                  : 0);
        });
    ExcelUtil<IoTUserApplicationVO> util =
        new ExcelUtil<IoTUserApplicationVO>(IoTUserApplicationVO.class);
    util.exportExcel(response, list, "鐢ㄦ埛搴旂敤淇℃伅鏁版嵁");
  }

  /** 鑾峰彇鐢ㄦ埛搴旂敤淇℃伅璇︾粏淇℃伅 */
  @Operation(summary = "鍚敤鎺ㄩ€?)
  @PostMapping(value = "/{appUniqueId}/{pushType}/{enable}")
  public AjaxResult<Void> enableOrDisablePush(
      @PathVariable("appUniqueId") String appUniqueId,
      @PathVariable("pushType") String pushType,
      @PathVariable("enable") boolean enable) {
    IoTUserApplication application =
        iotUserApplicationService.selectIotUserApplicationById(appUniqueId);
    IoTUser user = loginIoTUnionUser(SecurityUtils.getUnionId());
    if (!user.isAdmin()
        && ObjectUtil.isNotEmpty(application)
        && !application.getUnionId().equals(user.getUnionId())) {
      throw new IoTException("浣犳棤鏉冩搷浣?);
    }
    boolean flag = iotUserApplicationService.enableOrDisablePushCfg(appUniqueId, pushType, enable);
    if (flag) {
      return AjaxResult.success();
    }
    return AjaxResult.error("澶辫触");
  }

  /** 鑾峰彇鐢ㄦ埛搴旂敤淇℃伅璇︾粏淇℃伅 */
  @Operation(summary = "鑾峰彇鐢ㄦ埛搴旂敤淇℃伅璇︾粏淇℃伅")
  @GetMapping(value = "/{appUniqueId}")
  public AjaxResult<IoTUserApplication> getInfo(@PathVariable("appUniqueId") String appUniqueId) {
    IoTUserApplication application =
        iotUserApplicationService.selectIotUserApplicationById(appUniqueId);
    IoTUser user = loginIoTUnionUser(SecurityUtils.getUnionId());
    if (!user.isAdmin()
        && ObjectUtil.isNotEmpty(application)
        && !application.getUnionId().equals(user.getUnionId())) {
      throw new IoTException("浣犳棤鏉冩搷浣?);
    }
    return AjaxResult.success(application);
  }

  /** 鏂板鐢ㄦ埛搴旂敤淇℃伅 */
  @Operation(summary = "鏂板鐢ㄦ埛搴旂敤淇℃伅")
  @PostMapping
  @Transactional
  @Log(title = "鏂板鐢ㄦ埛搴旂敤淇℃伅", businessType = BusinessType.INSERT)
  public AjaxResult<Void> add(@RequestBody IoTUserApplication iotUserApplication) {
    String appId = RandomUtil.randomString(16);
    // 妫€鏌ppid鏄惁閲嶅
    while (!CollectionUtils.isEmpty(
        iotUserApplicationService.selectIotUserApplicationList(
            IoTUserApplication.builder().appId(appId).build(),
            IoTUser.builder().identity(0).build()))) {
      appId = RandomUtil.randomString(16);
    }
    iotUserApplication.setAppUniqueId(String.valueOf(IdUtil.getSnowflake().nextId()));
    iotUserApplication.setAppId(appId);
    iotUserApplication.setAppSecret(RandomUtil.randomString(32));
    iotUserApplication.setCreateDate(new Date());
    iotUserApplication.setUnionId(SecurityUtils.getUnionId());
    if (iotUserApplicationService.insertIotAppUser(iotUserApplication) == 0) {
      throw new IoTException("鏂板搴旂敤澶辫触锛?);
    }
    if (oauthClientDetailsService.insert(
            OAuth2ClientDetails.builder()
                .clientId(iotUserApplication.getAppId())
                .clientSecret(new BCryptPasswordEncoder().encode(iotUserApplication.getAppSecret()))
                .scope("all")
                .AuthorizedGrantTypes("client_credentials")
                .webServerRedirectUri("http://localhost:9091/client-authcode/login")
                .accessTokenValidity(7200)
                .refreshTokenValidity(36000)
                .autoapprove("1")
                .iotUnionId(iotUserApplication.getUnionId())
                .build())
        == 0) {
      throw new IoTException("璁よ瘉淇℃伅鏂板澶辫触锛?);
    }
    return AjaxResult.success();
  }

  /** 閲嶇疆瀵嗛挜 */
  @Operation(summary = "閲嶇疆瀵嗛挜")
  @PutMapping(value = "/reset")
  @Transactional
  @Log(title = "閲嶇疆瀵嗛挜", businessType = BusinessType.UPDATE)
  public AjaxResult<Void> resetSecret(@RequestBody IoTUserApplication iotUserApplication) {
    IoTUser user = loginIoTUnionUser(SecurityUtils.getUnionId());
    
    // 鏉冮檺妫€鏌?    IoTUserApplication oldApplication = 
        iotUserApplicationService.selectIotUserApplicationById(iotUserApplication.getAppUniqueId());
    if (!user.isAdmin()
        && ObjectUtil.isNotEmpty(oldApplication)
        && !oldApplication.getUnionId().equals(user.getUnionId())) {
      throw new IoTException("浣犳棤鏉冩搷浣?);
    }
    // 璋冪敤service灞傛柟娉曞畬鎴愬瘑閽ラ噸缃拰MQTT閰嶇疆鍚屾
    if (!iotUserApplicationService.resetAppSecretAndSyncMqtt(
        iotUserApplication.getAppUniqueId(), user.getUnionId())) {
      throw new IoTException("搴旂敤瀵嗛挜閲嶇疆澶辫触");
    }
    return AjaxResult.success();
  }

  /** 淇敼鐢ㄦ埛搴旂敤淇℃伅 */
  @Operation(summary = "淇敼搴旂敤淇℃伅")
  @PutMapping
  @Log(title = "淇敼鐢ㄦ埛搴旂敤淇℃伅", businessType = BusinessType.UPDATE)
  public AjaxResult<Map<String, String>> edit(@RequestBody IoTUserApplication iotUserApplication) {
    log.info(
        "淇敼鐢ㄦ埛搴旂敤淇℃伅,鎿嶄綔浜?{},鍙傛暟={}",
        SecurityUtils.getUnionId(),
        JSONUtil.toJsonStr(iotUserApplication));
    IoTUser iotUser = ioTUserService.selectUserByUnionId(SecurityUtils.getUnionId());
    IoTUserApplication app =
        iotUserApplicationService.selectIotUserApplicationById(iotUserApplication.getAppUniqueId());
    if (app != null
        && iotUser != null
        && !app.getUnionId().equalsIgnoreCase(iotUser.getUnionId())
        && !iotUser.isAdmin()) {
      throw new IoTException("鏃犳潈闄愭搷浣?);
    }
    int appCount = iotUserApplicationMapper.countMqtt(app.getUnionId());
    Map<String, String> map = new HashMap<>();
    map.put("message", "success");
    iotUserApplication.setUnionId(app.getUnionId());
    iotUserApplicationService.updateIotUserApplication(iotUserApplication);
    return AjaxResult.success(map);
  }

  /** 鍒犻櫎鐢ㄦ埛搴旂敤淇℃伅 */
  @Operation(summary = "鍒犻櫎鐢ㄦ埛搴旂敤淇℃伅")
  @DeleteMapping("/{appUniqueId}")
  @Transactional
  @Log(title = "鍒犻櫎鐢ㄦ埛搴旂敤淇℃伅", businessType = BusinessType.DELETE)
  public AjaxResult<Void> remove(@PathVariable String[] appUniqueId) {
    log.info("鍒犻櫎鐢ㄦ埛搴旂敤淇℃伅,鎿嶄綔浜?{},鍙傛暟={}", SecurityUtils.getUnionId(), JSONUtil.toJsonStr(appUniqueId));

    if (iIotDeviceService.selectDevByAppUniqueId(appUniqueId) > 0) {
      throw new IoTException("璇ュ簲鐢ㄤ笅鏈夌粦瀹氳澶囷紝绂佹鍒犻櫎锛?);
    }
    List<IoTUserApplicationVO> list =
        iotUserApplicationService.selectIotUserApplicationList(
            IoTUserApplication.builder().appUniqueId(appUniqueId[0]).build(),
            loginIoTUnionUser(SecurityUtils.getUnionId()));
    if (CollectionUtils.isEmpty(list)) {
      throw new IoTException("鎮ㄦ病鏈夋潈闄愭搷浣滄搴旂敤锛?);
    }
    List<IoTUserApplication> applications =
        iotUserApplicationService.selectIotUserApplicationByIds(appUniqueId);
    if (oauthClientDetailsService.deleteByClientIds(
            applications.stream().map(IoTUserApplication::getAppId).toArray(String[]::new))
        == 0) {
      throw new IoTException("搴旂敤瀵瑰簲鎺堟潈淇℃伅鍒犻櫎澶辫触锛?);
    }
    if (iotUserApplicationService.deleteIotUserApplicationByIds(appUniqueId) == 0) {
      throw new IoTException("搴旂敤鍒犻櫎澶辫触锛?);
    }
    return AjaxResult.success();
  }

  @Operation(summary = "鎺ㄩ€佸湴鍧€娴嬭瘯")
  @GetMapping(value = "/check")
  public AjaxResult<Void> checkUrl(IoTUserApplication iotUserApplication) {
    String url = iotUserApplication.getNotifyUrl();
    BaseUPRequest downRequest = new BaseUPRequest();
    downRequest.setIotId("1111111111");
    downRequest.setDeviceName("娴嬭瘯");
    downRequest.setDeviceId("11111111");
    downRequest.setDebug(true);
    downRequest.setTime(new Date().getTime());
    try {
      HttpRequest request = HttpUtil.createPost(url);
      request.timeout(3000);
      String timestamp = String.valueOf(System.currentTimeMillis());
      String signature = String.valueOf((timestamp + url).hashCode());
      request.header("X-Timestamp", timestamp);
      request.header("X-Signature", signature);
      request.header(Header.CONTENT_TYPE, "application/json");
      request.body(JSONUtil.toJsonStr(downRequest));
      HttpResponse postBody = request.execute();
      if (postBody == null) {
        throw new IoTException("璇ュ湴鍧€鏃犳硶姝ｅ父璁块棶!");
      }
      if (postBody.getStatus() != 200) {
        throw new IoTException("璇ュ湴鍧€鏃犳硶姝ｅ父璁块棶! 閿欒鐮侊細" + postBody.getStatus());
      }
      return AjaxResult.success("200");
    } catch (Exception e) {
      return AjaxResult.success(e.getMessage());
    }
  }

  /** HTTP鎺ㄩ€佸惎/鍋滅敤 */
  @Operation(summary = "HTTP鎺ㄩ€佸惎/鍋滅敤")
  @PostMapping(value = "/enable")
  public AjaxResult<Void> HttpEnable(@RequestBody IoTUserApplication iotUserApplication) {
    IoTUser iotUser = ioTUserService.selectUserByUnionId(SecurityUtils.getUnionId());
    IoTUserApplication app =
        iotUserApplicationService.selectIotUserApplicationById(iotUserApplication.getAppUniqueId());
    if (app != null
        && iotUser != null
        && !app.getUnionId().equalsIgnoreCase(iotUser.getUnionId())
        && !iotUser.isAdmin()) {
      throw new IoTException("鏃犳潈闄愭搷浣?);
    }
    iotUserApplication.setUnionId(app.getUnionId());
    iotUserApplicationService.updateIotUserApplication(iotUserApplication);
    return AjaxResult.success();
  }
}

