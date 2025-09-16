package org.example.util;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
import java.nio.file.Files;
import java.nio.file.Paths;

public class DatabaseInitializer {
    private static final String DB_URL = "jdbc:sqlite:users.db";
    private static final String INIT_SCRIPT = "db_script/init.sql";

    public static void initializeDatabase() {
        try {
            // 创建数据库连接
            Connection conn = DriverManager.getConnection(DB_URL);
            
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
            System.out.println("数据库初始化成功！");
        } catch (SQLException | IOException e) {
            System.err.println("数据库初始化失败: " + e.getMessage());
            e.printStackTrace();
        }
    }
}