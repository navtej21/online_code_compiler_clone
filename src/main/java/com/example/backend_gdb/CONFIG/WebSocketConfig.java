package com.example.backend_gdb.CONFIG;

import org.springframework.context.annotation.Configuration;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.config.annotation.EnableWebSocket;
import org.springframework.web.socket.config.annotation.WebSocketConfigurer;
import org.springframework.web.socket.config.annotation.WebSocketHandlerRegistry;


@Configuration
@EnableWebSocket
public class WebSocketConfig implements WebSocketConfigurer {


    private final JobResultWebSocketHandler webSocketHandler;

    public WebSocketConfig(JobResultWebSocketHandler webSocketHandler){
        this.webSocketHandler=webSocketHandler;
    }


    @Override
    public void registerWebSocketHandlers(WebSocketHandlerRegistry registry) {
        registry.addHandler(webSocketHandler,"/ws/job-result").setAllowedOrigins("*");
    }
}
