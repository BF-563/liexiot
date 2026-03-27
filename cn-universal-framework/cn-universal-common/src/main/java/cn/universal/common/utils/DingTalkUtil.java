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

import cn.hutool.core.codec.Base64;
import cn.hutool.core.util.StrUtil;
import cn.hutool.extra.spring.SpringUtil;
import cn.hutool.http.HttpUtil;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import java.net.URLEncoder;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import lombok.extern.slf4j.Slf4j;

@Slf4j
public class DingTalkUtil {

  //	@Value("${notice.dingTalk.dingTalk-addr}")
  private static final String token =
      "https://oapi.dingtalk.com/robot/send?access_token=f731085dd9ef094114794a0f5ff2cc09e017d18acea205415cc03039af472661";
  //	@Value("${notice.dingTalk.dingTalk-secret}")
  private static final String secret =
      "SEC34946b12a19f67f32f0e7a1a42b1ca110f6c2ddb224214ce474e594b025efd1e";
  //	@Value("${notice.dingTalk.sign}")
  private static final String mark = "platform Universal";
  private static Set<String> prodProfileActive =
      Stream.of("test", "test2", "prod").collect(Collectors.toSet());

  // 绗笁鏂硅皟鐢ㄥけ璐ラ拤閽夐€氱煡
  public static void send(String msg) {
    String actProfiles = SpringUtil.getActiveProfile();
    if (StrUtil.isBlank(actProfiles) || !prodProfileActive.contains(actProfiles)) {
      log.warn("闈炴寮忕幆澧冿紝涓鍙戦€侀拤閽夊憡璀?msg={}", msg);
      return;
    }
    try {
      String res = "";
      Long timestamp = System.currentTimeMillis();
      String stringToSign = timestamp + "\n" + secret;
      Mac mac = Mac.getInstance("HmacSHA256");
      mac.init(new SecretKeySpec(secret.getBytes("UTF-8"), "HmacSHA256"));
      byte[] signData = mac.doFinal(stringToSign.getBytes("UTF-8"));
      String sign = URLEncoder.encode(Base64.encode(signData), "UTF-8");
      String url = token + "&timestamp=" + timestamp + "&sign=" + sign;
      JSONObject jsonObject = new JSONObject();
      JSONObject text = new JSONObject();
      JSONObject at = new JSONObject();
      msg = mark + ":" + actProfiles + ":" + msg;
      jsonObject.set("msgtype", "text");
      text.set("content", msg);
      jsonObject.set("text", text);
      List<String> phone = new ArrayList<>();
      at.set("atMobiles", phone);
      jsonObject.set("at", at);
      String response = HttpUtil.post(url, JSONUtil.toJsonStr(jsonObject));
      JSONObject result = JSONUtil.parseObj(response);
      Integer errCode = result.getInt("errcode");
      if (errCode == 0) {
        res = "鎴愬姛";
      } else {
        switch (errCode) {
          case -1:
            res = "绯荤粺绻佸繖";
            break;
          case 88:
            res = "閴存潈寮傚父";
            break;
          case 404:
            res = "璇锋眰鐨刄RI鍦板潃涓嶅瓨鍦?;
            break;
          case 34015:
            res = "鍙戦€佺兢浼氳瘽娑堟伅澶辫触";
            break;
          case 34016:
            res = "浼氳瘽娑堟伅鐨勫唴瀹硅秴闀?;
            break;
          case 40001:
            res = "鑾峰彇access_token鏃禨ecret閿欒锛屾垨鑰卆ccess_token鏃犳晥";
            break;
          case 40002:
            res = "涓嶅悎娉曠殑鍑瘉绫诲瀷";
            break;
          default:
            res = result.getStr("errmsg");
            break;
        }
      }
      if (!"".equals(res) && !"鎴愬姛".equals(res)) {
        log.error("閽夐拤绯荤粺鐩戞祴鎺ㄩ€佸け璐ワ紝鍘熷洜{}", res);
      }
    } catch (Exception e) {
      log.error("閽夐拤璋冪敤寮傚父:", e);
    }
  }
}

