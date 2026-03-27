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

package cn.universal.persistence.mapper;

import cn.universal.persistence.common.BaseMapper;
import cn.universal.persistence.entity.IoTUser;
import cn.universal.persistence.entity.bo.IoTUserBO;
import java.util.List;
 

public interface IoTUserMapper extends BaseMapper<IoTUser> {

  /**
   * 鏇存柊鐧诲綍鏃堕棿
   *
   * @param id 鐢ㄦ埛ID
   */
  int updateLoginDate(Long id);

  List<IoTUser> selectList(IoTUser iotUser);

  /**
   * 鏍规嵁鏉′欢鍒嗛〉鏌ヨ鏈凡閰嶇敤鎴疯鑹插垪琛?   *
   * @param user 鐢ㄦ埛淇℃伅
   * @return 鐢ㄦ埛淇℃伅闆嗗悎淇℃伅
   */
  public List<IoTUser> selectAllocatedList(IoTUserBO user);

  /**
   * 閫氳繃鐢ㄦ埛鎵嬫満鍙锋煡璇㈢敤鎴?   *
   * @param mobile 鐢ㄦ埛鎵嬫満鍙?   * @return 鐢ㄦ埛瀵硅薄淇℃伅
   */
  public IoTUser selectUserByMobile(String mobile);

  /**
   * 鏍规嵁鏉′欢鍒嗛〉鏌ヨ鏈垎閰嶇敤鎴疯鑹插垪琛?   *
   * @param user 鐢ㄦ埛淇℃伅
   * @return 鐢ㄦ埛淇℃伅闆嗗悎淇℃伅
   */
  public List<IoTUser> selectUnallocatedList(IoTUserBO user);

  

  int doAccountDisable();
}

