package org.example.websocket;

import javax.websocket.*;
import java.net.URI;
import java.util.concurrent.CountDownLatch;

@ClientEndpoint
public class ChatClient {
    private Session session;
    private CountDownLatch latch;
    private MessageHandler messageHandler;

    public ChatClient() {
        this.latch = new CountDownLatch(1);
    }

    public void connect(String username) throws Exception {
        WebSocketContainer container = ContainerProvider.getWebSocketContainer();
        String uri = "ws://localhost:8081/ws/chat/" + username;
        session = container.connectToServer(this, URI.create(uri));
        latch.await();
    }

    @OnOpen
    public void onOpen(Session session) {
        System.out.println("Connected to server");
        this.session = session;
        latch.countDown();
    }

    @OnMessage
    public void onMessage(String message) {
        System.out.println("Received message: " + message);
        if (messageHandler != null) {
            messageHandler.onMessage(message);
        }
    }

    @OnClose
    public void onClose(Session session, CloseReason closeReason) {
        System.out.println("Connection closed: " + closeReason);
    }

    @OnError
    public void onError(Session session, Throwable throwable) {
        System.err.println("Error occurred: " + throwable.getMessage());
        throwable.printStackTrace();
    }

    public void sendMessage(String message) {
        if (session != null && session.isOpen()) {
            session.getAsyncRemote().sendText(message);
        }
    }

    public void setMessageHandler(MessageHandler handler) {
        this.messageHandler = handler;
    }

    public void close() throws Exception {
        if (session != null && session.isOpen()) {
            session.close();
        }
    }

    public interface MessageHandler {
        void onMessage(String message);
    }
}