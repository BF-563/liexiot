# 浠呭嚟涓€涓?docker-compose 鏂囦欢杩愯锛堝彂甯冭鏄庯級

姝よ鏄庢寚瀵间綘濡備綍鈥滆劚绂绘簮鐮佲€濓紝浠呮彁渚涗竴涓?`docker-compose.release.yml` 缁欎粬浜哄嵆鍙繍琛屾暣濂楁湇鍔°€?
## 鏍稿績鎬濊矾
- 鏋勫缓骞舵帹閫佸悗绔€佸墠绔€侊紙鍙€夛級鑷畾涔?MySQL 鍒濆闀滃儚鍒伴暅鍍忎粨搴擄紙Docker Hub/GHCR/绉佹湁浠撳簱锛夈€?- 鍦?`docker-compose.release.yml` 涓紩鐢ㄨ繖浜涢暅鍍忥紝涓嶅啀浣跨敤 `build`锛屼笉鎸傝浇鏈湴鐩綍銆?- 榛樿鐜鍙橀噺鍐呭祵鍦?compose 涓紝鎷垮埌鏂囦欢鍗冲彲 `docker compose up -d`銆?
## 闀滃儚鍑嗗
1. 鍚庣闀滃儚锛堢ず渚嬶級
   ```bash
   # 鍦ㄤ粨搴撴牴鎴?cn-universal-web 涓嬪畬鎴愭墦鍖?   mvn -q -DskipTests -pl cn-universal-web package
   # 鏋勫缓闀滃儚
   cd cn-universal-web
   docker build -t liexiot/cn-universal-backend:1.0.0 .
   docker push liexiot/cn-universal-backend:1.0.0
   ```

2. 鍓嶇闀滃儚锛堢ず渚嬶級
   ```bash
   cd cn-universal-web-ui
   npm ci && npm run build
   docker build -t liexiot/cn-universal-frontend:1.0.0 .
   docker push liexiot/cn-universal-frontend:1.0.0
   ```

3. MySQL 鍒濆鍖栭暅鍍忥紙鍙€夛級
   - 鑻ラ渶鑷姩鍒濆鍖栨暟鎹簱锛堣€屼笉闈犳湰鍦版寕杞斤級锛屽彲鏋勫缓鑷畾涔?MySQL 闀滃儚锛屽皢 `docker/mysql/init` 涓?SQL 澶嶅埗鍒?`/docker-entrypoint-initdb.d`銆?   - 绀轰緥 Dockerfile锛?     ```Dockerfile
     FROM mysql:8.0
     COPY init/ /docker-entrypoint-initdb.d/
     ```
   - 鏋勫缓涓庢帹閫侊細
     ```bash
     cd docker/mysql
     docker build -t liexiot/cn-universal-mysql:8.0-inited .
     docker push liexiot/cn-universal-mysql:8.0-inited
     ```
   - 鐒跺悗鍦?`docker-compose.release.yml` 涓皢 `MYSQL_IMAGE` 璁剧疆涓鸿闀滃儚銆?
## 杩愯锛堜粎鍑竴涓?compose 鏂囦欢锛?- 灏?`docker/docker-compose.release.yml` 鍙戠粰浣跨敤鑰呮垨鍙戝竷鍒版枃妗ｄ腑銆?- 浣跨敤鑰呭彧闇€鎵ц锛?  ```bash
  docker compose -f docker-compose.release.yml up -d
  ```
- 璁块棶锛?  - 鍓嶇锛歚http://localhost:80`
  - 鍚庣鍋ュ悍锛歚http://localhost:9092/actuator/health`
  - Adminer锛歚http://localhost:8081`

## 瀹夊叏涓庢簮鐮佹硠婕?- 闀滃儚涓笉鍖呭惈婧愮爜锛氬悗绔?Dockerfile 浠呭鍒?`target/cn-universal-web/` 鐨勬墦鍖呬骇鐗╋紱鍓嶇浠呭鍒?`dist/` 涓?`nginx.conf`銆?- `.dockerignore` 宸叉帓闄や簡 `src/`銆乣.git` 绛夛紝鏋勫缓涓婁笅鏂囦笉浼氬甫婧愮爜銆?- 涓婁紶闀滃儚鍒板叕寮€浠撳簱涓嶄細娉勬紡婧愪唬鐮侊紝鍙閬靛惊涓婅堪鏋勫缓瑙勮寖銆?
## 鍙傛暟瑕嗙洊锛堝彲閫夛級
- `docker-compose.release.yml` 浣跨敤浜嗗彲瑕嗙洊鐨勯暅鍍忓拰閰嶇疆椤癸紝渚嬪锛?  - `BACKEND_IMAGE`銆乣FRONTEND_IMAGE`銆乣MYSQL_IMAGE` 绛夐暅鍍忓悕
  - `SPRING_DATASOURCE_*`銆乣REDIS_*`銆乣MQTT_*` 绛夐厤缃?- 浣跨敤鑰呭彲鍦ㄨ繍琛屽墠閫氳繃鐜鍙橀噺瑕嗙洊锛屼笉闇€瑕侀澶?`.env` 鏂囦欢銆?
## 娉ㄦ剰浜嬮」
- 濡傛湭閲囩敤鑷畾涔?MySQL 鍒濆鍖栭暅鍍忥紝璇风‘璁ゅ悗绔兘鑷缓搴撹〃锛堜緥濡備娇鐢?Flyway/Liquibase锛夈€傚惁鍒欓娆″惎鍔ㄩ渶瑕佹墜宸ュ鍏ュ垵濮嬪寲 SQL銆?- 鍙戝竷鍓嶅缓璁湪鍏ㄦ柊鏈哄櫒涓婄敤璇?`docker-compose.release.yml` 鍋氫竴娆″畬鏁磋捣璺戦獙璇侊紝纭繚鏃犳湰鍦拌矾寰勪緷璧栥€
