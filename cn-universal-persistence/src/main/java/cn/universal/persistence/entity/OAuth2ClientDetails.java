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

package cn.universal.persistence.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.io.Serializable;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

@Table(name = "oauth_client_details")
@Entity
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Accessors(chain = true)
public class OAuth2ClientDetails implements Serializable {

  /** 瀹㈡埛绔爣璇?*/
  @Id
  @Column(name = "client_id")
  private String clientId;

  /** 璧勬簮鏍囪瘑 */
  @Column(name = "resource_ids")
  private String resourceIds;

  /** 瀹㈡埛绔閽?*/
  @Column(name = "client_secret")
  private String clientSecret;

  private String scope;

  /**
   * 鎺堟潈绫诲瀷 Authorization_code锛氭巿鏉冪爜妯″紡 refresh_token锛氬埛鏂皌oken password锛氬瘑鐮佹ā寮?implicit锛氶殣绉佹巿鏉冩ā寮?   * client_credentials锛氬鎴风妯″紡
   */
  @Column(name = "Authorized_grant_types")
  private String AuthorizedGrantTypes;

  /** 鎺堟潈鎴愬姛鍚庡洖璋僓RL */
  @Column(name = "web_server_redirect_uri")
  private String webServerRedirectUri;

  private String Authorities;

  /** 璁块棶浠ょ墝鐨勬湁鏁堟椂闂?*/
  @Column(name = "access_token_validity")
  private Integer accessTokenValidity;

  /** 鍒锋柊浠ょ墝鐨勬湁鏁堟椂闂?*/
  @Column(name = "refresh_token_validity")
  private Integer refreshTokenValidity;

  /** 棰濆鐨勪俊鎭紝澶囩敤 */
  @Column(name = "additional_information")
  private String additionalInformation;

  /** 鑷姩鎵瑰噯鏍囪瘑锛?浠ｈ〃涓嶆樉绀烘巿鏉冮〉闈?1鏄剧ず鎺堟潈椤甸潰 */
  private String autoapprove;

  /** 鐢ㄦ埛鍚?*/
  private String username;

  /** 瀵嗙爜 */
  private String password;

  /** 鍞竴鏍囪瘑 */
  @Column(name = "iot_union_id")
  private String iotUnionId;

  private static final long serialVersionUID = 1L;

  /**
   * 鑾峰彇瀹㈡埛绔爣璇?   *
   * @return client_id - 瀹㈡埛绔爣璇?   */
  public String getClientId() {
    return clientId;
  }

  /**
   * 璁剧疆瀹㈡埛绔爣璇?   *
   * @param clientId 瀹㈡埛绔爣璇?   */
  public void setClientId(String clientId) {
    this.clientId = clientId;
  }

  /**
   * 鑾峰彇璧勬簮鏍囪瘑
   *
   * @return resource_ids - 璧勬簮鏍囪瘑
   */
  public String getResourceIds() {
    return resourceIds;
  }

  /**
   * 璁剧疆璧勬簮鏍囪瘑
   *
   * @param resourceIds 璧勬簮鏍囪瘑
   */
  public void setResourceIds(String resourceIds) {
    this.resourceIds = resourceIds;
  }

  /**
   * 鑾峰彇瀹㈡埛绔閽?   *
   * @return client_secret - 瀹㈡埛绔閽?   */
  public String getClientSecret() {
    return clientSecret;
  }

  /**
   * 璁剧疆瀹㈡埛绔閽?   *
   * @param clientSecret 瀹㈡埛绔閽?   */
  public void setClientSecret(String clientSecret) {
    this.clientSecret = clientSecret;
  }

  /**
   * @return scope
   */
  public String getScope() {
    return scope;
  }

  /**
   * @param scope
   */
  public void setScope(String scope) {
    this.scope = scope;
  }

  /**
   * 鑾峰彇鎺堟潈绫诲瀷 Authorization_code锛氭巿鏉冪爜妯″紡 refresh_token锛氬埛鏂皌oken password锛氬瘑鐮佹ā寮?implicit锛氶殣绉佹巿鏉冩ā寮?   * client_credentials锛氬鎴风妯″紡
   *
   * @return Authorized_grant_types - 鎺堟潈绫诲瀷 Authorization_code锛氭巿鏉冪爜妯″紡 refresh_token锛氬埛鏂皌oken
   *     password锛氬瘑鐮佹ā寮?implicit锛氶殣绉佹巿鏉冩ā寮?client_credentials锛氬鎴风妯″紡
   */
  public String getAuthorizedGrantTypes() {
    return AuthorizedGrantTypes;
  }

  /**
   * 璁剧疆鎺堟潈绫诲瀷 Authorization_code锛氭巿鏉冪爜妯″紡 refresh_token锛氬埛鏂皌oken password锛氬瘑鐮佹ā寮?implicit锛氶殣绉佹巿鏉冩ā寮?   * client_credentials锛氬鎴风妯″紡
   *
   * @param AuthorizedGrantTypes 鎺堟潈绫诲瀷 Authorization_code锛氭巿鏉冪爜妯″紡 refresh_token锛氬埛鏂皌oken password锛氬瘑鐮佹ā寮?   *     implicit锛氶殣绉佹巿鏉冩ā寮?client_credentials锛氬鎴风妯″紡
   */
  public void setAuthorizedGrantTypes(String AuthorizedGrantTypes) {
    this.AuthorizedGrantTypes = AuthorizedGrantTypes;
  }

  /**
   * 鑾峰彇鎺堟潈鎴愬姛鍚庡洖璋僓RL
   *
   * @return web_server_redirect_uri - 鎺堟潈鎴愬姛鍚庡洖璋僓RL
   */
  public String getWebServerRedirectUri() {
    return webServerRedirectUri;
  }

  /**
   * 璁剧疆鎺堟潈鎴愬姛鍚庡洖璋僓RL
   *
   * @param webServerRedirectUri 鎺堟潈鎴愬姛鍚庡洖璋僓RL
   */
  public void setWebServerRedirectUri(String webServerRedirectUri) {
    this.webServerRedirectUri = webServerRedirectUri;
  }

  /**
   * @return Authorities
   */
  public String getAuthorities() {
    return Authorities;
  }

  /**
   * @param Authorities
   */
  public void setAuthorities(String Authorities) {
    this.Authorities = Authorities;
  }

  /**
   * 鑾峰彇璁块棶浠ょ墝鐨勬湁鏁堟椂闂?   *
   * @return access_token_validity - 璁块棶浠ょ墝鐨勬湁鏁堟椂闂?   */
  public Integer getAccessTokenValidity() {
    return accessTokenValidity;
  }

  /**
   * 璁剧疆璁块棶浠ょ墝鐨勬湁鏁堟椂闂?   *
   * @param accessTokenValidity 璁块棶浠ょ墝鐨勬湁鏁堟椂闂?   */
  public void setAccessTokenValidity(Integer accessTokenValidity) {
    this.accessTokenValidity = accessTokenValidity;
  }

  /**
   * 鑾峰彇鍒锋柊浠ょ墝鐨勬湁鏁堟椂闂?   *
   * @return refresh_token_validity - 鍒锋柊浠ょ墝鐨勬湁鏁堟椂闂?   */
  public Integer getRefreshTokenValidity() {
    return refreshTokenValidity;
  }

  /**
   * 璁剧疆鍒锋柊浠ょ墝鐨勬湁鏁堟椂闂?   *
   * @param refreshTokenValidity 鍒锋柊浠ょ墝鐨勬湁鏁堟椂闂?   */
  public void setRefreshTokenValidity(Integer refreshTokenValidity) {
    this.refreshTokenValidity = refreshTokenValidity;
  }

  /**
   * 鑾峰彇棰濆鐨勪俊鎭紝澶囩敤
   *
   * @return additional_information - 棰濆鐨勪俊鎭紝澶囩敤
   */
  public String getAdditionalInformation() {
    return additionalInformation;
  }

  /**
   * 璁剧疆棰濆鐨勪俊鎭紝澶囩敤
   *
   * @param additionalInformation 棰濆鐨勪俊鎭紝澶囩敤
   */
  public void setAdditionalInformation(String additionalInformation) {
    this.additionalInformation = additionalInformation;
  }

  /**
   * 鑾峰彇鑷姩鎵瑰噯鏍囪瘑锛?浠ｈ〃涓嶆樉绀烘巿鏉冮〉闈?1鏄剧ず鎺堟潈椤甸潰
   *
   * @return autoapprove - 鑷姩鎵瑰噯鏍囪瘑锛?浠ｈ〃涓嶆樉绀烘巿鏉冮〉闈?1鏄剧ず鎺堟潈椤甸潰
   */
  public String getAutoapprove() {
    return autoapprove;
  }

  /**
   * 璁剧疆鑷姩鎵瑰噯鏍囪瘑锛?浠ｈ〃涓嶆樉绀烘巿鏉冮〉闈?1鏄剧ず鎺堟潈椤甸潰
   *
   * @param autoapprove 鑷姩鎵瑰噯鏍囪瘑锛?浠ｈ〃涓嶆樉绀烘巿鏉冮〉闈?1鏄剧ず鎺堟潈椤甸潰
   */
  public void setAutoapprove(String autoapprove) {
    this.autoapprove = autoapprove;
  }

  /**
   * 鑾峰彇鐢ㄦ埛鍚?   *
   * @return username - 鐢ㄦ埛鍚?   */
  public String getUsername() {
    return username;
  }

  /**
   * 璁剧疆鐢ㄦ埛鍚?   *
   * @param username 鐢ㄦ埛鍚?   */
  public void setUsername(String username) {
    this.username = username;
  }

  /**
   * 鑾峰彇瀵嗙爜
   *
   * @return password - 瀵嗙爜
   */
  public String getPassword() {
    return password;
  }

  /**
   * 璁剧疆瀵嗙爜
   *
   * @param password 瀵嗙爜
   */
  public void setPassword(String password) {
    this.password = password;
  }

  /**
   * 鑾峰彇鍞竴鏍囪瘑
   *
   * @return iot_union_id - 鍞竴鏍囪瘑
   */
  public String getIotUnionId() {
    return iotUnionId;
  }

  /**
   * 璁剧疆鍞竴鏍囪瘑
   *
   * @param iotUnionId 鍞竴鏍囪瘑
   */
  public void setIotUnionId(String iotUnionId) {
    this.iotUnionId = iotUnionId;
  }
}

