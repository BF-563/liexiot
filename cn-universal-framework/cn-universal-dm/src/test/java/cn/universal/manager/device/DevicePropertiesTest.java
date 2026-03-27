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

package cn.universal.manager.device;

import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import cn.universal.core.metadata.AbstractFunctionMetadata;
import cn.universal.core.metadata.DeviceMetadata;
import cn.universal.dm.device.entity.IoTDevicePropertiesBO;
import java.util.Optional;
import org.junit.Test;

/**
 * @author gitee.com/LiexIoT
 * @version 1.0
 * @since 2025/11/19
 */
public class DevicePropertiesTest {

  @Test
  public void metaProperties() {
    String str =
        "{\"events\":[{\"id\":\"offline\",\"name\":\"涓嬬嚎\",\"expands\":{\"level\":\"warn\"},"
            + "\"valueType\":{\"type\":\"string\",\"expands\":{\"maxLength\":\"50\"}}}],"
            + "\"properties\":[{\"id\":\"smokeConcentration\",\"name\":\"鐑熼浘娴撳害\",\"valueType\":{\"type\":\"int\","
            + "\"unit\":\"%\"}},{\"id\":\"greateValue\",\"name\":\"鏄惁瓒呮爣\",\"valueType\":{\"type\":\"boolean\"},"
            + "\"description\":\"鏄垨鑰呭惁\"},{\"id\":\"onlineStatus\",\"name\":\"寮€鍚姸鎬乗",\"valueType\":{\"type\":\"enum\","
            + "\"elements\":[{\"id\":\"open\",\"value\":\"0\",\"text\":\"寮€鍚痋"},{\"id\":\"close\",\"value\":\"1\","
            + "\"text\":\"鍏抽棴\"}]}}],\"functions\":[{\"id\":\"ConfigurationFunction\",\"name\":\"涓嬪彂閰嶇疆淇℃伅\",\"output\":{},"
            + "\"inputs\":[{\"id\":\"deviceRestart\",\"name\":\"璁惧妯″紡\",\"valueType\":{\"type\":\"enum\","
            + "\"elements\":[{\"text\":\"鍒跺喎\",\"value\":\"0\",\"id\":0},{\"id\":2,\"value\":\"1\",\"text\":\"鍒剁儹\"},"
            + "{\"id\":3,\"value\":\"2\",\"text\":\"閫氶\"}]},\"description\":\"璁惧閲嶅惎涓?鏈夋晥\"}]}],\"tags\":[]}";
    JSONObject json = JSONUtil.parseObj(str);
    DeviceMetadata data = new DeviceMetadata(json);
    Optional<AbstractFunctionMetadata> deviceIOTFunction =
        data.getFunction("ConfigurationFunction");
    System.out.println(JSONUtil.toJsonStr(deviceIOTFunction.get().getInputs()));
    IoTDevicePropertiesBO entity = new IoTDevicePropertiesBO();
    entity.withValue(data.getPropertyOrNull("onlineStatus"), 1);
    System.out.println(JSONUtil.toJsonStr(entity));

    IoTDevicePropertiesBO greateValue = new IoTDevicePropertiesBO();
    greateValue.withValue(data.getPropertyOrNull("greateValue"), "true");
    System.out.println(JSONUtil.toJsonStr(greateValue));
  }

  @Test
  public void rwMode() {
    String metadata =
        """
    {"events":[{"id":"online","name":"涓婄嚎","valueType":{"type":"string"}},{"id":"offline","name":"涓嬬嚎","valueType":{"type":"string"}},{"config":false,"expands":{"level":"urgent"},"id":"higher_temp","name":"楂樻俯棰勮","valueType":{"expands":{"maxLength":"50"},"type":"string"}}],"functions":[{"config":false,"description":"姘村喎闄嶆俯","id":"coolDown","inputs":[{"id":"waterLevel","name":"娴囨按閲?,"valueType":{"precision":"2","type":"float","unit":"cm鲁"}}],"name":"闄嶆俯","output":{}},{"config":false,"id":"setDeviceDesiredProperties","inputs":[{"id":"code","name":"缂栧彿","valueType":{"expands":{"maxLength":"50"},"type":"string"}},{"id":"humidity","name":"婀垮害","valueType":{"expands":{"maxLength":"50"},"type":"string"}},{"id":"temperture","name":"娓╁害","valueType":{"precision":"2","type":"float"}}],"name":"璁剧疆鏈熸湜鍊?,"output":{}}],"properties":[{"config":false,"description":"璁惧澶栧３娓╁害","id":"temperture","mode":"r","name":"澶栧３娓╁害","source":"device","valueType":{"type":"float","unit":"鈩?}},{"config":false,"id":"code","mode":"rw","name":"缂栧彿","source":"device","valueType":{"type":"string"}},{"config":false,"id":"humidity","mode":"rw","name":"婀垮害","source":"device","valueType":{"type":"int"}}],"tags":[]}
    """;
    DeviceMetadata deviceMetadata = new DeviceMetadata(new JSONObject(metadata));
    System.out.println(JSONUtil.toJsonStr(deviceMetadata.getProperties()));
  }
}

