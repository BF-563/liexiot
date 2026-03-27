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

package cn.universal.admin.system.service.impl;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import cn.universal.admin.common.service.BaseServiceImpl;
import cn.universal.admin.system.service.IIoTUserApplicationService;
import cn.universal.common.constant.IoTConstant;
import cn.universal.common.exception.IoTException;
import cn.universal.persistence.entity.IoTUser;
import cn.universal.persistence.entity.IoTUserApplication;
import cn.universal.persistence.entity.OAuth2ClientDetails;
import cn.universal.persistence.entity.vo.IoTUserApplicationVO;
import cn.universal.persistence.mapper.IoTUserApplicationMapper;
import cn.universal.persistence.mapper.OauthClientDetailsMapper;
import cn.universal.security.service.IoTUserService;
import cn.universal.security.utils.SecurityUtils;
import jakarta.annotation.Resource;
import java.util.List;
import java.util.Objects;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tk.mybatis.mapper.entity.Example;

/**
 * 鐢ㄦ埛搴旂敤淇℃伅Service涓氬姟灞傚鐞? *
 * @since 2025-12-30
 */
@Service
@Slf4j
public class IoTUserApplicationServiceImpl extends BaseServiceImpl
    implements IIoTUserApplicationService {

  @Resource private IoTUserApplicationMapper iotUserApplicationMapper;
  @Resource private IoTUserService ioTUserService;

  @Resource private OauthClientDetailsMapper oauthClientDetailsMapper;

  @Value("${mqtt.cfg.enable:true}")
  private boolean sysMqttEnabled;

  @Value("${mqtt.cfg.host:tcp://localhost:1883}")
  private String sysMqttHost;

  @Override
  public boolean EnDisableIoTUser(String unionId, boolean isEnable) {
    List<IoTUserApplication> select =
        iotUserApplicationMapper.select(IoTUserApplication.builder().unionId(unionId).build());
    if (CollectionUtil.isNotEmpty(select)) {
      // 澶勭悊搴旂敤
      for (IoTUserApplication iotUserApplication : select) {
        if (isEnable) {
          iotUserApplication.setAppStatus(IoTConstant.NORMAL);
        } else {
          iotUserApplication.setAppStatus(IoTConstant.UN_NORMAL);
        }
        iotUserApplicationMapper.updateByPrimaryKeySelective(iotUserApplication);
      }
    }
    // 澶勭悊oauth2閴存潈
    List<OAuth2ClientDetails> oauth2 =
        oauthClientDetailsMapper.select(OAuth2ClientDetails.builder().iotUnionId(unionId).build());
    if (CollectionUtil.isNotEmpty(oauth2)) {
      for (OAuth2ClientDetails details : oauth2) {
        OAuth2ClientDetails build = OAuth2ClientDetails.builder().build();
        if (isEnable) {
          build.setAuthorizedGrantTypes("client_credentials");
        } else {
          build.setAuthorizedGrantTypes("");
        }
        Example example = new Example(OAuth2ClientDetails.class);
        example.createCriteria().andEqualTo("clientId", details.getClientId());
        oauthClientDetailsMapper.updateByExampleSelective(build, example);
      }
    }
    return true;
  }

  @Override
  @Cacheable(cacheNames = "iot_app_user_name", key = "#applicationId")
  public String selectApplicationName(String applicationId) {
    IoTUserApplication iotUserApplication =
        iotUserApplicationMapper.selectOne(
            IoTUserApplication.builder().appUniqueId(applicationId).build());
    return iotUserApplication == null ? "" : iotUserApplication.getAppName();
  }

  /**
   * 鏌ヨ鐢ㄦ埛搴旂敤淇℃伅
   *
   * @param appUniqueId 鐢ㄦ埛搴旂敤淇℃伅ID
   * @return 鐢ㄦ埛搴旂敤淇℃伅
   */
  @Override
  public IoTUserApplication selectIotUserApplicationById(String appUniqueId) {
    return checkSelf(appUniqueId);
  }

  public IoTUserApplication checkSelf(String appUniqueId) {
    IoTUserApplication a = IoTUserApplication.builder().appUniqueId(appUniqueId).build();
    String unionId = queryIotUser(SecurityUtils.getUnionId()).getUnionId();
    if (!ioTUserService.selectUserByUnionId(unionId).isAdmin()) {
      a.setUnionId(unionId);
    }
    IoTUserApplication iotUserApplication = iotUserApplicationMapper.selectOne(a);
    if (Objects.isNull(iotUserApplication)) {
      throw new IoTException("鎮ㄦ病鏈夋潈闄愭搷浣滄搴旂敤锛?);
    }
    return iotUserApplication;
  }

  /**
   * 鏌ヨ鐢ㄦ埛搴旂敤淇℃伅鍒楄〃
   *
   * @param iotUserApplication 鐢ㄦ埛搴旂敤淇℃伅
   * @return 鐢ㄦ埛搴旂敤淇℃伅
   */
  @Override
  public List<IoTUserApplicationVO> selectIotUserApplicationList(
      IoTUserApplication iotUserApplication, IoTUser iotUser) {
    iotUserApplication.setUnionId(iotUser.isAdmin() ? null : iotUser.getUnionId());
    return iotUserApplicationMapper.selectIotUserApplicationList(iotUserApplication);
  }

  /**
   * 鏂板鐢ㄦ埛搴旂敤淇℃伅
   *
   * @param iotUserApplication 鐢ㄦ埛搴旂敤淇℃伅
   * @return 缁撴灉
   */
  @Override
  public int insertIotAppUser(IoTUserApplication iotUserApplication) {
    IoTUser iotUser = queryIotUser(iotUserApplication.getUnionId());
    iotUserApplication.setUnionId(iotUser.getUnionId());
    return iotUserApplicationMapper.insertIotUserApplication(iotUserApplication);
  }

  /**
   * 淇敼鐢ㄦ埛搴旂敤淇℃伅
   *
   * @param iotUserApplication 鐢ㄦ埛搴旂敤淇℃伅
   * @return 缁撴灉
   */
  @Override
  @CacheEvict(
      cacheNames = {
        "iot_dev_instance_bo",
        "iot_dev_metadata_bo",
        "iot_dev_shadow_bo",
        "iot_dev_action",
        "selectDevCount"
      },
      allEntries = true)
  public int updateIotUserApplication(IoTUserApplication iotUserApplication) {
    return iotUserApplicationMapper.updateIotUserApplication(iotUserApplication);
  }

  /**
   * 鍒犻櫎鐢ㄦ埛搴旂敤淇℃伅瀵硅薄
   *
   * @param appUniqueId 闇€瑕佸垹闄ょ殑鏁版嵁ID
   * @return 缁撴灉
   */
  @Override
  @CacheEvict(
      cacheNames = {
        "iot_dev_instance_bo",
        "iot_dev_metadata_bo",
        "iot_dev_shadow_bo",
        "iot_dev_action",
        "selectDevCount"
      },
      allEntries = true)
  public int deleteIotUserApplicationByIds(String[] appUniqueId) {
    return iotUserApplicationMapper.deleteIotUserApplicationByIds(appUniqueId);
  }

  @Override
  public List<IoTUserApplication> selectIotUserApplicationByIds(String[] appUniqueId) {
    String a = String.join(",", appUniqueId);
    return iotUserApplicationMapper.selectByIds(a);
  }

  /**
   * 鍒犻櫎鐢ㄦ埛搴旂敤淇℃伅淇℃伅 x
   *
   * @param appUniqueId 鐢ㄦ埛搴旂敤淇℃伅ID
   * @return 缁撴灉
   */
  @Override
  @CacheEvict(
      cacheNames = {
        "iot_dev_instance_bo",
        "iot_dev_metadata_bo",
        "iot_dev_shadow_bo",
        "iot_dev_action",
        "selectDevCount"
      },
      allEntries = true)
  public int deleteIotUserApplicationById(String appUniqueId) {
    return iotUserApplicationMapper.deleteIotUserApplicationById(appUniqueId);
  }

  @Override
  public List<IoTUserApplicationVO> selectApplicationList(
      IoTUserApplication application, IoTUser iotUser) {
    application.setUnionId(iotUser.isAdmin() ? null : iotUser.getUnionId());
    return iotUserApplicationMapper.selectApplicationList(application);
  }

  @Override
  public boolean enableOrDisablePushCfg(String appUniqueId, String pushType, boolean isEnable) {
    IoTUserApplication application =
        iotUserApplicationMapper.selectOne(
            IoTUserApplication.builder().appUniqueId(appUniqueId).build());
    if (application == null) {
      return false;
    }
    // 鑾峰彇褰撳墠鎺ㄩ€侀厤缃?    String pushCfgStr = application.getCfg();
    JSONObject pushCfg;
    if (StrUtil.isBlank(pushCfgStr)) {
      pushCfg = new JSONObject();
    } else {
      pushCfg = JSONUtil.parseObj(pushCfgStr);
    }

    switch (pushType) {
      case "mqtt":
        if (isEnable) {
          // MQTT鍚敤锛氳缃畊rl涓簊ysMqttHost銆乻upport涓簍rue銆乪nable涓簍rue
          // password涓篴pp_secret銆乽sername涓篴pp_id
          JSONObject mqttConfig = new JSONObject();
          mqttConfig.set("enable", true);
          mqttConfig.set("support", true);
          mqttConfig.set("url", sysMqttHost);
          mqttConfig.set("password", application.getAppSecret());
          mqttConfig.set("username", application.getAppId());
          mqttConfig.set("clientId", application.getAppId());

          pushCfg.set("mqtt", mqttConfig);
        } else {
          // MQTT绂佺敤锛氬彧璁剧疆enable涓篺alse
          if (pushCfg.containsKey("mqtt")) {
            JSONObject mqttConfig = pushCfg.getJSONObject("mqtt");
            mqttConfig.set("enable", false);
            pushCfg.set("mqtt", mqttConfig);
          }
        }
        break;
      case "http":
        if (isEnable) {
          // HTTP鍚敤锛氳缃甧nable鍜宻upport涓簍rue
          JSONObject httpConfig = pushCfg.getJSONObject("http");
          if(httpConfig!=null){
            httpConfig.set("enable", true);
            httpConfig.set("support", true);
            pushCfg.set("http", httpConfig);
          }
        } else {
          // HTTP绂佺敤锛氳缃甧nable涓篺alse
          if (pushCfg.containsKey("http")) {
            JSONObject httpConfig = pushCfg.getJSONObject("http");
            httpConfig.set("enable", false);
            pushCfg.set("http", httpConfig);
          }
        }
        break;
      default:
        return false;
    }
    // 鏇存柊鎺ㄩ€侀厤缃?    application.setCfg(pushCfg.toString());
    int result = iotUserApplicationMapper.updateIotUserApplication(application);
    return result > 0;
  }

  @Override
  @Transactional
  public boolean resetAppSecretAndSyncMqtt(String appUniqueId, String unionId) {
    // 鏌ヨ搴旂敤淇℃伅
    IoTUserApplication application =
        iotUserApplicationMapper.selectOne(
            IoTUserApplication.builder().appUniqueId(appUniqueId).build());

    if (application == null) {
      return false;
    }
    // 鐢熸垚鏂扮殑搴旂敤瀵嗛挜
    String newAppSecret = cn.hutool.core.util.RandomUtil.randomString(32);
    application.setAppSecret(newAppSecret);

    // 鏇存柊搴旂敤淇℃伅
    if (iotUserApplicationMapper.updateByPrimaryKeySelective(application) == 0) {
      return false;
    }
    // 妫€鏌QTT鏄惁寮€鍚紝濡傛灉寮€鍚垯鍚屾鏇存柊MQTT閰嶇疆涓殑瀵嗙爜
    String oldCfg = application.getCfg();
    if (StrUtil.isNotBlank(oldCfg)) {
      JSONObject cfg = JSONUtil.parseObj(oldCfg);
      if (cfg.containsKey("mqtt")) {
        JSONObject mqttConfig = cfg.getJSONObject("mqtt");
        if (mqttConfig.getBool("enable", false)) {
          // MQTT宸插惎鐢紝鏇存柊瀵嗙爜
          mqttConfig.set("password", newAppSecret);
          cfg.set("mqtt", mqttConfig);

          // 鏇存柊閰嶇疆
          IoTUserApplication updateCfg = new IoTUserApplication();
          updateCfg.setAppUniqueId(appUniqueId);
          updateCfg.setCfg(cfg.toString());
          iotUserApplicationMapper.updateByPrimaryKeySelective(updateCfg);
          log.info("搴旂敤 {} 瀵嗛挜閲嶇疆鍚庯紝MQTT閰嶇疆瀵嗙爜宸插悓姝ユ洿鏂?, appUniqueId);
        }
      }
    }
    return true;
  }
}

