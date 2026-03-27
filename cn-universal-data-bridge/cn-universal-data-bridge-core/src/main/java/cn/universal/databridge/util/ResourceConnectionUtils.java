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

package cn.universal.databridge.util;

import cn.universal.databridge.entity.ResourceConnection;
import lombok.extern.slf4j.Slf4j;

/**
 * 璧勬簮杩炴帴宸ュ叿绫?鎻愪緵璧勬簮杩炴帴鐩稿叧鐨勫伐鍏锋柟娉? *
 * @version 2.0 @Author gitee.com/LiexIoT
 * @since 2025/1/15
 */
@Slf4j
public class ResourceConnectionUtils {

  /** 璧勬簮绫诲瀷鍒版彃浠剁被鍨嬬殑榛樿鏄犲皠 */
  private static final java.util.Map<ResourceConnection.ResourceType, String>
      DEFAULT_RESOURCE_PLUGIN_MAPPING =
          java.util.Map.of(
              ResourceConnection.ResourceType.MYSQL, "JDBC",
              ResourceConnection.ResourceType.KAFKA, "KAFKA",
              ResourceConnection.ResourceType.MQTT, "MQTT",
              ResourceConnection.ResourceType.HTTP, "HTTP",
              ResourceConnection.ResourceType.IOTDB, "IOTDB",
              ResourceConnection.ResourceType.INFLUXDB, "INFLUXDB",
              ResourceConnection.ResourceType.ELASTICSEARCH, "ELASTICSEARCH",
              ResourceConnection.ResourceType.REDIS, "REDIS");

  /** 涓鸿祫婧愯繛鎺ヨ缃粯璁ょ殑鎻掍欢绫诲瀷锛堝鏋滄湭璁剧疆锛?*/
  public static void setDefaultPluginTypeIfMissing(ResourceConnection connection) {
    if (connection.getPluginType() == null || connection.getPluginType().trim().isEmpty()) {
      String defaultPluginType = DEFAULT_RESOURCE_PLUGIN_MAPPING.get(connection.getType());
      if (defaultPluginType != null) {
        connection.setPluginType(defaultPluginType);
        log.info("涓鸿祫婧愯繛鎺?{} 璁剧疆榛樿鎻掍欢绫诲瀷: {}", connection.getName(), defaultPluginType);
      } else {
        log.warn("璧勬簮绫诲瀷 {} 娌℃湁榛樿鐨勬彃浠剁被鍨?, connection.getType());
      }
    }
  }

  /** 鏍规嵁璧勬簮绫诲瀷鑾峰彇榛樿鐨勬彃浠剁被鍨?*/
  public static String getDefaultPluginType(ResourceConnection.ResourceType resourceType) {
    return DEFAULT_RESOURCE_PLUGIN_MAPPING.get(resourceType);
  }
}

