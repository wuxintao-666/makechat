package org.example.websocket;

import org.glassfish.tyrus.server.Server;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

public class WebSocketServer {
    private static Server server;
    
    public static void startServer() {
        // 创建服务器属性配置
        Map<String, Object> properties = new HashMap<>();
        
        server = new Server("localhost", 8081, "/ws", properties, ChatEndpoint.class);
        
        try {
            server.start();
            System.out.println("WebSocket服务器已启动，监听端口: 8081");
        } catch (Exception e) {
            System.err.println("启动WebSocket服务器失败: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    public static void stopServer() {
        if (server != null) {
            server.stop();
            System.out.println("WebSocket服务器已停止");
        }
    }
}