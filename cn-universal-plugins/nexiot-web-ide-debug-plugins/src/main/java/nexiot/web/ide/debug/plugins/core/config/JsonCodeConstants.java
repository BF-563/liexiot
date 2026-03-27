package liexiot.web.ide.debug.plugins.core.config;

import liexiot.web.ide.debug.plugins.core.exception.InvalidArgumentException;
import liexiot.web.ide.debug.plugins.core.model.JsonCode;
import org.apache.commons.lang3.StringUtils;

public interface JsonCodeConstants {

  JsonCode SUCCESS = new JsonCode(1, Constants.RESPONSE_MESSAGE_SUCCESS);

  JsonCode IS_READ_ONLY = new JsonCode(-2, "褰撳墠涓哄彧璇绘ā寮忥紝鏃犳硶鎿嶄綔");

  JsonCode PERMISSION_INVALID = new JsonCode(-10, "鏃犳潈闄愭搷浣?");

  JsonCode GROUP_NOT_FOUND = new JsonCode(1001, "鎵句笉鍒板垎缁勪俊鎭?);

  JsonCode NOT_SUPPORTED_GROUP_TYPE = new JsonCode(1002, "涓嶆敮鎸佽鍒嗙粍绫诲瀷");

  JsonCode TARGET_IS_REQUIRED = new JsonCode(1003, "鐩爣缃戝潃涓嶈兘涓虹┖");

  JsonCode SECRET_KEY_IS_REQUIRED = new JsonCode(1004, "secretKey涓嶈兘涓虹┖");

  JsonCode MOVE_NAME_CONFLICT = new JsonCode(1005, "绉诲姩鍚庡悕绉颁細閲嶅锛岃淇敼鍚嶇О鍚庡湪璇曘€?);

  JsonCode SRC_GROUP_CONFLICT = new JsonCode(1006, "婧愬璞″拰鍒嗙粍涓嶈兘涓€鑷?);

  JsonCode FILE_NOT_FOUND = new JsonCode(1007, "鎵句笉鍒板搴旀枃浠舵垨鍒嗙粍");

  JsonCode RESOURCE_LOCKED = new JsonCode(1008, "褰撳墠璧勬簮宸茶閿佸畾锛岃瑙ｉ攣鍚庡湪鎿嶄綔銆?);

  JsonCode PATH_CONFLICT = new JsonCode(1009, "璇ヨ矾寰勫凡琚娇鐢?璇锋崲涓€涓矾寰勫湪璇?);

  JsonCode RESOURCE_PATH_CONFLICT = new JsonCode(1010, "璧勬簮涓璠%s]鏈夊啿绐侊紝璇锋鏌?);

  JsonCode MOVE_PATH_CONFLICT = new JsonCode(1011, "绉诲姩鍚庤矾寰勪細鍐茬獊,璇锋崲涓€涓矾寰勫湪璇?);

  JsonCode SAVE_GROUP_PATH_CONFLICT = new JsonCode(1036, "淇濆瓨鍚庤矾寰勪細鍐茬獊,璇锋崲涓€涓矾寰勫湪璇?);

  JsonCode REQUEST_METHOD_REQUIRED = new JsonCode(1012, "璇锋眰鏂规硶涓嶈兘涓虹┖");

  JsonCode REQUEST_PATH_REQUIRED = new JsonCode(1013, "璇锋眰璺緞涓嶈兘涓虹┖");

  JsonCode FUNCTION_PATH_REQUIRED = new JsonCode(1014, "鍑芥暟璺緞涓嶈兘涓虹┖");

  JsonCode FILE_PATH_NOT_EXISTS = new JsonCode(1015, "閰嶇疆鐨勬枃浠惰矾寰勪笉瀛樺湪锛岃妫€鏌?);

  JsonCode REQUEST_PATH_CONFLICT = new JsonCode(1016, "鎺ュ彛[%s(%s)]涓庡簲鐢ㄥ啿绐侊紝鏃犳硶娉ㄥ唽");

  JsonCode SCRIPT_REQUIRED = new JsonCode(1017, "鑴氭湰鍐呭涓嶈兘涓虹┖");

  JsonCode NAME_REQUIRED = new JsonCode(1018, "鍚嶇О涓嶈兘涓虹┖");

  JsonCode PATH_REQUIRED = new JsonCode(1019, "璺緞涓嶈兘涓虹┖");

  JsonCode DS_URL_REQUIRED = new JsonCode(1020, "jdbcURL涓嶈兘涓虹┖");

  JsonCode DS_KEY_REQUIRED = new JsonCode(1021, "key涓嶈兘涓虹┖");

  JsonCode DS_KEY_CONFLICT = new JsonCode(1022, "鏁版嵁婧恔ey宸茶浣跨敤锛岃鏇存崲鍚庡湪璇?);

  JsonCode GROUP_ID_REQUIRED = new JsonCode(1023, "璇烽€夋嫨鍒嗙粍");

  JsonCode CRON_ID_REQUIRED = new JsonCode(1024, "cron琛ㄨ揪寮忎笉鑳戒负绌?);

  JsonCode NAME_INVALID = new JsonCode(1025, "鍚嶇О涓嶈兘鍖呭惈鐗规畩瀛楃锛屽彧鍏佽涓枃銆佹暟瀛椼€佸瓧姣嶄互鍙?_-.()鐨勭粍鍚堜笖涓嶈兘.寮€澶?);

  JsonCode DATASOURCE_KEY_INVALID = new JsonCode(1026, "鏁版嵁婧怟ey涓嶈兘鍖呭惈鐗规畩瀛楃锛屽彧鍏佽涓枃銆佹暟瀛椼€佸瓧姣嶄互鍙奯缁勫悎");

  JsonCode FILE_SAVE_FAILURE = new JsonCode(1027, "淇濆瓨澶辫触,鍚屼竴缁勪笅鍒嗙粍鍚嶇О涓嶈兘閲嶅涓斾笉鑳藉寘鍚壒娈婂瓧绗︺€?);

  JsonCode PARAMETER_INVALID = new JsonCode(1028, "鍙傛暟楠岃瘉澶辫触");

  JsonCode HEADER_INVALID = new JsonCode(1029, "header楠岃瘉澶辫触");

  JsonCode PATH_VARIABLE_INVALID = new JsonCode(1030, "璺緞鍙橀噺楠岃瘉澶辫触");

  JsonCode BODY_INVALID = new JsonCode(1031, "body楠岃瘉澶辫触");

  JsonCode FILE_IS_REQUIRED = new JsonCode(1032, "璇蜂笂浼犳枃浠?);

  JsonCode SIGN_IS_INVALID = new JsonCode(1033, "绛惧悕楠岃瘉澶辫触,璇锋鏌ョ閽ユ槸鍚︽纭?);

  JsonCode BACKUP_NOT_ENABLED = new JsonCode(1034, "鏈惎鐢ㄥ浠斤紝鏃犳硶鎿嶄綔");

  JsonCode API_NOT_FOUND = new JsonCode(1035, "鎵句笉鍒版帴鍙?);

  default void notNull(Object value, JsonCode jsonCode) {
    if (value == null) {
      throw new InvalidArgumentException(jsonCode);
    }
  }

  default void isTrue(boolean value, JsonCode jsonCode) {
    if (!value) {
      throw new InvalidArgumentException(jsonCode);
    }
  }

  default void notBlank(String value, JsonCode jsonCode) {
    isTrue(StringUtils.isNotBlank(value), jsonCode);
  }
}

