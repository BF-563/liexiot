/*
 *
 * Copyright (c) 2025, LiexIoT. All Rights Reserved.
 *
 * @Description: 鏁版嵁妗ユ帴杩炴帴姹犵鐞嗗櫒
 * @Author: gitee.com/LiexIoT
 * @Email: wo8335224@gmail.com
 * @Wechat: outlookFil
 *
 */

package cn.universal.databridge.util;

import cn.universal.databridge.entity.ResourceConnection;
import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import javax.sql.DataSource;
import lombok.extern.slf4j.Slf4j;

/**
 * 鏁版嵁妗ユ帴杩炴帴姹犵鐞嗗櫒
 * 鐙珛绠＄悊鏁版嵁妗ユ帴鐨勬暟鎹簱杩炴帴姹狅紝閬垮厤涓庢鏋剁殑tk.mybatis鍐茬獊
 *
 * @author gitee.com/LiexIoT
 * @version 1.0
 * @since 2025/1/15
 */
@Slf4j
public class DataBridgeConnectionManager {

    // 杩炴帴姹犵紦瀛?- 浣跨敤鐙珛鐨勫懡鍚嶇┖闂撮伩鍏嶅啿绐?    private final ConcurrentMap<String, DataSource> connectionPoolCache = new ConcurrentHashMap<>();
    
    // 淇濇椿璋冨害鍣?    private final ScheduledExecutorService keepAliveScheduler = Executors.newScheduledThreadPool(1);
    
    // 杩炴帴姹犻厤缃?- 閽堝鏁版嵁妗ユ帴浼樺寲
    private static final int MAX_POOL_SIZE = 3; // 鏁版嵁妗ユ帴涓嶉渶瑕佸お澶氳繛鎺?    private static final int MIN_IDLE = 1;
    private static final long CONNECTION_TIMEOUT = 20000L; // 20绉掕繛鎺ヨ秴鏃?    private static final long IDLE_TIMEOUT = 300000L; // 5鍒嗛挓绌洪棽瓒呮椂
    private static final long MAX_LIFETIME = 1800000L; // 30鍒嗛挓鏈€澶х敓鍛藉懆鏈?    private static final long VALIDATION_TIMEOUT = 2000L; // 2绉掗獙璇佽秴鏃?    
    // 淇濇椿閰嶇疆
    private static final long KEEP_ALIVE_INTERVAL = 300000L; // 5鍒嗛挓淇濇椿闂撮殧
    
    public DataBridgeConnectionManager() {
        // 鍚姩淇濇椿浠诲姟
        startKeepAliveTask();
    }

    /**
     * 鑾峰彇鎴栧垱寤烘暟鎹簮
     *
     * @param connection 杩炴帴閰嶇疆
     * @return 鏁版嵁婧?     */
    public DataSource getOrCreateDataSource(ResourceConnection connection) {
        String cacheKey = generateCacheKey(connection);
        
        // 鍏堟鏌ョ紦瀛樹腑鏄惁宸叉湁杩炴帴姹?        DataSource existingDataSource = connectionPoolCache.get(cacheKey);
        if (existingDataSource != null) {
            // 妫€鏌ヨ繛鎺ユ睜鏄惁鍋ュ悍
            if (isDataSourceHealthy(existingDataSource)) {
                log.debug("澶嶇敤鐜版湁鏁版嵁妗ユ帴杩炴帴姹? {}", cacheKey);
                return existingDataSource;
            } else {
                log.warn("杩炴帴姹犱笉鍋ュ悍锛岀Щ闄ゅ苟閲嶆柊鍒涘缓: {}", cacheKey);
                removeDataSource(connection);
            }
        }
        
        // 鍒涘缓鏂扮殑杩炴帴姹?        return connectionPoolCache.computeIfAbsent(cacheKey, key -> {
            log.info("鍒涘缓鏁版嵁妗ユ帴杩炴帴姹? {}", key);
            return createDataBridgeDataSource(connection);
        });
    }

    /**
     * 鍒涘缓鏁版嵁妗ユ帴涓撶敤鐨勬暟鎹簮
     *
     * @param connection 杩炴帴閰嶇疆
     * @return 鏁版嵁婧?     */
    private DataSource createDataBridgeDataSource(ResourceConnection connection) {
        try {
            log.info("鍒涘缓鏁版嵁妗ユ帴杩炴帴姹? {}:{}", connection.getHost(), connection.getPort());
            
            // 娴嬭瘯缃戠粶杩炴帴
            testNetworkConnection(connection);
            
            HikariConfig config = new HikariConfig();

            // 鍩烘湰杩炴帴淇℃伅
            String driverClassName = getDriverClassName(connection.getType().name());
            String jdbcUrl = buildConnectionUrl(connection);
            
            config.setDriverClassName(driverClassName);
            config.setJdbcUrl(jdbcUrl);
            config.setUsername(connection.getUsername());
            config.setPassword(connection.getPassword());

            // 鏁版嵁妗ユ帴涓撶敤杩炴帴姹犻厤缃?            config.setMaximumPoolSize(MAX_POOL_SIZE);
            config.setMinimumIdle(MIN_IDLE);
            config.setConnectionTimeout(CONNECTION_TIMEOUT);
            config.setIdleTimeout(IDLE_TIMEOUT);
            config.setMaxLifetime(MAX_LIFETIME);
            config.setValidationTimeout(VALIDATION_TIMEOUT);

            // 杩炴帴姹犲悕绉?- 浣跨敤鐙珛鍓嶇紑閬垮厤鍐茬獊
            config.setPoolName("DataBridge-" + connection.getId());

            // 杩炴帴娴嬭瘯閰嶇疆 - 鏍规嵁鏁版嵁搴撶被鍨嬭缃?            String dbType = connection.getType().name().toUpperCase();
            config.setConnectionTestQuery(getConnectionTestQuery(dbType));
            String initSql = getConnectionInitSql(dbType);
            if (initSql != null && !initSql.isEmpty()) {
                config.setConnectionInitSql(initSql);
            }

            // 鏁版嵁妗ユ帴涓撶敤閰嶇疆
            config.setInitializationFailTimeout(15000); // 15绉掑垵濮嬪寲瓒呮椂
            config.setRegisterMbeans(false); // 鍏抽棴JMX鐩戞帶锛岄伩鍏嶅啿绐?            config.setLeakDetectionThreshold(30000); // 30绉掕繛鎺ユ硠婕忔娴?            config.setAutoCommit(true);
            config.setKeepaliveTime(30000); // 30绉掍繚娲?
            // 鏁版嵁搴撶壒瀹氬睘鎬ч厤缃?            addDatabaseSpecificProperties(config, dbType);

            // 鍒涘缓鏁版嵁婧?            HikariDataSource dataSource = new HikariDataSource(config);
            
            // 娴嬭瘯杩炴帴
            testDataSource(dataSource);
            
            log.info("鏁版嵁妗ユ帴杩炴帴姹犲垱寤烘垚鍔?);
            return dataSource;
            
        } catch (Exception e) {
            log.error("鍒涘缓鏁版嵁妗ユ帴杩炴帴姹犲け璐? {}:{} - {}", 
                     connection.getHost(), connection.getPort(), e.getMessage());
            
            // 鏍规嵁閿欒绫诲瀷鎻愪緵瑙ｅ喅寤鸿
            if (e.getMessage().contains("Access denied")) {
                log.error("瑙ｅ喅寤鸿: 妫€鏌ySQL鐢ㄦ埛鏉冮檺锛岀‘淇濈敤鎴?'{}' 鏈夎闂暟鎹簱 '{}' 鐨勬潈闄?, 
                         connection.getUsername(), getDatabaseName(connection));
            } else if (e.getMessage().contains("Could not create connection")) {
                log.error("瑙ｅ喅寤鸿: 妫€鏌ョ綉缁滆繛鎺ュ拰MySQL鏈嶅姟锛岀‘淇濈鍙?{} 鍙闂?, connection.getPort());
            }
            
            throw new RuntimeException("鏁版嵁妗ユ帴杩炴帴姹犲垱寤哄け璐? " + e.getMessage(), e);
        }
    }

    /**
     * 娣诲姞MySQL鐗瑰畾灞炴€?     *
     * @param config HikariCP閰嶇疆
     */
    private void addMySQLProperties(HikariConfig config) {
        config.addDataSourceProperty("useSSL", "false");
        config.addDataSourceProperty("allowPublicKeyRetrieval", "true");
        config.addDataSourceProperty("autoReconnect", "true");
        config.addDataSourceProperty("failOverReadOnly", "false");
        config.addDataSourceProperty("maxReconnects", "2"); // 鍑忓皯閲嶈繛娆℃暟
        config.addDataSourceProperty("initialTimeout", "1");
        config.addDataSourceProperty("connectTimeout", "20000");
        config.addDataSourceProperty("socketTimeout", "20000");
        config.addDataSourceProperty("useLocalSessionState", "true");
        config.addDataSourceProperty("rewriteBatchedStatements", "true");
        config.addDataSourceProperty("cachePrepStmts", "true");
        config.addDataSourceProperty("useServerPrepStmts", "true");
        config.addDataSourceProperty("maintainTimeStats", "false");
        config.addDataSourceProperty("elideSetAutoCommits", "true");
        config.addDataSourceProperty("useLocalTransactionState", "true");
        config.addDataSourceProperty("alwaysSendSetIsolation", "false");
        config.addDataSourceProperty("cacheCallableStmts", "true");
        config.addDataSourceProperty("cacheResultSetMetadata", "true");
        config.addDataSourceProperty("cacheServerConfiguration", "true");
    }

    /**
     * 娣诲姞PostgreSQL鐗瑰畾灞炴€?     *
     * @param config HikariCP閰嶇疆
     */
    private void addPostgreSQLProperties(HikariConfig config) {
        config.addDataSourceProperty("tcpKeepAlive", "true");
        config.addDataSourceProperty("socketTimeout", "20");
        config.addDataSourceProperty("loginTimeout", "20");
    }

    /**
     * 娣诲姞Oracle鐗瑰畾灞炴€?     *
     * @param config HikariCP閰嶇疆
     */
    private void addOracleProperties(HikariConfig config) {
        config.addDataSourceProperty("oracle.net.CONNECT_TIMEOUT", "20000");
        config.addDataSourceProperty("oracle.jdbc.ReadTimeout", "20000");
    }

    /**
     * 娣诲姞SQL Server鐗瑰畾灞炴€?     *
     * @param config HikariCP閰嶇疆
     */
    private void addSQLServerProperties(HikariConfig config) {
        config.addDataSourceProperty("loginTimeout", "20");
        config.addDataSourceProperty("socketTimeout", "20000");
        config.addDataSourceProperty("encrypt", "false");
        config.addDataSourceProperty("trustServerCertificate", "true");
    }

    /**
     * 娣诲姞H2鐗瑰畾灞炴€?     *
     * @param config HikariCP閰嶇疆
     */
    private void addH2Properties(HikariConfig config) {
        // H2鏁版嵁搴撻€氬父涓嶉渶瑕佺壒娈婇厤缃?        config.addDataSourceProperty("AUTO_SERVER", "true");
    }

    /**
     * 娴嬭瘯缃戠粶杩炴帴
     *
     * @param connection 杩炴帴閰嶇疆
     */
    private void testNetworkConnection(ResourceConnection connection) {
        try {
            java.net.Socket socket = new java.net.Socket();
            socket.connect(new java.net.InetSocketAddress(connection.getHost(), connection.getPort()), 5000);
            socket.close();
        } catch (Exception e) {
            log.error("缃戠粶杩炴帴娴嬭瘯澶辫触: {}:{} - {}", connection.getHost(), connection.getPort(), e.getMessage());
            throw new RuntimeException("鏃犳硶杩炴帴鍒版暟鎹簱鏈嶅姟鍣? " + e.getMessage(), e);
        }
    }

    /**
     * 娴嬭瘯鏁版嵁婧愯繛鎺?     *
     * @param dataSource 鏁版嵁婧?     */
    private void testDataSource(DataSource dataSource) {
        try (java.sql.Connection conn = dataSource.getConnection()) {
            if (!conn.isValid(2)) {
                throw new RuntimeException("杩炴帴鏃犳晥");
            }
        } catch (Exception e) {
            log.error("鏁版嵁妗ユ帴杩炴帴娴嬭瘯澶辫触: {}", e.getMessage());
            throw new RuntimeException("鏁版嵁妗ユ帴杩炴帴娴嬭瘯澶辫触: " + e.getMessage(), e);
        }
    }

    /**
     * 妫€鏌ユ暟鎹簮鏄惁鍋ュ悍
     *
     * @param dataSource 鏁版嵁婧?     * @return 鏄惁鍋ュ悍
     */
    private boolean isDataSourceHealthy(DataSource dataSource) {
        try {
            if (dataSource instanceof HikariDataSource) {
                HikariDataSource hikariDataSource = (HikariDataSource) dataSource;
                
                // 妫€鏌ヨ繛鎺ユ睜鏄惁宸插叧闂?                if (hikariDataSource.isClosed()) {
                    return false;
                }
                
                // 妫€鏌ヨ繛鎺ユ睜鐘舵€?                try (java.sql.Connection conn = hikariDataSource.getConnection()) {
                    return conn.isValid(2);
                }
            }
            
            // 瀵逛簬闈濰ikariCP鏁版嵁婧愶紝灏濊瘯鑾峰彇杩炴帴
            try (java.sql.Connection conn = dataSource.getConnection()) {
                return conn.isValid(2);
            }
        } catch (Exception e) {
            return false;
        }
    }

    /**
     * 鏋勫缓杩炴帴URL
     *
     * @param connection 杩炴帴閰嶇疆
     * @return 杩炴帴URL
     */
    private String buildConnectionUrl(ResourceConnection connection) {
        String dbType = connection.getType().name().toUpperCase();
        String host = connection.getHost();
        Integer port = connection.getPort();
        String databaseName = getDatabaseName(connection);
        
        return switch (dbType) {
            case "MYSQL" -> String.format(
                "jdbc:mysql://%s:%d/%s?useSSL=false&allowPublicKeyRetrieval=true&autoReconnect=true&failOverReadOnly=false&maxReconnects=2&initialTimeout=1&connectTimeout=20000&socketTimeout=20000&useLocalSessionState=true&rewriteBatchedStatements=true&cachePrepStmts=true&useServerPrepStmts=true&maintainTimeStats=false&elideSetAutoCommits=true&useLocalTransactionState=true&alwaysSendSetIsolation=false&cacheCallableStmts=true&cacheResultSetMetadata=true&cacheServerConfiguration=true",
                host, port, databaseName);
            case "POSTGRESQL" -> String.format("jdbc:postgresql://%s:%d/%s", host, port, databaseName);
            case "H2" -> String.format("jdbc:h2:tcp://%s:%d/%s", host, port, databaseName);
            case "ORACLE" -> String.format("jdbc:oracle:thin:@%s:%d:%s", host, port, databaseName);
            case "SQLSERVER" -> String.format("jdbc:sqlserver://%s:%d;databaseName=%s;characterEncoding=UTF-8", host, port, databaseName);
            default -> throw new IllegalArgumentException("涓嶆敮鎸佺殑鏁版嵁搴撶被鍨? " + dbType);
        };
    }

    /**
     * 鑾峰彇鏁版嵁搴撳悕绉?     *
     * @param connection 杩炴帴閰嶇疆
     * @return 鏁版嵁搴撳悕绉?     */
    private String getDatabaseName(ResourceConnection connection) {
        // 浣跨敤鏁版嵁搴撳悕绉板瓧娈碉紝濡傛灉涓虹┖鍒欐牴鎹暟鎹簱绫诲瀷浣跨敤榛樿鍊?        String databaseName = connection.getDatabaseName();
        if (databaseName != null && !databaseName.trim().isEmpty()) {
            return databaseName;
        }
        // 鏍规嵁鏁版嵁搴撶被鍨嬭繑鍥為粯璁ゆ暟鎹簱鍚?        String dbType = connection.getType().name().toUpperCase();
        return switch (dbType) {
            case "MYSQL" -> "mysql";
            case "POSTGRESQL" -> "postgres";
            case "H2" -> "test";
            case "ORACLE" -> "ORCL";
            case "SQLSERVER" -> "master";
            default -> "mysql";
        };
    }

    /**
     * 鑾峰彇椹卞姩绫诲悕
     *
     * @param dbType 鏁版嵁搴撶被鍨?     * @return 椹卞姩绫诲悕
     */
    private String getDriverClassName(String dbType) {
        return switch (dbType.toUpperCase()) {
            case "MYSQL" -> "com.mysql.cj.jdbc.Driver";
            case "POSTGRESQL" -> "org.postgresql.Driver";
            case "H2" -> "org.h2.Driver";
            case "ORACLE" -> "oracle.jdbc.driver.OracleDriver";
            case "SQLSERVER" -> "com.microsoft.sqlserver.jdbc.SQLServerDriver";
            default -> throw new IllegalArgumentException("涓嶆敮鎸佺殑鏁版嵁搴撶被鍨? " + dbType);
        };
    }

    /**
     * 鑾峰彇杩炴帴娴嬭瘯SQL - 鏍规嵁鏁版嵁搴撶被鍨嬭繑鍥炰笉鍚岀殑娴嬭瘯SQL
     *
     * @param dbType 鏁版嵁搴撶被鍨?     * @return 娴嬭瘯SQL
     */
    private String getConnectionTestQuery(String dbType) {
        return switch (dbType) {
            case "ORACLE" -> "SELECT 1 FROM DUAL";
            case "SQLSERVER" -> "SELECT 1";
            default -> "SELECT 1";
        };
    }

    /**
     * 鑾峰彇杩炴帴鍒濆鍖朣QL - 鏍规嵁鏁版嵁搴撶被鍨嬭繑鍥炰笉鍚岀殑鍒濆鍖朣QL
     *
     * @param dbType 鏁版嵁搴撶被鍨?     * @return 鍒濆鍖朣QL锛屽鏋滀笉闇€瑕佸垯杩斿洖null
     */
    private String getConnectionInitSql(String dbType) {
        return switch (dbType) {
            case "MYSQL" -> "SET SESSION wait_timeout=28800";
            default -> null; // 鍏朵粬鏁版嵁搴撲笉闇€瑕佸垵濮嬪寲SQL
        };
    }

    /**
     * 娣诲姞鏁版嵁搴撶壒瀹氬睘鎬?     *
     * @param config HikariCP閰嶇疆
     * @param dbType 鏁版嵁搴撶被鍨?     */
    private void addDatabaseSpecificProperties(HikariConfig config, String dbType) {
        switch (dbType) {
            case "MYSQL":
                addMySQLProperties(config);
                break;
            case "POSTGRESQL":
                addPostgreSQLProperties(config);
                break;
            case "ORACLE":
                addOracleProperties(config);
                break;
            case "SQLSERVER":
                addSQLServerProperties(config);
                break;
            case "H2":
                addH2Properties(config);
                break;
            default:
                // 鍏朵粬鏁版嵁搴撲娇鐢ㄩ粯璁ら厤缃?                break;
        }
    }

    /**
     * 鐢熸垚缂撳瓨閿?- 浣跨敤鐙珛鍓嶇紑閬垮厤鍐茬獊
     *
     * @param connection 杩炴帴閰嶇疆
     * @return 缂撳瓨閿?     */
    private String generateCacheKey(ResourceConnection connection) {
        return String.format("DataBridge_%s_%s_%s_%s_%s",
                connection.getType().name(),
                connection.getHost(),
                connection.getPort(),
                connection.getUsername(),
                getDatabaseName(connection));
    }

    /**
     * 绉婚櫎鎸囧畾杩炴帴姹?     *
     * @param connection 杩炴帴閰嶇疆
     */
    public void removeDataSource(ResourceConnection connection) {
        String cacheKey = generateCacheKey(connection);
        DataSource dataSource = connectionPoolCache.remove(cacheKey);
        if (dataSource instanceof HikariDataSource) {
            try {
                ((HikariDataSource) dataSource).close();
                log.info("宸插叧闂暟鎹ˉ鎺ヨ繛鎺ユ睜: {}", cacheKey);
            } catch (Exception e) {
                log.warn("鍏抽棴鏁版嵁妗ユ帴杩炴帴姹犲け璐? {} - {}", cacheKey, e.getMessage());
            }
        }
    }

    /**
     * 鍚姩淇濇椿浠诲姟
     */
    private void startKeepAliveTask() {
        keepAliveScheduler.scheduleWithFixedDelay(() -> {
            try {
                connectionPoolCache.forEach((key, dataSource) -> {
                    if (!isDataSourceHealthy(dataSource)) {
                        log.warn("妫€娴嬪埌涓嶅仴搴风殑杩炴帴姹? {}", key);
                    }
                });
            } catch (Exception e) {
                log.error("杩炴帴姹犱繚娲绘鏌ュけ璐? {}", e.getMessage());
            }
        }, KEEP_ALIVE_INTERVAL, KEEP_ALIVE_INTERVAL, TimeUnit.MILLISECONDS);
        
        log.info("鏁版嵁妗ユ帴杩炴帴姹犱繚娲讳换鍔″凡鍚姩锛屾鏌ラ棿闅? {}绉?, KEEP_ALIVE_INTERVAL / 1000);
    }

    /**
     * 鍏抽棴鎵€鏈夎繛鎺ユ睜
     */
    public void shutdown() {
        log.info("寮€濮嬪叧闂墍鏈夋暟鎹ˉ鎺ヨ繛鎺ユ睜...");
        
        // 鍏抽棴淇濇椿璋冨害鍣?        keepAliveScheduler.shutdown();
        try {
            if (!keepAliveScheduler.awaitTermination(5, TimeUnit.SECONDS)) {
                keepAliveScheduler.shutdownNow();
            }
        } catch (InterruptedException e) {
            keepAliveScheduler.shutdownNow();
            Thread.currentThread().interrupt();
        }
        
        // 鍏抽棴鎵€鏈夎繛鎺ユ睜
        connectionPoolCache.forEach((key, dataSource) -> {
            try {
                if (dataSource instanceof HikariDataSource) {
                    ((HikariDataSource) dataSource).close();
                }
            } catch (Exception e) {
                log.warn("鍏抽棴鏁版嵁妗ユ帴杩炴帴姹犲け璐? {} - {}", key, e.getMessage());
            }
        });
        connectionPoolCache.clear();
        log.info("鎵€鏈夋暟鎹ˉ鎺ヨ繛鎺ユ睜宸插叧闂?);
    }

    /**
     * 鑾峰彇杩炴帴姹犵姸鎬?     *
     * @return 杩炴帴姹犵姸鎬佷俊鎭?     */
    public String getPoolStatus() {
        StringBuilder status = new StringBuilder();
        status.append("鏁版嵁妗ユ帴杩炴帴姹犵姸鎬?\n");
        connectionPoolCache.forEach((key, dataSource) -> {
            if (dataSource instanceof HikariDataSource) {
                HikariDataSource hikariDataSource = (HikariDataSource) dataSource;
                status.append(String.format("  %s: 娲昏穬=%d, 绌洪棽=%d, 绛夊緟=%d\n",
                        key,
                        hikariDataSource.getHikariPoolMXBean().getActiveConnections(),
                        hikariDataSource.getHikariPoolMXBean().getIdleConnections(),
                        hikariDataSource.getHikariPoolMXBean().getThreadsAwaitingConnection()));
            }
        });
        return status.toString();
    }

    /**
     * 鑾峰彇杩炴帴姹犳暟閲?     *
     * @return 杩炴帴姹犳暟閲?     */
    public int getPoolCount() {
        return connectionPoolCache.size();
    }

}

