-- =====================================================
-- 瑙嗛骞冲彴鏁版嵁搴撹〃缁撴瀯鍗囩骇鑴氭湰
-- 鍔熻兘: 鍒涘缓鏂扮殑璁惧琛ㄧ粨鏋?涓昏〃+鎵╁睍琛?
-- 浣滆€? LiexIoT
-- 鏃ユ湡: 2025-11-08
-- 娉ㄦ剰: video_platform_instance琛ㄧ粨鏋勬棤闇€鍙樻洿,淇濇寔鍘熸牱
-- =====================================================

-- 浣跨敤鏁版嵁搴?USE `univ`;

-- =====================================================
-- 姝ラ1: 鍒涘缓瑙嗛骞冲彴璁惧涓昏〃(鍏叡瀛楁)
-- =====================================================
CREATE TABLE IF NOT EXISTS `video_platform_device` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '涓婚敭ID',
  `instance_key` VARCHAR(100) NOT NULL COMMENT '骞冲彴瀹炰緥鍞竴鏍囪瘑',
  `device_id` VARCHAR(100) NOT NULL COMMENT '璁惧ID锛堝钩鍙颁晶鍞竴鏍囪瘑锛?,
  `device_name` VARCHAR(200) DEFAULT NULL COMMENT '璁惧鍚嶇О',
  `device_status` VARCHAR(50) DEFAULT NULL COMMENT '璁惧鐘舵€? online/offline/1/0绛?,
  `device_model` VARCHAR(100) DEFAULT NULL COMMENT '璁惧鍨嬪彿',
  `device_ip` VARCHAR(50) DEFAULT NULL COMMENT '璁惧IP鍦板潃',
  `device_port` INT DEFAULT NULL COMMENT '璁惧绔彛',
  `manufacturer` VARCHAR(100) DEFAULT NULL COMMENT '璁惧鍘傚晢',
  `org_id` VARCHAR(100) DEFAULT NULL COMMENT '鎵€灞炵粍缁嘔D',
  `org_name` VARCHAR(200) DEFAULT NULL COMMENT '鎵€灞炵粍缁囧悕绉?,
  `gps_x` VARCHAR(50) DEFAULT NULL COMMENT '缁忓害锛坙ongitude锛?,
  `gps_y` VARCHAR(50) DEFAULT NULL COMMENT '绾害锛坙atitude锛?,
  `gps_z` VARCHAR(50) DEFAULT NULL COMMENT 'Z杞撮珮搴︼紙altitude锛?,
  `configuration` TEXT COMMENT '璁惧閰嶇疆锛圝SON锛夊寘鍚玞hannelList銆佽兘鍔涢泦绛夊叕鍏辨墿灞曚俊鎭?,
  `remark` VARCHAR(500) DEFAULT NULL COMMENT '澶囨敞璇存槑',
  `enabled` TINYINT DEFAULT 1 COMMENT '鏄惁鍚敤锛?-绂佺敤锛?-鍚敤',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '鍒涘缓鏃堕棿',
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '鏇存柊鏃堕棿',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_instance_device` (`instance_key`, `device_id`),
  KEY `idx_instance_key` (`instance_key`),
  KEY `idx_device_status` (`device_status`),
  KEY `idx_org_id` (`org_id`),
  KEY `idx_enabled` (`enabled`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='瑙嗛骞冲彴璁惧涓昏〃';

-- =====================================================
-- 姝ラ2: 鍒涘缓瑙嗛骞冲彴璁惧鎵╁睍琛?璁惧绾у钩鍙扮壒鏈夊瓧娈?
-- =====================================================
CREATE TABLE IF NOT EXISTS `video_platform_device_ext` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '涓婚敭ID',
  `device_id` BIGINT NOT NULL COMMENT '鍏宠仈涓昏〃璁惧ID',
  `instance_key` VARCHAR(100) NOT NULL COMMENT '骞冲彴瀹炰緥鍞竴鏍囪瘑',
  `platform_device_id` VARCHAR(100) NOT NULL COMMENT '骞冲彴渚ц澶嘔D',
  
  -- WVP GB28181 璁惧绾х壒鏈夊瓧娈?  `charset` VARCHAR(20) DEFAULT NULL COMMENT 'WVP瀛楃闆? GB2312/UTF-8',
  `transport` VARCHAR(20) DEFAULT NULL COMMENT 'WVP浼犺緭鍗忚: UDP/TCP',
  `stream_mode` VARCHAR(50) DEFAULT NULL COMMENT 'WVP娴佹ā寮? TCP-ACTIVE/TCP-PASSIVE/UDP',
  `host_address` VARCHAR(100) DEFAULT NULL COMMENT 'WVP涓绘満鍦板潃',
  `expires` INT DEFAULT NULL COMMENT 'WVP娉ㄥ唽鏈夋晥鏈?绉?',
  `keepalive_time` DATETIME DEFAULT NULL COMMENT 'WVP鏈€鍚庡績璺虫椂闂?,
  `register_time` DATETIME DEFAULT NULL COMMENT 'WVP娉ㄥ唽鏃堕棿',
  `media_server_id` VARCHAR(100) DEFAULT NULL COMMENT 'WVP娴佸獟浣撴湇鍔″櫒ID',
  
  -- 娴峰悍ISC 璁惧绾х壒鏈夊瓧娈?  `encode_dev_index_code` VARCHAR(100) DEFAULT NULL COMMENT '娴峰悍缂栫爜璁惧绱㈠紩鐮?,
  `device_capability_set` VARCHAR(100) DEFAULT NULL COMMENT '娴峰悍璁惧鑳藉姏闆嗙紪鐮?,
  
  -- 澶у崕ICC 璁惧绾х壒鏈夊瓧娈?  `device_sn` VARCHAR(100) DEFAULT NULL COMMENT '澶у崕璁惧搴忓垪鍙?,
  `device_category` INT DEFAULT NULL COMMENT '澶у崕璁惧绫诲埆',
  `device_type` VARCHAR(50) DEFAULT NULL COMMENT '澶у崕璁惧绫诲瀷',
  `owner_code` VARCHAR(100) DEFAULT NULL COMMENT '澶у崕鎵€灞炶€呯紪鐮?,
  `is_online` VARCHAR(10) DEFAULT NULL COMMENT '澶у崕鍦ㄧ嚎鐘舵€? 0/1',
  `sleep_stat` INT DEFAULT NULL COMMENT '澶у崕浼戠湢鐘舵€? 0-闈炰紤鐪?1-浼戠湢',
  `third_proxy_port` INT DEFAULT NULL COMMENT '澶у崕绗笁鏂逛唬鐞嗙鍙?,
  `third_proxy_server_code` VARCHAR(100) DEFAULT NULL COMMENT '澶у崕绗笁鏂逛唬鐞嗘湇鍔″櫒缂栫爜',
  `license_limit` INT DEFAULT NULL COMMENT '澶у崕license闄愬埗',
  `offline_reason` VARCHAR(200) DEFAULT NULL COMMENT '澶у崕绂荤嚎鍘熷洜',
  `sub_system` VARCHAR(100) DEFAULT NULL COMMENT '澶у崕瀛愮郴缁熸爣璇?,
  `units_info` TEXT COMMENT '澶у崕鍗曞厓淇℃伅锛圝SON锛夊寘鍚玼nitType绛?,
  
  -- 鎵╁睍瀛楁锛堥鐣欙級
  `ext_field1` VARCHAR(500) DEFAULT NULL COMMENT '鎵╁睍瀛楁1',
  `ext_field2` VARCHAR(500) DEFAULT NULL COMMENT '鎵╁睍瀛楁2',
  `ext_field3` TEXT DEFAULT NULL COMMENT '鎵╁睍瀛楁3锛圝SON锛?,
  
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '鍒涘缓鏃堕棿',
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '鏇存柊鏃堕棿',
  
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_device_instance` (`device_id`, `instance_key`),
  UNIQUE KEY `uk_instance_platform_device` (`instance_key`, `platform_device_id`),
  KEY `idx_instance_key` (`instance_key`),
  KEY `idx_device_sn` (`device_sn`),
  KEY `idx_encode_dev_index_code` (`encode_dev_index_code`),
  KEY `idx_media_server_id` (`media_server_id`),
  CONSTRAINT `fk_video_device_ext` FOREIGN KEY (`device_id`) REFERENCES `video_platform_device` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='瑙嗛骞冲彴璁惧鎵╁睍琛?璁惧绾х壒鏈夊瓧娈?';

-- =====================================================
-- 姝ラ3: 鍒涘缓瑙嗛骞冲彴閫氶亾琛?閫氶亾绾ф暟鎹?
-- =====================================================
CREATE TABLE IF NOT EXISTS `video_platform_channel` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '涓婚敭ID',
  `device_id` BIGINT NOT NULL COMMENT '鍏宠仈璁惧涓昏〃ID',
  `instance_key` VARCHAR(100) NOT NULL COMMENT '骞冲彴瀹炰緥鍞竴鏍囪瘑',
  `platform_device_id` VARCHAR(100) NOT NULL COMMENT '骞冲彴渚ц澶嘔D',
  `channel_id` VARCHAR(100) NOT NULL COMMENT '閫氶亾ID锛堝钩鍙颁晶鍞竴鏍囪瘑锛?,
  
  -- 閫氶亾鍏叡瀛楁
  `channel_name` VARCHAR(200) DEFAULT NULL COMMENT '閫氶亾鍚嶇О',
  `channel_status` VARCHAR(50) DEFAULT NULL COMMENT '閫氶亾鐘舵€? online/offline',
  `channel_type` VARCHAR(50) DEFAULT NULL COMMENT '閫氶亾绫诲瀷: analog/digital/virtual',
  `parent_id` VARCHAR(100) DEFAULT NULL COMMENT '鐖堕€氶亾ID锛堢骇鑱斿満鏅級',
  `manufacturer` VARCHAR(100) DEFAULT NULL COMMENT '閫氶亾鍘傚晢',
  `model` VARCHAR(100) DEFAULT NULL COMMENT '閫氶亾鍨嬪彿',
  `owner` VARCHAR(100) DEFAULT NULL COMMENT '閫氶亾鎵€鏈夎€?,
  `civil_code` VARCHAR(100) DEFAULT NULL COMMENT '琛屾斂鍖哄垝',
  `address` VARCHAR(200) DEFAULT NULL COMMENT '瀹夎鍦板潃',
  `parental` INT DEFAULT 0 COMMENT '鏄惁鏈夊瓙璁惧: 0-鍚?1-鏄?,
  `safety_way` INT DEFAULT NULL COMMENT '淇′护瀹夊叏妯″紡',
  `register_way` INT DEFAULT NULL COMMENT '娉ㄥ唽鏂瑰紡',
  `secrecy` INT DEFAULT NULL COMMENT '淇濆瘑灞炴€?,
  `ip_address` VARCHAR(50) DEFAULT NULL COMMENT '閫氶亾IP鍦板潃',
  `port` INT DEFAULT NULL COMMENT '閫氶亾绔彛',
  `longitude` VARCHAR(50) DEFAULT NULL COMMENT '缁忓害',
  `latitude` VARCHAR(50) DEFAULT NULL COMMENT '绾害',
  `ptz_type` INT DEFAULT 0 COMMENT '浜戝彴绫诲瀷: 0-涓嶆敮鎸?1-鐞冩満 2-鍗婄悆 3-鍥哄畾鏋満 4-閬ユ帶鏋満',
  `position_type` INT DEFAULT NULL COMMENT '浣嶇疆绫诲瀷',
  
  -- WVP GB28181 閫氶亾绾х壒鏈夊瓧娈?  `stream_id` VARCHAR(100) DEFAULT NULL COMMENT 'WVP娴両D',
  `gb_stream_id` VARCHAR(100) DEFAULT NULL COMMENT 'WVP鍥芥爣娴両D',
  `has_audio` TINYINT DEFAULT 0 COMMENT 'WVP鏄惁鏈夐煶棰?,
  
  -- 娴峰悍ISC 閫氶亾绾х壒鏈夊瓧娈?  `camera_index_code` VARCHAR(100) DEFAULT NULL COMMENT '娴峰悍鎽勫儚鏈哄敮涓€鏍囪瘑鐮?鐢ㄤ簬鎶撳浘/棰勮)',
  `channel_no` VARCHAR(20) DEFAULT NULL COMMENT '娴峰悍閫氶亾鍙?,
  `camera_type` INT DEFAULT NULL COMMENT '娴峰悍鎽勫儚鏈虹被鍨? 0-鏋満/1-鐞冩満/2-鍗婄悆',
  `ptz` TINYINT DEFAULT NULL COMMENT '娴峰悍鏄惁鏀寔浜戝彴: 0-鍚?1-鏄?,
  `capability_set` VARCHAR(100) DEFAULT NULL COMMENT '娴峰悍閫氶亾鑳藉姏闆嗙紪鐮?,
  `install_location` VARCHAR(200) DEFAULT NULL COMMENT '娴峰悍瀹夎浣嶇疆',
  
  -- 澶у崕ICC 閫氶亾绾х壒鏈夊瓧娈?  `channel_code` VARCHAR(100) DEFAULT NULL COMMENT '澶у崕閫氶亾缂栫爜',
  `channel_seq` INT DEFAULT NULL COMMENT '澶у崕閫氶亾搴忓彿',
  `encode_format` VARCHAR(50) DEFAULT NULL COMMENT '澶у崕缂栫爜鏍煎紡',
  `resolution` VARCHAR(50) DEFAULT NULL COMMENT '澶у崕鍒嗚鲸鐜?,
  
  -- 閫氶亾鑳藉姏涓庨厤缃?  `capabilities` TEXT COMMENT '閫氶亾鑳藉姏闆嗭紙JSON锛? 褰曞儚/鎶撳浘/瀵硅/鎶ヨ绛?,
  `stream_config` TEXT COMMENT '娴侀厤缃紙JSON锛? 涓荤爜娴?瀛愮爜娴佸弬鏁?,
  
  -- 鎵╁睍瀛楁
  `ext_field1` VARCHAR(500) DEFAULT NULL COMMENT '鎵╁睍瀛楁1',
  `ext_field2` VARCHAR(500) DEFAULT NULL COMMENT '鎵╁睍瀛楁2',
  `ext_field3` TEXT DEFAULT NULL COMMENT '鎵╁睍瀛楁3锛圝SON锛?,
  
  `enabled` TINYINT DEFAULT 1 COMMENT '鏄惁鍚敤锛?-绂佺敤锛?-鍚敤',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '鍒涘缓鏃堕棿',
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '鏇存柊鏃堕棿',
  
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_device_channel` (`device_id`, `channel_id`),
  UNIQUE KEY `uk_instance_channel` (`instance_key`, `channel_id`),
  KEY `idx_instance_key` (`instance_key`),
  KEY `idx_platform_device_id` (`platform_device_id`),
  KEY `idx_channel_status` (`channel_status`),
  KEY `idx_camera_index_code` (`camera_index_code`),
  KEY `idx_channel_code` (`channel_code`),
  KEY `idx_ptz_type` (`ptz_type`),
  CONSTRAINT `fk_video_channel_device` FOREIGN KEY (`device_id`) REFERENCES `video_platform_device` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='瑙嗛骞冲彴閫氶亾琛?;

-- =====================================================
-- 姝ラ4: 楠岃瘉琛ㄧ粨鏋勫垱寤?-- =====================================================
SELECT 
    'video_platform_device' AS table_name,
    COUNT(*) AS column_count
FROM information_schema.COLUMNS 
WHERE TABLE_SCHEMA = 'univ' 
  AND TABLE_NAME = 'video_platform_device'

UNION ALL

SELECT 
    'video_platform_device_ext' AS table_name,
    COUNT(*) AS column_count
FROM information_schema.COLUMNS 
WHERE TABLE_SCHEMA = 'univ' 
  AND TABLE_NAME = 'video_platform_device_ext'

UNION ALL

SELECT 
    'video_platform_channel' AS table_name,
    COUNT(*) AS column_count
FROM information_schema.COLUMNS 
WHERE TABLE_SCHEMA = 'univ' 
  AND TABLE_NAME = 'video_platform_channel'

UNION ALL

SELECT 
    'video_platform_instance' AS table_name,
    COUNT(*) AS column_count
FROM information_schema.COLUMNS 
WHERE TABLE_SCHEMA = 'univ' 
  AND TABLE_NAME = 'video_platform_instance';

-- =====================================================
-- 姝ラ5: 妫€鏌ideo_platform_instance琛ㄧ幇鏈夋暟鎹?-- =====================================================
SELECT 
    platform_type,
    COUNT(*) AS instance_count,
    GROUP_CONCAT(instance_key) AS instance_keys
FROM video_platform_instance
GROUP BY platform_type;

-- =====================================================
-- 姝ラ6: 妫€鏌ユ槸鍚﹀瓨鍦ㄦ棫鐨勭紦瀛樿〃鏁版嵁闇€瑕佽縼绉?-- =====================================================
SELECT 
    CASE 
        WHEN EXISTS (
            SELECT 1 FROM information_schema.TABLES 
            WHERE TABLE_SCHEMA = 'univ' 
              AND TABLE_NAME = 'video_platform_device_cache'
        ) THEN '瀛樺湪鏃х紦瀛樿〃,闇€瑕佹墽琛屾暟鎹縼绉?
        ELSE '鏃犳棫缂撳瓨琛?鏃犻渶杩佺Щ'
    END AS migration_status,
    IFNULL((
        SELECT COUNT(*) 
        FROM video_platform_device_cache
    ), 0) AS cache_device_count;

-- =====================================================
-- 鍙€夋楠? 浠庢棫缂撳瓨琛ㄨ縼绉绘暟鎹?濡傛灉瀛樺湪)
-- =====================================================
-- 娉ㄦ剰: 鍙湁鍦╲ideo_platform_device_cache琛ㄥ瓨鍦ㄦ椂鎵嶆墽琛?-- 
-- INSERT INTO video_platform_device (
--     instance_key,
--     device_id,
--     device_name,
--     device_status,
--     device_model,
--     org_id,
--     configuration,
--     enabled,
--     create_time,
--     update_time
-- )
-- SELECT 
--     cache.instance_key,
--     cache.device_id,
--     cache.device_name,
--     cache.status AS device_status,
--     cache.model AS device_model,
--     cache.org_id,
--     cache.configuration,
--     1 AS enabled,
--     cache.create_time,
--     cache.update_time
-- FROM video_platform_device_cache cache
-- ON DUPLICATE KEY UPDATE
--     device_name = VALUES(device_name),
--     device_status = VALUES(device_status),
--     device_model = VALUES(device_model),
--     org_id = VALUES(org_id),
--     configuration = VALUES(configuration),
--     update_time = VALUES(update_time);

-- =====================================================
-- 浣跨敤璇存槑
-- =====================================================
-- 1. video_platform_instance琛ㄦ棤闇€鍙樻洿,淇濇寔鍘熺粨鏋勫拰鏁版嵁
-- 2. 鏂板垱寤簐ideo_platform_device涓昏〃(璁惧鍏叡瀛楁)
-- 3. 鏂板垱寤簐ideo_platform_device_ext鎵╁睍琛?璁惧绾х壒鏈夊瓧娈?
-- 4. 鏂板垱寤簐ideo_platform_channel閫氶亾琛?1璁惧:N閫氶亾)
-- 5. 濡傛灉瀛樺湪video_platform_device_cache鏃ц〃,闇€瑕佸崟鐙墽琛岃縼绉?-- 6. 杩佺Щ鍚庡缓璁姣忎釜骞冲彴瀹炰緥鎵ц涓€娆″己鍒跺悓姝ヤ互鑾峰彇瀹屾暣鏁版嵁
-- 7. 缁勭粐鏍戠紦瀛樿〃video_platform_org_cache淇濇寔涓嶅彉
-- 8. 閫氶亾鏁版嵁灏嗕粠 configuration JSON涓彁鍙栧苟瀛樺叆video_platform_channel琛?
