package org.example.util;

public class DatabaseInitTool {
    public static void main(String[] args) {
        System.out.println("开始初始化数据库...");
        DatabaseInitializer.initializeDatabase();
        System.out.println("数据库初始化完成。");
    }
}