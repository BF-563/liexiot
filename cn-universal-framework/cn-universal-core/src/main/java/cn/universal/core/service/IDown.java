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

import cn.universal.common.domain.R;
import cn.universal.core.downlink.DownlinkContext;
import cn.universal.core.downlink.DownlinkInterceptorChain;
import cn.universal.core.message.UnifiedDownlinkCommand;

/** 锛堜笅琛岋級骞冲彴鍒拌澶?*/
public interface IDown {

  /** 鎵ц鏈嶅姟鍚嶇О */
  String name();

  /** 鎵ц鏈嶅姟code */
  String code();

  /**
   * 涓嬭澶勭悊锛堢粺涓€鍛戒护瀵硅薄锛?   * <p>杩欐槸鍞竴鐨勪笅琛屽叆鍙ｆ柟娉曪紝鎻愪緵绫诲瀷瀹夊叏鐨勫弬鏁颁紶閫?/p>
   * <p>姝ゆ柟娉曚細鑷姩搴旂敤鎷︽埅鍣ㄩ摼锛堝鏋滃凡閰嶇疆锛?/p>
   *
   * @param command 缁熶竴涓嬭鍛戒护瀵硅薄
   * @return 澶勭悊缁撴灉
   */
  default R doAction(UnifiedDownlinkCommand command) {
    // 妫€鏌ユ槸鍚﹀惎鐢ㄦ嫤鎴櫒妯″紡
    if (getInterceptorChain() != null) {
      // 鍚敤鎷︽埅鍣ㄦā寮?      DownlinkContext<?> context = createContext(command);
      context.setCommand(command); // 璁剧疆缁熶竴鍛戒护瀵硅薄
      return doActionWithInterceptors(context);
    } else {
      // 鏈惎鐢ㄦ嫤鎴櫒锛岀洿鎺ヨ皟鐢?doProcess锛堝悜鍚庡吋瀹癸級
      DownlinkContext<?> context = createContext(command);
      context.setCommand(command);
      context.setProtocolCode(code());
      context.setProtocolName(name());
      return doProcess(context);
    }
  }

  /** 浜у搧绾т笅琛屽鐞?*/
  default R downToThirdPlatform(String msg) {
    return null;
  }

  /**
   * 鍒涘缓涓嬭涓婁笅鏂?   * 鍩轰簬UnifiedDownlinkCommand鍒涘缓涓婁笅鏂囧璞?   *
   * @param command 缁熶竴涓嬭鍛戒护瀵硅薄
   * @return 涓嬭涓婁笅鏂?   */
  default DownlinkContext<?> createContext(UnifiedDownlinkCommand command) {
    DownlinkContext<?> context = new DownlinkContext<>();

    // 璁剧疆缁熶竴鍛戒护瀵硅薄
    context.setCommand(command);
    context.setRawMessage(command.toJson().toString());
    context.setJsonMessage(command.toJson());

    // 璁剧疆鍏抽敭淇℃伅鍒颁笂涓嬫枃
    context.setProductKey(command.getProductKey());
    context.setDeviceId(command.getDeviceId());
    context.setIotId(command.getIotId());

    return context;
  }

  /**
   * 鏍稿績澶勭悊鏂规硶锛堢敱瀛愮被瀹炵幇鍏蜂綋閫昏緫锛?姝ゆ柟娉曞湪鎷︽埅鍣ㄩ摼鎵ц瀹屾垚鍚庤璋冪敤 榛樿瀹炵幇锛氳皟鐢ㄥ師鏈夌殑 doAction 鏂规硶锛堝悜鍚庡吋瀹癸級
   *
   * @param context 涓嬭涓婁笅鏂?   * @return 澶勭悊缁撴灉
   */
  default R doProcess(DownlinkContext<?> context) {
    // 榛樿瀹炵幇锛氬悜鍚庡吋瀹癸紝璋冪敤鍘熸湁閫昏緫
    // 瀛愮被鍙互閲嶅啓姝ゆ柟娉曚互浣跨敤鎷︽埅鍣ㄦā寮?    return R.error("璇峰疄鐜?doProcess 鏂规硶鎴栭噸鍐?doAction 鏂规硶");
  }

  /**
   * 甯︽嫤鎴櫒鐨勪笅琛屽鐞嗘ā鏉挎柟娉?瀹氫箟浜嗗畬鏁寸殑鎵ц娴佺▼锛氬墠缃嫤鎴櫒 -> 涓疆鎷︽埅鍣?-> 鏍稿績澶勭悊 -> 鍚庣疆鎷︽埅鍣?   *
   * @param context 涓嬭涓婁笅鏂?   * @return 澶勭悊缁撴灉
   */
  default R doActionWithInterceptors(DownlinkContext<?> context) {
    DownlinkInterceptorChain chain = getInterceptorChain();
    Exception exception = null;

    try {
      // 璁板綍寮€濮嬫椂闂?      context.setStartTime(System.currentTimeMillis());
      context.setProtocolCode(code());
      context.setProtocolName(name());

      // 1. 鎵ц鍓嶇疆鎷︽埅鍣紙鍦ㄦ秷鎭浆鎹箣鍓嶏級
      if (chain != null && !chain.executePreInterceptors(context)) {
        return R.error("璇锋眰琚嫤鎴? " + context.getInterruptReason());
      }

      // 2. 鎵ц涓疆鎷︽埅鍣紙鍦ㄦ秷鎭浆鎹箣鍚庯紝鏍稿績澶勭悊涔嬪墠锛?      if (chain != null && !chain.executeMidInterceptors(context)) {
        return R.error("璇锋眰琚嫤鎴? " + context.getInterruptReason());
      }

      // 3. 鎵ц鏍稿績澶勭悊閫昏緫
      R result = doProcess(context);
      context.setResult(result);

      // 4. 鎵ц鍚庣疆鎷︽埅鍣?      if (chain != null) {
        chain.executePostInterceptors(context);
      }

      return result;

    } catch (Exception e) {
      exception = e;
      context.setException(e);
      return R.error("澶勭悊寮傚父: " + e.getMessage());
    } finally {
      // 璁板綍缁撴潫鏃堕棿
      context.setEndTime(System.currentTimeMillis());

      // 5. 瑙﹀彂瀹屾垚鎷︽埅鍣紙鏃犺鎴愬姛澶辫触閮戒細鎵ц锛?      if (chain != null) {
        chain.triggerAfterCompletion(context, exception);
      }
    }
  }

  /**
   * 鑾峰彇鎷︽埅鍣ㄩ摼锛堢敱Spring娉ㄥ叆锛?瀛愮被闇€瑕侀€氳繃渚濊禆娉ㄥ叆鎻愪緵鎷︽埅鍣ㄩ摼瀹炰緥 榛樿瀹炵幇锛氳繑鍥?null锛堜笉浣跨敤鎷︽埅鍣級
   *
   * @return 鎷︽埅鍣ㄩ摼
   */
  default DownlinkInterceptorChain getInterceptorChain() {
    // 榛樿杩斿洖 null锛宒oActionWithInterceptors 涓凡鍋?null 妫€鏌?    // 瀛愮被鍙互閲嶅啓姝ゆ柟娉曚互鍚敤鎷︽埅鍣?    return null;
  }

  /**
   * 淇濆瓨璁惧浜戠鎸囦护
   *
   * @param productKey 浜у搧key
   * @param deviceId 璁惧搴忓垪鍙?   */
  default void storeCommand(String productKey, String deviceId, Object data) {}
}

