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

package cn.universal.dm.device.service.log;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.util.CharsetUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import cn.universal.common.constant.IoTConstant.MessageType;
import cn.universal.core.metadata.AbstractPropertyMetadata;
import cn.universal.dm.device.entity.IoTDevicePropertiesBO;
import cn.universal.dm.device.service.impl.IoTDeviceService;
import cn.universal.dm.device.service.impl.IoTProductDeviceService;
import cn.universal.persistence.base.BaseUPRequest;
import cn.universal.persistence.dto.IoTDeviceDTO;
import cn.universal.persistence.dto.LogStorePolicyDTO;
import cn.universal.persistence.entity.IoTDeviceEvents;
import cn.universal.persistence.entity.IoTDeviceLog;
import cn.universal.persistence.entity.IoTProduct;
import cn.universal.persistence.entity.vo.IoTDeviceLogMetadataVO;
import cn.universal.persistence.entity.vo.IoTDeviceLogVO;
import cn.universal.persistence.query.LogQuery;
import cn.universal.persistence.query.PageBean;
import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import jakarta.annotation.Resource;
import java.util.ArrayList;
import java.util.List;
import lombok.extern.slf4j.Slf4j;
import org.apache.iotdb.rpc.IoTDBConnectionException;
import org.apache.iotdb.rpc.StatementExecutionException;
import org.apache.iotdb.session.Session;
import org.apache.iotdb.tsfile.read.common.Field;
import org.apache.iotdb.tsfile.read.common.RowRecord;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

/**
 * IoTDB 瀛樺偍鏃ュ織
 *
 * <p>閫氳繃閰嶇疆鏂囦欢鍔ㄦ€佸姞杞? * 
 * <p><b>閲嶈繛鏈哄埗璇存槑锛?/b>
 * IoTDB Session 瀹㈡埛绔病鏈夊唴缃嚜鍔ㄩ噸杩炴満鍒讹紙瀹樻柟鏂囨。鏄庣‘璇存槑锛夛紝
 * 鍥犳鏈被瀹炵幇浜嗙粺涓€鐨勯噸杩炵鐞嗘満鍒讹紝绗﹀悎瀹樻柟鎺ㄨ崘鐨勬渶浣冲疄璺点€? * 鎵€鏈変笟鍔′唬鐮侀€氳繃 getSession() 鏂规硶鑾峰彇 session锛屾棤闇€鍏冲績閲嶈繛缁嗚妭銆? *
 * @author gitee.com/LiexIoT
 * @version 1.0
 * @since 2025/1/15 16:10
 */
@Component
@Slf4j
@ConditionalOnProperty(prefix = "iotdb", name = "enable", havingValue = "true")
public class IoTDBIoTDeviceLogService extends AbstractIoTDeviceLogService {

  private String storePolicy = "iotdb";

  @Value("${iotdb.host:127.0.0.1}")
  private String host;

  @Value("${iotdb.port:6667}")
  private Integer port;

  @Value("${iotdb.username:root}")
  private String username;

  @Value("${iotdb.password:root}")
  private String password;

  @Value("${iotdb.storage.group:root.device}")
  private String storageGroup;

  @Resource private IoTDeviceService iotDeviceService;

  @Resource private IoTProductDeviceService iotProductDeviceService;

  private volatile Session session;

  private final Object sessionLock = new Object();
  @Value("${iotdb.reconnect.maxRetries:3}")
  private int maxRetries;
  @Value("${iotdb.reconnect.backoffMillis:}")
  private String backoffConfig;
  private long[] backoffMillis = new long[]{200, 500, 1000};
  
  // 閲嶈繛鍐峰嵈鏃堕棿锛堟绉掞級锛岄槻姝㈤绻侀噸杩?  @Value("${iotdb.reconnect.cooldownMillis:5000}")
  private long reconnectCooldownMillis;
  
  // 鏈€鍚庝竴娆￠噸杩炲皾璇曟椂闂?  private volatile long lastReconnectAttemptTime = 0;
  
  // 閲嶈繛鐘舵€侊細false=鏈噸杩炰腑, true=閲嶈繛涓?  private volatile boolean reconnecting = false;

  @Value("${iotdb.alert.enabled:false}")
  private boolean alertEnabled;
  @Value("${iotdb.alert.templateId:0}")
  private Long alertTemplateId;
  @Value("${iotdb.alert.receivers:}")
  private String alertReceivers;

  @PostConstruct
  public void init() {
    try {
      createAndOpenSession();
      log.info("鍒濆鍖朓oTDB杩炴帴鎴愬姛锛宧ost={}, port={}", host, port);
    } catch (Exception e) {
      log.error("鍒濆鍖朓oTDB杩炴帴澶辫触锛宧ost={}, port={}", host, port, e);
      // 鍒濆鍖栧け璐ユ椂纭繚 session 涓?null
      session = null;
    }
  }

  /**
   * 鍒涘缓骞舵墦寮€ IoTDB Session
   * 娉ㄦ剰锛氭鏂规硶浼氭姏鍑哄紓甯革紝璋冪敤鏂归渶瑕佸鐞?   */
  private void createAndOpenSession() throws Exception {
    Session newSession = null;
    try {
      // 1. 鍒涘缓鏂?Session
      newSession = new Session.Builder()
          .host(host)
          .port(port)
          .username(username)
          .password(password)
          .build();
      
      // 2. 鎵撳紑杩炴帴锛堣繖涓€姝ヤ細鍒濆鍖栧唴閮ㄧ殑 deviceIdToEndpoint 绛?Map锛?      newSession.open();

      // 3. 鍒涘缓瀛樺偍缁?      try {
        newSession.setStorageGroup(storageGroup);
        log.info("鍒涘缓瀛樺偍缁勬垚鍔? {}", storageGroup);
      } catch (Exception e) {
        // 瀛樺偍缁勫彲鑳藉凡瀛樺湪锛屽拷鐣ラ敊璇?        log.debug("瀛樺偍缁勫彲鑳藉凡瀛樺湪: {}", storageGroup);
      }

      // 4. 鍒涘缓鏃堕棿搴忓垪锛堢被浼糓ySQL鐨勮〃缁撴瀯锛?      createTimeseries();
      
      // 5. 鍙湁瀹屽叏鎴愬姛鍚庢墠璧嬪€肩粰鎴愬憳鍙橀噺
      session = newSession;
      
    } catch (Exception e) {
      // 澶辫触鏃跺叧闂柊鍒涘缓鐨?Session
      if (newSession != null) {
        try {
          newSession.close();
        } catch (Exception ignore) {}
      }
      throw e; // 閲嶆柊鎶涘嚭寮傚父锛岃璋冪敤鏂圭煡閬撳垵濮嬪寲澶辫触
    }
  }

  /**
   * 鍒涘缓鏃堕棿搴忓垪锛堝姩鎬佸垱寤猴紝绫讳技鑷姩寤鸿〃锛?   * 棰勫畾涔夊父鐢ㄥ瓧娈电殑鏁版嵁绫诲瀷锛岄槻姝?IoTDB 鑷姩鎺ㄦ柇閿欒
   * 
   * MySQL 琛ㄧ粨鏋勬槧灏勶細
   * - iot_device_log: device_name(varchar32), message_type(varchar20), command_id(varchar32),
   *                   command_status(tinyint), event(varchar80), point(varchar128), content(text)
   * - iot_device_log_metadata: property(varchar32), ext1(varchar255), ext2(varchar655), ext3(varchar255)
   */
  private void createTimeseries() {
    try {
      log.debug("IoTDB 灏嗗湪鏁版嵁鎻掑叆鏃惰嚜鍔ㄥ垱寤烘椂闂村簭鍒楋紙绫诲瀷瀹氫箟涓?MySQL 琛ㄧ粨鏋勫榻愶級");
      log.debug("=== iot_device_log 瀛楁绫诲瀷鏄犲皠 ===");
      log.debug("  device_name    : varchar(32)  -> TEXT");
      log.debug("  message_type   : varchar(20)  -> TEXT");
      log.debug("  command_id     : varchar(32)  -> TEXT");
      log.debug("  command_status : tinyint      -> INT32");
      log.debug("  event          : varchar(80)  -> TEXT");
      log.debug("  point          : varchar(128) -> TEXT");
      log.debug("  content        : text         -> TEXT");
      log.debug("=== iot_device_log_metadata 瀛楁绫诲瀷鏄犲皠 ===");
      log.debug("  property       : varchar(32)  -> TEXT");
      log.debug("  ext1           : varchar(255) -> TEXT");
      log.debug("  ext2           : varchar(655) -> TEXT");
      log.debug("  ext3           : varchar(255) -> TEXT");
      log.debug("  create_time    : datetime     -> INT64(timestamp)");
      log.debug("  max_storage    : int          -> INT32");
    } catch (Exception e) {
      log.warn("棰勫垱寤烘椂闂村簭鍒楀け璐ワ紙涓嶅奖鍝嶄娇鐢級: {}", e.getMessage());
    }
  }

  // === IoTDB閲嶈瘯涓庨噸杩炴満鍒?===
  private long[] getBackoffMillis() {
    try {
      if (backoffConfig != null && !backoffConfig.isEmpty()) {
        String[] arr = backoffConfig.split(",");
        long[] res = new long[arr.length];
        for (int i = 0; i < arr.length; i++) {
          res[i] = Long.parseLong(arr[i].trim());
        }
        return res;
      }
    } catch (Exception e) {
      log.warn("瑙ｆ瀽閲嶈瘯閫€閬块厤缃け璐? {}", backoffConfig);
    }
    return backoffMillis;
  }

  /**
   * 缁熶竴鑾峰彇 Session锛岃嚜鍔ㄥ鐞嗛噸杩為€昏緫
   * 
   * <p>杩欐槸鎵€鏈変笟鍔′唬鐮佽幏鍙?session 鐨勫敮涓€鍏ュ彛銆?   * IoTDB Session 鏈韩娌℃湁鍐呯疆鑷姩閲嶈繛鏈哄埗锛堝畼鏂规枃妗ｆ槑纭鏄庯級锛?   * 鍥犳闇€瑕佸湪搴旂敤灞傚疄鐜伴噸杩為€昏緫锛岃繖鏄畼鏂规帹鑽愮殑鍋氭硶銆?   * 
   * <p>閲嶈繛绛栫暐锛?   * 1. 鍐峰嵈鏃堕棿鏈哄埗锛氶伩鍏嶉绻侀噸杩烇紙榛樿5绉掞級
   * 2. 閿欏紑閲嶈繛锛氫娇鐢ㄩ攣纭繚鍚屼竴鏃堕棿鍙湁涓€涓嚎绋嬫墽琛岄噸杩?   * 3. 绛夊緟鏈哄埗锛氬叾浠栫嚎绋嬬瓑寰呴噸杩炲畬鎴愶紝閬垮厤閲嶅閲嶈繛
   * 
   * @return Session 瀹炰緥锛屽鏋滈噸杩炲け璐ヨ繑鍥?null
   */
  private Session getSession() {
    // 蹇€熻矾寰勶細濡傛灉 session 宸插瓨鍦紝鐩存帴杩斿洖
    Session currentSession = session;
    if (currentSession != null) {
      return currentSession;
    }
    
    // 妫€鏌ュ喎鍗存椂闂达紝閬垮厤棰戠箒閲嶈繛
    long now = System.currentTimeMillis();
    long timeSinceLastAttempt = now - lastReconnectAttemptTime;
    
    if (timeSinceLastAttempt < reconnectCooldownMillis) {
      // 杩樺湪鍐峰嵈鏈熷唴锛岀瓑寰呭叾浠栫嚎绋嬬殑閲嶈繛缁撴灉
      long waitTime = reconnectCooldownMillis - timeSinceLastAttempt;
      log.debug("IoTDB閲嶈繛鍐峰嵈涓紝绛夊緟 {}ms", waitTime);
      
      synchronized (sessionLock) {
        // 绛夊緟鏈熼棿鍙兘鍏朵粬绾跨▼宸茬粡閲嶈繛鎴愬姛
        if (session != null) {
          return session;
        }
        
        // 绛夊緟涓€娈垫椂闂达紝璁╁叾浠栫嚎绋嬪畬鎴愰噸杩?        try {
          sessionLock.wait(Math.min(waitTime, 1000)); // 鏈€澶氱瓑寰?绉?        } catch (InterruptedException e) {
          Thread.currentThread().interrupt();
        }
        
        // 鍐嶆妫€鏌?        if (session != null) {
          return session;
        }
      }
    }
    
    // 鎵ц閲嶈繛锛堝甫閿侊紝纭繚鍙湁涓€涓嚎绋嬫墽琛岄噸杩烇級
    synchronized (sessionLock) {
      // 鍙岄噸妫€鏌ワ細鍙兘鍏朵粬绾跨▼宸茬粡閲嶈繛鎴愬姛
      if (session != null) {
        return session;
      }
      
      // 妫€鏌ユ槸鍚︽鍦ㄩ噸杩炰腑
      if (reconnecting) {
        log.debug("鍏朵粬绾跨▼姝ｅ湪閲嶈繛IoTDB锛岀瓑寰呴噸杩炲畬鎴?);
        // 绛夊緟閲嶈繛瀹屾垚锛堟渶澶氱瓑寰?绉掞級
        long waitStart = System.currentTimeMillis();
        while (reconnecting && (System.currentTimeMillis() - waitStart) < 5000) {
          try {
            sessionLock.wait(500); // 姣?00ms妫€鏌ヤ竴娆?          } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            break;
          }
          if (session != null) {
            return session; // 鍏朵粬绾跨▼閲嶈繛鎴愬姛
          }
        }
        // 濡傛灉绛夊緟瓒呮椂锛屽皾璇曡嚜宸遍噸杩?        if (reconnecting) {
          log.warn("绛夊緟鍏朵粬绾跨▼閲嶈繛瓒呮椂锛屽皾璇曡嚜宸遍噸杩?);
        }
      }
      
      // 鏇存柊閲嶈繛灏濊瘯鏃堕棿
      lastReconnectAttemptTime = System.currentTimeMillis();
      
      // 鏍囪姝ｅ湪閲嶈繛
      reconnecting = true;
      
      try {
        // 1. 鍏堝叧闂棫杩炴帴
        if (session != null) {
          try {
            session.close();
            log.debug("宸插叧闂棫鐨?IoTDB Session");
          } catch (Exception ignore) {
            // 鍏抽棴澶辫触涓嶅奖鍝嶉噸杩?          }
        }
        
        // 2. 娓呯┖ session
        session = null;
        
        // 3. 灏濊瘯鍒涘缓鏂拌繛鎺?        createAndOpenSession();
        log.info("鉁?IoTDB閲嶈繛鎴愬姛");
        return session;
        
      } catch (Exception e) {
        log.error("鉁?IoTDB閲嶈繛澶辫触锛岄敊璇? {}", e.getMessage());
        // 閲嶈繛澶辫触鏃剁‘淇?session 涓?null
        session = null;
        return null;
      } finally {
        // 閲嶇疆閲嶈繛鏍囧織
        reconnecting = false;
        // 閫氱煡绛夊緟鐨勭嚎绋?        sessionLock.notifyAll();
      }
    }
  }

  /**
   * 鏍囪 session 鏃犳晥锛岃Е鍙戜笅娆￠噸杩?   * 褰撴娴嬪埌杩炴帴閿欒鏃惰皟鐢ㄦ鏂规硶
   */
  private void invalidateSession() {
    synchronized (sessionLock) {
      if (session != null) {
        try {
          session.close();
        } catch (Exception ignore) {
          // 蹇界暐鍏抽棴寮傚父
        }
        session = null;
      }
    }
  }

  /**
   * 鍒ゆ柇寮傚父鏄惁闇€瑕侀噸杩?   */
  private boolean isReconnectNeeded(Exception e) {
    if (e == null) {
      return false;
    }
    String errMsg = e.getMessage();
    if (errMsg == null) {
      return false;
    }
    return errMsg.contains("deviceIdToEndpoint") ||
           errMsg.contains("Connection refused") ||
           errMsg.contains("Broken pipe") ||
           errMsg.contains("Connection reset") ||
           errMsg.contains("Session is closed") ||
           errMsg.contains("session鏈垵濮嬪寲");
  }

  /**
   * 甯﹂噸璇曟満鍒剁殑鎵ц鍣?   * 
   * @param action 瑕佹墽琛岀殑鎿嶄綔
   * @param operation 鎿嶄綔鍚嶇О锛堢敤浜庢棩蹇楋級
   * @param path IoTDB璺緞
   * @param iotId 璁惧ID
   * @return 鎿嶄綔缁撴灉
   * @throws Exception 鎵€鏈夐噸璇曞け璐ュ悗鎶涘嚭鏈€鍚庝竴娆″紓甯?   */
  private <T> T executeWithRetry(java.util.concurrent.Callable<T> action, String operation, String path, String iotId) throws Exception {
    Exception last = null;
    long[] delays = getBackoffMillis();
    int retries = Math.max(maxRetries, 1);
    
    for (int i = 0; i < retries; i++) {
      try {
        // 缁熶竴鑾峰彇 session锛堣嚜鍔ㄥ鐞嗛噸杩烇級
        Session currentSession = getSession();
        if (currentSession == null) {
          throw new IllegalStateException("IoTDB Session 涓嶅彲鐢ㄤ笖閲嶈繛澶辫触");
        }
        
        // 鎵ц鎿嶄綔
        return action.call();
        
      } catch (Exception e) {
        last = e;
        String errMsg = e.getMessage();
        
        // 鍒ゆ柇鏄惁闇€瑕侀噸杩?        boolean needReconnect = isReconnectNeeded(e);
        
        log.warn("IoTDB {} 澶辫触锛宲ath={}, iotId={}, attempt={}/{}, needReconnect={}, error={}", 
            operation, path, iotId, (i + 1), retries, needReconnect, errMsg);
        
        // 闇€瑕侀噸杩炴椂锛屾爣璁?session 鏃犳晥
        if (needReconnect) {
          invalidateSession();
        }
        
        // 鏈€鍚庝竴娆￠噸璇曞け璐ワ紝涓嶅啀绛夊緟
        if (i < retries - 1 && i < delays.length) {
          try {
            Thread.sleep(delays[i]);
          } catch (InterruptedException ie) {
            Thread.currentThread().interrupt();
            break;
          }
        }
      }
    }
    
    // 鎵€鏈夐噸璇曢兘澶辫触
    triggerIoTDBAlert("IoTDB鎿嶄綔澶辫触: " + operation, "path=" + path + ", iotId=" + iotId, last);
    throw last;
  }

  private void triggerIoTDBAlert(String title, String content, Throwable e) {
    log.error("{} - {}, err={}", title, content, e == null ? "" : e.toString());
    // 濡傞渶鎺ㄩ€佸埌澶栭儴閫氱煡娓犻亾锛岃鍦?cn-universal-notice 妯″潡閰嶇疆妯℃澘锛屽苟鍦ㄦ澶勬帴鍏ュ搴旀湇鍔?  }

  @PreDestroy
  public void closeSession() {
    if (session != null) {
      try {
        session.close();
        log.info("IoTDB杩炴帴宸插叧闂?);
      } catch (Exception e) {
        log.error("鍏抽棴IoTDB杩炴帴澶辫触", e);
      }
    }
  }

  @Override
  @Async("taskExecutor")
  public void saveDeviceLog(BaseUPRequest upRequest, IoTDeviceDTO noUse, IoTProduct ioTProduct) {
    /** 浜у搧鏁版嵁瀛樺偍绛栫暐锛屼笉涓虹┖鍒欎繚瀛樻棩蹇?*/
    if (StrUtil.isNotBlank(ioTProduct.getStorePolicy())) {
      IoTDeviceDTO ioTDeviceDTO = iotDeviceService.selectDevInstanceBO(upRequest.getIotId());
      try {
        IoTDeviceLog ioTDeviceLog = build(upRequest, ioTDeviceDTO);
        saveDeviceLogToIoTDB(ioTDeviceLog, upRequest);
        log.info("IoTDB鎻掑叆璁惧鏃ュ織鎴愬姛锛宨otId={}", upRequest.getIotId());
      } catch (Exception e) {
        log.error("淇濆瓨璁惧鏃ュ織鍒癐oTDB鎶ラ敊={}", e);
      }

      // 澶勭悊瀛樺偍绛栫暐閰嶇疆
      String storePolicyConfiguration = ioTProduct.getStorePolicyConfiguration();
      try {
        if (StrUtil.isNotBlank(storePolicyConfiguration)
            || MessageType.EVENT.equals(upRequest.getMessageType())) {
          LogStorePolicyDTO productLogStorePolicy =
              iotProductDeviceService.getProductLogStorePolicy(ioTProduct.getProductKey());
          saveLogStorePolicy(productLogStorePolicy, upRequest, ioTProduct);
        }
      } catch (Exception e) {
        log.error("IoTDB淇濆瓨璁惧灞炴€ф墿灞曟棩蹇楁姤閿?{}", e);
      }
    }
  }

  @Override
  public void saveDeviceLog(
      IoTDeviceLog ioTDeviceLog, IoTDeviceDTO ioTDeviceDTO, IoTProduct ioTProduct) {
    /** 浜у搧鏁版嵁瀛樺偍绛栫暐锛屼笉涓虹┖鍒欎繚瀛樻棩蹇?*/
    if (StrUtil.isNotBlank(ioTProduct.getStorePolicy())) {
      try {
        saveDeviceLogToIoTDB(ioTDeviceLog, null);
        log.info("IoTDB鎻掑叆璁惧鏃ュ織鎴愬姛锛宨otId={}", ioTDeviceDTO.getIotId());
      } catch (Exception e) {
        log.error("淇濆瓨璁惧鏃ュ織鍒癐oTDB鎶ラ敊={}", e);
      }
    }
  }

  /**
   * 鏍规嵁瀛樺偍绛栫暐淇濆瓨鍏冩暟鎹棩蹇?   * 鏀寔灞炴€у拰浜嬩欢鐨勮缁嗕俊鎭瓨鍌?   */
  private void saveLogStorePolicy(
      LogStorePolicyDTO logStorePolicyDTO, BaseUPRequest up, IoTProduct ioTProduct) {
    // 澶勭悊灞炴€ф秷鎭?    if (MessageType.PROPERTIES.equals(up.getMessageType())
        && up.getProperties() != null
        && CollectionUtil.isNotEmpty(logStorePolicyDTO.getProperties())) {
      up.getProperties()
          .forEach(
              (key, value) -> {
                if (logStorePolicyDTO.getProperties().containsKey(key)) {
                  try {
                    AbstractPropertyMetadata propertyOrNull =
                        getDeviceMetadata(ioTProduct.getMetadata()).getPropertyOrNull(key);
                    IoTDevicePropertiesBO ioTDevicePropertiesBO = new IoTDevicePropertiesBO();
                    ioTDevicePropertiesBO.withValue(propertyOrNull, value);
                    // 鏋勫缓鍏冩暟鎹苟淇濆瓨
                    String property = key;
                    String propertyName = ioTDevicePropertiesBO.getPropertyName();
                    String formatValue = ioTDevicePropertiesBO.getFormatValue();
                    String symbol = ioTDevicePropertiesBO.getSymbol();
                    String content = StrUtil.str(value, CharsetUtil.charset("UTF-8"));
                    long ts = up.getTime() != null ? up.getTime() : System.currentTimeMillis();
                    savePropertySeriesToIoTDB(
                        up, property, content, propertyName, formatValue, symbol, ts);
                  } catch (Exception e) {
                    log.error(
                        "IoTDB淇濆瓨灞炴€у厓鏁版嵁澶辫触: iotId={}, property={}", up.getIotId(), key, e);
                  }
                }
              });
    }

    // 澶勭悊浜嬩欢娑堟伅
    if (MessageType.EVENT.equals(up.getMessageType())) {
      try {
        boolean allowedEvent = CollectionUtil.isNotEmpty(logStorePolicyDTO.getEvent())
            && logStorePolicyDTO.getEvent().containsKey(up.getEvent());

        if (!allowedEvent) {
          log.debug("璺宠繃鏈厤缃簨浠跺啓鍏? iotId={}, event={}", up.getIotId(), up.getEvent());
          return;
        }

        int maxStorage = logStorePolicyDTO.getEvent().get(up.getEvent()).getMaxStorage();
        long ts = up.getTime() != null ? up.getTime() : System.currentTimeMillis();
        saveEventSeriesToIoTDB(up, maxStorage, ts);
      } catch (Exception e) {
        log.error("IoTDB淇濆瓨浜嬩欢鍏冩暟鎹け璐? iotId={}, event={}", up.getIotId(), up.getEvent(), e);
      }
    }
  }

  /**
   * 淇濆瓨灞炴€у厓鏁版嵁鍒癐oTDB
   * 璺緞: root.device.{productKey}.{deviceId}.property_metadata
   * 瀛楁涓嶮ySQL涓€鑷达細message_type,property,content,device_name,device_id,iot_id,product_key,create_time,ext1,ext2,ext3
   */
  private void savePropertyMetadataToIoTDB(
      BaseUPRequest up,
      String property,
      String content,
      String propertyName,
      String formatValue,
      String symbol,
      long timestamp)
      throws Exception {
    // 閫氳繃 executeWithRetry 缁熶竴澶勭悊锛屾棤闇€鍦ㄦ妫€鏌?session

    String metadataPath =
        buildDevicePath(up.getProductKey(), up.getDeviceId()) + ".property_metadata";

    // 涓嶮ySQL涓€鑷寸殑瀛楁
    List<String> measurements =
        List.of(
            "message_type",
            "property",
            "content",
            "device_name",
            "device_id",
            "iot_id",
            "product_key",
            "create_time",
            "ext1",
            "ext2",
            "ext3");
    
    // 鏄惧紡鎸囧畾鏁版嵁绫诲瀷锛堝榻?MySQL iot_device_log_metadata 琛級
    List<org.apache.iotdb.tsfile.file.metadata.enums.TSDataType> types =
        List.of(
            org.apache.iotdb.tsfile.file.metadata.enums.TSDataType.TEXT,   // message_type: varchar(20)
            org.apache.iotdb.tsfile.file.metadata.enums.TSDataType.TEXT,   // property: varchar(32)
            org.apache.iotdb.tsfile.file.metadata.enums.TSDataType.TEXT,   // content: text
            org.apache.iotdb.tsfile.file.metadata.enums.TSDataType.TEXT,   // device_name: varchar(64)
            org.apache.iotdb.tsfile.file.metadata.enums.TSDataType.TEXT,   // device_id: varchar(64)
            org.apache.iotdb.tsfile.file.metadata.enums.TSDataType.TEXT,   // iot_id: varchar(128)
            org.apache.iotdb.tsfile.file.metadata.enums.TSDataType.TEXT,   // product_key: varchar(64)
            org.apache.iotdb.tsfile.file.metadata.enums.TSDataType.INT64,  // create_time: datetime
            org.apache.iotdb.tsfile.file.metadata.enums.TSDataType.TEXT,   // ext1: varchar(255)
            org.apache.iotdb.tsfile.file.metadata.enums.TSDataType.TEXT,   // ext2: varchar(655)
            org.apache.iotdb.tsfile.file.metadata.enums.TSDataType.TEXT);  // ext3: varchar(255)
    
    List<Object> values =
        List.of(
            escapeValue(MessageType.PROPERTIES.name()),
            escapeValue(property),
            escapeValue(content),
            escapeValue(up.getDeviceName()),
            escapeValue(up.getDeviceId()),
            escapeValue(up.getIotId()),
            escapeValue(up.getProductKey()),
            timestamp,  // INT64 涓嶉渶瑕?String.valueOf
            escapeValue(propertyName),
            escapeValue(formatValue),
            escapeValue(symbol));

    try {
      executeWithRetry(() -> {
        Session currentSession = getSession();
        if (currentSession == null) {
          throw new IllegalStateException("IoTDB Session 涓嶅彲鐢?);
        }
        currentSession.insertRecord(metadataPath, timestamp, measurements, types, values);
        return null;
      }, "insertRecord", metadataPath, up.getIotId());
      log.debug(
          "IoTDB鎻掑叆灞炴€у厓鏁版嵁鎴愬姛: path={}, property={}, iotId={}",
          metadataPath,
          property,
          up.getIotId());
    } catch (Exception e) {
      log.error(
          "IoTDB鎻掑叆灞炴€у厓鏁版嵁澶辫触: path={}, property={}, iotId={}",
          metadataPath,
          property,
          up.getIotId(),
          e);
      throw e;
    }
  }

  /**
   * 淇濆瓨浜嬩欢鍏冩暟鎹埌IoTDB
   * 璺緞: root.device.{productKey}.{deviceId}.event_metadata
   */
  private void saveEventMetadataToIoTDB(BaseUPRequest up, int maxStorage) throws Exception {
    saveEventMetadataToIoTDB(up, maxStorage, System.currentTimeMillis());
  }

  /**
   * 淇濆瓨浜嬩欢鍏冩暟鎹埌IoTDB
   * 璺緞: root.device.{productKey}.{deviceId}.event_metadata
   */
  private void saveEventMetadataToIoTDB(BaseUPRequest up, int maxStorage, long timestamp) throws Exception {
    // 閫氳繃 executeWithRetry 缁熶竴澶勭悊锛屾棤闇€鍦ㄦ妫€鏌?session

    String metadataPath = buildDevicePath(up.getProductKey(), up.getDeviceId()) + ".event_metadata";

    // 涓嶮ySQL淇濇寔涓€鑷寸殑瀛楁
    List<String> measurements =
        List.of(
            "message_type",
            "event",
            "content",
            "device_name",
            "device_id",
            "iot_id",
            "product_key",
            "create_time",
            "ext1",
            "max_storage");
    
    // 鏄惧紡鎸囧畾鏁版嵁绫诲瀷锛堝榻?MySQL iot_device_log_metadata 琛級
    List<org.apache.iotdb.tsfile.file.metadata.enums.TSDataType> types =
        List.of(
            org.apache.iotdb.tsfile.file.metadata.enums.TSDataType.TEXT,   // message_type: varchar(20)
            org.apache.iotdb.tsfile.file.metadata.enums.TSDataType.TEXT,   // event: varchar(32)
            org.apache.iotdb.tsfile.file.metadata.enums.TSDataType.TEXT,   // content: text
            org.apache.iotdb.tsfile.file.metadata.enums.TSDataType.TEXT,   // device_name: varchar(64)
            org.apache.iotdb.tsfile.file.metadata.enums.TSDataType.TEXT,   // device_id: varchar(64)
            org.apache.iotdb.tsfile.file.metadata.enums.TSDataType.TEXT,   // iot_id: varchar(128)
            org.apache.iotdb.tsfile.file.metadata.enums.TSDataType.TEXT,   // product_key: varchar(64)
            org.apache.iotdb.tsfile.file.metadata.enums.TSDataType.INT64,  // create_time: datetime
            org.apache.iotdb.tsfile.file.metadata.enums.TSDataType.TEXT,   // ext1: varchar(255)
            org.apache.iotdb.tsfile.file.metadata.enums.TSDataType.INT32); // max_storage: int
    
    List<Object> values =
        List.of(
            escapeValue(MessageType.EVENT.name()),
            escapeValue(up.getEvent()),
            escapeValue(up.getEventName()),
            escapeValue(up.getDeviceName()),
            escapeValue(up.getDeviceId()),
            escapeValue(up.getIotId()),
            escapeValue(up.getProductKey()),
            timestamp,  // INT64 涓嶉渶瑕?String.valueOf
            escapeValue(JSONUtil.toJsonStr(up.getData())),
            maxStorage);  // INT32 涓嶉渶瑕?String.valueOf

    try {
      executeWithRetry(() -> {
        Session currentSession = getSession();
        if (currentSession == null) {
          throw new IllegalStateException("IoTDB Session 涓嶅彲鐢?);
        }
        currentSession.insertRecord(metadataPath, timestamp, measurements, types, values);
        return null;
      }, "insertRecord", metadataPath, up.getIotId());
      log.debug(
          "IoTDB鎻掑叆浜嬩欢鍏冩暟鎹垚鍔? path={}, event={}, iotId={}",
          metadataPath,
          up.getEvent(),
          up.getIotId());
    } catch (Exception e) {
      log.error(
          "IoTDB鎻掑叆浜嬩欢鍏冩暟鎹け璐? path={}, event={}, iotId={}",
          metadataPath,
          up.getEvent(),
          up.getIotId(),
          e);
      throw e;
    }
  }

  /**
   * 淇濆瓨璁惧鏃ュ織鍒癐oTDB
   * 鏁版嵁璺緞缁撴瀯:
   * - 璁惧鏃ュ織: root.device.{productKey}.{deviceId}.log
   * - 鍏冩暟鎹? root.device.{productKey}.{deviceId}.metadata
   */
  private void saveDeviceLogToIoTDB(IoTDeviceLog ioTDeviceLog, BaseUPRequest upRequest) throws Exception {
    // 閫氳繃 executeWithRetry 缁熶竴澶勭悊锛屾棤闇€鍦ㄦ妫€鏌?session

    // 涓绘棩蹇楄矾寰?(瀵瑰簲iot_device_log_*)
    String devicePath = buildDevicePath(ioTDeviceLog.getProductKey(), ioTDeviceLog.getDeviceId()) + ".log";

    // 鏃堕棿鎴筹紙姣锛?    long timestamp = ioTDeviceLog.getCreateTime().atZone(java.time.ZoneId.systemDefault()).toInstant().toEpochMilli();

    // 瀛楁瀹氫箟锛堝榻?MySQL iot_device_log 琛ㄧ粨鏋勶級
    List<String> measurements = List.of("message_type", "content", "event", "command_id", "command_status", "point", "device_name");
    
    // 鏄惧紡鎸囧畾鏁版嵁绫诲瀷锛堥噸瑕侊細闃叉 IoTDB 鑷姩鎺ㄦ柇閿欒锛?    List<org.apache.iotdb.tsfile.file.metadata.enums.TSDataType> types = List.of(
        org.apache.iotdb.tsfile.file.metadata.enums.TSDataType.TEXT,    // message_type: varchar(20)
        org.apache.iotdb.tsfile.file.metadata.enums.TSDataType.TEXT,    // content: text
        org.apache.iotdb.tsfile.file.metadata.enums.TSDataType.TEXT,    // event: varchar(80)
        org.apache.iotdb.tsfile.file.metadata.enums.TSDataType.TEXT,    // command_id: varchar(32)
        org.apache.iotdb.tsfile.file.metadata.enums.TSDataType.INT32,   // command_status: tinyint
        org.apache.iotdb.tsfile.file.metadata.enums.TSDataType.TEXT,    // point: varchar(128)
        org.apache.iotdb.tsfile.file.metadata.enums.TSDataType.TEXT     // device_name: varchar(32)
    );
    
    // 瀛楁鍊硷紙闇€瑕佹牴鎹被鍨嬭浆鎹級
    List<Object> values = List.of(
        escapeValue(ioTDeviceLog.getMessageType()),
        escapeValue(ioTDeviceLog.getContent()),
        escapeValue(ioTDeviceLog.getEvent()),
        escapeValue(ioTDeviceLog.getCommandId()),
        ioTDeviceLog.getCommandStatus() != null ? ioTDeviceLog.getCommandStatus() : 0,  // INT32 涓嶉渶瑕?String.valueOf
        escapeValue(ioTDeviceLog.getPoint()),
        escapeValue(ioTDeviceLog.getDeviceName())
    );

    try {
      executeWithRetry(() -> {
        Session currentSession = getSession();
        if (currentSession == null) {
          throw new IllegalStateException("IoTDB Session 涓嶅彲鐢?);
        }
        currentSession.insertRecord(devicePath, timestamp, measurements, types, values);
        return null;
      }, "insertRecord", devicePath, ioTDeviceLog.getIotId());
      log.debug("IoTDB鎻掑叆璁惧鏃ュ織鎴愬姛: path={}, timestamp={}, productKey={}, deviceId={}",
          devicePath, timestamp, ioTDeviceLog.getProductKey(), ioTDeviceLog.getDeviceId());
    } catch (Exception e) {
      log.error("IoTDB鎻掑叆璁惧鏃ュ織澶辫触: path={}, productKey={}, deviceId={}, error={}",
          devicePath, ioTDeviceLog.getProductKey(), ioTDeviceLog.getDeviceId(), e.getMessage());
      throw e;
    }
  }

  /**
   * 鎸夊睘鎬у悕鎷嗗垎鏃堕棿搴忓垪鍐欏叆
   * 璺緞: root.device.{productKey}.{deviceId}.property.{sanitizedProperty}
   * 绮剧畝瀛楁锛歮essage_type,content,create_time,ext1,ext2,ext3
   */
  private void savePropertySeriesToIoTDB(BaseUPRequest up,
                                        String property,
                                        String content,
                                        String propertyName,
                                        String formatValue,
                                        String symbol,
                                        long timestamp) throws Exception {
    // 閫氳繃 executeWithRetry 缁熶竴澶勭悊锛屾棤闇€鍦ㄦ妫€鏌?session

    String seriesPath = buildDevicePath(up.getProductKey(), up.getDeviceId()) + ".property." + sanitizePathNode(property);

    List<String> measurements = List.of("message_type","content","create_time","device_name","device_id","iot_id","product_key","ext1","ext2","ext3");

    List<org.apache.iotdb.tsfile.file.metadata.enums.TSDataType> types = List.of(
        org.apache.iotdb.tsfile.file.metadata.enums.TSDataType.TEXT,
        org.apache.iotdb.tsfile.file.metadata.enums.TSDataType.TEXT,
        org.apache.iotdb.tsfile.file.metadata.enums.TSDataType.INT64,
        org.apache.iotdb.tsfile.file.metadata.enums.TSDataType.TEXT,
        org.apache.iotdb.tsfile.file.metadata.enums.TSDataType.TEXT,
        org.apache.iotdb.tsfile.file.metadata.enums.TSDataType.TEXT,
        org.apache.iotdb.tsfile.file.metadata.enums.TSDataType.TEXT,
        org.apache.iotdb.tsfile.file.metadata.enums.TSDataType.TEXT,
        org.apache.iotdb.tsfile.file.metadata.enums.TSDataType.TEXT,
        org.apache.iotdb.tsfile.file.metadata.enums.TSDataType.TEXT
    );

    List<Object> values = List.of(
        escapeValue(MessageType.PROPERTIES.name()),
        escapeValue(content),
        timestamp,
        escapeValue(up.getDeviceName()),
        escapeValue(up.getDeviceId()),
        escapeValue(up.getIotId()),
        escapeValue(up.getProductKey()),
        escapeValue(propertyName),
        escapeValue(formatValue),
        escapeValue(symbol)
    );

    executeWithRetry(() -> {
      Session currentSession = getSession();
      if (currentSession == null) {
        throw new IllegalStateException("IoTDB Session 涓嶅彲鐢?);
      }
      currentSession.insertRecord(seriesPath, timestamp, measurements, types, values);
      return null;
    }, "insertRecord", seriesPath, up.getIotId());

    log.debug("IoTDB鎻掑叆灞炴€ф媶鍒嗗簭鍒楁垚鍔? path={}, property={}, iotId={}", seriesPath, property, up.getIotId());
  }

  /**
   * 鎸変簨浠跺悕鎷嗗垎鏃堕棿搴忓垪鍐欏叆
   * 璺緞: root.device.{productKey}.{deviceId}.event.{sanitizedEvent}
   * 绮剧畝瀛楁锛歮essage_type,content,create_time,ext1(maxStorage)
   */
  private void saveEventSeriesToIoTDB(BaseUPRequest up, int maxStorage, long timestamp) throws Exception {
    // 閫氳繃 executeWithRetry 缁熶竴澶勭悊锛屾棤闇€鍦ㄦ妫€鏌?session

    String seriesPath = buildDevicePath(up.getProductKey(), up.getDeviceId()) + ".event." + sanitizePathNode(up.getEvent());

    List<String> measurements = List.of("message_type","content","create_time","device_name","device_id","iot_id","product_key","ext1");

    List<org.apache.iotdb.tsfile.file.metadata.enums.TSDataType> types = List.of(
        org.apache.iotdb.tsfile.file.metadata.enums.TSDataType.TEXT,
        org.apache.iotdb.tsfile.file.metadata.enums.TSDataType.TEXT,
        org.apache.iotdb.tsfile.file.metadata.enums.TSDataType.INT64,
        org.apache.iotdb.tsfile.file.metadata.enums.TSDataType.TEXT,
        org.apache.iotdb.tsfile.file.metadata.enums.TSDataType.TEXT,
        org.apache.iotdb.tsfile.file.metadata.enums.TSDataType.TEXT,
        org.apache.iotdb.tsfile.file.metadata.enums.TSDataType.TEXT,
        org.apache.iotdb.tsfile.file.metadata.enums.TSDataType.TEXT
    );

    List<Object> values = List.of(
        escapeValue(MessageType.EVENT.name()),
        escapeValue(up.getEventName()),
        timestamp,
        escapeValue(up.getDeviceName()),
        escapeValue(up.getDeviceId()),
        escapeValue(up.getIotId()),
        escapeValue(up.getProductKey()),
        String.valueOf(maxStorage)
    );

    executeWithRetry(() -> {
      Session currentSession = getSession();
      if (currentSession == null) {
        throw new IllegalStateException("IoTDB Session 涓嶅彲鐢?);
      }
      currentSession.insertRecord(seriesPath, timestamp, measurements, types, values);
      return null;
    }, "insertRecord", seriesPath, up.getIotId());

    log.debug("IoTDB鎻掑叆浜嬩欢鎷嗗垎搴忓垪鎴愬姛: path={}, event={}, iotId={}", seriesPath, up.getEvent(), up.getIotId());
  }

  /**
   * 杞箟瀛楃涓插€硷紝闃叉SQL娉ㄥ叆
   */
  private String escapeValue(String value) {
    if (value == null) {
      return "";
    }
    return value.replace("\\", "\\\\").replace("'", "\\'");
  }

  /**
   * 浠?iotId 涓В鏋愬嚭 productKey 鍜?deviceId
   * iotId 鏍煎紡: productKey + deviceId (鐩存帴鎷兼帴锛屾棤鍒嗛殧绗?
   * 鎴?productKey:deviceId (浣跨敤:鍒嗛殧绗?
   *
   * @param iotId 璁惧鍞竴ID
   * @param productKey 浜у搧Key锛堝彲閫夛紝濡傛灉宸茬煡锛?   * @return 鏁扮粍 [productKey, deviceId]锛岃В鏋愬け璐ヨ繑鍥?null
   */
  /**
   * 浠?iotId 涓В鏋愬嚭 productKey 鍜?deviceId
   * iotId 鏍煎紡: productKey + deviceId (鐩存帴鎷兼帴锛屾棤鍒嗛殧绗?
   * 鎴?productKey:deviceId (浣跨敤:鍒嗛殧绗?
   *
   * @param iotId 璁惧鍞竴ID
   * @param productKey 浜у搧Key锛堝彲閫夛紝濡傛灉宸茬煡锛?   * @return 鏁扮粍 [productKey, deviceId]锛岃В鏋愬け璐ヨ繑鍥?null
   */
  private String[] parseIotId(String iotId, String productKey) {
    if (StrUtil.isBlank(iotId)) {
      return null;
    }

    // 濡傛灉鍖呭惈鍐掑彿锛屼娇鐢ㄥ垎闅旂瑙ｆ瀽 (TCP/UDP鍗忚)
    if (iotId.contains(":")) {
      String[] parts = iotId.split(":", 2);
      if (parts.length == 2) {
        return parts;  // [productKey, deviceId]
      }
    }

    // 濡傛灉宸茬煡 productKey锛岀洿鎺ユ彁鍙?deviceId
    if (StrUtil.isNotBlank(productKey) && iotId.startsWith(productKey)) {
      String deviceId = iotId.substring(productKey.length());
      if (StrUtil.isNotBlank(deviceId)) {
        return new String[]{productKey, deviceId};
      }
    }

    // 鏃犳硶瑙ｆ瀽
    log.warn("鏃犳硶浠?iotId 瑙ｆ瀽鍑?productKey 鍜?deviceId: iotId={}, productKey={}", iotId, productKey);
    return null;
  }

  /**
   * 鏋勫缓璁惧璺緞
   * 璺緞缁撴瀯: root.device.{productKey}.{deviceId}
   * 杩欑缁撴瀯鑷姩瀹炵幇浜哅ySQL涓寜iot_id鍝堝笇鍒嗚〃鐨勬晥鏋?   *
   * IoTDB璺緞鍛藉悕瑙勮寖:
   * 1. 蹇呴』浠ュ瓧姣嶆垨涓嬪垝绾垮紑澶?   * 2. 鍚庣画鍙寘鍚瓧姣嶃€佹暟瀛椼€佷笅鍒掔嚎
   * 3. 涓嶈兘鍖呭惈鐗规畩瀛楃
   */
  private String buildDevicePath(String productKey, String deviceId) {
    // 娓呯悊璺緞涓殑鐗规畩瀛楃锛圛oTDB璺緞鍛藉悕瑙勮寖锛?    String cleanProductKey = sanitizePathNode(productKey);
    String cleanDeviceId = sanitizePathNode(deviceId);
    return storageGroup + "." + cleanProductKey + "." + cleanDeviceId;
  }

  /**
   * 娓呯悊璺緞鑺傜偣锛岀‘淇濈鍚圛oTDB鍛藉悕瑙勮寖
   * @param node 鍘熷鑺傜偣鍚嶇О
   * @return 娓呯悊鍚庣殑鍚堟硶鑺傜偣鍚嶇О
   */
  private String sanitizePathNode(String node) {
    if (node == null || node.isEmpty()) {
      return "device_unknown";
    }

    // 1. 鏇挎崲鐗规畩瀛楃涓轰笅鍒掔嚎
    String cleaned = node.replaceAll("[^a-zA-Z0-9_]", "_");

    // 2. 濡傛灉浠ユ暟瀛楀紑澶达紝娣诲姞鍓嶇紑 "d_"
    if (cleaned.matches("^[0-9].*")) {
      cleaned = "d_" + cleaned;
    }

    // 3. 濡傛灉涓虹┖鎴栧彧鏈変笅鍒掔嚎锛屼娇鐢ㄩ粯璁ゅ€?    if (cleaned.isEmpty() || cleaned.matches("^_+$")) {
      cleaned = "device_" + Math.abs(node.hashCode());
    }

    return cleaned;
  }

  private String resolvePathNode(String path, String tag) {
    if (StrUtil.isBlank(path) || StrUtil.isBlank(tag)) {
      return "";
    }
    int idx = path.indexOf(tag);
    if (idx < 0) {
      return "";
    }
    String sub = path.substring(idx + tag.length());
    int dot = sub.indexOf('.');
    if (dot >= 0) {
      return sub.substring(0, dot);
    }
    return sub;
  }

  @Override
  public PageBean<IoTDeviceLogVO> pageList(LogQuery logQuery) {
    try {
      // 缁熶竴鑾峰彇 session
      Session currentSession = getSession();
      if (currentSession == null) {
        log.warn("IoTDB session涓嶅彲鐢ㄤ笖閲嶈繛澶辫触锛岃繑鍥炵┖缁撴灉");
        return new PageBean<>(new ArrayList<>(), 0L, logQuery.getPageSize(), logQuery.getPageNum());
      }

      // 鏋勫缓鏌ヨ璺緞锛屼娇鐢ㄤ笌鍐欏叆鐩稿悓鐨勮矾寰勬竻鐞嗛€昏緫
      String queryPath = null;

      // 浼樺厛绾?1: 濡傛灉鍚屾椂鏈?productKey 鍜?deviceId锛岀簿纭煡璇?      if (StrUtil.isNotBlank(logQuery.getProductKey()) && StrUtil.isNotBlank(logQuery.getDeviceId())) {
        queryPath = buildDevicePath(logQuery.getProductKey(), logQuery.getDeviceId()) + ".log";
        log.debug("IoTDB浣跨敤绮剧‘璺緞鏌ヨ: {}", queryPath);
      }
      // 浼樺厛绾?2: 濡傛灉鏈?iotId锛屽皾璇曡В鏋?      else if (StrUtil.isNotBlank(logQuery.getIotId())) {
        String[] parsed = parseIotId(logQuery.getIotId(), logQuery.getProductKey());
        if (parsed != null && parsed.length == 2) {
          queryPath = buildDevicePath(parsed[0], parsed[1]) + ".log";
          log.debug("IoTDB浠?iotId 瑙ｆ瀽璺緞: iotId={}, 瑙ｆ瀽鍚?{}", logQuery.getIotId(), queryPath);
        } else {
          log.warn("IoTDB鏃犳硶瑙ｆ瀽 iotId: {}", logQuery.getIotId());
          return new PageBean<>(new ArrayList<>(), 0L, logQuery.getPageSize(), logQuery.getPageNum());
        }
      }
      // 浼樺厛绾?3: 濡傛灉鍙湁 productKey锛屾ā绯婃煡璇?      else if (StrUtil.isNotBlank(logQuery.getProductKey())) {
        String cleanProductKey = sanitizePathNode(logQuery.getProductKey());
        queryPath = storageGroup + "." + cleanProductKey + ".*.log";
        log.debug("IoTDB浣跨敤浜у搧妯＄硦鏌ヨ: {}", queryPath);
      }
      // 鏃犳硶鏋勫缓鏌ヨ璺緞
      else {
        log.warn("IoTDB鏌ヨ鍙傛暟涓嶈冻锛岄渶瑕?productKey+deviceId 鎴?iotId");
        return new PageBean<>(new ArrayList<>(), 0L, logQuery.getPageSize(), logQuery.getPageNum());
      }

      // 鏋勫缓 SQL
      // 娉ㄦ剰: IoTDB 浼氳嚜鍔ㄨ繑鍥?time 鍒楋紝涓嶉渶瑕佸湪 SELECT 涓樉寮忔寚瀹?      // 娉ㄦ剰: IoTDB 涓嶆敮鎸?WHERE 1=1锛屽繀椤绘湁瀹為檯鐨勮繃婊ゆ潯浠舵垨涓嶅姞 WHERE
      StringBuilder sql = new StringBuilder();
      sql.append("SELECT message_type, content, event, command_id, command_status, point, device_name FROM ")
          .append(queryPath);

      // 鍔ㄦ€佹瀯寤?WHERE 瀛愬彞
      boolean hasWhere = false;
      if (StrUtil.isNotBlank(logQuery.getMessageType())) {
        sql.append(hasWhere ? " AND" : " WHERE");
        sql.append(" message_type='").append(logQuery.getMessageType()).append("'");
        hasWhere = true;
      }
      if (StrUtil.isNotBlank(logQuery.getEvent())) {
        sql.append(hasWhere ? " AND" : " WHERE");
        sql.append(" event='").append(logQuery.getEvent()).append("'");
        hasWhere = true;
      }
      
      // 娣诲姞鏃堕棿鑼冨洿鏌ヨ鏉′欢
      if (logQuery.getBeginCreateTime() != null) {
        sql.append(hasWhere ? " AND" : " WHERE");
        sql.append(" time >= ").append(logQuery.getBeginCreateTime() * 1000); // 杞崲涓烘绉?        hasWhere = true;
      }
      if (logQuery.getEndCreateTime() != null) {
        sql.append(hasWhere ? " AND" : " WHERE");
        sql.append(" time <= ").append(logQuery.getEndCreateTime() * 1000); // 杞崲涓烘绉?      }

      sql.append(" ORDER BY time DESC LIMIT ").append(logQuery.getPageSize())
          .append(" OFFSET ").append((logQuery.getPageNum() - 1) * logQuery.getPageSize());

      log.debug("IoTDB鏌ヨSQL: {}", sql);

      // 鎵ц鏌ヨ
      List<IoTDeviceLogVO> resultList = new ArrayList<>();
      long total = 0;

      try {
        // 1. 鍏堟煡璇㈡€绘暟锛堜笉甯﹀垎椤碉級
        String countSql = buildCountSql(queryPath, logQuery);
        log.debug("IoTDB缁熻SQL: {}", countSql);

        try {
          // 纭繚 session 鍙敤
          Session countSession = getSession();
          if (countSession == null) {
            log.warn("IoTDB session涓嶅彲鐢紝璺宠繃缁熻鏌ヨ");
          } else {
            var countDataSet = countSession.executeQueryStatement(countSql);
            if (countDataSet.hasNext()) {
              RowRecord countRecord = countDataSet.next();
              if (!countRecord.getFields().isEmpty()) {
                Field countField = countRecord.getFields().get(0);
                String countValue = getFieldValue(countField);
                total = countValue != null ? Long.parseLong(countValue) : 0;
              }
            }
            countDataSet.closeOperationHandle();
          }
        } catch (Exception e) {
          log.warn("IoTDB缁熻鏌ヨ澶辫触锛屼娇鐢ㄧ粨鏋滈泦澶у皬: {}", e.getMessage());
          // 濡傛灉鏄繛鎺ラ敊璇紝鏍囪 session 鏃犳晥
          if (isReconnectNeeded(e instanceof Exception ? (Exception) e : new RuntimeException(e.getMessage()))) {
            invalidateSession();
          }
        }

        // 2. 鏌ヨ鏁版嵁
        Session querySession = getSession();
        if (querySession == null) {
          log.warn("IoTDB session涓嶅彲鐢紝璺宠繃鏁版嵁鏌ヨ");
        } else {
          var dataSet = querySession.executeQueryStatement(sql.toString());

          while (dataSet.hasNext()) {
          RowRecord record = dataSet.next();
          IoTDeviceLogVO vo = new IoTDeviceLogVO();

          // 璁剧疆鏃堕棿鎴筹紙IoTDB 鑷姩杩斿洖锛?          vo.setId(record.getTimestamp());
          // 杞崲涓?LocalDateTime
          vo.setCreateTime(java.time.LocalDateTime.ofInstant(
              java.time.Instant.ofEpochMilli(record.getTimestamp()),
              java.time.ZoneId.systemDefault()
          ));

          // 瑙ｆ瀽瀛楁鍊硷紙娉ㄦ剰锛欼oTDB杩斿洖鐨勫瓧娈甸『搴忎笌SELECT涓殑椤哄簭涓€鑷达級
          List<Field> fields = record.getFields();
          if (fields.size() >= 7) {
            vo.setMessageType(getFieldValue(fields.get(0)));
            vo.setContent(getFieldValue(fields.get(1)));
            vo.setEvent(getFieldValue(fields.get(2)));
            vo.setCommandId(getFieldValue(fields.get(3)));
            vo.setCommandStatus(parseIntValue(fields.get(4)));
            vo.setPoint(getFieldValue(fields.get(5)));
            vo.setDeviceName(getFieldValue(fields.get(6)));
          }

            // 璁剧疆鍏朵粬瀛楁
            vo.setProductKey(logQuery.getProductKey());
            vo.setDeviceId(logQuery.getDeviceId());
            vo.setIotId(logQuery.getIotId());

            resultList.add(vo);
          }

          dataSet.closeOperationHandle();
        }

        // 濡傛灉娌℃湁缁熻鍒版€绘暟锛屼娇鐢ㄧ粨鏋滈泦澶у皬
        if (total == 0 && !resultList.isEmpty()) {
          total = resultList.size();
        }

        log.debug("IoTDB鏌ヨ鎴愬姛锛岃繑鍥?{} 鏉¤褰曪紝鎬绘暟 {}", resultList.size(), total);

      } catch (IoTDBConnectionException | StatementExecutionException e) {
        log.error("IoTDB鎵ц鏌ヨ澶辫触: sql={}", sql, e);
        // 杩炴帴閿欒鏃舵爣璁?session 鏃犳晥
        if (isReconnectNeeded(e)) {
          invalidateSession();
        }
      }

      return new PageBean<>(resultList, total, logQuery.getPageSize(), logQuery.getPageNum());

    } catch (Exception e) {
      log.error("IoTDB鏌ヨ璁惧鏃ュ織澶辫触", e);
      return new PageBean<>(new ArrayList<>(), 0L, logQuery.getPageSize(), logQuery.getPageNum());
    }
  }

  @Override
  public IoTDeviceLogVO queryById(LogQuery logQuery) {
    try {
      // 缁熶竴鑾峰彇 session
      Session currentSession = getSession();
      if (currentSession == null) {
        log.warn("IoTDB session涓嶅彲鐢ㄤ笖閲嶈繛澶辫触锛岃繑鍥瀗ull");
        return null;
      }

      // 鏋勫缓鏌ヨ璺緞
      String queryPath;
      if (StrUtil.isNotBlank(logQuery.getProductKey()) && StrUtil.isNotBlank(logQuery.getDeviceId())) {
        queryPath = buildDevicePath(logQuery.getProductKey(), logQuery.getDeviceId()) + ".log";
      } else {
        log.warn("IoTDB鏌ヨ鏃ュ織璇︽儏鍙傛暟涓嶈冻");
        return null;
      }

      String sql = "SELECT message_type, content, event, command_id, command_status, point, device_name FROM "
          + queryPath + " WHERE time=" + logQuery.getId() + " LIMIT 1";

      log.debug("IoTDB鏌ヨ鏃ュ織璇︽儏SQL: {}", sql);

      try {
        // 纭繚 session 鍙敤
        Session detailSession = getSession();
        if (detailSession == null) {
          return null;
        }
        var dataSet = detailSession.executeQueryStatement(sql);

        if (dataSet.hasNext()) {
          RowRecord record = dataSet.next();
          IoTDeviceLogVO vo = new IoTDeviceLogVO();

          // 璁剧疆鏃堕棿鎴?          vo.setId(record.getTimestamp());
          vo.setCreateTime(java.time.LocalDateTime.ofInstant(
              java.time.Instant.ofEpochMilli(record.getTimestamp()),
              java.time.ZoneId.systemDefault()
          ));

          // 瑙ｆ瀽瀛楁鍊?          List<Field> fields = record.getFields();
          if (fields.size() >= 7) {
            vo.setMessageType(getFieldValue(fields.get(0)));
            vo.setContent(getFieldValue(fields.get(1)));
            vo.setEvent(getFieldValue(fields.get(2)));
            vo.setCommandId(getFieldValue(fields.get(3)));
            vo.setCommandStatus(parseIntValue(fields.get(4)));
            vo.setPoint(getFieldValue(fields.get(5)));
            vo.setDeviceName(getFieldValue(fields.get(6)));
          }

          // 璁剧疆鍏朵粬瀛楁
          vo.setProductKey(logQuery.getProductKey());
          vo.setDeviceId(logQuery.getDeviceId());
          vo.setIotId(logQuery.getIotId());

          dataSet.closeOperationHandle();
          return vo;
        }

        dataSet.closeOperationHandle();
        return null;

      } catch (IoTDBConnectionException | StatementExecutionException e) {
        log.error("IoTDB鎵ц鏃ュ織璇︽儏鏌ヨ澶辫触: sql={}", sql, e);
        // 杩炴帴閿欒鏃舵爣璁?session 鏃犳晥
        if (isReconnectNeeded(e)) {
          invalidateSession();
        }
        return null;
      }

    } catch (Exception e) {
      log.error("IoTDB鏌ヨ璁惧鏃ュ織璇︽儏澶辫触", e);
      return null;
    }
  }

  @Override
  public PageBean<IoTDeviceEvents> queryEventTotal(String productKey, String iotId) {
    List<IoTDeviceEvents> list = selectDevEvents(productKey);
    for (IoTDeviceEvents devEvent : list) {
      try {
        // 缁熶竴鑾峰彇 session
        Session currentSession = getSession();
        if (currentSession == null) {
          log.warn("IoTDB session涓嶅彲鐢ㄤ笖閲嶈繛澶辫触锛岃烦杩囦簨浠剁粺璁?);
          devEvent.setQty("0");
          devEvent.setTime("");
          continue;
        }

        // 浠?iotId 瑙ｆ瀽鍑?deviceId
        String[] parsed = parseIotId(iotId, productKey);
        if (parsed == null || parsed.length != 2) {
          log.warn("IoTDB鏃犳硶瑙ｆ瀽 iotId 鏌ヨ浜嬩欢缁熻: iotId={}, productKey={}", iotId, productKey);
          continue;
        }

        // 浣跨敤buildDevicePath鏋勫缓璺緞鏌ヨ浜嬩欢鍏冩暟鎹?        String devicePath = buildDevicePath(parsed[0], parsed[1]) + ".event_metadata";

        // IoTDB 涓嶆敮鎸佹贩鍚堣仛鍚堟煡璇紝闇€瑕佸垎涓ゆ鏌ヨ
        // 1. 鏌ヨ浜嬩欢鏁伴噺
        String countSql = "SELECT COUNT(content) FROM " + devicePath +
            " WHERE event='" + devEvent.getId() + "'";

        log.debug("IoTDB鏌ヨ浜嬩欢鏁伴噺SQL: {}", countSql);

        try {
          // 纭繚 session 鍙敤
          Session eventCountSession = getSession();
          if (eventCountSession == null) {
            devEvent.setQty("0");
            devEvent.setTime("");
            continue;
          }
          // 鏌ヨ鏁伴噺
          var countDataSet = eventCountSession.executeQueryStatement(countSql);
          long count = 0;

          if (countDataSet.hasNext()) {
            RowRecord countRecord = countDataSet.next();
            List<Field> countFields = countRecord.getFields();
            if (!countFields.isEmpty()) {
              String countValue = getFieldValue(countFields.get(0));
              if (countValue != null) {
                count = Long.parseLong(countValue);
              }
            }
          }
          countDataSet.closeOperationHandle();

          devEvent.setQty(count >= 100 ? "99+" : String.valueOf(count));

          // 2. 鏌ヨ鏈€鍚庢椂闂达紙鍙湁褰撴湁鏁版嵁鏃舵墠鏌ヨ锛?          if (count > 0) {
            String timeSql = "SELECT content FROM " + devicePath +
                " WHERE event='" + devEvent.getId() + "'" +
                " ORDER BY time DESC LIMIT 1";

            log.debug("IoTDB鏌ヨ浜嬩欢鏈€鍚庢椂闂碨QL: {}", timeSql);

            Session eventTimeSession = getSession();
            if (eventTimeSession == null) {
              devEvent.setTime("");
              continue;
            }
            var timeDataSet = eventTimeSession.executeQueryStatement(timeSql);
            if (timeDataSet.hasNext()) {
              RowRecord timeRecord = timeDataSet.next();
              // 鏃堕棿鎴冲湪 record.getTimestamp() 涓?              long timestamp = timeRecord.getTimestamp();
              devEvent.setTime(java.time.Instant.ofEpochMilli(timestamp).toString());
            } else {
              devEvent.setTime("");
            }
            timeDataSet.closeOperationHandle();
          } else {
            devEvent.setTime("");
          }

        } catch (IoTDBConnectionException | StatementExecutionException e) {
          log.warn("IoTDB鏌ヨ浜嬩欢缁熻澶辫触", e);
          devEvent.setQty("0");
          devEvent.setTime("");
          // 杩炴帴閿欒鏃舵爣璁?session 鏃犳晥
          if (isReconnectNeeded(e)) {
            invalidateSession();
          }
        }

      } catch (Exception e) {
        log.error("IoTDB鏌ヨ浜嬩欢缁熻澶辫触, productKey={}, iotId={}", productKey, iotId, e);
        devEvent.setQty("0");
        devEvent.setTime("");
      }
    }
    return new PageBean<>(list, 100L, 1, 100);
  }

  @Override
  public PageBean<IoTDeviceLogMetadataVO> queryLogMeta(LogQuery logQuery) {
    try {
      // 缁熶竴鑾峰彇 session
      Session currentSession = getSession();
      if (currentSession == null) {
        log.warn("IoTDB session涓嶅彲鐢ㄤ笖閲嶈繛澶辫触锛岃繑鍥炵┖缁撴灉");
        return new PageBean<>(new ArrayList<>(), 0L, logQuery.getPageSize(), logQuery.getPageNum());
      }

      // 鏋勫缓鏌ヨ璺緞 - 鏌ヨ灞炴€у拰浜嬩欢鐨勫厓鏁版嵁
      List<String> queryPaths = new ArrayList<>();
      String basePath = null;

      // 浼樺厛绾?1: 濡傛灉鍚屾椂鏈?productKey 鍜?deviceId
      if (StrUtil.isNotBlank(logQuery.getProductKey()) && StrUtil.isNotBlank(logQuery.getDeviceId())) {
        basePath = buildDevicePath(logQuery.getProductKey(), logQuery.getDeviceId());
        log.debug("IoTDB浣跨敤绮剧‘璺緞鏌ヨ鍏冩暟鎹? {}", basePath);
      }
      // 浼樺厛绾?2: 濡傛灉鏈?iotId锛屽皾璇曡В鏋?      else if (StrUtil.isNotBlank(logQuery.getIotId())) {
        String[] parsed = parseIotId(logQuery.getIotId(), logQuery.getProductKey());
        if (parsed != null && parsed.length == 2) {
          basePath = buildDevicePath(parsed[0], parsed[1]);
          log.debug("IoTDB浠?iotId 瑙ｆ瀽鍏冩暟鎹矾寰? iotId={}, 瑙ｆ瀽鍚?{}", logQuery.getIotId(), basePath);
        } else {
          log.warn("IoTDB鏃犳硶瑙ｆ瀽 iotId: {}", logQuery.getIotId());
          return new PageBean<>(new ArrayList<>(), 0L, logQuery.getPageSize(), logQuery.getPageNum());
        }
      }
      // 浼樺厛绾?3: 濡傛灉鍙湁 productKey
      else if (StrUtil.isNotBlank(logQuery.getProductKey())) {
        String cleanProductKey = sanitizePathNode(logQuery.getProductKey());
        String productBase = storageGroup + "." + cleanProductKey + ".*";
        boolean wantProperty = MessageType.PROPERTIES.name().equalsIgnoreCase(logQuery.getMessageType())
            || StrUtil.isNotBlank(logQuery.getProperty());
        boolean wantEvent = MessageType.EVENT.name().equalsIgnoreCase(logQuery.getMessageType())
            || StrUtil.isNotBlank(logQuery.getEvent());

        if (!wantProperty && !wantEvent) {
          queryPaths.add(productBase + ".property.*");
          queryPaths.add(productBase + ".event.*");
        } else {
          if (wantProperty) {
            queryPaths.add(productBase + ".property.*");
          }
          if (wantEvent) {
            queryPaths.add(productBase + ".event.*");
          }
        }
        log.debug("IoTDB浣跨敤浜у搧妯＄硦鏌ヨ鍏冩暟鎹?);
      }
      else {
        log.warn("IoTDB鏌ヨ鍏冩暟鎹弬鏁颁笉瓒?);
        return new PageBean<>(new ArrayList<>(), 0L, logQuery.getPageSize(), logQuery.getPageNum());
      }

      // 濡傛灉鏈夊熀纭€璺緞锛屾坊鍔犲睘鎬ф垨浜嬩欢搴忓垪璺緞锛堟寜鍙傛暟/绫诲瀷閫夋嫨锛?      if (basePath != null && queryPaths.isEmpty()) {
        boolean wantProperty = MessageType.PROPERTIES.name().equalsIgnoreCase(logQuery.getMessageType())
            || StrUtil.isNotBlank(logQuery.getProperty());
        boolean wantEvent = MessageType.EVENT.name().equalsIgnoreCase(logQuery.getMessageType())
            || StrUtil.isNotBlank(logQuery.getEvent());

        if (!wantProperty && !wantEvent) {
          // 鏈寚瀹氱被鍨嬩笌鍏蜂綋鍚嶆椂锛屼袱绫婚兘鏌ヨ
          queryPaths.add(basePath + ".property.*");
          queryPaths.add(basePath + ".event.*");
        } else {
          if (wantProperty) {
            if (StrUtil.isNotBlank(logQuery.getProperty())) {
              queryPaths.add(basePath + ".property." + sanitizePathNode(logQuery.getProperty()));
            } else {
              queryPaths.add(basePath + ".property.*");
            }
          }
          if (wantEvent) {
            if (StrUtil.isNotBlank(logQuery.getEvent())) {
              queryPaths.add(basePath + ".event." + sanitizePathNode(logQuery.getEvent()));
            } else {
              queryPaths.add(basePath + ".event.*");
            }
          }
        }
      }

      List<IoTDeviceLogMetadataVO> resultList = new ArrayList<>();
      long total = 0;

      // 鎵ц瀵规瘡涓矾寰勭殑鏌ヨ
      for (String queryPath : queryPaths) {
        StringBuilder sql = new StringBuilder();
        // 鏀归€犲悗瀛楁绮剧畝锛氬睘鎬?鍒楋紝浜嬩欢4鍒?        if (queryPath.contains(".property.")) {
          sql.append("SELECT message_type, content, create_time, device_name, device_id, iot_id, product_key, ext1, ext2, ext3 FROM ")
              .append(queryPath);
        } else if (queryPath.contains(".event.")) {
          sql.append("SELECT message_type, content, create_time, device_name, device_id, iot_id, product_key, ext1 FROM ")
              .append(queryPath);
        } else {
          continue; // 璺宠繃涓嶆槸鍏冩暟鎹殑璺緞
        }

        // 浠呬繚鐣欐椂闂磋寖鍥磋繃婊?        boolean hasWhere = false;
        
        // 娣诲姞鏃堕棿鑼冨洿鏌ヨ鏉′欢
        if (logQuery.getBeginCreateTime() != null) {
          sql.append(hasWhere ? " AND" : " WHERE");
          sql.append(" time >= ").append(logQuery.getBeginCreateTime() * 1000); // 杞崲涓烘绉?          hasWhere = true;
        }
        if (logQuery.getEndCreateTime() != null) {
          sql.append(hasWhere ? " AND" : " WHERE");
          sql.append(" time <= ").append(logQuery.getEndCreateTime() * 1000); // 杞崲涓烘绉?        }

        // 鍏堟煡璇㈡€绘暟锛堜粎鎸夋椂闂磋繃婊わ級
        String countSql = buildMetadataCountSql(queryPath, logQuery);
        log.debug("IoTDB鏌ヨ鍏冩暟鎹€绘暟SQL: {}", countSql);

        try {
          var countDataSet = session.executeQueryStatement(countSql);
          if (countDataSet.hasNext()) {
            RowRecord countRecord = countDataSet.next();
            if (!countRecord.getFields().isEmpty()) {
              Field countField = countRecord.getFields().get(0);
              String countValue = getFieldValue(countField);
              total += countValue != null ? Long.parseLong(countValue) : 0;
            }
          }
          countDataSet.closeOperationHandle();
        } catch (Exception e) {
          log.warn("IoTDB鍏冩暟鎹粺璁℃煡璇㈠け璐? {}", e.getMessage());
        }

        sql.append(" ORDER BY time DESC LIMIT ").append(logQuery.getPageSize())
            .append(" OFFSET ").append((logQuery.getPageNum() - 1) * logQuery.getPageSize());

        log.debug("IoTDB鏌ヨ鍏冩暟鎹甋QL: {}", sql);

        // 鎵ц鏌ヨ
        try {
          // 纭繚 session 鍙敤
          Session metaSession = getSession();
          if (metaSession == null) {
            log.warn("IoTDB session涓嶅彲鐢紝璺宠繃鍏冩暟鎹煡璇?);
            continue;
          }
          var dataSet = metaSession.executeQueryStatement(sql.toString());

          while (dataSet.hasNext()) {
            RowRecord record = dataSet.next();
            IoTDeviceLogMetadataVO vo = new IoTDeviceLogMetadataVO();

            // 璁剧疆鏃堕棿鎴?            vo.setCreateTime(java.time.LocalDateTime.ofInstant(
                java.time.Instant.ofEpochMilli(record.getTimestamp()),
                java.time.ZoneId.systemDefault()
            ));

            // 瑙ｆ瀽瀛楁鍊尖€斺€斿睘鎬?鍒楋紝浜嬩欢4鍒?            List<Field> fields = record.getFields();
            if (queryPath.contains(".property.")) {
              if (fields.size() >= 10) {
                vo.setMessageType(getFieldValue(fields.get(0)));
                vo.setContent(getFieldValue(fields.get(1)));
                vo.setDeviceName(getFieldValue(fields.get(3)));
                vo.setDeviceId(getFieldValue(fields.get(4)));
                vo.setIotId(getFieldValue(fields.get(5)));
                vo.setProductKey(getFieldValue(fields.get(6)));
                vo.setExt1(getFieldValue(fields.get(7)));   
                vo.setExt2(getFieldValue(fields.get(8)));   
                vo.setExt3(getFieldValue(fields.get(9)));   
              }
              String prop = StrUtil.isNotBlank(logQuery.getProperty()) ? logQuery.getProperty() : resolvePathNode(queryPath, ".property.");
              vo.setProperty(prop);
            } else if (queryPath.contains(".event.")) {
              if (fields.size() >= 8) {
                vo.setMessageType(getFieldValue(fields.get(0)));
                vo.setContent(getFieldValue(fields.get(1)));
                vo.setDeviceName(getFieldValue(fields.get(3)));
                vo.setDeviceId(getFieldValue(fields.get(4)));
                vo.setIotId(getFieldValue(fields.get(5)));
                vo.setProductKey(getFieldValue(fields.get(6)));
                vo.setExt1(getFieldValue(fields.get(7)));   
              }
              String evt = StrUtil.isNotBlank(logQuery.getEvent()) ? logQuery.getEvent() : resolvePathNode(queryPath, ".event.");
              vo.setEvent(evt);
            }

            resultList.add(vo);
          }

          dataSet.closeOperationHandle();
          log.debug("IoTDB鏌ヨ鍏冩暟鎹垚鍔燂紝杩斿洖 {} 鏉¤褰?, resultList.size());

        } catch (IoTDBConnectionException | StatementExecutionException e) {
          log.error("IoTDB鎵ц鍏冩暟鎹煡璇㈠け璐? sql={}", sql, e);
          // 杩炴帴閿欒鏃舵爣璁?session 鏃犳晥
          if (isReconnectNeeded(e)) {
            invalidateSession();
          }
        }
      }

      // 濡傛灉娌℃湁缁熻鍒版€绘暟锛屼娇鐢ㄧ粨鏋滈泦澶у皬
      if (total == 0 && !resultList.isEmpty()) {
        total = resultList.size();
      }

      return new PageBean<>(resultList, total, logQuery.getPageSize(), logQuery.getPageNum());

    } catch (Exception e) {
      log.error("IoTDB鏌ヨ璁惧鍏冩暟鎹け璐?, e);
      return new PageBean<>(new ArrayList<>(), 0L, logQuery.getPageSize(), logQuery.getPageNum());
    }
  }

  @Override
  public String getPolicy() {
    return storePolicy;
  }

  @Override
  public JSONObject configMetadata() {
    JSONObject config = new JSONObject();
    config.put("host", host);
    config.put("port", port);
    config.put("username", username);
    config.put("storageGroup", storageGroup);
    return config;
  }

  /**
   * 浠?Field 涓幏鍙栧瓧绗︿覆鍊?   */
  private String getFieldValue(Field field) {
    if (field == null || field.getDataType() == null) {
      return null;
    }

    try {
      Object value = field.getObjectValue(field.getDataType());
      return value != null ? value.toString() : null;
    } catch (Exception e) {
      log.warn("IoTDB瑙ｆ瀽瀛楁鍊煎け璐?, e);
      return null;
    }
  }

  /**
   * 浠?Field 涓幏鍙栨暣鍨嬪€?   * 娉ㄦ剰: IoTDB 鍙兘杩斿洖娴偣鏁版牸寮忥紙濡?"0.0"锛夛紝闇€瑕佸厛杞崲涓?Double 鍐嶅彇鏁?   */
  private Integer parseIntValue(Field field) {
    String value = getFieldValue(field);
    if (value == null || value.isEmpty()) {
      return null;
    }

    try {
      // 鍏堝皾璇曡浆涓?Double锛堝吋瀹?"0.0" 杩欑鏍煎紡锛?      Double doubleValue = Double.parseDouble(value);
      return doubleValue.intValue();
    } catch (NumberFormatException e) {
      log.warn("IoTDB瑙ｆ瀽鏁村瀷澶辫触: {}", value);
      return null;
    }
  }

  /**
   * 鏋勫缓缁熻SQL
   */
  private String buildCountSql(String queryPath, LogQuery logQuery) {
    StringBuilder sql = new StringBuilder();
    sql.append("SELECT COUNT(*) FROM ").append(queryPath);

    // 鍔ㄦ€佹瀯寤?WHERE 瀛愬彞
    boolean hasWhere = false;
    if (StrUtil.isNotBlank(logQuery.getMessageType())) {
      sql.append(hasWhere ? " AND" : " WHERE");
      sql.append(" message_type='").append(logQuery.getMessageType()).append("'");
      hasWhere = true;
    }
    if (StrUtil.isNotBlank(logQuery.getEvent())) {
      sql.append(hasWhere ? " AND" : " WHERE");
      sql.append(" event='").append(logQuery.getEvent()).append("'");
      hasWhere = true;
    }
    
    // 娣诲姞鏃堕棿鑼冨洿鏌ヨ鏉′欢
    if (logQuery.getBeginCreateTime() != null) {
      sql.append(hasWhere ? " AND" : " WHERE");
      sql.append(" time >= ").append(logQuery.getBeginCreateTime() * 1000); // 杞崲涓烘绉?      hasWhere = true;
    }
    if (logQuery.getEndCreateTime() != null) {
      sql.append(hasWhere ? " AND" : " WHERE");
      sql.append(" time <= ").append(logQuery.getEndCreateTime() * 1000); // 杞崲涓烘绉?    }

    return sql.toString();
  }

  /**
   * 鏋勫缓鍏冩暟鎹粺璁QL
   */
  private String buildMetadataCountSql(String queryPath, LogQuery logQuery) {
    StringBuilder sql = new StringBuilder();
    sql.append("SELECT COUNT(*) FROM ").append(queryPath);

    boolean hasWhere = false;
    
    // 娣诲姞鏃堕棿鑼冨洿鏌ヨ鏉′欢
    if (logQuery.getBeginCreateTime() != null) {
      sql.append(hasWhere ? " AND" : " WHERE");
      sql.append(" time >= ").append(logQuery.getBeginCreateTime() * 1000); // 杞崲涓烘绉?      hasWhere = true;
    }
    if (logQuery.getEndCreateTime() != null) {
      sql.append(hasWhere ? " AND" : " WHERE");
      sql.append(" time <= ").append(logQuery.getEndCreateTime() * 1000); // 杞崲涓烘绉?    }

    return sql.toString();
  }
}
