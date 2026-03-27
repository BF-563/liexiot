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

package cn.universal.web.controller;

import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONObject;
import cn.universal.admin.platform.service.IIoTDeviceService;
import cn.universal.common.domain.R;
import cn.universal.persistence.entity.IoTDevice;
import cn.universal.persistence.entity.IoTDeviceFenceRel;
import cn.universal.persistence.entity.IoTDeviceGeoFence;
import cn.universal.persistence.entity.bo.IoTDeviceBO;
import cn.universal.persistence.entity.vo.IoTDeviceGeoFenceVO;
import cn.universal.persistence.entity.vo.IoTDeviceVO;
import cn.universal.persistence.mapper.IoTDeviceFenceRelMapper;
import cn.universal.persistence.mapper.IoTDeviceGeoFenceMapper;
import cn.universal.persistence.mapper.IoTDeviceMapper;
import cn.universal.persistence.query.IoTDeviceQuery;
import cn.universal.persistence.query.PageBean;
import cn.universal.security.BaseController;
import cn.universal.web.context.IoTInnerAuthContext;
import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
import java.math.BigDecimal;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * IoT璁惧浣嶇疆鍜屽湴鐞嗗洿鏍忕鐞嗘帶鍒跺櫒
 *
 * <p>鎻愪緵IoT璁惧鐨勪綅缃湇鍔″拰鍦扮悊鍥存爮鍔熻兘锛屽寘鎷細 - 鍦扮悊鍥存爮鐨勫垱寤恒€佷慨鏀广€佸垹闄ゅ拰鏌ヨ - 鍥存爮涓庤澶囩殑鍏宠仈绠＄悊 - 鍥存爮瑙﹀彂瑙勫垯閰嶇疆 - 璁惧浣嶇疆鐩戞帶
 *
 * <p>鏀寔澶氱鍥存爮绫诲瀷锛堝渾褰€佸杈瑰舰绛夛級鍜屾椂闂磋鍒欓厤缃紝 鐢ㄤ簬璁惧鐨勪綅缃洃鎺у拰鍖哄煙绠＄悊銆? *
 * @author gitee.com/LiexIoT
 * @version 1.0
 * @since 2025/1/1
 */
@RestController
@RequestMapping("iot/location")
@Slf4j
public class FenceController extends BaseController {

  /** IoT鍐呴儴璁よ瘉涓婁笅鏂?*/
  @Resource private IoTInnerAuthContext ioTInnerAuthContext;

  /** IoT璁惧鍦扮悊鍥存爮鏁版嵁璁块棶灞?*/
  @Resource private IoTDeviceGeoFenceMapper ioTDeviceGeoFenceMapper;

  /** IoT璁惧鏁版嵁璁块棶灞?*/
  @Resource private IoTDeviceMapper ioTDeviceMapper;

  /** IoT璁惧鍥存爮鍏宠仈鏁版嵁璁块棶灞?*/
  @Resource private IoTDeviceFenceRelMapper ioTDeviceFenceRelMapper;

  /** IoT璁惧鏈嶅姟 */
  @Resource private IIoTDeviceService iIotDeviceService;

  /** 鍥存爮鏈嶅姟 */
  //  @Resource private FenceService fenceService;

  /**
   * 鏌ヨ鍥存爮鍒楄〃
   *
   * <p>鏍规嵁鏌ヨ鏉′欢鍒嗛〉鑾峰彇鍦扮悊鍥存爮鍒楄〃锛屾敮鎸佹寜鍚嶇О銆佺被鍨嬨€?瑙﹀彂鏂瑰紡绛夋潯浠剁瓫閫?   *
   * @param downRequest 鍔犲瘑鐨勮姹傛暟鎹?   * @param request HTTP璇锋眰瀵硅薄
   * @return 鍥存爮鍒楄〃鍒嗛〉缁撴灉
   */
  @PostMapping(value = "/selectFence")
  public R selectFence(@RequestBody String downRequest, HttpServletRequest request) {
    JSONObject jsonObject = ioTInnerAuthContext.checkAndDecryptMsg(downRequest, request);
    IoTDeviceGeoFence ioTDeviceGeoFence = new IoTDeviceGeoFence();
    int page = 0;
    int size = 0;
    if (jsonObject.containsKey("page") && jsonObject.containsKey("size")) {
      page = jsonObject.getInt("page");
      size = jsonObject.getInt("size");
    }
    ioTDeviceGeoFence.setName(jsonObject.getStr("name"));
    ioTDeviceGeoFence.setTouchWay(jsonObject.getStr("touchWay"));
    ioTDeviceGeoFence.setType(jsonObject.getStr("type"));
    ioTDeviceGeoFence.setWeekTime(jsonObject.getStr("weekTime"));
    ioTDeviceGeoFence.setCreatorUser(jsonObject.getStr("creatorUser"));
    ioTDeviceGeoFence.setCreatorId(jsonObject.getStr("creatorUser"));
    if (jsonObject.containsKey("queryUserList")) {
      ioTDeviceGeoFence.setQueryUserList(
          jsonObject.getJSONArray("queryUserList").stream()
              .map(Object::toString)
              .collect(Collectors.toList()));
    }
    Page<IoTDeviceGeoFence> p = PageHelper.startPage(page, size);
    List<IoTDeviceGeoFenceVO> devInstanceVOList =
        ioTDeviceGeoFenceMapper.selectList(ioTDeviceGeoFence);
    PageBean pageBean =
        new PageBean(devInstanceVOList, new PageInfo(devInstanceVOList).getTotal(), size, page);
    return R.ok(pageBean);
  }

  /**
   * 鍒涘缓鍦扮悊鍥存爮
   *
   * <p>鍒涘缓鏂扮殑鍦扮悊鍥存爮锛屾敮鎸佸渾褰㈠拰澶氳竟褰㈠洿鏍忕被鍨嬶紝 鍙厤缃Е鍙戞潯浠躲€佹椂闂磋鍒欑瓑
   *
   * @param downRequest 鍔犲瘑鐨勮姹傛暟鎹?   * @param request HTTP璇锋眰瀵硅薄
   * @return 鍒涘缓鐨勫洿鏍廔D
   */
  @PostMapping("/setFence")
  public R setFence(@RequestBody String downRequest, HttpServletRequest request) {
    JSONObject jsonObject = ioTInnerAuthContext.checkAndDecryptMsg(downRequest, request);
    IoTDeviceGeoFence ioTDeviceGeoFence = new IoTDeviceGeoFence();
    BigDecimal redius = null;
    if (StrUtil.isNotEmpty(jsonObject.getStr("radius"))) {
      redius = new BigDecimal(jsonObject.getStr("radius"));
    }
    ioTDeviceGeoFence.setName(jsonObject.getStr("name"));
    ioTDeviceGeoFence.setStatus(Integer.parseInt(jsonObject.getStr("status")));
    ioTDeviceGeoFence.setTouchWay(jsonObject.getStr("touchWay"));
    ioTDeviceGeoFence.setFence(jsonObject.getStr("fence"));
    ioTDeviceGeoFence.setType(jsonObject.getStr("type"));
    ioTDeviceGeoFence.setPoint(jsonObject.getStr("point"));
    ioTDeviceGeoFence.setRadius(redius);
    ioTDeviceGeoFence.setWeekTime(jsonObject.getStr("weekTime"));
    ioTDeviceGeoFence.setBeginTime(jsonObject.getStr("beginTime"));
    ioTDeviceGeoFence.setEndTime(jsonObject.getStr("endTime"));
    ioTDeviceGeoFence.setCreatorUser(jsonObject.getStr("creatorUser"));
    ioTDeviceGeoFence.setCreatorId(jsonObject.getStr("creatorUser"));
    ioTDeviceGeoFence.setNoTriggerTime(jsonObject.getStr("noTriggerTime"));
    ioTDeviceGeoFence.setDelayTime(jsonObject.getInt("delayTime"));
    ioTDeviceGeoFence.setCreateDate(new Date());
    ioTDeviceGeoFence.setUpdateDate(new Date());
    ioTDeviceGeoFenceMapper.insert(ioTDeviceGeoFence);
    return R.ok(ioTDeviceGeoFence.getId());
  }

  /**
   * 淇敼鍦扮悊鍥存爮
   *
   * <p>鏇存柊鐜版湁鍦扮悊鍥存爮鐨勯厤缃俊鎭紝鍖呮嫭鍥存爮褰㈢姸銆佽Е鍙戞潯浠剁瓑
   *
   * @param downRequest 鍔犲瘑鐨勮姹傛暟鎹?   * @param request HTTP璇锋眰瀵硅薄
   * @return 鏇存柊缁撴灉
   */
  @PostMapping("/updateFence")
  public R updateFence(@RequestBody String downRequest, HttpServletRequest request) {
    JSONObject jsonObject = ioTInnerAuthContext.checkAndDecryptMsg(downRequest, request);
    IoTDeviceGeoFence ioTDeviceGeoFence = new IoTDeviceGeoFence();
    BigDecimal redius = null;
    Integer status = null;
    if (StrUtil.isNotEmpty(jsonObject.getStr("radius"))) {
      redius = new BigDecimal(jsonObject.getStr("radius"));
    }
    if (StrUtil.isNotEmpty(jsonObject.getStr("status"))) {
      status = Integer.parseInt(jsonObject.getStr("status"));
    }
    ioTDeviceGeoFence.setId(jsonObject.getLong("id"));
    ioTDeviceGeoFence.setName(jsonObject.getStr("name"));
    ioTDeviceGeoFence.setStatus(status);
    ioTDeviceGeoFence.setTouchWay(jsonObject.getStr("touchWay"));
    ioTDeviceGeoFence.setFence(jsonObject.getStr("fence"));
    ioTDeviceGeoFence.setType(jsonObject.getStr("type"));
    ioTDeviceGeoFence.setPoint(jsonObject.getStr("point"));
    ioTDeviceGeoFence.setRadius(redius);
    ioTDeviceGeoFence.setWeekTime(jsonObject.getStr("weekTime"));
    ioTDeviceGeoFence.setBeginTime(jsonObject.getStr("beginTime"));
    ioTDeviceGeoFence.setEndTime(jsonObject.getStr("endTime"));
    ioTDeviceGeoFence.setCreatorUser(jsonObject.getStr("creatorUser"));
    ioTDeviceGeoFence.setCreatorId(jsonObject.getStr("creatorUser"));
    ioTDeviceGeoFence.setNoTriggerTime(jsonObject.getStr("noTriggerTime"));
    ioTDeviceGeoFence.setDelayTime(jsonObject.getInt("delayTime"));
    ioTDeviceGeoFence.setUpdateDate(new Date());
    Integer result = ioTDeviceGeoFenceMapper.updateFence(ioTDeviceGeoFence);
    return R.ok(result);
  }

  /**
   * 鍒犻櫎鍦扮悊鍥存爮
   *
   * <p>鍒犻櫎鎸囧畾鐨勫湴鐞嗗洿鏍忓強鍏朵笌璁惧鐨勫叧鑱斿叧绯?   *
   * @param id 鍥存爮ID
   * @return 鍒犻櫎缁撴灉
   */
  @RequestMapping(value = "/{id}")
  public R delFence(@PathVariable("id") String id) {
    Integer result = ioTDeviceGeoFenceMapper.deleteByIds(id);
    IoTDeviceFenceRel ioTDeviceFenceRel = new IoTDeviceFenceRel();
    ioTDeviceFenceRel.setFenceId(Long.parseLong(id));
    ioTDeviceFenceRelMapper.delete(ioTDeviceFenceRel);
    return R.ok(result);
  }

  /**
   * 鏍规嵁鍥存爮ID鏌ヨ鍥存爮璇︽儏
   *
   * <p>鑾峰彇鎸囧畾鍥存爮鐨勫畬鏁撮厤缃俊鎭?   *
   * @param downRequest 鍔犲瘑鐨勮姹傛暟鎹?   * @param request HTTP璇锋眰瀵硅薄
   * @return 鍥存爮璇︾粏淇℃伅
   */
  @PostMapping("/selectFenceById")
  public R selectFenceById(@RequestBody String downRequest, HttpServletRequest request) {
    JSONObject jsonObject = ioTInnerAuthContext.checkAndDecryptMsg(downRequest, request);
    Long id = jsonObject.getLong("id");
    IoTDeviceGeoFence ioTDeviceGeoFence = ioTDeviceGeoFenceMapper.selectByPrimaryKey(id);
    return R.ok(ioTDeviceGeoFence);
  }

  /** 澶嶅埗鍥存爮 */
  @PostMapping("/fence/copy")
  public R copyFence(@RequestBody String downRequest, HttpServletRequest request) {

    JSONObject jsonObject = ioTInnerAuthContext.checkAndDecryptMsg(downRequest, request);
    Long id = jsonObject.getLong("id");
    IoTDeviceGeoFence ioTDeviceGeoFence = ioTDeviceGeoFenceMapper.selectByPrimaryKey(id);
    ioTDeviceGeoFence.setId(null);
    ioTDeviceGeoFence.setCreateDate(new Date());
    ioTDeviceGeoFence.setUpdateDate(new Date());
    ioTDeviceGeoFence.setName("澶嶅埗-" + ioTDeviceGeoFence.getName());
    ioTDeviceGeoFenceMapper.insert(ioTDeviceGeoFence);
    return R.ok(ioTDeviceGeoFence);
  }

  /** 鏌ヨ缁戝畾鍥存爮璁惧鍒楄〃 */
  @PostMapping("/selectFenceDevice")
  public R selectFenceDevice(@RequestBody String downRequest, HttpServletRequest request) {
    JSONObject jsonObject = ioTInnerAuthContext.checkAndDecryptMsg(downRequest, request);
    IoTDeviceBO ioTDeviceBO = new IoTDeviceBO();
    int page = 0;
    int size = 0;
    if (jsonObject.containsKey("page") && jsonObject.containsKey("size")) {
      page = jsonObject.getInt("page");
      size = jsonObject.getInt("size");
    }
    ioTDeviceBO.setFenceId(jsonObject.getStr("id"));
    if (StrUtil.isNotEmpty(jsonObject.getStr("deviceName"))) {
      ioTDeviceBO.setDeviceName(jsonObject.getStr("deviceName"));
    }
    if (StrUtil.isNotEmpty(jsonObject.getStr("online"))) {
      ioTDeviceBO.setOnline(jsonObject.getStr("online"));
    }
    Page<IoTDeviceVO> ioTDeviceVOList =
        iIotDeviceService.selectFenceDevice(ioTDeviceBO, page, size);
    PageBean pageBean =
        new PageBean(ioTDeviceVOList, new PageInfo(ioTDeviceVOList).getTotal(), size, page);
    return R.ok(pageBean);
  }

  /** 鏍规嵁璁惧iotId涓庡垱寤鸿€呮煡璇㈠洿鏍?*/
  @PostMapping("/selectFenceByIotId")
  public R selectFenceByIotId(@RequestBody String downRequest, HttpServletRequest request) {
    JSONObject jsonObject = ioTInnerAuthContext.checkAndDecryptMsg(downRequest, request);
    String iotId = jsonObject.getStr("iotId");
    List<IoTDeviceGeoFenceVO> ioTDeviceGeoFenceVOS =
        ioTDeviceFenceRelMapper.selectFenceByIotId(iotId);
    PageBean pageBean =
        new PageBean(ioTDeviceGeoFenceVOS, new PageInfo(ioTDeviceGeoFenceVOS).getTotal(), 999, 1);
    return R.ok(pageBean);
  }

  /** 缁戝畾璁惧 */
  @PostMapping("/addFenceDevice")
  public R addFenceDevice(@RequestBody String downRequest, HttpServletRequest request) {
    JSONObject jsonObject = ioTInnerAuthContext.checkAndDecryptMsg(downRequest, request);
    IoTDeviceFenceRel ioTDeviceFenceRel = new IoTDeviceFenceRel();
    Long fenceId = jsonObject.getLong("fenceId");
    ioTDeviceFenceRel.setFenceId(fenceId);
    ioTDeviceFenceRel.setCreateDate(new Date());
    String[] ids = jsonObject.getStr("deviceIds").split(",");
    for (String id : ids) {
      IoTDevice ioTDevice =
          ioTDeviceMapper.getOneByDeviceId(IoTDeviceQuery.builder().deviceId(id).build());
      ioTDeviceFenceRel.setIotId(ioTDevice.getIotId());
      ioTDeviceFenceRel.setDeviceId(id);
      ioTDeviceFenceRel.setCreatorId(ioTDevice.getCreatorId());
      ioTDeviceFenceRelMapper.insert(ioTDeviceFenceRel);
    }
    return R.ok();
  }

  /** 瑙ｇ粦璁惧 */
  @PostMapping("/delFenceDevice")
  public R delFenceDevice(@RequestBody String downRequest, HttpServletRequest request) {
    JSONObject jsonObject = ioTInnerAuthContext.checkAndDecryptMsg(downRequest, request);
    Long fenceId = jsonObject.getLong("fenceId");
    String[] ids = jsonObject.getStr("deviceIds").split(",");
    for (String id : ids) {
      ioTDeviceFenceRelMapper.deleteDeviceIdAndFenceId(id, fenceId);
    }
    return R.ok();
  }
}

