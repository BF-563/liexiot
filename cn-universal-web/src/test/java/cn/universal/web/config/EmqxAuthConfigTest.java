package cn.universal.web.config;

import static org.junit.jupiter.api.Assertions.*;

import cn.universal.web.service.EmqxAuthService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.test.context.ActiveProfiles;

/**
 * EMQX 璁よ瘉閰嶇疆娴嬭瘯绫? *
 * @author gitee.com/LiexIoT
 * @version 1.0
 * @since 2025/1/20
 */
@SpringBootTest
@ActiveProfiles("test")
class EmqxAuthConfigTest {

  @Autowired private EmqxAuthService emqxAuthService;

  @Autowired private BCryptPasswordEncoder bCryptPasswordEncoder;

  @Test
  void testEmqxAuthServiceBean() {
    assertNotNull(emqxAuthService, "EmqxAuthService Bean 搴旇琚纭垱寤?);
  }

  @Test
  void testBCryptPasswordEncoderBean() {
    assertNotNull(bCryptPasswordEncoder, "BCryptPasswordEncoder Bean 搴旇琚纭垱寤?);
  }

  @Test
  void testPasswordEncoding() {
    String rawPassword = "testPassword123";
    String encodedPassword = bCryptPasswordEncoder.encode(rawPassword);

    assertNotNull(encodedPassword, "缂栫爜鍚庣殑瀵嗙爜涓嶅簲璇ヤ负绌?);
    assertNotEquals(rawPassword, encodedPassword, "缂栫爜鍚庣殑瀵嗙爜搴旇涓庡師濮嬪瘑鐮佷笉鍚?);
    assertTrue(bCryptPasswordEncoder.matches(rawPassword, encodedPassword), "瀵嗙爜鍖归厤搴旇鎴愬姛");
  }
}

