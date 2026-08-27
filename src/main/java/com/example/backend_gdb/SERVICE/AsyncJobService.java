package com.example.backend_gdb.SERVICE;


import com.example.backend_gdb.RESPONSE_DTO.ExecuteResponse;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import tools.jackson.databind.ObjectMapper;

@Service
public class AsyncJobService {

    private final CodeExecutionerService executionService;
    private final StringRedisTemplate redisTemplate;
    private final ObjectMapper objectMapper = new ObjectMapper();

    public AsyncJobService(CodeExecutionerService executionService, StringRedisTemplate redisTemplate) {
        this.executionService = executionService;
        this.redisTemplate = redisTemplate;
    }

    @Async("codeExecutionExecutor")
    public void runJobAsync(String jobId, String language, String code) {
        ExecuteResponse result = executionService.execute(language, code); // Phase 2 code, unchanged
        try {
            String resultJson = objectMapper.writeValueAsString(result);
            redisTemplate.convertAndSend("job-result:" + jobId, resultJson);
        } catch (Exception e) {
            redisTemplate.convertAndSend("job-result:" + jobId,
                    "{\"stdout\":\"\",\"stderr\":\"Internal error publishing result\",\"exitCode\":-1}");
        }
    }
}