package com.example.backend_gdb.CONTROLLER;


import com.example.backend_gdb.REQUEST_DTO.ExecuteRequest;
import com.example.backend_gdb.SERVICE.AsyncJobService;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api")
public class AsyncExecuteController {

    private final AsyncJobService asyncJobService;

    public AsyncExecuteController(AsyncJobService asyncJobService) {
        this.asyncJobService = asyncJobService;
    }

    @PostMapping("/execute-async")
    public Map<String, String> executeAsync(@RequestBody ExecuteRequest request) {
        String jobId = UUID.randomUUID().toString();
        asyncJobService.runJobAsync(jobId, request.getLanguage(), request.getCode());
        return Map.of("jobId", jobId);
    }
}
