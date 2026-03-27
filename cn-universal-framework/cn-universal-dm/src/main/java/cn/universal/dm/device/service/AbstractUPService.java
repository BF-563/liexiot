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

package cn.universal.dm.device.service;

import cn.hutool.core.util.IdUtil;
import cn.universal.common.constant.IoTConstant;
import cn.universal.core.message.UPRequest;
import cn.universal.core.service.ICodecService;
import cn.universal.core.service.IUP;
import java.util.List;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;

/**
 * 涓婅娑堟伅宸ュ叿鎶借薄绫伙紝鎻愪緵缁熶竴鐨勬秷鎭紪瑙ｇ爜銆佸崗璁鐞嗗強璇锋眰杞彂鑳藉姏銆?瀛愮被闇€瀹炵幇娑堟伅瑙ｆ瀽閫昏緫锛屽苟澶勭悊鐗瑰畾绫诲瀷鐨勪笂琛岃姹傦紙濡傝澶囨敞鍐屻€佹暟鎹笂鎶ョ瓑锛夈€? *
 * @param <T> 娉涘瀷鍙傛暟锛屼唬琛ㄥ叿浣撶殑涓婅璇锋眰绫诲瀷锛岄渶缁ф壙鑷?{@link UPRequest}
 * @author gitee.com/LiexIoT
 * @version 1.0
 * @since 2020/10/21
 */
@Slf4j
public abstract class AbstractUPService<T extends UPRequest> extends AbstratIoTService
    implements IUP {

  @Autowired protected ICodecService codecService;

  /** 娑堟伅杞崲 */
  protected abstract List<T> convert(String request);

  @Override
  @Async
  public void asyncUP(String request) {
    String traceId = IdUtil.fastSimpleUUID();
    MDC.put(IoTConstant.TRACE_ID, traceId);

    Thread currentThread = Thread.currentThread();
    String threadInfo =
        String.format(
            "%s(id=%d)",
            currentThread.getName().isEmpty()
                ? "VirtualThread-" + currentThread.getId()
                : currentThread.getName(),
            currentThread.getId());

    long startTime = System.currentTimeMillis();
    log.info(
        "寮傛寮€濮?- 缁勪欢鍚?{}, 绾跨▼={}, TraceId={}, 寮€濮嬫椂闂?{}, 涓婅娑堟伅={}",
        currentComponent(),
        threadInfo,
        traceId,
        startTime,
        request);

    try {
      // 妯℃嫙涓€浜涘鐞嗘椂闂存潵瑙傚療骞跺彂鏁堟灉
      //      Thread.sleep(3000); // 3绉掑鐞嗘椂闂?      realUPAction(request);

      long endTime = System.currentTimeMillis();
      log.info(
          "寮傛瀹屾垚 - 缁勪欢鍚?{}, 绾跨▼={}, TraceId={}, 缁撴潫鏃堕棿={}, 鑰楁椂={}ms",
          currentComponent(),
          threadInfo,
          traceId,
          endTime,
          (endTime - startTime));
    } catch (Exception e) {
      log.warn("寮傛澶勭悊琚腑鏂?- TraceId={}", traceId);
    } finally {
      MDC.remove(IoTConstant.TRACE_ID);
    }
  }

  // 娴嬭瘯鏂规硶锛氭ā鎷熺畝鍗曠殑寮傛澶勭悊
  @Async("virtualThreadExecutor")
  public void testAsync(String message) {
    Thread currentThread = Thread.currentThread();
    String threadInfo =
        String.format(
            "%s(id=%d)",
            currentThread.getName().isEmpty()
                ? "VirtualThread-" + currentThread.getId()
                : currentThread.getName(),
            currentThread.getId());

    log.info("娴嬭瘯寮傛寮€濮?- 绾跨▼={}, 娑堟伅={}", threadInfo, message);

    try {
      // 妯℃嫙澶勭悊鏃堕棿锛屼絾涓嶉樆濉?      Thread.sleep(2000);
    } catch (InterruptedException e) {
      Thread.currentThread().interrupt();
    }

    log.info("娴嬭瘯寮傛瀹屾垚 - 绾跨▼={}, 娑堟伅={}", threadInfo, message);
  }

  protected abstract Object realUPAction(String upMsg);

  /** 褰撳墠iot缁勪欢鍚嶇О */
  protected abstract String currentComponent();
}

