package com.example.backend_gdb.CONFIG;

import org.jspecify.annotations.Nullable;
import org.springframework.data.redis.connection.Message;
import org.springframework.data.redis.connection.MessageListener;
import org.springframework.stereotype.Component;


@Component
public class JobResultSubscriber implements MessageListener {

    private final JobResultWebSocketHandler wsHandler;

    public JobResultSubscriber(JobResultWebSocketHandler wsHandler) {
        this.wsHandler = wsHandler;
    }


    @Override
    public void onMessage(Message message, byte @Nullable [] pattern) {
        String channel = new String(message.getChannel());
        String jobId = channel.substring("job-result:".length());
        System.out.println("REDIS RECEIVED for jobId=[" + jobId + "]");
        String resultJson = new String(message.getBody());
        wsHandler.sendResult(jobId, resultJson);
    }
}
