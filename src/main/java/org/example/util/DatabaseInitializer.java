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
        System.out.println("尝试连接到数据库服务器...");
        try(Connection conn = DriverManager.getConnection(DB_URL, USERNAME, PASSWORD)){
            System.out.println("成功连接到数据库服务器");
            
            // 创建数据库
            try (Statement stmt = conn.createStatement()) {
                System.out.println("创建数据库: " + DB_NAME);
                stmt.execute("CREATE DATABASE IF NOT EXISTS " + DB_NAME);
                stmt.execute("USE " + DB_NAME);
                System.out.println("成功创建并使用数据库: " + DB_NAME);
            }
            
            // 读取并执行初始化脚本
            System.out.println("读取初始化脚本: " + INIT_SCRIPT);
            String scriptContent = new String(Files.readAllBytes(Paths.get(INIT_SCRIPT)));
            System.out.println("脚本内容长度: " + scriptContent.length());
            
            // 分割并执行每个SQL语句
            String[] statements = scriptContent.split(";");
            System.out.println("分割成 " + statements.length + " 个语句");
            
            for (int i = 0; i < statements.length; i++) {
                String sql = statements[i].trim();
                if (!sql.isEmpty()) {
                    System.out.println("执行语句 " + (i+1) + ": " + sql);
                    try (Statement stmt = conn.createStatement()) {
                        stmt.execute(sql);
                        System.out.println("语句 " + (i+1) + " 执行成功");
                    } catch (SQLException e) {
                        System.err.println("执行语句 " + (i+1) + " 时出错: " + e.getMessage());
                        throw e;
                    }
                }
            }
            
            conn.close();
            System.out.println("MySQL数据库初始化成功！");
        } catch (SQLException e) {
            System.err.println("MySQL数据库初始化失败 - SQL异常: " + e.getMessage());
            e.printStackTrace(System.err);
        } catch (IOException e) {
            System.err.println("MySQL数据库初始化失败 - IO异常: " + e.getMessage());
            e.printStackTrace(System.err);
        } catch (Exception e) {
            System.err.println("MySQL数据库初始化失败 - 其他异常: " + e.getMessage());
            e.printStackTrace(System.err);
        }
    }
}