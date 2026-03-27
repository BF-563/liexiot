/*
 *
 * Copyright (c) 2025, LiexIoT. All Rights Reserved.
 *
 * @Description: 鏈枃浠剁敱 gitee.com/LiexIoT 寮€鍙戝苟鎷ユ湁鐗堟潈锛屾湭缁忔巿鏉冧弗绂佹搮鑷晢鐢ㄣ€佸鍒舵垨浼犳挱銆? *
 * @Author: gitee.com/LiexIoT
 *
 * @Email: wo8335224@gmail.com
 *
 * @Wechat: outlookFil
 *
 *
 */

package cn.universal.dm.device.service.log;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.collection.ConcurrentHashSet;
import cn.hutool.core.util.RandomUtil;
import cn.hutool.core.util.StrUtil;
import cn.universal.common.constant.IoTConstant;
import cn.universal.common.constant.IoTConstant.MessageType;
import cn.universal.dm.device.service.impl.IoTProductDeviceService;
import cn.universal.persistence.base.BaseUPRequest;
import cn.universal.persistence.dto.IoTDeviceDTO;
import cn.universal.persistence.entity.IoTDeviceEvents;
import cn.universal.persistence.entity.IoTDeviceLog;
import cn.universal.persistence.entity.IoTProduct;
import cn.universal.persistence.entity.vo.IoTDeviceLogMetadataVO;
import cn.universal.persistence.entity.vo.IoTDeviceLogVO;
import cn.universal.persistence.mapper.IoTDeviceMapper;
import cn.universal.persistence.query.LogQuery;
import cn.universal.persistence.query.PageBean;
import jakarta.annotation.Resource;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeansException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.ApplicationContext;
import org.springframework.context.ApplicationContextAware;
import org.springframework.stereotype.Component;

/**
 * @author gitee.com/LiexIoT
 * @version 1.0
 * @since 2025/9/23
 */
@Component
@Slf4j
public class DefaultIoTDeviceLogService implements IIoTDeviceDataService, ApplicationContextAware {

  @Resource private IoTDeviceMapper ioTDeviceMapper;

  @Resource private IoTProductDeviceService iotProductDeviceService;
  private Map<String, IIoTDeviceLogService> policies = new ConcurrentHashMap<>();

  @Autowired
  @Qualifier("virtualScheduledExecutor")
  private ScheduledExecutorService scheduledExecutorService;

  private AtomicBoolean scheduled = new AtomicBoolean();
  // 灏介噺鍑忓皯锛岃浠栬蛋绱㈠紩
  private static final int LOG_MAX_SIZE = 200;

  // 1. 鍩虹闂撮殧锛堝浐瀹?2绉掞級
  private static final long BASE_INTERVAL = 12 * 1000;
  // 2. 鑺傜偣绾у亸绉昏寖鍥达紙0~8绉掞紝鎵撴暎闆嗙兢鑺傜偣鐨勫熀鍑嗘椂闂达級
  private static final int NODE_OFFSET_RANGE = 8000;
  // 3. 姣忔鎵ц鐨勯殢鏈烘姈鍔ㄨ寖鍥达紙卤200ms锛岄伩鍏嶉暱鏈熻繍琛屽悗瓒嬪悓锛?  private static final int RANDOM_JITTER_RANGE = 200;
  // 鑺傜偣涓撳睘鐨勫浐瀹氬亸绉婚噺锛堟瘡涓妭鐐瑰惎鍔ㄦ椂鐢熸垚涓€娆★級
  private long nodeFixedOffset;

  // 鍒濆鍖栬妭鐐瑰亸绉婚噺锛堟瀯閫犳柟娉曚腑鎵ц锛屼繚璇佹瘡涓妭鐐瑰敮涓€锛?  public DefaultIoTDeviceLogService() {
    // 鐢熸垚0~8000ms鐨勫浐瀹氬亸绉婚噺锛屼笉鍚岃妭鐐瑰惎鍔ㄦ椂鐢熸垚鐨勫€间笉鍚?    this.nodeFixedOffset = RandomUtil.randomInt(0, NODE_OFFSET_RANGE);
    log.info("褰撳墠鑺傜偣瀹氭椂浠诲姟鍩虹鍋忕Щ閲忥細{}ms", nodeFixedOffset);
  }

  private Set<String> devBoSet = new ConcurrentHashSet<>();

  @Override
  public void setApplicationContext(ApplicationContext applicationContext) throws BeansException {
    Map<String, IIoTDeviceLogService> beansOfType =
        applicationContext.getBeansOfType(IIoTDeviceLogService.class);
    beansOfType.forEach(
        (k, v) -> {
          policies.put(v.getPolicy().toLowerCase(), v);
        });
    if (scheduled.compareAndSet(false, true)) {
      // 4. 鍒濆寤惰繜 = 鑺傜偣鍥哄畾鍋忕Щ + 灏忚寖鍥撮殢鏈烘姈鍔紙棣栨鎵ц灏辨墦鏁ｏ級
      long initialDelay =
          nodeFixedOffset + RandomUtil.randomInt(-RANDOM_JITTER_RANGE, RANDOM_JITTER_RANGE);
      // 纭繚鍒濆寤惰繜涓嶄负璐熸暟
      initialDelay = Math.max(0, initialDelay);

      // 5. 寰幆闂撮殧 = 鍩虹闂撮殧 + 姣忔闅忔満鎶栧姩锛堥伩鍏嶅浐瀹氶棿闅旇秼鍚岋級
      scheduledExecutorService.scheduleWithFixedDelay(
          this::doOnline,
          initialDelay, // 鑺傜偣涓撳睘鍒濆寤惰繜锛屼繚璇侀泦缇ゅ惎鍔ㄦ椂涓嶅悓鏃舵墽琛?          BASE_INTERVAL + RandomUtil.randomInt(-RANDOM_JITTER_RANGE, RANDOM_JITTER_RANGE),
          TimeUnit.MILLISECONDS);
      // 涓洪泦缇ょ殑鑺傜偣涓嶅湪缁熶竴鏃堕棿缁欐暟鎹簱閫犳垚鍘嬪姏
      log.info(
          "褰撳墠鑺傜偣瀹氭椂浠诲姟宸插惎鍔紝鍒濆寤惰繜锛歿}ms锛屽惊鐜棿闅旓細{}ms",
          initialDelay,
          BASE_INTERVAL + RandomUtil.randomInt(-RANDOM_JITTER_RANGE, RANDOM_JITTER_RANGE));
    }
  }

  @Override
  public void saveDeviceLog(
      BaseUPRequest upRequest, IoTDeviceDTO ioTDeviceDTO, IoTProduct ioTProduct) {
    IIoTDeviceLogService logService =
        policies.getOrDefault(ioTProduct.getStorePolicy(), policies.get("none"));
    logService.saveDeviceLog(upRequest, ioTDeviceDTO, ioTProduct);
    // 濡傛灉鏄澶囩湡瀹炰笂鎶ユ暟鎹垨浜嬩欢锛屽鐞嗗湪绾跨姸鎬?    if (!IoTConstant.notDeviceDataReportEvent.contains(upRequest.getEvent())
        && MessageType.devReallyReport(upRequest.getMessageType())) {
      updateOnline(ioTDeviceDTO.getIotId());
    }
  }

  @Override
  public void saveDeviceLog(
      IoTDeviceLog ioTDeviceLog, IoTDeviceDTO ioTDeviceDTO, IoTProduct ioTProduct) {
    IIoTDeviceLogService logService =
        policies.getOrDefault(ioTProduct.getStorePolicy(), policies.get("none"));
    logService.saveDeviceLog(ioTDeviceLog, ioTDeviceDTO, ioTProduct);
    // 濡傛灉鏄澶囩湡瀹炰笂鎶ユ暟鎹垨浜嬩欢锛屽鐞嗗湪绾跨姸鎬?    if (!IoTConstant.notDeviceDataReportEvent.contains(ioTDeviceLog.getEvent())
        && MessageType.devReallyReport(MessageType.find(ioTDeviceLog.getMessageType()))) {
      updateOnline(ioTDeviceDTO.getIotId());
    }
  }

  @Override
  public PageBean<IoTDeviceLogVO> pageList(LogQuery logQuery) {
    IoTProduct product = iotProductDeviceService.getProduct(logQuery.getProductKey());
    IIoTDeviceLogService logService =
        policies.getOrDefault(product.getStorePolicy(), policies.get("none"));
    PageBean<IoTDeviceLogVO> ioTDeviceLogVOPageBean = logService.pageList(logQuery);
    if (CollectionUtil.isNotEmpty(ioTDeviceLogVOPageBean.getList())) {
      ioTDeviceLogVOPageBean.getList().stream()
          .forEach(
              ioTDeviceLogVO -> {
                if (ioTDeviceLogVO.getEvent() != null) {
                  String eventName =
                      iotProductDeviceService.getEventOrFunctionName(
                          ioTDeviceLogVO.getProductKey(), ioTDeviceLogVO.getEvent());
                  if (StrUtil.isNotBlank(eventName)) {
                    ioTDeviceLogVO.setEvent(ioTDeviceLogVO.getEvent() + " " + eventName);
                  }
                }
              });
    }
    return ioTDeviceLogVOPageBean;
  }

  @Override
  public IoTDeviceLogVO queryById(LogQuery logQuery) {
    IoTProduct product = iotProductDeviceService.getProduct(logQuery.getProductKey());
    IIoTDeviceLogService logService =
        policies.getOrDefault(product.getStorePolicy(), policies.get("none"));
    return logService.queryById(logQuery);
  }

  @Override
  public PageBean<IoTDeviceEvents> queryEventTotal(String productKey, String iotId) {
    IoTProduct product = iotProductDeviceService.getProduct(productKey);
    IIoTDeviceLogService logService =
        policies.getOrDefault(product.getStorePolicy(), policies.get("none"));
    return logService.queryEventTotal(productKey, iotId);
  }

  @Override
  public PageBean<IoTDeviceLogMetadataVO> queryLogMeta(LogQuery logQuery) {
    IoTProduct product = iotProductDeviceService.getProduct(logQuery.getProductKey());
    IIoTDeviceLogService logService =
        policies.getOrDefault(product.getStorePolicy(), policies.get("none"));
    return logService.queryLogMeta(logQuery);
  }

  private void updateOnline(String iotId) {
    if (devBoSet.size() < LOG_MAX_SIZE) {
      devBoSet.add(iotId);
    } else {
      log.warn("璁惧鏈€鍚庢洿鏂版椂闂磋揪鍒?000闃堝€?);
      // just write current devBoSet to file.
      doOnline();
      // after force writing, add accessLogData to current devBoSet
      devBoSet.add(iotId);
    }
  }

  public void flushLogBatch(Set<String> iotIds) {
    if (iotIds == null || iotIds.isEmpty()) {
      return;
    }
    try {
      ioTDeviceMapper.batchFlushLog(iotIds);
      log.info("鎵归噺鏇存柊鏈€鍚庨€氫俊鏃堕棿iotIds={}", iotIds);
    } catch (Exception e) {
      log.error("鎵归噺鏇存柊璁惧鏈€鍚庝竴娆￠€氫俊鏃堕棿寮傚父={}", e);
    }
  }

  private void doOnline() {
    // log.debug("寮€濮嬭繘琛岃澶囨渶鍚庡湪绾挎椂闂村鐞?);
    try {
      Set<String> snapshot;
      synchronized (devBoSet) {
        if (devBoSet.isEmpty()) {
          return;
        }
        snapshot = new HashSet<>(devBoSet);
        devBoSet.clear();
      }
      flushLogBatch(snapshot);
    } catch (Exception e) {
      log.error("鏇存柊璁惧鏈€鍚庝竴娆￠€氫俊鏃堕棿杩涚▼寮傚父={}", e);
    }
  }
}

