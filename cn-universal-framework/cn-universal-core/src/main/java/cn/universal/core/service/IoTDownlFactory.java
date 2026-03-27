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

package cn.universal.core.service;

import cn.universal.common.constant.IoTConstant;
import cn.universal.common.domain.R;
import cn.universal.common.exception.IoTException;
import cn.universal.core.message.UnifiedDownlinkCommand;
import cn.universal.core.protocol.ProtocolModuleInfo;
import cn.universal.core.protocol.ProtocolModuleRegistry;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeansException;
import org.springframework.context.ApplicationContext;
import org.springframework.context.ApplicationContextAware;
import org.springframework.stereotype.Component;

/**
 * 澶氬疄鐜拌矾鐢? *
 * @author gitee.com/LiexIoT
 * @version 1.0
 * @since 2025/8/12 19:11
 */
@Component
@Slf4j
public class IoTDownlFactory implements ApplicationContextAware {

  private static Map<String, IDown> iDownMap = new HashMap<>();
  private static Map<String, IUP> iupMap = new HashMap<>();

  @Override
  public void setApplicationContext(ApplicationContext applicationContext) throws BeansException {
    // 澶勭悊涓嬭
    Map<String, IDown> downMap = applicationContext.getBeansOfType(IDown.class);
    downMap.forEach((key, value) -> iDownMap.put(value.code(), value));
    log.info("[CORE][鏈嶅姟宸ュ巶] 鍒濆鍖朓Down鏈嶅姟: {}", iDownMap.keySet());
    // 澶勭悊涓婅
    Map<String, IUP> upMap = applicationContext.getBeansOfType(IUP.class);
    upMap.forEach((key, value) -> iupMap.put(value.name(), value));
    log.info("[CORE][鏈嶅姟宸ュ巶] 鍒濆鍖朓UP鏈嶅姟: {}", iupMap.keySet());
  }

  public static <T extends IDown> T getIDown(String code) {
    //    T service = (T) iDownMap.get(code);
    //    if (service == null) {
    //      log.warn("[CORE][鏈嶅姟宸ュ巶] 鏈壘鍒颁笅琛屾湇鍔? {}, 鍙敤鏈嶅姟: {}", code, iDownMap.keySet());
    //    }
    //    return service;
    return getIDownOrThrow(code);
  }

  public static <T extends IUP> T getIUP(String code) {
    T service = (T) iupMap.get(code);
    if (service == null) {
      log.warn("[CORE][鏈嶅姟宸ュ巶] 鏈壘鍒颁笂琛屾湇鍔? {}, 鍙敤鏈嶅姟: {}", code, iupMap.keySet());
    }
    return service;
  }

  /** 鑾峰彇涓嬭鏈嶅姟锛屽鏋滀笉瀛樺湪鍒欐姏鍑築izException */
  public static <T extends IDown> T getIDownOrThrow(String code) {
    T service = (T) iDownMap.get(code);
    if (service == null) {
      log.error("[CORE][鏈嶅姟宸ュ巶] 鏈壘鍒颁笅琛屾湇鍔? {}, 鍙敤鏈嶅姟: {}", code, iDownMap.keySet());
      throw new IoTException(String.format("鍗忚妯″潡 [%s] 鏈惎鐢ㄦ垨涓嶅彲鐢紝鍙敤鍗忚: %s", code, iDownMap.keySet()));
    }
    return service;
  }

  /** 鑾峰彇涓婅鏈嶅姟锛屽鏋滀笉瀛樺湪鍒欐姏鍑築izException */
  public static <T extends IUP> T getIUPOrThrow(String code) {
    T service = (T) iupMap.get(code);
    if (service == null) {
      log.error("[CORE][鏈嶅姟宸ュ巶] 鏈壘鍒颁笂琛屾湇鍔? {}, 鍙敤鏈嶅姟: {}", code, iupMap.keySet());
      throw new IoTException(String.format("鍗忚妯″潡 [%s] 鏈惎鐢ㄦ垨涓嶅彲鐢紝鍙敤鍗忚: %s", code, iupMap.keySet()));
    }
    return service;
  }

  /** 鑾峰彇宸插惎鐢ㄧ殑涓嬭鏈嶅姟鍒楄〃 */
  public static Set<String> getEnabledDownServices() {
    return iDownMap.keySet();
  }

  /** 鑾峰彇宸插惎鐢ㄧ殑涓婅鏈嶅姟鍒楄〃 */
  public static Set<String> getEnabledUpServices() {
    return iupMap.keySet();
  }

  /** 妫€鏌ユ湇鍔℃槸鍚﹀彲鐢?*/
  public static boolean isServiceAvailable(String code) {
    return iDownMap.containsKey(code) || iupMap.containsKey(code);
  }

  /** 瀹夊叏璋冪敤涓嬭鏈嶅姟锛屾崟鑾峰紓甯稿苟杩斿洖閿欒鍝嶅簲 */
  public static R safeInvokeDown(String code, String operation, String msg) {
    IDown service = getIDownOrThrow(code); // 浣跨敤鎶涘嚭寮傚父鐨勭増鏈?    try {
      switch (operation) {
        case "down":
          // 灏哠tring杞崲涓篣nifiedDownlinkCommand
          UnifiedDownlinkCommand command = UnifiedDownlinkCommand.fromString(msg);
          return service.doAction(command);
        case IoTConstant.DOWN_TO_THIRD_PLATFORM:
          return service.downToThirdPlatform(msg);
        default:
          return R.error("涓嶆敮鎸佺殑鎿嶄綔: " + operation);
      }
    } catch (IoTException e) {
      // 涓氬姟寮傚父鐩存帴杩斿洖閿欒淇℃伅
      return R.error(e.getMessage());
    } catch (Exception e) {
      log.error(
          "[CORE][鏈嶅姟宸ュ巶] 璋冪敤涓嬭鏈嶅姟寮傚父: code={}, operation={}, error={}",
          code,
          operation,
          e.getMessage());
      return R.error("鏈嶅姟璋冪敤寮傚父: " + e.getMessage());
    }
  }

  /**
   * 鑾峰彇鍗忚妯″潡璇︾粏淇℃伅
   *
   * @param code 鍗忚浠ｇ爜
   * @return 鍗忚妯″潡璇︾粏淇℃伅锛屽寘鍚厓鏁版嵁鍜岃繍琛岀姸鎬?   */
  public static Map<String, Object> getProtocolModuleDetail(String code) {
    Map<String, Object> detail = new HashMap<>();

    // 鑾峰彇鍗忚鍏冩暟鎹?    ProtocolModuleInfo moduleInfo = ProtocolModuleRegistry.getModuleInfo(code);
    if (moduleInfo != null) {
      detail.put("code", moduleInfo.getCode());
      detail.put("name", moduleInfo.getName());
      detail.put("description", moduleInfo.getDescription());
      detail.put("version", moduleInfo.getVersion());
      detail.put("vendor", moduleInfo.getVendor());
      detail.put("isCore", moduleInfo.isCore());
      detail.put("category", moduleInfo.getCategory().name());
      detail.put("categoryDescription", moduleInfo.getCategory().getDescription());
    } else {
      // 濡傛灉娌℃湁娉ㄥ唽鍏冩暟鎹紝浣跨敤榛樿淇℃伅
      detail.put("code", code);
      detail.put("name", code.toUpperCase());
      detail.put("description", "鏈煡鍗忚");
      detail.put("version", "unknown");
      detail.put("vendor", "unknown");
      detail.put("isCore", false);
      detail.put("category", "UNKNOWN");
      detail.put("categoryDescription", "鏈煡");
    }

    // 鑾峰彇杩愯鐘舵€?    boolean downAvailable = iDownMap.containsKey(code);
    boolean upAvailable = iupMap.containsKey(code);
    boolean available = downAvailable || upAvailable;

    detail.put("available", available);
    detail.put("downAvailable", downAvailable);
    detail.put("upAvailable", upAvailable);
    detail.put("status", available ? "宸插惎鐢? : "鏈惎鐢?);

    return detail;
  }

  /**
   * 鑾峰彇鎵€鏈夊崗璁ā鍧楃殑璇︾粏淇℃伅
   *
   * @return 鎵€鏈夊崗璁ā鍧楃殑璇︾粏淇℃伅鏄犲皠
   */
  public static Map<String, Map<String, Object>> getAllProtocolModuleDetails() {
    Map<String, Map<String, Object>> allDetails = new HashMap<>();

    // 鑾峰彇鎵€鏈夊凡娉ㄥ唽鐨勫崗璁唬鐮?    Set<String> allCodes = ProtocolModuleRegistry.getAllProtocolCodes();

    // 娣诲姞杩愯鏃跺彂鐜扮殑鍗忚锛堝彲鑳芥病鏈夋敞鍐屽厓鏁版嵁锛?    allCodes.addAll(iDownMap.keySet());
    allCodes.addAll(iupMap.keySet());

    for (String code : allCodes) {
      allDetails.put(code, getProtocolModuleDetail(code));
    }

    return allDetails;
  }
}

