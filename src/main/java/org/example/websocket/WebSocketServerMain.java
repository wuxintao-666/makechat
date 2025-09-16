package org.example.websocket;

public class WebSocketServerMain {
    public static void main(String[] args) {
        try {
            WebSocketServer.startServer();
            System.out.println("WebSocket服务器已启动，端口: 8081");
            
            // 保持服务器运行
            while (true) {
                Thread.sleep(1000);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}