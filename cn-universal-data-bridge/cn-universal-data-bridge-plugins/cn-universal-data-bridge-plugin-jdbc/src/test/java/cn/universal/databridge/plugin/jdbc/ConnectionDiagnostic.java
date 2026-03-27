/*
 *
 * Copyright (c) 2025, LiexIoT. All Rights Reserved.
 *
 * @Description: MySQL杩炴帴璇婃柇宸ュ叿
 * @Author: gitee.com/LiexIoT
 * @Email: wo8335224@gmail.com
 * @Wechat: outlookFil
 *
 */

package cn.universal.databridge.plugin.jdbc;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/**
 * MySQL杩炴帴璇婃柇宸ュ叿
 * 鐢ㄤ簬鎺掓煡杩炴帴闂
 */
public class ConnectionDiagnostic {

    public static void main(String[] args) {
        // 娴嬭瘯涓嶅悓鐨勮繛鎺ラ厤缃?        testConnection("jdbc:mysql://192.168.31.194:3306/test?useSSL=false&allowPublicKeyRetrieval=true", "root", "password");
        testConnection("jdbc:mysql://192.168.31.194:3306/test?useSSL=false&allowPublicKeyRetrieval=true&autoReconnect=true", "root", "password");
        testConnection("jdbc:mysql://192.168.31.194:3306/test?useSSL=false&allowPublicKeyRetrieval=true&useLocalSessionState=true", "root", "password");
    }

    private static void testConnection(String url, String username, String password) {
        System.out.println("=== 娴嬭瘯杩炴帴閰嶇疆 ===");
        System.out.println("URL: " + url);
        System.out.println("Username: " + username);
        
        try {
            // 璁剧疆杩炴帴灞炴€?            Properties props = new Properties();
            props.setProperty("user", username);
            props.setProperty("password", password);
            props.setProperty("useSSL", "false");
            props.setProperty("allowPublicKeyRetrieval", "true");
            props.setProperty("autoReconnect", "true");
            props.setProperty("failOverReadOnly", "false");
            props.setProperty("maxReconnects", "3");
            props.setProperty("connectTimeout", "30000");
            props.setProperty("socketTimeout", "30000");
            
            Connection conn = DriverManager.getConnection(url, props);
            System.out.println("鉁?杩炴帴鎴愬姛锛?);
            
            // 娴嬭瘯鏌ヨ
            conn.createStatement().executeQuery("SELECT 1");
            System.out.println("鉁?鏌ヨ娴嬭瘯鎴愬姛锛?);
            
            conn.close();
            System.out.println("鉁?杩炴帴鍏抽棴鎴愬姛锛?);
            
        } catch (SQLException e) {
            System.out.println("鉂?杩炴帴澶辫触: " + e.getMessage());
            System.out.println("閿欒浠ｇ爜: " + e.getErrorCode());
            System.out.println("SQL鐘舵€? " + e.getSQLState());
        }
        
        System.out.println();
    }
}

