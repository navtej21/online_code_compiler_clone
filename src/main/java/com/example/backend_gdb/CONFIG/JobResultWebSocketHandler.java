package com.example.backend_gdb.CONFIG;
package com.example.backendgdb.config;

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
        jobSessions.put(jobId, session);
    }

    public void sendResult(String jobId, String resultJson) {
        WebSocketSession session = jobSessions.remove(jobId);
        if (session != null && session.isOpen()) {
            try {
                session.sendMessage(new TextMessage(resultJson));
            } catch (Exception ignored) {
                // session may have closed between check and send — safe to ignore for a demo
            }
        }
    }
}