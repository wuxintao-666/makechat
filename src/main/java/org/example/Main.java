package org.example;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;

import org.example.ui.RegisterFrame;
import org.example.util.DatabaseInitializer;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                // 初始化数据库
                DatabaseInitializer.initializeDatabase();
                
                try {
                    // 设置系统外观
                    UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
                } catch (Exception e) {
                    System.err.println("设置系统外观时发生错误:");
                    e.printStackTrace(System.err);
                }
                new RegisterFrame().setVisible(true);
            }
        });
    }
}