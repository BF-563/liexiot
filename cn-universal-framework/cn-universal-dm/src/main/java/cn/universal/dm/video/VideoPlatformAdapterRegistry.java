/*
 *
 * Copyright (c) 2025, LiexIoT. All Rights Reserved.
 *
 * @Description: 瑙嗛骞冲彴閫傞厤鍣ㄦ敞鍐屼腑蹇? * @Author: gitee.com/LiexIoT
 *
 */
package cn.universal.dm.video;

import cn.universal.common.exception.BaseException;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * 閫傞厤鍣ㄦ敞鍐屼腑蹇冿紝鑷姩鍙戠幇骞剁鐞嗘墍鏈夎棰戝钩鍙伴€傞厤鍣? */
@Slf4j
@Component
public class VideoPlatformAdapterRegistry {

  private final Map<String, VideoPlatformAdapter> adapterMap = new ConcurrentHashMap<>();

  @Autowired
  public VideoPlatformAdapterRegistry(List<VideoPlatformAdapter> adapters) {
    for (VideoPlatformAdapter adapter : adapters) {
      String platformType = adapter.getSupportedPlatformType();
      adapterMap.put(platformType, adapter);
      log.info("娉ㄥ唽瑙嗛骞冲彴閫傞厤鍣細{} -> {}", platformType, adapter.getClass().getSimpleName());
    }
  }

  /**
   * 鏍规嵁骞冲彴绫诲瀷鑾峰彇閫傞厤鍣?   */
  public VideoPlatformAdapter getAdapter(String platformType) {
    VideoPlatformAdapter adapter = adapterMap.get(platformType);
    if (adapter == null) {
      throw new BaseException("涓嶆敮鎸佺殑瑙嗛骞冲彴绫诲瀷锛? + platformType);
    }
    return adapter;
  }

  /**
   * 妫€鏌ユ槸鍚︽敮鎸佹寚瀹氬钩鍙扮被鍨?   */
  public boolean isSupported(String platformType) {
    return adapterMap.containsKey(platformType);
  }
}

