package com.commerce.config;

import jakarta.websocket.*;
import jakarta.websocket.server.ServerEndpoint;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 智能客服websocket端点
 * ws://127.0.0.1:8080/ws/chat?adminId=1
 */
@ServerEndpoint("/ws/chat")
@Component
public class SmartChatWebSocketServer {

    // 存储在线会话 key:adminId value:session
    private static final Map<Long, Session> ONLINE_SESSION_MAP = new ConcurrentHashMap<>();

    private Long adminId;

    /**
     * 客户端建立连接
     */
    @OnOpen
    public void onOpen(Session session) {
        // 获取url参数 adminId
        String query = session.getQueryString();
        if(query != null && query.startsWith("adminId=")){
            adminId = Long.parseLong(query.split("=")[1]);
            ONLINE_SESSION_MAP.put(adminId, session);
        }
    }

    /**
     * 收到客户端消息
     * message：前端传过来的json消息
     */
    @OnMessage
    public void onMessage(String message, Session session) {
        System.out.println("收到客服消息：" + message);
        // 此处可以对接AI回复逻辑，也可以直接转发给对应管理员会话
        try {
            // 模拟智能客服自动回复
            String reply = "{\"type\":\"reply\",\"content\":\"您好，智能客服已收到您的消息，请稍候，管理员很快接入！\"}";
            session.getBasicRemote().sendText(reply);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    /**
     * 连接关闭
     */
    @OnClose
    public void onClose() {
        if(adminId != null){
            ONLINE_SESSION_MAP.remove(adminId);
        }
    }

    /**
     * 发生错误
     */
    @OnError
    public void onError(Session session, Throwable error) {
        error.printStackTrace();
    }

    /**
     * 服务端主动推送消息给指定管理员
     */
    public void sendMsg(Long targetAdminId, String msg) throws IOException {
        Session session = ONLINE_SESSION_MAP.get(targetAdminId);
        if(session != null && session.isOpen()){
            session.getBasicRemote().sendText(msg);
        }
    }
}