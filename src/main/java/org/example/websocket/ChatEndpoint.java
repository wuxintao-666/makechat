package org.example.websocket;

import javax.websocket.*;
import javax.websocket.server.PathParam;
import javax.websocket.server.ServerEndpoint;
import java.io.IOException;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@ServerEndpoint("/chat/{username}")
public class ChatEndpoint {
    // 存储所有连接的会话
    private static final Map<String, Session> sessions = new ConcurrentHashMap<>();
    
    @OnOpen
    public void onOpen(Session session, @PathParam("username") String username) {
        sessions.put(username, session);
        System.out.println("用户 " + username + " 已连接");
        
        // 通知所有用户该用户上线了
        broadcastUserStatus(username, "online");
    }
    
    @OnMessage
    public void onMessage(String message, Session session) throws IOException {
        // 解析消息格式: 发送者|接收者|消息内容
        String[] parts = message.split("\\|", 3);
        if (parts.length == 3) {
            String sender = parts[0];
            String receiver = parts[1];
            String content = parts[2];
            
            // 查找接收者的会话
            Session receiverSession = sessions.get(receiver);
            if (receiverSession != null && receiverSession.isOpen()) {
                // 发送消息给指定的接收者
                receiverSession.getBasicRemote().sendText(sender + ": " + content);
            }
            
            // 同时发送消息给发送者（用于确认消息已发送）
            if (session.isOpen()) {
                session.getBasicRemote().sendText("我: " + content);
            }
        } else {
            // 如果不是特定格式，广播消息给所有连接的客户端
            for (Session s : sessions.values()) {
                if (s.isOpen()) {
                    s.getBasicRemote().sendText(message);
                }
            }
        }
    }
    
    @OnClose
    public void onClose(Session session, @PathParam("username") String username) {
        sessions.remove(username);
        System.out.println("用户 " + username + " 已断开连接");
        
        // 通知所有用户该用户下线了
        broadcastUserStatus(username, "offline");
    }
    
    @OnError
    public void onError(Session session, Throwable throwable) {
        System.err.println("WebSocket错误: " + throwable.getMessage());
        throwable.printStackTrace();
    }
    
    // 发送消息给指定用户
    private void sendMessageToUser(String username, String message) {
        Session session = sessions.get(username);
        if (session != null && session.isOpen()) {
            try {
                session.getBasicRemote().sendText(message);
            } catch (IOException e) {
                System.err.println("发送消息给用户 " + username + " 失败: " + e.getMessage());
            }
        }
    }
    
    // 广播用户状态
    private void broadcastUserStatus(String username, String status) {
        String message = "USER_STATUS:" + username + ":" + status;
        for (Session session : sessions.values()) {
            if (session.isOpen()) {
                try {
                    session.getBasicRemote().sendText(message);
                } catch (IOException e) {
                    System.err.println("广播用户状态失败: " + e.getMessage());
                }
            }
        }
    }
}