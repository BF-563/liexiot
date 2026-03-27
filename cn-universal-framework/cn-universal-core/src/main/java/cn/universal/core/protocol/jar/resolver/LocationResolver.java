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

package cn.universal.core.protocol.jar.resolver;

import cn.universal.common.exception.CodecException;

/**
 * Location 瑙ｆ瀽鍣ㄦ帴鍙? * 鐢ㄤ簬璇嗗埆鍜屽鐞嗕笉鍚岀被鍨嬬殑 location
 *
 * @author gitee.com/LiexIoT
 * @version 1.0
 * @since 2025/11/02
 */
public interface LocationResolver {
    /**
     * 鍒ゆ柇鏄惁鏀寔璇?location
     *
     * @param location location 鍊?     * @return 鏄惁鏀寔
     */
    boolean supports(String location);

    /**
     * 瑙ｆ瀽 location锛岃繑鍥炲疄闄呯殑缂栬В鐮佸櫒瀹炰緥
     *
     * @param location location 鍊?     * @param provider provider 绫诲悕
     * @return 缂栬В鐮佸櫒瀹炰緥锛屽鏋滄棤娉曡В鏋愯繑鍥?null
     * @throws CodecException 瑙ｆ瀽寮傚父
     */
    Object resolve(String location, String provider) throws CodecException;
}


