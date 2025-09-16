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

public class MainFrame extends JFrame {
    private String loggedInUser;
    private Long loggedInUserId;
    private UserService userService;
    private ChatClient chatClient;
    
    // UI组件
    private JList<String> friendList;
    private DefaultListModel<String> friendListModel;
    private JTextArea chatArea;
    private JTextField messageField;
    private JList<String> pendingRequestsList;
    private DefaultListModel<String> pendingRequestsModel;
    private JTextField addFriendField;
    
    // 保存按钮引用以避免硬编码获取组件
    private JButton sendButton;
    private JButton addFriendButton;
    private JButton acceptButton;
    private JButton rejectButton;
    private JButton logoutButton;
    
    public MainFrame(String username, Long userId) {
        this.loggedInUser = username;
        this.loggedInUserId = userId;
        this.userService = new UserService();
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
        
        // 初始化聊天区域
        chatArea = new JTextArea();
        chatArea.setEditable(false);
        chatArea.setLineWrap(true);
        chatArea.setWrapStyleWord(true);
        
        // 初始化消息输入框
        messageField = new JTextField();
        
        // 初始化好友申请列表
        pendingRequestsModel = new DefaultListModel<>();
        pendingRequestsList = new JList<>(pendingRequestsModel);
        pendingRequestsList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        
        // 初始化添加好友输入框
        addFriendField = new JTextField();
        
        // 初始化按钮
        sendButton = new JButton("发送");
        addFriendButton = new JButton("添加");
        acceptButton = new JButton("接受");
        rejectButton = new JButton("拒绝");
        logoutButton = new JButton("退出登录");
    }

    private void setupLayout() {
        setTitle("主界面 - 欢迎, " + loggedInUser);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());
        
        // 创建主面板
        JPanel mainPanel = new JPanel(new GridLayout(1, 3, 10, 10));
        
        // 左侧面板 - 好友列表和添加好友
        JPanel leftPanel = new JPanel(new BorderLayout());
        leftPanel.setBorder(new TitledBorder("好友列表"));
        
        // 好友列表滚动面板
        JScrollPane friendListScrollPane = new JScrollPane(friendList);
        leftPanel.add(friendListScrollPane, BorderLayout.CENTER);
        
        // 添加好友面板
        JPanel addFriendPanel = new JPanel(new BorderLayout());
        addFriendPanel.setBorder(new TitledBorder("添加好友"));
        addFriendPanel.add(new JLabel("用户名:"), BorderLayout.WEST);
        addFriendPanel.add(addFriendField, BorderLayout.CENTER);
        addFriendPanel.add(addFriendButton, BorderLayout.EAST);
        leftPanel.add(addFriendPanel, BorderLayout.SOUTH);
        
        // 中间面板 - 聊天区域
        JPanel centerPanel = new JPanel(new BorderLayout());
        centerPanel.setBorder(new TitledBorder("聊天"));
        
        // 聊天区域滚动面板
        JScrollPane chatScrollPane = new JScrollPane(chatArea);
        centerPanel.add(chatScrollPane, BorderLayout.CENTER);
        
        // 消息输入面板
        JPanel messagePanel = new JPanel(new BorderLayout());
        messagePanel.add(messageField, BorderLayout.CENTER);
        messagePanel.add(sendButton, BorderLayout.EAST);
        centerPanel.add(messagePanel, BorderLayout.SOUTH);
        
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
        
        // 将三个面板添加到主面板
        mainPanel.add(leftPanel);
        mainPanel.add(centerPanel);
        mainPanel.add(rightPanel);
        
        add(mainPanel, BorderLayout.CENTER);
        
        // 底部面板 - 退出按钮
        JPanel bottomPanel = new JPanel(new FlowLayout());
        bottomPanel.add(logoutButton);
        add(bottomPanel, BorderLayout.SOUTH);
        
        pack();
    }

    private void setupEventHandlers() {
        // 发送消息按钮事件
        sendButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                sendMessage();
            }
        });
        
        // 消息输入框回车事件
        messageField.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                sendMessage();
            }
        });
        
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
        
        // 退出登录按钮事件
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
        setSize(800, 600); // 设置初始大小
    }
    
    private void initializeWebSocketClient() {
        try {
            chatClient = new ChatClient();
            chatClient.setMessageHandler(new ChatClient.MessageHandler() {
                @Override
                public void onMessage(String message) {
                    // 在聊天区域显示接收到的消息
                    chatArea.append(message + "\n");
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
    
    private void sendMessage() {
        String message = messageField.getText().trim();
        if (!message.isEmpty()) {
            String selectedFriend = friendList.getSelectedValue();
            if (selectedFriend != null) {
                // 通过WebSocket发送消息
                if (chatClient != null) {
                    // 构造消息格式: 发送者|接收者|消息内容
                    String formattedMessage = loggedInUser + "|" + selectedFriend + "|" + message;
                    chatClient.sendMessage(formattedMessage);
                    chatArea.append("我: " + message + "\n");
                    messageField.setText("");
                } else {
                    JOptionPane.showMessageDialog(this, "聊天客户端未初始化", "错误", JOptionPane.ERROR_MESSAGE);
                }
            } else {
                JOptionPane.showMessageDialog(this, "请选择一个好友发送消息", "提示", JOptionPane.INFORMATION_MESSAGE);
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
                    loadPendingRequests();
                    loadFriends();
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