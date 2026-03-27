/*
 *
 * Copyright (c) 2025, LiexIoT. All Rights Reserved.
 *
 * @Description: 鏈枃浠剁敱 gitee.com/LiexIoT 寮€鍙戝苟鎷ユ湁鐗堟潈,鏈粡鎺堟潈涓ョ鎿呰嚜鍟嗙敤銆佸鍒舵垨浼犳挱銆? * @Author: gitee.com/LiexIoT
 * @Email: wo8335224@gmail.com
 * @Wechat: outlookFil
 *
 *
 */

package cn.universal.dm.downlink.converter;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.StrUtil;
import cn.universal.core.downlink.DownlinkContext;
import cn.universal.core.downlink.converter.DownRequestConverter;
import cn.universal.core.message.UnifiedDownlinkCommand;
import cn.universal.dm.device.service.AbstratIoTService;
import cn.universal.persistence.base.BaseDownRequest;
import cn.universal.persistence.dto.IoTDeviceDTO;
import cn.universal.persistence.entity.IoTProduct;
import lombok.extern.slf4j.Slf4j;

/**
 * 涓嬭璇锋眰杞崲鍣ㄦ娊璞″熀绫? * 鎻愪緵閫氱敤鐨勮浆鎹㈤€昏緫锛屽噺灏戝悇鍗忚杞崲鍣ㄧ殑閲嶅浠ｇ爜
 *
 * <p>鏈被浣滀负鍙€夌殑杈呭姪鍩虹被锛屽崗璁浆鎹㈠櫒鍙互閫夋嫨锛? * <ul>
 *   <li>缁ф壙姝ょ被 - 浜彈閫氱敤閫昏緫澶嶇敤</li>
 *   <li>鐩存帴瀹炵幇{@link DownRequestConverter}鎺ュ彛 - 瀹屽叏鑷畾涔?/li>
 * </ul>
 *
 * <p>閫氱敤鍔熻兘锛? * <ul>
 *   <li>澶嶅埗閫氱敤瀛楁锛坧roductKey銆乨eviceId銆乧md绛夛級</li>
 *   <li>鍔犺浇浜у搧閰嶇疆锛圛oTProduct锛?/li>
 *   <li>鍔犺浇璁惧淇℃伅锛圛oTDeviceDTO锛?/li>
 *   <li>璁剧疆涓婁笅鏂囦俊鎭?/li>
 * </ul>
 *
 * <p>瀛愮被鍙渶瀹炵幇锛? * <ul>
 *   <li>{@link #createRequest()} - 鍒涘缓鍗忚鐗瑰畾鐨勮姹傚璞?/li>
 *   <li>{@link #supportedProtocol()} - 杩斿洖鏀寔鐨勫崗璁唬鐮?/li>
 *   <li>{@link #fillProtocolSpecificFields(BaseDownRequest, UnifiedDownlinkCommand, DownlinkContext)} - 濉厖鍗忚鐗瑰畾瀛楁锛堝彲閫夛級</li>
 * </ul>
 *
 * @param <T> 鍗忚鐗瑰畾鐨凞ownRequest绫诲瀷
 * @version 1.0
 * @since 2025/10/25
 */
@Slf4j
public abstract class AbstractDownRequestConverter<T extends BaseDownRequest>
    extends AbstratIoTService implements DownRequestConverter<T> {

  /**
   * 杞崲缁熶竴鍛戒护涓哄崗璁壒瀹氳姹?   *
   * <p>鎵ц娴佺▼锛?   * <ol>
   *   <li>鍒涘缓璇锋眰瀵硅薄</li>
   *   <li>澶嶅埗閫氱敤瀛楁</li>
   *   <li>鍔犺浇浜у搧閰嶇疆</li>
   *   <li>鍔犺浇璁惧淇℃伅</li>
   *   <li>濉厖鍗忚鐗瑰畾瀛楁</li>
   *   <li>璁剧疆涓婁笅鏂?/li>
   * </ol>
   *
   * @param command 缁熶竴涓嬭鍛戒护
   * @param context 涓嬭涓婁笅鏂?   * @return 鍗忚鐗瑰畾鐨勮姹傚璞?   */
  @Override
  public T convert(UnifiedDownlinkCommand command, DownlinkContext<?> context) {
    // 1. 鍒涘缓璇锋眰瀵硅薄
    T request = createRequest();

    // 2. 澶嶅埗閫氱敤瀛楁
    copyCommonFields(request, command);

    // 3. 鍔犺浇浜у搧閰嶇疆
    loadProduct(request, command, context);

    // 4. 鍔犺浇璁惧淇℃伅
    loadDevice(request, command, context);

    // 5. 濉厖鍗忚鐗瑰畾瀛楁
    fillProtocolSpecificFields(request, command, context);

    // 6. 璁剧疆涓婁笅鏂?    updateContext(request, command, context);

    return request;
  }

  /**
   * 鍒涘缓鍗忚鐗瑰畾鐨勮姹傚璞?   *
   * <p>瀛愮被蹇呴』瀹炵幇姝ゆ柟娉曪紝杩斿洖瀵瑰簲鍗忚鐨凴equest瀵硅薄
   *
   * @return 鍗忚鐗瑰畾鐨勮姹傚璞?   */
  protected abstract T createRequest();

  /**
   * 澶嶅埗閫氱敤瀛楁
   *
   * <p>灏哢nifiedDownlinkCommand涓殑閫氱敤瀛楁澶嶅埗鍒癇aseDownRequest
   *
   * @param request 鐩爣璇锋眰瀵硅薄
   * @param command 婧愬懡浠ゅ璞?   */
  protected void copyCommonFields(T request, UnifiedDownlinkCommand command) {
    // 浣跨敤BeanUtil澶嶅埗鍚屽悕瀛楁
    BeanUtil.copyProperties(command, request);

    // 璁剧疆data瀛楁锛堟墿灞曞弬鏁帮級
    if (command.getExtensions() != null && !command.getExtensions().isEmpty()) {
      request.setData(new cn.hutool.json.JSONObject(command.getExtensions()));
    }

    // 璁剧疆params瀛楁锛堝吋瀹规棫鏍煎紡锛?    if (command.getFunction() != null) {
      request.setParams(command.getFunction());
    }
  }

  /**
   * 鍔犺浇浜у搧閰嶇疆
   *
   * <p>浠庢暟鎹簱鍔犺浇浜у搧淇℃伅骞惰缃埌璇锋眰瀵硅薄涓?   *
   * @param request 璇锋眰瀵硅薄
   * @param command 鍛戒护瀵硅薄
   * @param context 涓婁笅鏂?   */
  protected void loadProduct(T request, UnifiedDownlinkCommand command, DownlinkContext<?> context) {
    String productKey = command.getProductKey();
    if (StrUtil.isNotBlank(productKey)) {
      try {
        IoTProduct product = getProduct(productKey);
        request.setIoTProduct(product);
        context.setAttribute("product", product);
      } catch (Exception e) {
        log.warn("鍔犺浇浜у搧閰嶇疆澶辫触: productKey={}, error={}", productKey, e.getMessage());
      }
    }
  }

  /**
   * 鍔犺浇璁惧淇℃伅
   *
   * <p>浠庢暟鎹簱鍔犺浇璁惧淇℃伅骞惰缃埌璇锋眰瀵硅薄涓?   *
   * @param request 璇锋眰瀵硅薄
   * @param command 鍛戒护瀵硅薄
   * @param context 涓婁笅鏂?   */
  protected void loadDevice(T request, UnifiedDownlinkCommand command, DownlinkContext<?> context) {
    String productKey = command.getProductKey();
    String deviceId = command.getDeviceId();

    if (StrUtil.isNotBlank(productKey) && StrUtil.isNotBlank(deviceId)) {
      try {
        cn.universal.persistence.query.IoTDeviceQuery query = 
            new cn.universal.persistence.query.IoTDeviceQuery();
        query.setProductKey(productKey);
        query.setDeviceId(deviceId);
        IoTDeviceDTO device = getIoTDeviceDTO(query);
        if (device != null) {
          request.setIoTDeviceDTO(device);
          context.setAttribute("device", device);
        }
      } catch (Exception e) {
        log.debug("鍔犺浇璁惧淇℃伅澶辫触(鍙兘鏄柊澧炶澶囧満鏅?: pk={}, deviceId={}", productKey, deviceId);
      }
    }
  }

  /**
   * 濉厖鍗忚鐗瑰畾瀛楁
   *
   * <p>瀛愮被鍙互閲嶅啓姝ゆ柟娉曪紝娣诲姞鍗忚鐗瑰畾鐨勮浆鎹㈤€昏緫
   * <p>榛樿瀹炵幇涓虹┖锛屼笉鍋氫换浣曞鐞?   *
   * @param request 璇锋眰瀵硅薄
   * @param command 鍛戒护瀵硅薄
   * @param context 涓婁笅鏂?   */
  protected void fillProtocolSpecificFields(
      T request, UnifiedDownlinkCommand command, DownlinkContext<?> context) {
    // 榛樿涓嶅仛浠讳綍澶勭悊锛屽瓙绫诲彲浠ラ噸鍐?  }

  /**
   * 鏇存柊涓婁笅鏂囦俊鎭?   *
   * <p>灏嗚浆鎹㈣繃绋嬩腑鐨勫叧閿俊鎭褰曞埌涓婁笅鏂囦腑
   *
   * @param request 璇锋眰瀵硅薄
   * @param command 鍛戒护瀵硅薄
   * @param context 涓婁笅鏂?   */
  protected void updateContext(T request, UnifiedDownlinkCommand command, DownlinkContext<?> context) {
    context.setAttribute("requestType", request.getClass().getSimpleName());
    context.setAttribute("protocol", supportedProtocol());
  }

  /**
   * 杞崲鍓嶇殑棰勫鐞?   *
   * <p>榛樿瀹炵幇锛氶獙璇佸繀濉弬鏁?   *
   * @param command 缁熶竴涓嬭鍛戒护
   * @param context 涓嬭涓婁笅鏂?   */
  @Override
  public void preConvert(UnifiedDownlinkCommand command, DownlinkContext<?> context) {
    // 楠岃瘉蹇呭～鍙傛暟
    command.validate();

    log.debug("寮€濮嬭浆鎹㈠懡浠? protocol={}, cmd={}, productKey={}, deviceId={}",
        supportedProtocol(),
        command.getCmd(),
        command.getProductKey(),
        command.getDeviceId());
  }

  /**
   * 杞崲鍚庣殑鍚庡鐞?   *
   * <p>榛樿瀹炵幇锛氳褰曟棩蹇?   *
   * @param command 缁熶竴涓嬭鍛戒护
   * @param request 杞崲鍚庣殑璇锋眰瀵硅薄
   * @param context 涓嬭涓婁笅鏂?   */
  @Override
  public void postConvert(UnifiedDownlinkCommand command, T request, DownlinkContext<?> context) {
    log.debug("鍛戒护杞崲瀹屾垚: protocol={}, requestType={}",
        supportedProtocol(),
        request.getClass().getSimpleName());
  }
}

