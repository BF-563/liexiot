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

package cn.universal.persistence.entity.dto;

import java.io.Serializable;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 浜у搧瀵煎嚭瀹屾暣鍖匘TO - 鍖呭惈浜у搧銆佸崗璁€佺綉缁滈厤缃€佺墿妯″瀷绛夊畬鏁翠俊鎭? * 鏀寔瀵煎嚭鍚庣洿鎺ュ鍏ヤ娇鐢紝鏃犻渶棰濆閰嶇疆
 *
 * @author LiexIoT
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProductExportPackageDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 瀵煎嚭鐗堟湰鍙凤紝鐢ㄤ簬鍏煎鎬ф鏌?*/
    private String exportVersion = "1.0";

    /** 瀵煎嚭鏃堕棿鎴?*/
    private Long exportTime;

    /** 瀵煎嚭鐢ㄦ埛ID */
    private String exportUserId;

    /** 浜у搧鍩烘湰淇℃伅 */
    private ProductInfoDTO product;

    /** 璁惧鍗忚淇℃伅锛堝鏋滄湁鑷畾涔夊崗璁級 */
    private DeviceProtocolDTO protocol;

    /** 缃戠粶閰嶇疆淇℃伅锛圱CP/MQTT绛夛級 */
    private NetworkConfigDTO network;

    /**
     * 浜у搧鍩烘湰淇℃伅
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ProductInfoDTO implements Serializable {
        
        /** 浜у搧缂栧彿 */
        private String productId;

        /** 浜у搧KEY - 瀵煎叆鏃朵細閲嶆柊鐢熸垚 */
        private String productKey;

        /** 浜у搧瀵嗛挜 - 瀵煎叆鏃朵細閲嶆柊鐢熸垚 */
        private String productSecret;

        /** 浜у搧鏍囩 */
        private String tags;

        /** 鎺ュ叆鏂瑰紡锛歵cp, mqtt, ctaiot, onenet绛?*/
        private String thirdPlatform;

        /** 绗笁鏂瑰钩鍙伴厤缃俊鎭?*/
        private String thirdConfiguration;

        /** 鍘傚晢缂栧彿 */
        private String companyNo;

        /** 鍒嗙被ID - 瀵煎叆鏃朵娇鐢ㄩ粯璁ゅ垎绫?00100 */
        private String classifiedId;

        /** 鍒嗙被鍚嶇О */
        private String classifiedName;

        /** 璁惧绫诲瀷: GATEWAY, DEVICE, GATEWAY_SUB_DEVICE */
        private String deviceNode;

        /** 鎵€灞炵綉鍏砅roductKey - 濡傛灉鏄瓙璁惧 */
        private String gwProductKey;

        /** 娑堟伅鍗忚 */
        private String messageProtocol;

        /** 浜у搧鍚嶇О */
        private String name;

        /** 浜у搧鐘舵€?*/
        private Byte state;

        /** 浜у搧鎻忚堪 */
        private String describe;

        /** 鏁版嵁瀛樺偍绛栫暐锛歮ysql, influxdb, iotdb绛?*/
        private String storePolicy;

        /** 浼犺緭鍗忚: TCP, MQTT, COAP, UDP */
        private String transportProtocol;

        /** 鍥剧墖鍦板潃 */
        private String photoUrl;

        /** 鍗忚閰嶇疆 */
        private String configuration;

        /** 鏁版嵁瀛樺偍绛栫暐閰嶇疆 */
        private String storePolicyConfiguration;

        /** 鐗╂ā鍨婮SON */
        private String metadata;

        /** 绗笁鏂瑰钩鍙颁骇鍝佷笅鍙戜俊鎭紙浠匔TWing绛夐渶瑕侊級 */
        private String thirdDownRequest;
    }

    /**
     * 璁惧鍗忚淇℃伅
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class DeviceProtocolDTO implements Serializable {
        
        /** 鍗忚鍚嶇О */
        private String name;

        /** 鍗忚鎻忚堪 */
        private String description;

        /** 鍗忚鐘舵€?*/
        private Byte state;

        /** 鍗忚绫诲瀷锛歮agic, jar绛?*/
        private String type;

        /** 鍗忚閰嶇疆锛堝寘鍚玡ncode/decode鑴氭湰锛?*/
        private String configuration;

        /** 鍗忚绀轰緥 */
        private String example;
    }

    /**
     * 缃戠粶閰嶇疆淇℃伅
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class NetworkConfigDTO implements Serializable {
        
        /** 缃戠粶绫诲瀷锛歍CP_SERVER, TCP_CLIENT, MQTT_SERVER, MQTT_CLIENT绛?*/
        private String type;

        /** 缃戠粶鍚嶇О */
        private String name;

        /** 缃戠粶鎻忚堪 */
        private String description;

        /** 缃戠粶鐘舵€?*/
        private Boolean state;

        /** 缃戠粶閰嶇疆JSON */
        private String configuration;
    }
}

