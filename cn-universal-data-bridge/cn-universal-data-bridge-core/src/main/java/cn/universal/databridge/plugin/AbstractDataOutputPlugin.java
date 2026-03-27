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

package cn.universal.databridge.plugin;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONObject;
import cn.universal.databridge.entity.DataBridgeConfig;
import cn.universal.databridge.entity.ResourceConnection;
import cn.universal.persistence.base.BaseUPRequest;
import java.util.List;
import java.util.Map;
import lombok.extern.slf4j.Slf4j;

/**
 * 鏁版嵁杈撳嚭鎻掍欢鎶借薄鍩虹被 鎻愪緵杈撳嚭鏂瑰悜鐨勫叕鍏卞疄鐜? *
 * @version 2.0 @Author gitee.com/LiexIoT
 * @since 2025/1/15
 */
@Slf4j
public abstract class AbstractDataOutputPlugin extends AbstractDataBridgePlugin
    implements DataOutputPlugin {
  // 鍗犱綅绗﹀墠缂€锛堝弻澶ф嫭鍙烽伩鍏嶅啿绐侊級
  public static final String LEFT_PLACEHOLDER_PREFIX = "{{";
  // 鍗犱綅绗﹀悗缂€
  public static final String RIGHT_PLACEHOLDER_SUFFIX = "}}";

  @Override
  public void batchProcessOutput(
      List<BaseUPRequest> requests, DataBridgeConfig config, ResourceConnection connection) {
    if (CollectionUtil.isEmpty(requests)) {
      return;
    }

    try {
      // 1. 瑙ｆ瀽閰嶇疆
      JSONObject configJson = parseConfig(config);

      // 2. 杩囨护鏁版嵁
      List<BaseUPRequest> filteredRequests = filterRequests(requests, configJson);
      if (CollectionUtil.isEmpty(filteredRequests)) {
        log.debug("鎵€鏈夋暟鎹兘琚繃婊わ紝璺宠繃澶勭悊");
        return;
      }

      // 3. 妫€鏌ユ槸鍚︽湁Magic鑴氭湰
      if (StrUtil.isNotBlank(config.getMagicScript())) {
        // 浣跨敤Magic鑴氭湰澶勭悊
        processWithMagicScript(filteredRequests, config, connection);
      } else {
        // 浣跨敤榛樿妯℃澘澶勭悊
        processWithDefaultTemplate(filteredRequests, config, connection, configJson);
      }

      log.info("鏁版嵁杈撳嚭澶勭悊瀹屾垚锛屽鐞嗘暟閲? {}/{}", filteredRequests.size(), requests.size());

    } catch (Exception e) {
      log.error("鏁版嵁杈撳嚭澶勭悊澶辫触: {}", e.getMessage(), e);
      throw new RuntimeException("鏁版嵁杈撳嚭澶勭悊澶辫触: " + e.getMessage(), e);
    }
  }

  /** 浣跨敤Magic鑴氭湰澶勭悊鏁版嵁 - 瀛愮被鍙噸鍐?*/
  protected void processWithMagicScript(
      List<BaseUPRequest> requests, DataBridgeConfig config, ResourceConnection connection) {
    for (BaseUPRequest request : requests) {
      try {
        // 鎵цMagic鑴氭湰 - 杈撳嚭鏂瑰悜 (IoT -> 澶栭儴绯荤粺)
        Object processedData =
            executeIotToYourScript(config.getMagicScript(), request, config, connection);

        // 澶勭悊Magic鑴氭湰杩斿洖鐨勬暟鎹?        processProcessedData(processedData, request, config, connection);

      } catch (Exception e) {
        String deviceKey =
            request.getIoTDeviceDTO() != null ? request.getIoTDeviceDTO().getDeviceId() : null;
        log.error("Magic鑴氭湰澶勭悊澶辫触锛岃澶? {}, 閿欒: {}", deviceKey, e.getMessage(), e);
      }
    }
  }

  /** 浣跨敤榛樿妯℃澘澶勭悊鏁版嵁 - 瀛愮被鍙噸鍐?*/
  protected void processWithDefaultTemplate(
      List<BaseUPRequest> requests,
      DataBridgeConfig config,
      ResourceConnection connection,
      JSONObject configJson) {
    for (BaseUPRequest request : requests) {
      try {
        // 鏋勫缓妯℃澘鍙橀噺
        Map<String, Object> variables = buildTemplateVariables(request, configJson);

        // 澶勭悊妯℃澘
        String template = config.getTemplate();
        String processedTemplate = processTemplate(template, variables);

        // 澶勭悊妯℃澘缁撴灉
        processTemplateResult(processedTemplate, request, config, connection);

      } catch (Exception e) {
        String deviceKey =
            request.getIoTDeviceDTO() != null ? request.getIoTDeviceDTO().getDeviceId() : null;
        log.error("榛樿妯℃澘澶勭悊澶辫触锛岃澶? {}, 閿欒: {}", deviceKey, e.getMessage(), e);
      }
    }
  }

  /** 澶勭悊Magic鑴氭湰杩斿洖鐨勬暟鎹?- 瀛愮被蹇呴』瀹炵幇 */
  protected abstract void processProcessedData(
      Object processedData,
      BaseUPRequest request,
      DataBridgeConfig config,
      ResourceConnection connection);

  /** 澶勭悊妯℃澘缁撴灉 - 瀛愮被蹇呴』瀹炵幇 */
  protected abstract void processTemplateResult(
      String templateResult,
      BaseUPRequest request,
      DataBridgeConfig config,
      ResourceConnection connection);
}

