# InfluxDB 璁惧鏃ュ織瀛樺偍绛栫暐瀹炵幇鏂囨。

## 姒傝堪

`InfluxDBDeviceLogService` 鏄?LiexIoT 骞冲彴涓?InfluxDB 鏃跺簭鏁版嵁搴撳瓨鍌ㄧ瓥鐣ョ殑瀹炵幇锛岀敤浜庨珮鏁堝瓨鍌ㄥ拰鏌ヨ鐗╄仈缃戣澶囨棩蹇楁暟鎹€?
## 涓昏鐗规€?
1. **鏃跺簭鏁版嵁浼樺寲**: 涓撲负鏃堕棿搴忓垪鏁版嵁璁捐锛屾敮鎸侀珮鏁堢殑鏃堕棿鑼冨洿鏌ヨ
2. **鑷姩鏁版嵁娓呯悊**: 閫氳繃 InfluxDB 淇濈暀绛栫暐锛圧etention Policy锛夎嚜鍔ㄦ竻鐞嗚繃鏈熸暟鎹?3. **鐏垫椿鐨勬煡璇?*: 浣跨敤 Flux 鏌ヨ璇█锛屾敮鎸佸鏉傜殑鏁版嵁鍒嗘瀽
4. **鍒嗙瀛樺偍**: 涓绘棩蹇椼€佸睘鎬у厓鏁版嵁銆佷簨浠跺厓鏁版嵁鍒嗗埆瀛樺偍锛屾彁楂樻煡璇㈡晥鐜?
## 鏁版嵁妯″瀷

### Measurement锛堟祴閲忓€硷級

- `device_log`: 璁惧涓绘棩蹇?- `property_metadata`: 灞炴€у厓鏁版嵁鏃ュ織  
- `event_metadata`: 浜嬩欢鍏冩暟鎹棩蹇?
### Tags锛堢储寮曞瓧娈碉級

| Tag 鍚嶇О | 璇存槑 | 绀轰緥 |
|---------|------|------|
| productKey | 浜у搧鏍囪瘑 | product_001 |
| deviceId | 璁惧ID | device_123 |
| iotId | 璁惧鍞竴ID | product_001device_123 |
| messageType | 娑堟伅绫诲瀷 | PROPERTIES/EVENT/FUNCTIONS |
| event | 浜嬩欢鏍囪瘑 | alarm_event |
| property | 灞炴€ф爣璇?| temperature |

### Fields锛堟暟鎹瓧娈碉級

| Field 鍚嶇О | 绫诲瀷 | 璇存槑 |
|-----------|------|------|
| content | String | 鍐呭鏁版嵁锛圝SON鏍煎紡锛?|
| deviceName | String | 璁惧鍚嶇О |
| commandId | String | 鍛戒护ID |
| commandStatus | Integer | 鍛戒护鐘舵€?|
| point | String | 鍦扮悊浣嶇疆鍧愭爣 |
| ext1 | String | 鎵╁睍瀛楁1锛堝睘鎬у悕/浜嬩欢鏁版嵁锛?|
| ext2 | String | 鎵╁睍瀛楁2锛堟牸寮忓寲鍊硷級 |
| ext3 | String | 鎵╁睍瀛楁3锛堝崟浣嶇鍙凤級 |

## 閰嶇疆璇存槑

### Maven 渚濊禆

宸插湪 `cn-universal-dm/pom.xml` 涓坊鍔狅細

```xml
<!-- InfluxDB 瀹㈡埛绔緷璧?-->
<dependency>
    <groupId>com.influxdb</groupId>
    <artifactId>influxdb-client-java</artifactId>
    <version>6.10.0</version>
</dependency>
```

### 搴旂敤閰嶇疆

鍦?`application.yml` 涓坊鍔狅細

```yaml
influxdb:
  enable: true  # 鍚敤 InfluxDB 瀛樺偍绛栫暐
  url: http://127.0.0.1:8086
  token: your-influxdb-token
  org: liexiot
  bucket: device_logs
```

### InfluxDB 鏈嶅姟閰嶇疆

1. **瀹夎 InfluxDB 2.x**
   ```bash
   # Docker 鏂瑰紡
   docker run -d -p 8086:8086 \
     --name influxdb \
     -v influxdb-data:/var/lib/influxdb2 \
     influxdb:2.7
   ```

2. **鍒涘缓 Token**
   - 璁块棶 http://localhost:8086
   - 鐧诲綍鍚庤繘鍏?Data > Tokens
   - 鐢熸垚鏂扮殑 All Access Token

3. **閰嶇疆淇濈暀绛栫暐锛圧etention Policy锛?*
   ```bash
   # 璁剧疆 30 澶╀繚鐣欑瓥鐣ワ紙鑷姩鍒犻櫎 30 澶╁墠鐨勬暟鎹級
   influx bucket update \
     --name device_logs \
     --retention 720h  # 30澶?= 30*24 = 720灏忔椂
   ```

## 鍏抽敭瀹炵幇

### 1. 鏁版嵁鍐欏叆

```java
// 涓绘棩蹇楀啓鍏?Point point = Point.measurement("device_log")
    .addTag("productKey", productKey)
    .addTag("deviceId", deviceId)
    .addTag("iotId", iotId)
    .addTag("messageType", messageType)
    .addField("content", content)
    .addField("deviceName", deviceName)
    .time(Instant.now(), WritePrecision.MS);

writeApi.writePoint(point);
```

### 2. 鏁版嵁鏌ヨ

浣跨敤 Flux 鏌ヨ璇█锛?
```java
String flux = """
    from(bucket: "device_logs")
      |> range(start: -30d)
      |> filter(fn: (r) => r._measurement == "device_log")
      |> filter(fn: (r) => r.iotId == "device_001")
      |> sort(columns: ["_time"], desc: true)
      |> limit(n: 10)
    """;

List<FluxTable> tables = queryApi.query(flux);
```

### 3. 鍒嗛〉瀹炵幇

```java
// Flux 鍒嗛〉
int offset = (pageNum - 1) * pageSize;
flux.append("  |> limit(n: ").append(pageSize)
    .append(", offset: ").append(offset).append(")\n");
```

## InfluxDB 涓嶅吋瀹圭殑鍦版柟鍙婂鐞嗘柟妗?
### 1. 娌℃湁鑷 ID

**闂**: InfluxDB 涓嶆敮鎸佷紶缁熺殑鑷 ID
**鏂规**: 浣跨敤鏃堕棿鎴筹紙姣锛変綔涓哄敮涓€鏍囪瘑

```java
vo.setId(record.getTime().toEpochMilli());  // 鏃堕棿鎴充綔涓篒D
```

### 2. Tags 鍙兘鏄瓧绗︿覆绫诲瀷

**闂**: Tags 涓嶆敮鎸佹暟鍊肩被鍨?**鏂规**: 鏁板€煎瓧娈电粺涓€瀛樺偍鍦?Fields 涓?
```java
.addTag("productKey", productKey)      // Tag: 瀛楃涓?.addField("commandStatus", status)     // Field: 鏁村瀷
```

### 3. 涓嶆敮鎸?UPDATE/DELETE

**闂**: InfluxDB 涓嶆敮鎸佷紶缁熺殑鏇存柊鍜屽垹闄ゆ搷浣?**鏂规**: 
- 浣跨敤 Retention Policy 鑷姩娓呯悊杩囨湡鏁版嵁
- 涓嶅疄鐜?MySQL 涓殑 `deleteTopPropertiesRecord` 閫昏緫
- 寤鸿鍦?InfluxDB 涓厤缃悎閫傜殑淇濈暀绛栫暐

### 4. 鏌ヨ缁撴灉鏍煎紡鐗规畩

**闂**: InfluxDB 鏌ヨ杩斿洖鐨勬槸 field-value 褰㈠紡锛屾瘡涓瓧娈典竴涓?table
**鏂规**: 鎸夋椂闂存埑鍒嗙粍閲嶇粍鏁版嵁

```java
Map<Instant, IoTDeviceLogVO> recordMap = new HashMap<>();
for (FluxTable table : tables) {
    for (FluxRecord record : table.getRecords()) {
        Instant time = record.getTime();
        IoTDeviceLogVO vo = recordMap.computeIfAbsent(time, ...);
        // 鏍规嵁 _field 濉厖瀵瑰簲瀛楁
        String field = record.getField();
        switch (field) {
            case "content": vo.setContent(...); break;
            case "deviceName": vo.setDeviceName(...); break;
        }
    }
}
```

### 5. 涓嶆敮鎸佸鏉?JOIN 鏌ヨ

**闂**: InfluxDB 涓嶆敮鎸佸琛?JOIN
**鏂规**: 
- 鏁版嵁棰勮仛鍚?- 搴旂敤灞傚娆℃煡璇㈠悎骞剁粨鏋?- 鍚堢悊璁捐 measurement 鍜?tags 閬垮厤 JOIN 闇€姹?
## 鎬ц兘浼樺寲寤鸿

### 1. 鍚堢悊浣跨敤 Tags

- **Tags 鐢ㄤ簬绱㈠紩**: 楂橀鏌ヨ瀛楁璁剧疆涓?Tag锛坧roductKey, deviceId 绛夛級
- **闄愬埗 Tag 鍩烘暟**: Tag 鍊间笉瑕佸お澶氾紙閬垮厤楂樺熀鏁伴棶棰橈級
- **Fields 瀛樺偍鏁版嵁**: 浣庨鏌ヨ瀛楁鎴栨暟鍊煎瓧娈佃缃负 Field

### 2. 鏃堕棿鑼冨洿鏌ヨ

```java
// 鉁?鎺ㄨ崘锛氶檺鍒舵椂闂磋寖鍥?flux.append("  |> range(start: -30d)\n");

// 鉂?閬垮厤锛氭棤闄愬埗鏃堕棿鑼冨洿
flux.append("  |> range(start: 0)\n");
```

### 3. 浣跨敤淇濈暀绛栫暐

```bash
# 璁剧疆涓嶅悓鐨勪繚鐣欑瓥鐣?influx bucket create --name device_logs_30d --retention 720h
influx bucket create --name device_logs_365d --retention 8760h
```

### 4. 鎵归噺鍐欏叆

```java
// 浣跨敤鎵归噺鍐欏叆API鎻愰珮鎬ц兘
WriteApi writeApi = influxDBClient.getWriteApi();
writeApi.writePoints(points);  // 鎵归噺鍐欏叆
```

## 涓庡叾浠栧瓨鍌ㄧ瓥鐣ョ殑瀵规瘮

| 鐗规€?| MySQL | IoTDB | ClickHouse | **InfluxDB** |
|------|-------|-------|------------|-------------|
| 鏁版嵁妯″瀷 | 鍏崇郴鍨?| 鏃跺簭 | 鍒楀紡 | **鏃跺簭** |
| 鏌ヨ璇█ | SQL | SQL | SQL | **Flux** |
| 鏃堕棿搴忓垪浼樺寲 | 鉂?| 鉁?| 鉁?| **鉁?* |
| 鑷ID | 鉁?| 鉂?| 鉁?| **鉂?* |
| 鑷姩鏁版嵁娓呯悊 | 鉂?| 鉁?| 鉁?| **鉁?* (Retention Policy) |
| 澶嶆潅鏌ヨ | 鉁?| 鈿狅笍 | 鉁?| **鈿狅笍** |
| 鍐欏叆鎬ц兘 | 鈿狅笍 | 鉁?| 鉁?| **鉁?* |
| 鏌ヨ鎬ц兘 | 鈿狅笍 | 鉁?| 鉁?| **鉁?* |

## 浣跨敤绀轰緥

### 1. 鍚敤 InfluxDB 瀛樺偍绛栫暐

鍦ㄤ骇鍝侀厤缃腑閫夋嫨 `influxdb` 瀛樺偍绛栫暐锛?
```java
ioTProduct.setStorePolicy("influxdb");
```

### 2. 鏌ヨ璁惧鏃ュ織

```java
LogQuery query = new LogQuery();
query.setIotId("product_001device_123");
query.setMessageType("PROPERTIES");
query.setPageNum(1);
query.setPageSize(10);

PageBean<IoTDeviceLogVO> result = influxDBDeviceLogService.pageList(query);
```

### 3. 鏌ヨ浜嬩欢缁熻

```java
PageBean<IoTDeviceEvents> events = 
    influxDBDeviceLogService.queryEventTotal("product_001", "iotId_123");
```

## 鏁呴殰鎺掓煡

### 1. 渚濊禆鏈姞杞?
**鐜拌薄**: 缂栬瘧閿欒 `com.influxdb cannot be resolved`

**瑙ｅ喅**:
```bash
# 鍒锋柊 Maven 渚濊禆
mvn clean install -U

# 鎴栧湪 IDE 涓墜鍔ㄥ埛鏂?# IntelliJ IDEA: Maven > Reload All Maven Projects
# Eclipse: 鍙抽敭椤圭洰 > Maven > Update Project
```

### 2. 杩炴帴澶辫触

**鐜拌薄**: `InfluxDB杩炴帴澶辫触`

**妫€鏌?*:
- InfluxDB 鏈嶅姟鏄惁鍚姩
- URL 閰嶇疆鏄惁姝ｇ‘
- Token 鏄惁鏈夋晥
- 缃戠粶鏄惁鍙揪

### 3. 鏌ヨ鏃犳暟鎹?
**鐜拌薄**: 鏌ヨ杩斿洖绌虹粨鏋?
**鎺掓煡**:
- 妫€鏌ユ椂闂磋寖鍥达紙榛樿鏌ヨ鏈€杩?0澶╋級
- 妫€鏌ヨ繃婊ゆ潯浠舵槸鍚︽纭?- 妫€鏌?bucket 鍚嶇О鏄惁鍖归厤
- 浣跨敤 InfluxDB UI 鐩存帴鏌ヨ楠岃瘉鏁版嵁鏄惁瀛樺湪

## 娉ㄦ剰浜嬮」

1. **渚濊禆瀹夎**: 棣栨浣跨敤闇€瑕佹墽琛?`mvn clean install` 瀹夎 InfluxDB 渚濊禆
2. **閰嶇疆寮€鍏?*: 閫氳繃 `influxdb.enable=true` 鍚敤锛岄伩鍏嶆湭閰嶇疆鏃跺惎鍔ㄦ姤閿?3. **鏃堕棿鎴崇簿搴?*: 浣跨敤姣绮惧害锛圵ritePrecision.MS锛変繚鎸佷笌 MySQL 涓€鑷?4. **鏁版嵁娓呯悊**: 渚濊禆 InfluxDB Retention Policy锛屼笉鍦ㄥ簲鐢ㄥ眰瀹炵幇鍒犻櫎閫昏緫
5. **鏌ヨ浼樺寲**: 濮嬬粓闄愬埗鏃堕棿鑼冨洿锛岄伩鍏嶅叏閲忔壂鎻?
## 鏈潵浼樺寲鏂瑰悜

1. **杩炵画鏌ヨ锛圕ontinuous Queries锛?*: 棰勮仛鍚堝父鐢ㄧ粺璁℃暟鎹?2. **涓嬮噰鏍凤紙Downsampling锛?*: 闀挎湡鏁版嵁闄嶄綆绮惧害瀛樺偍
3. **澶?Bucket 绛栫暐**: 涓嶅悓鏁版嵁绫诲瀷浣跨敤涓嶅悓鐨?Bucket 鍜屼繚鐣欑瓥鐣?4. **闆嗙兢閮ㄧ讲**: InfluxDB Enterprise 鏀寔闆嗙兢閮ㄧ讲锛屾彁楂樺彲鐢ㄦ€?
## 鍙傝€冭祫鏂?
- [InfluxDB 瀹樻柟鏂囨。](https://docs.influxdata.com/influxdb/v2.7/)
- [Flux 鏌ヨ璇█](https://docs.influxdata.com/flux/v0.x/)
- [InfluxDB Java Client](https://github.com/influxdata/influxdb-client-java)

