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

package cn.universal.core.protocol;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeansException;
import org.springframework.context.ApplicationContext;
import org.springframework.context.ApplicationContextAware;
import org.springframework.stereotype.Component;

/**
 * 鍗忚妯″潡娉ㄥ唽鍣? *
 * <p>缁熶竴绠＄悊鎵€鏈夊崗璁ā鍧楃殑鍏冩暟鎹俊鎭拰鐘舵€? *
 * @author gitee.com/LiexIoT
 * @version 1.0
 * @since 2025/1/2
 */
@Component
@Slf4j
public class ProtocolModuleRegistry implements ApplicationContextAware {

  private static final Map<String, ProtocolModuleInfo> moduleInfoMap = new HashMap<>();

  @Override
  public void setApplicationContext(ApplicationContext applicationContext) throws BeansException {
    // 鎵弿鎵€鏈夊疄鐜颁簡 ProtocolModuleInfo 鎺ュ彛鐨凚ean
    Map<String, ProtocolModuleInfo> moduleInfoBeans =
        applicationContext.getBeansOfType(ProtocolModuleInfo.class);

    moduleInfoBeans.forEach(
        (beanName, moduleInfo) -> {
          String code = moduleInfo.getCode();
          moduleInfoMap.put(code, moduleInfo);
          log.info("[鍗忚妯″潡娉ㄥ唽] 娉ㄥ唽鍗忚妯″潡: {} -> {}", code, moduleInfo.getName());
        });

    log.info("[鍗忚妯″潡娉ㄥ唽] 瀹屾垚鍗忚妯″潡娉ㄥ唽锛屽叡娉ㄥ唽 {} 涓ā鍧? {}", moduleInfoMap.size(), moduleInfoMap.keySet());
  }

  /**
   * 鑾峰彇鍗忚妯″潡淇℃伅
   *
   * @param code 鍗忚浠ｇ爜
   * @return 鍗忚妯″潡淇℃伅锛屽鏋滀笉瀛樺湪杩斿洖null
   */
  public static ProtocolModuleInfo getModuleInfo(String code) {
    return moduleInfoMap.get(code);
  }

  /**
   * 鑾峰彇鎵€鏈夊凡娉ㄥ唽鐨勫崗璁ā鍧椾俊鎭?   *
   * @return 鍗忚妯″潡淇℃伅鏄犲皠
   */
  public static Map<String, ProtocolModuleInfo> getAllModuleInfo() {
    return new HashMap<>(moduleInfoMap);
  }

  /**
   * 鑾峰彇鎵€鏈夊凡娉ㄥ唽鐨勫崗璁唬鐮?   *
   * @return 鍗忚浠ｇ爜闆嗗悎
   */
  public static Set<String> getAllProtocolCodes() {
    return moduleInfoMap.keySet();
  }

  /**
   * 鑾峰彇鏍稿績鍗忚妯″潡
   *
   * @return 鏍稿績鍗忚妯″潡鍒楄〃
   */
  public static List<ProtocolModuleInfo> getCoreModules() {
    return moduleInfoMap.values().stream()
        .filter(ProtocolModuleInfo::isCore)
        .collect(Collectors.toList());
  }

  /**
   * 鑾峰彇鍙€夊崗璁ā鍧?   *
   * @return 鍙€夊崗璁ā鍧楀垪琛?   */
  public static List<ProtocolModuleInfo> getOptionalModules() {
    return moduleInfoMap.values().stream()
        .filter(info -> !info.isCore())
        .collect(Collectors.toList());
  }

  /**
   * 鎸夊垎绫昏幏鍙栧崗璁ā鍧?   *
   * @param category 鍗忚鍒嗙被
   * @return 鎸囧畾鍒嗙被鐨勫崗璁ā鍧楀垪琛?   */
  public static List<ProtocolModuleInfo> getModulesByCategory(
      ProtocolModuleInfo.ProtocolCategory category) {
    return moduleInfoMap.values().stream()
        .filter(info -> info.getCategory() == category)
        .collect(Collectors.toList());
  }

  /**
   * 妫€鏌ュ崗璁ā鍧楁槸鍚﹀凡娉ㄥ唽
   *
   * @param code 鍗忚浠ｇ爜
   * @return true-宸叉敞鍐岋紝false-鏈敞鍐?   */
  public static boolean isRegistered(String code) {
    return moduleInfoMap.containsKey(code);
  }
}

