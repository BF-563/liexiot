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

import cn.hutool.core.util.StrUtil;
import cn.universal.common.exception.IoTException;
import cn.universal.persistence.entity.IoTUserApplication;
import cn.universal.persistence.entity.OAuth2ClientDetails;
import cn.universal.persistence.mapper.IoTUserApplicationMapper;
import cn.universal.persistence.mapper.IoTUserMapper;
import cn.universal.persistence.mapper.OauthClientDetailsMapper;
import jakarta.annotation.Resource;
import java.util.List;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Component;

/**
 * 鐢ㄦ埛APP閴存潈鏈嶅姟绫? *
 * <p>鎻愪緵IoT骞冲彴涓敤鎴峰簲鐢ㄧ▼搴忕殑璁よ瘉鍜屾巿鏉冨姛鑳斤紝鍖呮嫭锛?- OAuth2瀹㈡埛绔俊鎭煡璇?- 鐢ㄦ埛搴旂敤鍏宠仈鍏崇郴绠＄悊 - 搴旂敤ID鍜孶nionID鐨勬槧灏勬煡璇? *
 * <p>鎵€鏈夋煡璇㈡柟娉曢兘浣跨敤浜哠pring Cache缂撳瓨锛屾彁楂樻煡璇㈡€ц兘
 *
 * @author gitee.com/LiexIoT
 * @version 1.0
 * @since 2025/8/12 16:10
 */
@Component
public class UserApplicationService {

  @Resource private IoTUserApplicationMapper applicationMapper;

  @Resource private IoTUserMapper iotUserMapper;

  @Resource private OauthClientDetailsMapper oauthClientDetailsMapper;

  /**
   * 鏍规嵁瀹㈡埛绔疘D鏌ヨOAuth2瀹㈡埛绔缁嗕俊鎭?   *
   * <p>鐢ㄤ簬楠岃瘉瀹㈡埛绔韩浠斤紝鑾峰彇瀹㈡埛绔殑鎺堟潈淇℃伅銆侀噸瀹氬悜URI绛夐厤缃?缁撴灉浼氳缂撳瓨锛屾彁楂橀绻佹煡璇㈢殑鎬ц兘
   *
   * @param clientId OAuth2瀹㈡埛绔疘D锛屼笉鑳戒负绌?   * @return OAuth2瀹㈡埛绔缁嗕俊鎭紝濡傛灉涓嶅瓨鍦ㄨ繑鍥瀗ull
   * @throws IoTException 褰揷lientId涓虹┖鏃舵姏鍑轰笟鍔″紓甯?   */
  @Cacheable(cacheNames = "iot_oauth_client", key = "''+#clientId", unless = "#result == null")
  public OAuth2ClientDetails getOauthUnionId(String clientId) {
    if (StrUtil.isBlank(clientId)) {
      throw new IoTException("clientId can't be null");
    }
    OAuth2ClientDetails clientDetails = OAuth2ClientDetails.builder().clientId(clientId).build();
    clientDetails = oauthClientDetailsMapper.selectOne(clientDetails);
    if (clientDetails == null) {
      return null;
    }
    return clientDetails;
  }

  /**
   * 鏍规嵁UnionID鏌ヨ鐢ㄦ埛鍏宠仈鐨勬墍鏈夊簲鐢ㄧ▼搴?   *
   * <p>UnionID鏄敤鎴峰湪IoT骞冲彴涓殑鍞竴鏍囪瘑锛屼竴涓敤鎴峰彲浠ュ叧鑱斿涓簲鐢?鐢ㄤ簬鑾峰彇鐢ㄦ埛鍦ㄦ墍鏈夊簲鐢ㄤ腑鐨勬潈闄愬拰閰嶇疆淇℃伅
   *
   * @param unionId 鐢ㄦ埛鍦↖oT骞冲彴涓殑鍞竴鏍囪瘑锛屼笉鑳戒负绌?   * @return 鐢ㄦ埛鍏宠仈鐨勫簲鐢ㄧ▼搴忓垪琛?   * @throws IoTException 褰搖nionId涓虹┖鎴栨煡璇㈠け璐ユ椂鎶涘嚭涓氬姟寮傚父
   */
  @Cacheable(cacheNames = "iot_unionId", key = "''+#unionId", unless = "#result == null")
  public List<IoTUserApplication> getUserAppByUnionId(String unionId) {
    if (StrUtil.isBlank(unionId)) {
      throw new IoTException("platform application user unionId can't be null");
    }
    List<IoTUserApplication> applications =
        applicationMapper.selectIotUserApplicationByUnionId(unionId);
    if (applications == null) {
      throw new IoTException("inner error,please connect admin");
    }
    return applications;
  }

  /**
   * 鏍规嵁搴旂敤ID鏌ヨ搴旂敤璇︾粏淇℃伅锛堝寘鍚垹闄ょ姸鎬佹鏌ワ級
   *
   * <p>鐢ㄤ簬楠岃瘉搴旂敤鐨勬湁鏁堟€э紝鍙繑鍥炴湭鍒犻櫎鐨勫簲鐢ㄤ俊鎭?濡傛灉搴旂敤涓嶅瓨鍦ㄦ垨宸插垹闄わ紝浼氭姏鍑轰笟鍔″紓甯?   *
   * @param appId 搴旂敤ID锛屼笉鑳戒负绌?   * @return 搴旂敤璇︾粏淇℃伅
   * @throws IoTException 褰揳ppId涓虹┖鎴栧簲鐢ㄤ笉瀛樺湪鏃舵姏鍑轰笟鍔″紓甯?   */
  @Cacheable(cacheNames = "iot_appid", key = "''+#appId", unless = "#result == null")
  public IoTUserApplication getUserAppByAppid(String appId) {
    if (StrUtil.isBlank(appId)) {
      throw new IoTException("appId can't be null");
    }
    IoTUserApplication queryObject = IoTUserApplication.builder().appId(appId).deleted(0).build();
    IoTUserApplication iotUser = applicationMapper.selectOne(queryObject);

    if (iotUser == null) {
      throw new IoTException("inner error,please connect admin");
    }
    return iotUser;
  }

  /**
   * 鏍规嵁搴旂敤ID鏌ヨ搴旂敤璇︾粏淇℃伅锛堜笉鍖呭惈鍒犻櫎鐘舵€佹鏌ワ級
   *
   * <p>涓巊etUserAppByAppid鐨勫尯鍒槸涓嶆鏌ュ垹闄ょ姸鎬侊紝杩斿洖鎵€鏈夊簲鐢ㄤ俊鎭?閫傜敤浜庨渶瑕佹煡鐪嬪凡鍒犻櫎搴旂敤鐨勫満鏅?   *
   * @param appId 搴旂敤ID锛屼笉鑳戒负绌?   * @return 搴旂敤璇︾粏淇℃伅锛屽彲鑳戒负null
   * @throws IoTException 褰揳ppId涓虹┖鏃舵姏鍑轰笟鍔″紓甯?   */
  @Cacheable(cacheNames = "iot_appid", key = "''+#appId", unless = "#result == null")
  public IoTUserApplication getIotUserByAppid(String appId) {
    if (StrUtil.isBlank(appId)) {
      throw new IoTException("appId can't be null");
    }
    IoTUserApplication queryObject = IoTUserApplication.builder().appId(appId).deleted(0).build();
    IoTUserApplication iotUser = applicationMapper.selectOne(queryObject);
    return iotUser;
  }
}

