package org.example.util;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

public class DatabaseInitializer {
    private static final String DB_URL = "jdbc:mysql://localhost:3306/?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true";
    private static final String DB_NAME = "userdb";
    private static final String USERNAME = "root";
    private static final String PASSWORD = "ABCabc314614";
    private static final String INIT_SCRIPT = "db_script/init.sql";

    public static void initializeDatabase() {
        try {
            // 创建数据库连接（连接到MySQL服务器）
            Connection conn = DriverManager.getConnection(DB_URL, USERNAME, PASSWORD);
            
            // 创建数据库
            try (Statement stmt = conn.createStatement()) {
                stmt.execute("CREATE DATABASE IF NOT EXISTS " + DB_NAME);
                stmt.execute("USE " + DB_NAME);
            }
            
            // 读取并执行初始化脚本
            String scriptContent = new String(Files.readAllBytes(Paths.get(INIT_SCRIPT)));
            
            // 分割并执行每个SQL语句
            String[] statements = scriptContent.split(";");
            for (String sql : statements) {
                sql = sql.trim();
                if (!sql.isEmpty()) {
                    try (Statement stmt = conn.createStatement()) {
                        stmt.execute(sql);
                    }
                }
            }
            
            conn.close();
            System.out.println("MySQL数据库初始化成功！");
        } catch (SQLException | IOException e) {
            System.err.println("MySQL数据库初始化失败: " + e.getMessage());
            e.printStackTrace();
        }
    }
}