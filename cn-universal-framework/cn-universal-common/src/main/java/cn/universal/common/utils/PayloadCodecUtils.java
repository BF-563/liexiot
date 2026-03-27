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

package cn.universal.common.utils;

import cn.hutool.core.util.CharsetUtil;
import cn.hutool.core.util.HexUtil;
import cn.hutool.core.util.StrUtil;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

/**
 * Payload 缂栬В鐮佸伐鍏风被
 *
 * <p>鐢ㄤ簬鍗忚灞傜殑瀛楄妭鏁扮粍涓庡瓧绗︿覆涔嬮棿鐨勮浆鎹紝鏀寔 HEX 鍜?STRING 涓ょ缂栫爜鏂瑰紡
 *
 * <p>閫傜敤浜?TCP/MQTT/UDP 绛夊崗璁殑 payload 缂栬В鐮? *
 * @author gitee.com/LiexIoT
 * @version 2.0
 * @since 2025/12/05
 */
public class PayloadCodecUtils {

  private static final Map<String, PayloadCodec> codecs = new HashMap<>();

  static {
    register(new HexCodec());
    register(new StringCodec());
  }

  /**
   * 娉ㄥ唽缂栬В鐮佸櫒
   *
   * @param codec 缂栬В鐮佸櫒瀹炰緥
   */
  public static void register(PayloadCodec codec) {
    codecs.put(codec.getType(), codec);
  }

  /**
   * 鑾峰彇缂栬В鐮佸櫒
   *
   * @param codecType 缂栬В鐮佺被鍨嬶紙HEX/STRING锛?   * @return 缂栬В鐮佸櫒瀹炰緥
   */
  public static Optional<PayloadCodec> getCodec(String codecType) {
    return Optional.ofNullable(codecs.get(codecType));
  }

  /**
   * 瑙ｇ爜锛歜yte[] -> String
   *
   * @param codecType 缂栬В鐮佺被鍨嬶紙HEX/STRING锛?   * @param bytes 瀛楄妭鏁扮粍
   * @return 瑙ｇ爜鍚庣殑瀛楃涓?   */
  public static String decode(String codecType, byte[] bytes) {
    if (codecType == null || bytes == null) {
      return null;
    }
    return getCodec(codecType).map(codec -> codec.decode(bytes)).orElse(null);
  }

  /**
   * 缂栫爜锛歋tring -> byte[]
   *
   * @param codecType 缂栬В鐮佺被鍨嬶紙HEX/STRING锛?   * @param payload 瀛楃涓?   * @return 缂栫爜鍚庣殑瀛楄妭鏁扮粍
   */
  public static byte[] encode(String codecType, String payload) {
    if (codecType == null) {
      // 榛樿浣跨敤 STRING 缂栫爜
      return getCodec(CodecType.STRING.name()).map(codec -> codec.encode(payload)).orElse(null);
    }
    return getCodec(codecType).map(codec -> codec.encode(payload)).orElse(null);
  }

  /** Payload 缂栬В鐮佸櫒鎺ュ彛 */
  public interface PayloadCodec {

    /** 鑾峰彇缂栬В鐮佺被鍨嬫爣璇?*/
    String getType();

    /** 瑙ｇ爜锛歜yte[] -> String */
    String decode(byte[] bytes);

    /** 缂栫爜锛歋tring -> byte[] */
    byte[] encode(String payload);
  }

  /** HEX 缂栬В鐮佸櫒 */
  static class HexCodec implements PayloadCodec {

    @Override
    public String getType() {
      return CodecType.HEX.name();
    }

    @Override
    public String decode(byte[] bytes) {
      return HexUtil.encodeHexStr(bytes);
    }

    @Override
    public byte[] encode(String payload) {
      return HexUtil.decodeHex(payload);
    }
  }

  /** STRING 缂栬В鐮佸櫒锛圲TF-8锛?*/
  static class StringCodec implements PayloadCodec {

    @Override
    public String getType() {
      return CodecType.STRING.name();
    }

    @Override
    public String decode(byte[] bytes) {
      return StrUtil.str(bytes, CharsetUtil.UTF_8);
    }

    @Override
    public byte[] encode(String payload) {
      try {
        return StrUtil.isNotBlank(payload) ? payload.getBytes(CharsetUtil.UTF_8) : null;
      } catch (Exception e) {
      }
      return null;
    }
  }

  /** 缂栬В鐮佺被鍨嬫灇涓?*/
  public enum CodecType {
    /** HEX 16杩涘埗缂栫爜 */
    HEX,
    /** STRING UTF-8瀛楃涓茬紪鐮?*/
    STRING
  }
}

