package com.example.spring_seatreservation.Other;

import com.alibaba.fastjson.JSON;
import org.springframework.stereotype.Component;

import javax.websocket.*;
import javax.websocket.server.PathParam;
import javax.websocket.server.ServerEndpoint;
import java.io.IOException;
import java.util.concurrent.ConcurrentHashMap;

/**
 * WebSocket服务器 - 用于实时推送座位状态变化
 */
@Component
@ServerEndpoint("/websocket/seat/{areaId}")
public class SeatWebSocketServer {

    /**
     * 存储每个客户端对应的SeatWebSocketServer对象
     */
    private static ConcurrentHashMap<String, SeatWebSocketServer> webSocketMap = new ConcurrentHashMap<>();

    /**
     * 与某个客户端的连接会话，需要通过它来给客户端发送数据
     */
    private Session session;

    /**
     * 区域ID
     */
    private String areaId;

    /**
     * 连接建立成功调用的方法
     */
    @OnOpen
    public void onOpen(Session session, @PathParam("areaId") String areaId) {
        this.session = session;
        this.areaId = areaId;
        webSocketMap.put(areaId + "_" + session.getId(), this);
        System.out.println("WebSocket连接已建立，区域ID: " + areaId);
    }

    /**
     * 连接关闭调用的方法
     */
    @OnClose
    public void onClose() {
        webSocketMap.remove(areaId + "_" + session.getId());
        System.out.println("WebSocket连接已关闭，区域ID: " + areaId);
    }

    /**
     * 收到客户端消息后调用的方法
     */
    @OnMessage
    public void onMessage(String message, Session session) {
        System.out.println("收到客户端消息: " + message);
    }

    /**
     * 发生错误时调用
     */
    @OnError
    public void onError(Session session, Throwable error) {
        error.printStackTrace();
    }

    /**
     * 发送消息给指定区域的所有客户端
     */
    public static void sendMessageToArea(String areaId, Object message) {
        String messageStr = JSON.toJSONString(message);
        webSocketMap.forEach((key, server) -> {
            if (key.startsWith(areaId + "_")) {
                try {
                    server.sendMessage(messageStr);
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }
        });
    }

    /**
     * 发送消息给所有客户端
     */
    public static void sendMessageToAll(Object message) {
        String messageStr = JSON.toJSONString(message);
        webSocketMap.forEach((key, server) -> {
            try {
                server.sendMessage(messageStr);
            } catch (IOException e) {
                e.printStackTrace();
            }
        });
    }

    /**
     * 实现服务器主动推送
     */
    public void sendMessage(String message) throws IOException {
        this.session.getBasicRemote().sendText(message);
    }
}

