package org.example;

import org.example.ui.RegisterFrame;
import org.example.util.DatabaseInitializer;

import javax.swing.*;

public class Main {
    public static void main(String[] args) {
        // 初始化数据库
        DatabaseInitializer.initializeDatabase();
        
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                try {
                    // 设置系统外观
                    UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
                } catch (Exception e) {
                    e.printStackTrace();
                }
                new RegisterFrame().setVisible(true);
            }
        });
    }
}