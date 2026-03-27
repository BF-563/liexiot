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

package cn.universal.security.service;

import cn.universal.persistence.entity.IoTUser;
import cn.universal.persistence.entity.bo.IoTUserBO;
import java.util.List;

/** 鐢ㄦ埛涓氬姟灞傛帴鍙?*/
public interface IoTUserService {

  /**
   * 鏌ヨ鐢ㄦ埛鍒楄〃
   *
   * @param ioTUser 鐢ㄦ埛淇℃伅
   * @return 鐢ㄦ埛淇℃伅闆嗗悎淇℃伅
   */
  List<IoTUser> selectUserList(IoTUser ioTUser);

  /**
   * 鏌ヨ宸插垎閰嶇敤鎴疯鑹插垪琛?   *
   * @param ioTUser 鐢ㄦ埛淇℃伅
   * @return 鐢ㄦ埛淇℃伅闆嗗悎淇℃伅
   */
  List<IoTUser> selectAllocatedList(IoTUserBO ioTUser);

  /**
   * 鏍规嵁鏉′欢鍒嗛〉鏌ヨ鏈垎閰嶇敤鎴疯鑹插垪琛?   *
   * @param ioTUserBO 鐢ㄦ埛淇℃伅BO
   * @return 鐢ㄦ埛淇℃伅闆嗗悎淇℃伅
   */
  List<IoTUser> selectUnallocatedList(IoTUserBO ioTUserBO);

  /**
   * 閫氳繃鐢ㄦ埛鍚嶆煡璇㈢敤鎴?   *
   * @param userName 鐢ㄦ埛鍚?   * @return 鐢ㄦ埛瀵硅薄淇℃伅
   */
  IoTUser selectUserByUserName(String userName);

  /**
   * 閫氳繃鐢ㄦ埛ID鏌ヨ鐢ㄦ埛
   *
   * @param userId 鐢ㄦ埛ID
   * @return 鐢ㄦ埛瀵硅薄淇℃伅
   */
  IoTUser selectUserById(Long userId);

  /**
   * 閫氳繃鐢ㄦ埛鎵嬫満鍙锋煡璇㈢敤鎴?   *
   * @param mobile 鐢ㄦ埛鎵嬫満鍙?   * @return 鐢ㄦ埛瀵硅薄淇℃伅
   */
  IoTUser selectUserByMobile(String mobile);

  /**
   * 閫氳繃鐢ㄦ埛unionId鏌ヨ鐢ㄦ埛
   *
   * @param
   * @return 鐢ㄦ埛瀵硅薄淇℃伅
   */
  IoTUser selectUserByUnionId(String unionId);

  /**
   * 鏌ヨ鐢ㄦ埛
   *
   * @param ioTUser 鏌ヨ鏉′欢
   * @return
   */
  IoTUser queryOne(IoTUser ioTUser);

  /**
   * 鏍￠獙鐢ㄦ埛鍚嶇О鏄惁鍞竴
   *
   * @param ioTUser 鐢ㄦ埛
   * @return 缁撴灉
   */
  String checkUserNameUnique(IoTUser ioTUser);

  /**
   * 鏍￠獙鎵嬫満鍙风爜鏄惁鍞竴
   *
   * @param ioTUser 鐢ㄦ埛
   * @return 缁撴灉
   */
  String checkPhoneUnique(IoTUser ioTUser);

  /**
   * 鏍￠獙鐢ㄦ埛鏄惁鍏佽鎿嶄綔
   *
   * @param ioTUser 鐢ㄦ埛淇℃伅
   */
  void checkUserAllowed(IoTUser ioTUser);

  /**
   * 鏂板鐢ㄦ埛淇℃伅
   *
   * @param ioTUserBO 鐢ㄦ埛淇℃伅
   * @return 缁撴灉
   */
  int insertUser(IoTUserBO ioTUserBO);

  /**
   * 淇敼鐢ㄦ埛淇℃伅
   *
   * @param ioTUserBO 鐢ㄦ埛淇℃伅
   * @return 缁撴灉
   */
  int updateUser(IoTUserBO ioTUserBO);

  void updateUserById(IoTUser iotUser);

  /**
   * 鐢ㄦ埛鎺堟潈瑙掕壊
   *
   * @param unionId 鐢ㄦ埛ID
   * @param roleIds 瑙掕壊缁?   */
  public void insertUserAuth(String unionId, Long[] roleIds);

  /**
   * 閫氳繃鐢ㄦ埛ID鍒犻櫎鐢ㄦ埛
   *
   * @param userId 鐢ㄦ埛ID
   * @return 缁撴灉
   */
  int deleteUserById(Long userId);

  /**
   * 鎵归噺鍒犻櫎鐢ㄦ埛淇℃伅
   *
   * @param userIds 闇€瑕佸垹闄ょ殑鐢ㄦ埛ID
   * @return 缁撴灉
   */
  int deleteUserByIds(Long[] userIds);
}

