package com.example.backend_gdb.CONFIG;

import org.springframework.stereotype.Component;
import org.springframework.web.socket.*;
import org.springframework.web.socket.handler.TextWebSocketHandler;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class JobResultWebSocketHandler extends TextWebSocketHandler {

    private final Map<String, WebSocketSession> jobSessions = new ConcurrentHashMap<>();

    @Override
    protected void handleTextMessage(WebSocketSession session, TextMessage message) {
        String jobId = message.getPayload();
        System.out.println("WS REGISTERED jobId=[" + jobId + "]");
        jobSessions.put(jobId, session);
    }

    public void sendResult(String jobId, String resultJson) {

        System.out.println("SEND RESULT looking for jobId=[" + jobId + "]");
        WebSocketSession session = jobSessions.remove(jobId);
        System.out.println("SESSION FOUND? " + (session != null));
        if (session != null && session.isOpen()) {
            try {
                session.sendMessage(new TextMessage(resultJson));
                System.out.println("MESSAGE SENT to jobId=[" + jobId + "]");
            } catch (Exception e) {
                System.out.println("FAILED TO SEND: " + e.getMessage());
            }
        }
    }
}