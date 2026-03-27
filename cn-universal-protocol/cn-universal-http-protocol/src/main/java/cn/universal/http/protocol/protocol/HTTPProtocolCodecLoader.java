package cn.universal.http.protocol.protocol;

import cn.universal.common.exception.CodecException;
import cn.universal.core.protocol.loader.IProtocolCodecLoader;
import cn.universal.core.protocol.support.ProtocolCodecSupport.CodecMethod;
import cn.universal.http.protocol.enums.HTTPCodecMethod;

/**
 * HTTP鍗忚缂栬В鐮佸姞杞藉櫒鎺ュ彛
 *
 * <p>缁ф壙閫氱敤鍗忚鍔犺浇鍣ㄦ帴鍙ｏ紝鍚屾椂淇濇寔HTTP鐗规湁鐨勬柟娉? *
 * @author gitee.com/LiexIoT
 * @version 1.0
 * @since 2025/01/20
 */
public interface HTTPProtocolCodecLoader extends IProtocolCodecLoader {

  /**
   * 鍔犺浇HTTP鍗忚缂栬В鐮佸櫒
   *
   * @param definition HTTP鍗忚鏀寔瀹氫箟
   * @param codecMethod HTTP缂栬В鐮佹柟娉?   * @throws CodecException 缂栬В鐮佸紓甯?   */
  default void load(HTTPProtocolSupportDefinition definition, HTTPCodecMethod codecMethod)
      throws CodecException {
    load(definition.getProductKey(), codecMethod.toUnifiedMethod());
  }

  /** HTTP缂栬В鐮佹搷浣?- 娣诲姞 */
  default String codecAdd(String productKey, String payload) throws CodecException {
    return execute(productKey, payload, CodecMethod.codecAdd);
  }

  /** HTTP缂栬В鐮佹搷浣?- 鍒犻櫎 */
  default String codecDelete(String productKey, String payload) throws CodecException {
    return execute(productKey, payload, CodecMethod.codecDelete);
  }

  /** HTTP缂栬В鐮佹搷浣?- 鏇存柊 */
  default String codecUpdate(String productKey, String payload) throws CodecException {
    return execute(productKey, payload, CodecMethod.codecUpdate);
  }

  /** HTTP缂栬В鐮佹搷浣?- 鏌ヨ */
  default String codecQuery(String productKey, String payload) throws CodecException {
    return execute(productKey, payload, CodecMethod.codecQuery);
  }

  /** HTTP缂栫爜鎿嶄綔 */
  default String encode(String productKey, String payload) throws CodecException {
    return execute(productKey, payload, CodecMethod.encode);
  }

  /** HTTP瑙ｇ爜鎿嶄綔 */
  default String decode(String productKey, String payload) throws CodecException {
    return execute(productKey, payload, CodecMethod.decode);
  }
}

