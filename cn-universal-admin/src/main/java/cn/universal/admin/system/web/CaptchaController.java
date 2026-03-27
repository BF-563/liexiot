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

package cn.universal.admin.system.web;

import cn.hutool.captcha.AbstractCaptcha;
import cn.hutool.captcha.CaptchaUtil;
import cn.hutool.captcha.generator.RandomGenerator;
import cn.hutool.core.util.IdUtil;
import cn.universal.common.domain.R;
import cn.universal.common.utils.RSAUtils;
import jakarta.annotation.Resource;
import java.awt.Color;
import java.awt.Font;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.TimeUnit;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/** 楠岃瘉鐮佹搷浣滃鐞?*/
@RestController
@Slf4j
public class CaptchaController {

  @Resource private StringRedisTemplate stringRedisTemplate;

  // 鍙厤缃弬鏁?  private static final int WIDTH = 160;
  private static final int HEIGHT = 60;
  private static final int LENGTH = 4;
  private static final String FONT_NAME = "Arial";
  private static final int FONT_SIZE = 48;
  private static final Color BACKGROUND = Color.WHITE;
  private static final String CAPTCHA_TYPE = "circle"; // 鍙€? line/shear/circle

  /**
   * 鑾峰彇楠岃瘉鐮佸浘鐗囧拰鍏挜
   *
   * @param type 鍙€夊弬鏁帮紝楠岃瘉鐮佺被鍨?line/shear/circle)
   */
  @GetMapping("/getCaptchaCode")
  public R getCode(@RequestParam(value = "type", required = false) String type) throws IOException {
    Map<String, Object> map = new HashMap<>();
    String uuid = IdUtil.simpleUUID();
    String verifyKey = "captcha_codes:" + uuid;

    // 鐢熸垚楠岃瘉鐮?    AbstractCaptcha captcha = createCaptcha(type);
    captcha.createCode();
    stringRedisTemplate.opsForValue().set(verifyKey, captcha.getCode(), 2, TimeUnit.MINUTES);
    map.put("uuid", uuid);
    map.put("img", captcha.getImageBase64());

    // 鑾峰彇/鐢熸垚RSA鍏挜
    try {
      String publicKey = stringRedisTemplate.opsForValue().get("RSAPublicKey");
      if (publicKey == null) {
        RSAUtils.genKeyPair();
        String rsaPublicKey = RSAUtils.keyMap.get(0);
        String rsaPrivateKey = RSAUtils.keyMap.get(1);
        publicKey = rsaPublicKey;
        stringRedisTemplate.opsForValue().set("RSAPublicKey", rsaPublicKey, 24, TimeUnit.HOURS);
        stringRedisTemplate.opsForValue().set("RSAPrivateKey", rsaPrivateKey, 24, TimeUnit.HOURS);
      }
      map.put("key", publicKey);
    } catch (Exception e) {
      log.error("rsa瀵嗛挜鐢熸垚澶辫触,閿欒淇℃伅:{}", e.toString());
    }
    return R.ok(map);
  }

  /** 鍒涘缓楠岃瘉鐮佸璞★紝鏀寔澶氱绫诲瀷 */
  private AbstractCaptcha createCaptcha(String type) {
    String useType = (type == null || type.isEmpty()) ? CAPTCHA_TYPE : type;
    Font font = new Font(FONT_NAME, Font.BOLD, FONT_SIZE);
    AbstractCaptcha captcha;
    switch (useType) {
      case "circle":
        captcha = CaptchaUtil.createCircleCaptcha(WIDTH, HEIGHT, LENGTH, 20);
        break;
      case "shear":
        captcha = CaptchaUtil.createShearCaptcha(WIDTH, HEIGHT, LENGTH, 4);
        break;
      default:
        captcha = CaptchaUtil.createLineCaptcha(WIDTH, HEIGHT, LENGTH, 150);
        break;
    }
    captcha.setFont(font);
    captcha.setBackground(BACKGROUND);
    captcha.setGenerator(new RandomGenerator(LENGTH));
    return captcha;
  }
}

