package org.example.ui;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class MainFrame extends JFrame {
    private String loggedInUser;
    
    public MainFrame(String username) {
        this.loggedInUser = username;
        initializeComponents();
        setupLayout();
        setupEventHandlers();
        setupFrame();
    }

    private void initializeComponents() {
        // 可以在这里添加主界面的组件
    }

    private void setupLayout() {
        setTitle("主界面 - 欢迎, " + loggedInUser);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());
        
        // 添加欢迎标签
        JLabel welcomeLabel = new JLabel("欢迎使用聊天应用, " + loggedInUser + "!", JLabel.CENTER);
        welcomeLabel.setFont(new Font("微软雅黑", Font.BOLD, 16));
        add(welcomeLabel, BorderLayout.CENTER);
        
        // 添加退出按钮
        JButton logoutButton = new JButton("退出登录");
        JPanel buttonPanel = new JPanel(new FlowLayout());
        buttonPanel.add(logoutButton);
        add(buttonPanel, BorderLayout.SOUTH);
        
        pack();
    }

    private void setupEventHandlers() {
        // 退出登录按钮事件
        JButton logoutButton = (JButton) ((JPanel) getContentPane().getComponent(1)).getComponent(0);
        logoutButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                dispose(); // 关闭当前窗口
                // 重新打开登录窗口
                SwingUtilities.invokeLater(new Runnable() {
                    @Override
                    public void run() {
                        new LoginFrame().setVisible(true);
                    }
                });
            }
        });
    }

    private void setupFrame() {
        setLocationRelativeTo(null); // 居中显示
        setResizable(true); // 允许调整大小
        setSize(400, 300); // 设置初始大小
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                try {
                    // 设置系统外观
                    UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
                } catch (Exception e) {
                    System.err.println("设置系统外观时发生异常: " + e.getMessage());
                    e.printStackTrace(System.err);
                }
                new MainFrame("测试用户").setVisible(true);
            }
        });
    }
}