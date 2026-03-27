/*
 *
 * Copyright (c) 2025, LiexIoT. All Rights Reserved.
 *
 * @Description: 鏈枃浠剁敱 gitee.com/LiexIoT 寮€鍙戝苟鎷ユ湁鐗堟潈,鏈粡鎺堟潈涓ョ鎿呰嚜鍟嗙敤銆佸鍒舵垨浼犳挱銆? * @Author: gitee.com/LiexIoT
 * @Email: wo8335224@gmail.com
 * @Wechat: outlookFil
 *
 *
 */

package cn.universal.core.downlink.converter;

import cn.universal.core.downlink.DownlinkContext;
import cn.universal.core.message.DownRequest;
import cn.universal.core.message.UnifiedDownlinkCommand;

/**
 * 涓嬭璇锋眰杞崲鍣ㄦ帴鍙? * 璐熻矗灏嗙粺涓€鐨刄nifiedDownlinkCommand杞崲涓哄崗璁壒瀹氱殑DownRequest瀵硅薄
 *
 * <p>璁捐鍘熷垯锛? * <ul>
 *   <li>鍗曚竴鑱岃矗锛氭瘡涓浆鎹㈠櫒鍙礋璐ｄ竴绉嶅崗璁殑杞崲</li>
 *   <li>鏃犵姸鎬侊細杞崲鍣ㄥ簲璇ユ槸鏃犵姸鎬佺殑锛屽彲浠ヨ澶氭澶嶇敤</li>
 *   <li>鍚戝悗鍏煎锛氳浆鎹㈠櫒搴旇鑳藉鐞嗘棫鏍煎紡鐨勬暟鎹?/li>
 *   <li>寮傚父澶勭悊锛氳浆鎹㈠け璐ュ簲璇ユ姏鍑烘槑纭殑寮傚父</li>
 * </ul>
 *
 * <p>瀹炵幇绀轰緥锛? * <pre>{@code
 * @Component("mqttConverter")
 * public class MQTTDownRequestConverter implements DownRequestConverter<MQTTDownRequest> {
 *
 *     @Override
 *     public MQTTDownRequest convert(UnifiedDownlinkCommand command, DownlinkContext<?> context) {
 *         MQTTDownRequest request = new MQTTDownRequest();
 *         // 鎵ц杞崲閫昏緫
 *         return request;
 *     }
 *
 *     @Override
 *     public String supportedProtocol() {
 *         return "MQTT";
 *     }
 * }
 * }</pre>
 *
 * <p>娉ㄦ剰锛氭硾鍨嬪弬鏁癟浣跨敤{@link DownRequest}浣滀负涓婄晫锛屼互淇濇寔鏍稿績妯″潡鐨勭嫭绔嬫€с€? * 瀹為檯浣跨敤鏃讹紝寤鸿浣跨敤{@link cn.universal.persistence.base.BaseDownRequest}鐨勫瓙绫汇€? *
 * @param <T> 鍗忚鐗瑰畾鐨凞ownRequest绫诲瀷锛堥€氬父鏄疊aseDownRequest鐨勫瓙绫伙級
 * @version 1.0
 * @since 2025/10/25
 */
public interface DownRequestConverter<T extends DownRequest> {

  /**
   * 杞崲缁熶竴鍛戒护涓哄崗璁壒瀹氳姹?   *
   * <p>杞崲杩囩▼搴旇鍖呮嫭锛?   * <ol>
   *   <li>澶嶅埗閫氱敤瀛楁锛坧roductKey銆乨eviceId绛夛級</li>
   *   <li>璁剧疆鍗忚鐗瑰畾瀛楁</li>
   *   <li>鎵ц缂栬В鐮侊紙濡傛灉闇€瑕侊級</li>
   *   <li>鍔犺浇浜у搧閰嶇疆</li>
   *   <li>鍔犺浇璁惧淇℃伅</li>
   * </ol>
   *
   * @param command 缁熶竴涓嬭鍛戒护瀵硅薄
   * @param context 涓嬭涓婁笅鏂囷紙鍙敤浜庡瓨鍌ㄤ腑闂寸粨鏋滐級
   * @return 鍗忚鐗瑰畾鐨勪笅琛岃姹傚璞?   * @throws IllegalArgumentException 鍙傛暟楠岃瘉澶辫触
   * @throws IllegalStateException 杞崲杩囩▼涓姸鎬佸紓甯?   */
  T convert(UnifiedDownlinkCommand command, DownlinkContext<?> context);

  /**
   * 鑾峰彇鏀寔鐨勫崗璁唬鐮?   *
   * <p>鍗忚浠ｇ爜搴旇涓巤@link cn.universal.core.service.IDown#code()}杩斿洖鍊间竴鑷?   *
   * @return 鍗忚浠ｇ爜锛堝锛歁QTT銆丠TTP銆乀CP銆乁DP绛夛級
   */
  String supportedProtocol();

  /**
   * 鑾峰彇杞崲鍣ㄤ紭鍏堢骇
   *
   * <p>褰撳涓浆鎹㈠櫒鏀寔鍚屼竴鍗忚鏃讹紝浼樺厛绾ч珮鐨勪細琚紭鍏堜娇鐢?   * <p>鏁板瓧瓒婂皬浼樺厛绾ц秺楂橈紝榛樿涓?00
   *
   * @return 浼樺厛绾э紙0-鏈€楂橈紝Integer.MAX_VALUE-鏈€浣庯級
   */
  default int getPriority() {
    return 100;
  }

  /**
   * 妫€鏌ユ槸鍚︽敮鎸佹寚瀹氱殑鍛戒护
   *
   * <p>榛樿瀹炵幇锛氭敮鎸佹墍鏈夊懡浠?   * <p>瀛愮被鍙互閲嶅啓姝ゆ柟娉曚互瀹炵幇鏇寸粏绮掑害鐨勬帶鍒?   *
   * @param command 缁熶竴涓嬭鍛戒护
   * @return true-鏀寔锛宖alse-涓嶆敮鎸?   */
  default boolean supports(UnifiedDownlinkCommand command) {
    return true;
  }

  /**
   * 杞崲鍓嶇殑棰勫鐞嗛挬瀛?   *
   * <p>鍦ㄦ墽琛宑onvert涔嬪墠璋冪敤锛屽彲鐢ㄤ簬锛?   * <ul>
   *   <li>鍙傛暟楠岃瘉</li>
   *   <li>鍙傛暟鏍囧噯鍖?/li>
   *   <li>鏃ュ織璁板綍</li>
   * </ul>
   *
   * @param command 缁熶竴涓嬭鍛戒护
   * @param context 涓嬭涓婁笅鏂?   */
  default void preConvert(UnifiedDownlinkCommand command, DownlinkContext<?> context) {
    // 榛樿绌哄疄鐜?  }

  /**
   * 杞崲鍚庣殑鍚庡鐞嗛挬瀛?   *
   * <p>鍦ㄦ墽琛宑onvert涔嬪悗璋冪敤锛屽彲鐢ㄤ簬锛?   * <ul>
   *   <li>缁撴灉楠岃瘉</li>
   *   <li>鏁版嵁澧炲己</li>
   *   <li>鏃ュ織璁板綍</li>
   * </ul>
   *
   * @param command 缁熶竴涓嬭鍛戒护
   * @param request 杞崲鍚庣殑璇锋眰瀵硅薄
   * @param context 涓嬭涓婁笅鏂?   */
  default void postConvert(
      UnifiedDownlinkCommand command, T request, DownlinkContext<?> context) {
    // 榛樿绌哄疄鐜?  }
}

