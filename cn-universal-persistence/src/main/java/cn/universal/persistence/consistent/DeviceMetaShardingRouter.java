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

package cn.universal.persistence.consistent;

import cn.hutool.core.util.ObjectUtil;
import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;
import jakarta.annotation.PostConstruct;
import java.util.SortedMap;
import java.util.TreeMap;
import java.util.concurrent.TimeUnit;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/** 鏍规嵁璁惧iotId鐨刪ash鍊煎垎琛?@Author gitee.com/LiexIoT */
@Component
public class DeviceMetaShardingRouter implements ITableShardingStrategy {

  private static Integer maxTableShard;
  private static Integer virtualNode;

  /** 鏃ュ織鍒嗚〃鏄惁寮€鍚?*/
  @Value("${shard.logMeta.enable}")
  private Boolean enable;

  /** 鏃ュ織鍒嗚〃鏁伴噺 */
  @Value("${shard.logMeta.table.number}")
  public void setMaxTableShard(Integer maxTableShard) {
    DeviceMetaShardingRouter.maxTableShard = maxTableShard;
  }

  /** 姣忎釜瀹為檯鑺傜偣瀵瑰簲鑺傜偣鏁伴噺 */
  @Value("${shard.logMeta.virtual.number}")
  public void setVirtualNode(Integer virtualNode) {
    DeviceMetaShardingRouter.virtualNode = virtualNode;
  }

  /** key琛ㄧず鏃ュ織琛ㄥ簭鍙风殑hash鍊硷紝value琛ㄧず鏃ュ織琛ㄥ簭鍙?*/
  private static SortedMap<Integer, Integer> sortedMap = new TreeMap<>();

  private static Cache<String, Integer> tableNoMap =
      Caffeine.newBuilder().expireAfterWrite(5, TimeUnit.MINUTES).maximumSize(2048).build();

  //  static {
  //    for (int i = 0; i < maxTableShard; i++) {
  //      for (int j = 0; j <= virtualNode; j++) {
  //        int hash = getHash("ww048gf52544ea28frece10a1a#" + i + "_" + j);
  //        sortedMap.put(hash, i);
  //      }
  //    }
  //  }
  @PostConstruct
  private void initMap() {
    for (int i = 0; i < maxTableShard; i++) {
      for (int j = 0; j <= virtualNode; j++) {
        int hash = getHash("ww048gf52544ea28frece10a1a#" + i + "_" + j);
        sortedMap.put(hash, i);
      }
    }
  }

  @Override
  public String generateTableName(String tableNamePrefix, Object value) {
    if (!enable) {
      return tableNamePrefix;
    }
    verificationTableNamePrefix(tableNamePrefix);
    if (ObjectUtil.isEmpty(value)) {
      throw new RuntimeException("鏃ュ織浜嬩欢琛ㄥ垎琛ㄥ紓甯革紝璁惧iotId涓虹┖");
    }
    String iotId = value.toString();
    // 鑾峰彇鍒嗚〃搴忓彿
    Integer tableNo = tableNoMap.getIfPresent(iotId);
    if (tableNo == null) {
      tableNo = convertToHash(iotId);
    }
    return tableNamePrefix + "_" + tableNo;
  }

  /** 鏍规嵁璁惧iotId杞崲hash鑾峰彇鍒嗚〃搴忓彿 */
  private int convertToHash(String iotId) {
    int hash = getHash(iotId);
    SortedMap<Integer, Integer> subMap = sortedMap.tailMap(hash);
    if (subMap.isEmpty()) {
      // 濡傛灉娌℃湁姣旇key鐨刪ash鍊煎ぇ鐨勶紝鍒欎粠绗竴涓猲ode寮€濮?      Integer i = sortedMap.firstKey();
      // 杩斿洖瀵瑰簲鐨勬棩蹇楄〃搴忓彿
      Integer tableNo = sortedMap.get(i);
      tableNoMap.put(iotId, tableNo);
      return tableNo;
    } else {
      // 绗竴涓狵ey灏辨槸椤烘椂閽堣繃鍘荤node鏈€杩戠殑閭ｄ釜缁撶偣
      Integer i = subMap.firstKey();
      // 杩斿洖瀵瑰簲鐨勬棩蹇楄〃搴忓彿
      Integer tableNo = subMap.get(i);
      tableNoMap.put(iotId, tableNo);
      return tableNo;
    }
    //    int hash = mod(getHash(iotId), HASH_RING);
    //    hash = hash % MAX_TABLE_SHARD;

    //    return hash;
  }

  /** 璁＄畻Hash鍊? 浣跨敤FNV1_32_HASH绠楁硶 */
  public static int getHash(String str) {
    final int p = 16777619;
    int hash = (int) 2166136261L;
    for (int i = 0; i < str.length(); i++) {
      hash = (hash ^ str.charAt(i)) * p;
    }
    hash += hash << 13;
    hash ^= hash >> 7;
    hash += hash << 3;
    hash ^= hash >> 17;
    hash += hash << 5;

    if (hash < 0) {
      hash = Math.abs(hash);
    }
    return hash;
  }
}

