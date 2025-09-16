package org.example.ui;

import org.example.service.UserService;
import org.example.model.User;
import org.example.model.Friendship;
import org.example.websocket.ChatClient;

import javax.swing.*;
import javax.swing.border.TitledBorder;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.List;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

public class MainFrame extends JFrame {
    private String loggedInUser;
    private Long loggedInUserId;
    private UserService userService;
    private ChatClient chatClient;
    
    // UI组件
    private JList<String> friendList;
    private DefaultListModel<String> friendListModel;
    private JList<String> pendingRequestsList;
    private DefaultListModel<String> pendingRequestsModel;
    private JTextField addFriendField;
    
    // 保存按钮引用以避免硬编码获取组件
    private JButton addFriendButton;
    private JButton acceptButton;
    private JButton rejectButton;
    private JButton deleteFriendButton;
    private JButton refreshButton;
    private JButton logoutButton;
    
    // 简化聊天界面的组件
    private JFrame chatOnlyFrame;
    private JTextArea chatOnlyArea;
    private JTextField chatOnlyMessageField;
    private JButton chatOnlySendButton;
    private String currentChatFriend; // 当前聊天的好友
    
    // 用于存储每个好友的聊天记录
    private Map<String, StringBuilder> chatHistories;
    
    public MainFrame(String username, Long userId) {
        this.loggedInUser = username;
        this.loggedInUserId = userId;
        this.userService = new UserService();
        this.chatHistories = new HashMap<>();
        initializeComponents();
        setupLayout();
        setupEventHandlers();
        setupFrame();
        initializeWebSocketClient();
        loadFriends();
        loadPendingRequests();
    }

    private void initializeComponents() {
        // 初始化好友列表
        friendListModel = new DefaultListModel<>();
        friendList = new JList<>(friendListModel);
        friendList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        
        // 初始化好友申请列表
        pendingRequestsModel = new DefaultListModel<>();
        pendingRequestsList = new JList<>(pendingRequestsModel);
        pendingRequestsList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        
        // 初始化添加好友输入框
        addFriendField = new JTextField();
        
        // 初始化按钮
        addFriendButton = new JButton("添加");
        acceptButton = new JButton("接受");
        acceptButton.setBackground(new Color(144, 238, 144)); // 浅绿色
        rejectButton = new JButton("拒绝");
        rejectButton.setBackground(new Color(255, 182, 193)); // 浅红色
        deleteFriendButton = new JButton("删除好友");
        refreshButton = new JButton("刷新");
        logoutButton = new JButton("退出登录");
        
        // 初始化简化聊天界面的组件
        chatOnlyArea = new JTextArea();
        chatOnlyArea.setEditable(false);
        chatOnlyArea.setLineWrap(true);
        chatOnlyArea.setWrapStyleWord(true);
        
        chatOnlyMessageField = new JTextField();
        chatOnlySendButton = new JButton("发送");
    }

    private void setupLayout() {
        setTitle("主界面 - 欢迎, " + loggedInUser);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());
        
        // 创建主面板
        JPanel mainPanel = new JPanel(new GridLayout(1, 2, 10, 10));
        
        // 左侧面板 - 好友列表和添加好友
        JPanel leftPanel = new JPanel(new BorderLayout());
        leftPanel.setBorder(new TitledBorder("好友列表"));
        
        // 好友列表滚动面板
        JScrollPane friendListScrollPane = new JScrollPane(friendList);
        leftPanel.add(friendListScrollPane, BorderLayout.CENTER);
        
        // 删除好友按钮面板
        JPanel deleteFriendPanel = new JPanel(new FlowLayout());
        deleteFriendPanel.add(deleteFriendButton);
        leftPanel.add(deleteFriendPanel, BorderLayout.NORTH);
        
        // 添加好友面板
        JPanel addFriendPanel = new JPanel(new BorderLayout());
        addFriendPanel.setBorder(new TitledBorder("添加好友"));
        addFriendPanel.add(new JLabel("用户名:"), BorderLayout.WEST);
        addFriendPanel.add(addFriendField, BorderLayout.CENTER);
        addFriendPanel.add(addFriendButton, BorderLayout.EAST);
        leftPanel.add(addFriendPanel, BorderLayout.SOUTH);
        
        // 右侧面板 - 好友申请
        JPanel rightPanel = new JPanel(new BorderLayout());
        rightPanel.setBorder(new TitledBorder("好友申请"));
        
        // 好友申请列表滚动面板
        JScrollPane pendingRequestsScrollPane = new JScrollPane(pendingRequestsList);
        rightPanel.add(pendingRequestsScrollPane, BorderLayout.CENTER);
        
        // 好友申请操作面板
        JPanel requestActionPanel = new JPanel(new FlowLayout());
        requestActionPanel.add(acceptButton);
        requestActionPanel.add(rejectButton);
        rightPanel.add(requestActionPanel, BorderLayout.SOUTH);
        
        // 将两个面板添加到主面板
        mainPanel.add(leftPanel);
        mainPanel.add(rightPanel);
        
        add(mainPanel, BorderLayout.CENTER);
        
        // 底部面板 - 退出按钮
        JPanel bottomPanel = new JPanel(new FlowLayout());
        bottomPanel.add(refreshButton);
        bottomPanel.add(logoutButton);
        add(bottomPanel, BorderLayout.SOUTH);
        
        pack();
    }

    private void setupEventHandlers() {
        // 添加好友按钮事件
        addFriendButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                addFriend();
            }
        });
        
        // 接受好友申请按钮事件
        acceptButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                acceptFriendRequest();
            }
        });
        
        // 拒绝好友申请按钮事件
        rejectButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                rejectFriendRequest();
            }
        });
        
        // 删除好友按钮事件
        deleteFriendButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                deleteFriend();
            }
        });
        
        // 退出登录按钮事件
        logoutButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                // 关闭WebSocket连接
                if (chatClient != null) {
                    try {
                        chatClient.close(); // 需要在ChatClient中添加close方法
                    } catch (Exception ex) {
                        System.err.println("关闭WebSocket连接时出错: " + ex.getMessage());
                    }
                }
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
        
        // 刷新按钮事件
        refreshButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                // 刷新好友列表和好友申请列表
                loadFriends();
                loadPendingRequests();
                JOptionPane.showMessageDialog(MainFrame.this, "界面已刷新", "提示", JOptionPane.INFORMATION_MESSAGE);
            }
        });
        
        // 简化聊天界面的事件处理
        chatOnlySendButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                sendChatOnlyMessage();
            }
        });
        
        chatOnlyMessageField.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                sendChatOnlyMessage();
            }
        });
        
        // 双击好友列表中的好友打开简化聊天窗口
        friendList.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                if (evt.getClickCount() == 2) {
                    openChatOnlyWindow();
                }
            }
        });
    }

    private void setupFrame() {
        setLocationRelativeTo(null); // 居中显示
        setResizable(true); // 允许调整大小
        setSize(600, 500); // 设置初始大小
    }
    
    private void initializeWebSocketClient() {
        try {
            chatClient = new ChatClient();
            chatClient.setMessageHandler(new ChatClient.MessageHandler() {
                @Override
                public void onMessage(String message) {
                    if (message.startsWith("CHAT:")) {
                        // 处理聊天消息
                        String[] parts = message.split(":", 3);
                        if (parts.length == 3) {
                            String sender = parts[1];
                            String content = parts[2];
                            // 保存聊天记录（无论聊天窗口是否打开）
                            saveChatHistory(sender, sender + ": " + content + "\n");
                            // 如果聊天窗口打开且是当前聊天的好友，则更新显示
                            if (chatOnlyArea != null && sender.equals(currentChatFriend)) {
                                chatOnlyArea.append(sender + ": " + content + "\n");
                            }
                        }
                    } else if (message.startsWith("USER_STATUS:")) {
                        // 处理用户状态消息
                        String[] parts = message.split(":");
                        if (parts.length == 3) {
                            String username = parts[1];
                            String status = parts[2];
                            // 更新用户状态的逻辑可以在这里实现
                            System.out.println("用户 " + username + " 状态更新为: " + status);
                        }
                    } else if (message.startsWith("FRIEND_REQUEST:")) {
                        // 处理好友请求消息
                        String[] parts = message.split(":");
                        if (parts.length >= 3) {
                            String requester = parts[1];
                            // 显示好友请求对话框
                            SwingUtilities.invokeLater(() -> {
                                int option = JOptionPane.showConfirmDialog(
                                    MainFrame.this,
                                    requester + " 想添加您为好友，是否接受？",
                                    "好友请求",
                                    JOptionPane.YES_NO_OPTION
                                );
                                
                                if (option == JOptionPane.YES_OPTION) {
                                    // 接受好友请求
                                    acceptFriendRequestFromWebSocket(requester);
                                }
                            });
                        }
                    } else if (message.startsWith("REFRESH_FRIENDS")) {
                        // 刷新好友列表
                        SwingUtilities.invokeLater(() -> {
                            loadFriends();
                            loadPendingRequests();
                        });
                    } else {
                        // 处理其他消息
                        // 保存聊天记录
                        saveChatHistory("system", message + "\n");
                        // 如果聊天窗口打开，则更新显示
                        if (chatOnlyArea != null) {
                            chatOnlyArea.append(message + "\n");
                        }
                    }
                }
            });
            
            // 在后台线程中连接到WebSocket服务器，添加重试机制
            new Thread(() -> {
                int retryCount = 0;
                final int maxRetries = 5;
                while (retryCount < maxRetries) {
                    try {
                        chatClient.connect(loggedInUser);
                        System.out.println("成功连接到WebSocket服务器");
                        break; // 连接成功，跳出循环
                    } catch (Exception e) {
                        retryCount++;
                        System.err.println("连接WebSocket服务器失败 (尝试 " + retryCount + "/" + maxRetries + "): " + e.getMessage());
                        if (retryCount < maxRetries) {
                            try {
                                Thread.sleep(2000); // 等待2秒后重试
                            } catch (InterruptedException ie) {
                                Thread.currentThread().interrupt();
                                break;
                            }
                        } else {
                            SwingUtilities.invokeLater(() -> {
                                JOptionPane.showMessageDialog(MainFrame.this, 
                                    "无法连接到聊天服务器，已重试" + maxRetries + "次: " + e.getMessage(), 
                                    "连接错误", 
                                    JOptionPane.ERROR_MESSAGE);
                            });
                        }
                    }
                }
            }).start();
        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, 
                "初始化聊天客户端失败: " + e.getMessage(), 
                "初始化错误", 
                JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void loadFriends() {
        friendListModel.clear();
        List<Friendship> friendships = userService.findFriendshipsByUserId(loggedInUserId);
        if (friendships != null) {
            for (Friendship friendship : friendships) {
                if ("accepted".equals(friendship.getStatus())) {
                    // 获取好友信息
                    Long friendId = friendship.getUserId().equals(loggedInUserId) ? 
                        friendship.getFriendId() : friendship.getUserId();
                    User friend = userService.findUserById(friendId);
                    if (friend != null) {
                        friendListModel.addElement(friend.getUsername());
                        // 初始化聊天记录
                        if (!chatHistories.containsKey(friend.getUsername())) {
                            chatHistories.put(friend.getUsername(), new StringBuilder());
                        }
                    }
                }
            }
        }
    }
    
    private void loadPendingRequests() {
        pendingRequestsModel.clear();
        List<Friendship> friendships = userService.findFriendshipsByUserId(loggedInUserId);
        if (friendships != null) {
            for (Friendship friendship : friendships) {
                if ("pending".equals(friendship.getStatus()) && 
                    friendship.getFriendId().equals(loggedInUserId)) {
                    // 这是一个发送给当前用户的好友申请
                    User requester = userService.findUserById(friendship.getUserId());
                    if (requester != null) {
                        pendingRequestsModel.addElement(requester.getUsername());
                    }
                }
            }
        }
    }
    
    private void addFriend() {
        String friendUsername = addFriendField.getText().trim();
        if (!friendUsername.isEmpty()) {
            User friend = userService.findUserById(loggedInUserId);
            if (friend != null && !friend.getUsername().equals(friendUsername)) {
                // 查找要添加的好友
                User targetUser = null;
                List<User> allUsers = userService.findAllUsers();
                if (allUsers != null) {
                    for (User user : allUsers) {
                        if (user.getUsername().equals(friendUsername)) {
                            targetUser = user;
                            break;
                        }
                    }
                }
                
                if (targetUser != null) {
                    // 发送好友申请
                    boolean success = userService.sendFriendRequest(loggedInUserId, targetUser.getId());
                    if (success) {
                        // 通过WebSocket发送好友请求消息
                        if (chatClient != null) {
                            String friendRequestMessage = "FRIEND_REQUEST:" + loggedInUser + ":" + friendUsername;
                            chatClient.sendMessage(friendRequestMessage);
                        }
                        JOptionPane.showMessageDialog(this, "好友申请已发送", "提示", JOptionPane.INFORMATION_MESSAGE);
                        addFriendField.setText("");
                    } else {
                        JOptionPane.showMessageDialog(this, "发送好友申请失败，可能已存在好友关系", "错误", JOptionPane.ERROR_MESSAGE);
                    }
                } else {
                    JOptionPane.showMessageDialog(this, "用户不存在", "错误", JOptionPane.ERROR_MESSAGE);
                }
            } else {
                JOptionPane.showMessageDialog(this, "不能添加自己为好友", "错误", JOptionPane.ERROR_MESSAGE);
            }
        } else {
            JOptionPane.showMessageDialog(this, "请输入用户名", "提示", JOptionPane.INFORMATION_MESSAGE);
        }
    }
    
    private void acceptFriendRequest() {
        String requesterUsername = pendingRequestsList.getSelectedValue();
        if (requesterUsername != null) {
            // 查找申请者
            User requester = null;
            List<User> allUsers = userService.findAllUsers();
            if (allUsers != null) {
                for (User user : allUsers) {
                    if (user.getUsername().equals(requesterUsername)) {
                        requester = user;
                        break;
                    }
                }
            }
            
            if (requester != null) {
                // 接受好友申请
                boolean success = userService.acceptFriendRequest(requester.getId(), loggedInUserId);
                if (success) {
                    JOptionPane.showMessageDialog(this, "好友申请已接受", "提示", JOptionPane.INFORMATION_MESSAGE);
                    // 使用SwingUtilities.invokeLater确保在EDT中更新UI
                    SwingUtilities.invokeLater(() -> {
                        loadPendingRequests();
                        loadFriends();
                    });
                } else {
                    JOptionPane.showMessageDialog(this, "接受好友申请失败", "错误", JOptionPane.ERROR_MESSAGE);
                }
            } else {
                JOptionPane.showMessageDialog(this, "用户不存在", "错误", JOptionPane.ERROR_MESSAGE);
            }
        } else {
            JOptionPane.showMessageDialog(this, "请选择一个好友申请", "提示", JOptionPane.INFORMATION_MESSAGE);
        }
    }
    
    private void rejectFriendRequest() {
        String requesterUsername = pendingRequestsList.getSelectedValue();
        if (requesterUsername != null) {
            // 在实际应用中，应该从数据库中删除好友申请
            // 这里我们只是从列表中移除
            pendingRequestsModel.removeElement(requesterUsername);
            JOptionPane.showMessageDialog(this, "好友申请已拒绝", "提示", JOptionPane.INFORMATION_MESSAGE);
        } else {
            JOptionPane.showMessageDialog(this, "请选择一个好友申请", "提示", JOptionPane.INFORMATION_MESSAGE);
        }
    }
    
    private void deleteFriend() {
        String friendUsername = friendList.getSelectedValue();
        if (friendUsername != null) {
            // 确认删除操作
            int option = JOptionPane.showConfirmDialog(
                this,
                "确定要删除好友 " + friendUsername + " 吗？",
                "确认删除",
                JOptionPane.YES_NO_OPTION
            );
            
            if (option == JOptionPane.YES_OPTION) {
                // 查找要删除的好友
                User friend = null;
                List<User> allUsers = userService.findAllUsers();
                if (allUsers != null) {
                    for (User user : allUsers) {
                        if (user.getUsername().equals(friendUsername)) {
                            friend = user;
                            break;
                        }
                    }
                }
                
                if (friend != null) {
                    // 删除好友关系
                    boolean success = userService.deleteFriend(loggedInUserId, friend.getId());
                    if (success) {
                        // 通知好友删除操作
                        if (chatClient != null) {
                            String deleteMessage = "FRIEND_DELETED:" + loggedInUser + ":" + friendUsername;
                            chatClient.sendMessage(deleteMessage);
                        }
                        
                        // 刷新好友列表
                        loadFriends();
                        JOptionPane.showMessageDialog(this, "好友已删除", "提示", JOptionPane.INFORMATION_MESSAGE);
                    } else {
                        JOptionPane.showMessageDialog(this, "删除好友失败", "错误", JOptionPane.ERROR_MESSAGE);
                    }
                } else {
                    JOptionPane.showMessageDialog(this, "用户不存在", "错误", JOptionPane.ERROR_MESSAGE);
                }
            }
        } else {
            JOptionPane.showMessageDialog(this, "请选择一个好友删除", "提示", JOptionPane.INFORMATION_MESSAGE);
        }
    }

    private void acceptFriendRequestFromWebSocket(String requesterUsername) {
        // 查找申请者
        User requester = null;
        List<User> allUsers = userService.findAllUsers();
        if (allUsers != null) {
            for (User user : allUsers) {
                if (user.getUsername().equals(requesterUsername)) {
                    requester = user;
                    break;
                }
            }
        }
        
        if (requester != null) {
            // 接受好友申请
            boolean success = userService.acceptFriendRequest(requester.getId(), loggedInUserId);
            if (success) {
                // 通知服务器好友请求已被接受
                if (chatClient != null) {
                    chatClient.sendMessage("FRIEND_ACCEPTED:" + loggedInUser + ":" + requesterUsername);
                }
                
                // 刷新好友列表
                SwingUtilities.invokeLater(() -> {
                    loadFriends();
                    loadPendingRequests();
                });
            } else {
                JOptionPane.showMessageDialog(this, "接受好友申请失败", "错误", JOptionPane.ERROR_MESSAGE);
            }
        } else {
            JOptionPane.showMessageDialog(this, "用户不存在", "错误", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    // 打开简化聊天窗口的方法
    private void openChatOnlyWindow() {
        String selectedFriend = friendList.getSelectedValue();
        if (selectedFriend != null) {
            currentChatFriend = selectedFriend; // 记录当前聊天的好友
            // 创建简化聊天窗口
            chatOnlyFrame = new JFrame("与 " + selectedFriend + " 聊天");
            chatOnlyFrame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
            chatOnlyFrame.setLayout(new BorderLayout());
            
            // 聊天区域
            JScrollPane chatScrollPane = new JScrollPane(chatOnlyArea);
            chatScrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_ALWAYS);
            chatOnlyFrame.add(chatScrollPane, BorderLayout.CENTER);
            
            // 消息输入面板
            JPanel messagePanel = new JPanel(new BorderLayout());
            messagePanel.add(chatOnlyMessageField, BorderLayout.CENTER);
            messagePanel.add(chatOnlySendButton, BorderLayout.EAST);
            chatOnlyFrame.add(messagePanel, BorderLayout.SOUTH);
            
            // 设置窗口属性
            chatOnlyFrame.setSize(400, 500);
            chatOnlyFrame.setLocationRelativeTo(this);
            chatOnlyFrame.setVisible(true);
            
            // 显示该好友的聊天记录
            displayChatHistory(selectedFriend);
        } else {
            JOptionPane.showMessageDialog(this, "请选择一个好友", "提示", JOptionPane.INFORMATION_MESSAGE);
        }
    }
    
    // 发送简化聊天窗口中的消息
    private void sendChatOnlyMessage() {
        String message = chatOnlyMessageField.getText().trim();
        if (!message.isEmpty()) {
            String selectedFriend = friendList.getSelectedValue();
            if (selectedFriend != null) {
                // 通过WebSocket发送消息
                if (chatClient != null) {
                    // 构造消息格式: 发送者|接收者|消息内容
                    String formattedMessage = loggedInUser + "|" + selectedFriend + "|" + message;
                    chatClient.sendMessage(formattedMessage);
                    // 保存聊天记录
                    saveChatHistory(selectedFriend, "我: " + message + "\n");
                    // 更新聊天窗口显示
                    chatOnlyArea.append("我: " + message + "\n");
                    chatOnlyMessageField.setText("");
                } else {
                    JOptionPane.showMessageDialog(chatOnlyFrame, "聊天客户端未初始化", "错误", JOptionPane.ERROR_MESSAGE);
                }
            } else {
                JOptionPane.showMessageDialog(chatOnlyFrame, "请选择一个好友发送消息", "提示", JOptionPane.INFORMATION_MESSAGE);
            }
        }
    }
    
    // 保存聊天记录
    private void saveChatHistory(String friend, String message) {
        if (!chatHistories.containsKey(friend)) {
            chatHistories.put(friend, new StringBuilder());
        }
        chatHistories.get(friend).append(message);
    }
    
    // 显示聊天记录
    private void displayChatHistory(String friend) {
        if (chatHistories.containsKey(friend)) {
            chatOnlyArea.setText(chatHistories.get(friend).toString());
        } else {
            chatOnlyArea.setText(""); // 如果没有聊天记录，则清空聊天区域
        }
        // 将光标移到文本末尾
        chatOnlyArea.setCaretPosition(chatOnlyArea.getDocument().getLength());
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
                new MainFrame("测试用户", 1L).setVisible(true);
            }
        });
    }
}