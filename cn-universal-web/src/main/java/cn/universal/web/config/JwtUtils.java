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

package cn.universal.web.config;

import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;

/** JWT 宸ュ叿绫?- 绠€鍖栫増鏈?浣跨敤 Spring Authorization Server 鍐呯疆鐨?JWT 鍔熻兘 */
@Component
public class JwtUtils {

  /** 楠岃瘉 token 鏄惁鏈夋晥 娉ㄦ剰锛氬疄闄呯殑 JWT 楠岃瘉鐢?Spring Authorization Server 澶勭悊 */
  public Boolean validateToken(String token) {
    // 杩欓噷鍙互娣诲姞棰濆鐨勯獙璇侀€昏緫
    // 瀹為檯鐨?JWT 楠岃瘉鐢?Spring Authorization Server 鐨?JWT 瑙ｇ爜鍣ㄥ鐞?    return token != null && !token.isEmpty();
  }

  /** 浠?token 涓彁鍙栫敤鎴峰悕 娉ㄦ剰锛氬疄闄呯殑 JWT 瑙ｆ瀽鐢?Spring Authorization Server 澶勭悊 */
  public String extractUsername(String token) {
    // 杩欓噷鍙互娣诲姞棰濆鐨勮В鏋愰€昏緫
    // 瀹為檯鐨?JWT 瑙ｆ瀽鐢?Spring Authorization Server 澶勭悊
    return null;
  }

  /** 鐢熸垚鑷畾涔?claims */
  public Map<String, Object> generateClaims(UserDetails userDetails) {
    Map<String, Object> claims = new HashMap<>();
    claims.put("username", userDetails.getUsername());
    claims.put("Authorities", userDetails.getAuthorities());
    claims.put("created", new Date());
    return claims;
  }
}

