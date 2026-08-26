package com.example.backend_gdb.CONTROLLER;

import com.example.backend_gdb.REQUEST_DTO.ExecuteRequest;
import com.example.backend_gdb.RESPONSE_DTO.ExecuteResponse;
import com.example.backend_gdb.SERVICE.CodeExecutionerService;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class CodeExecutionController {


    private final CodeExecutionerService codeExecutionerService;

    public CodeExecutionController(CodeExecutionerService codeExecutionerService) {
        this.codeExecutionerService = codeExecutionerService;
    }

    @PostMapping("/execute")
    public ExecuteResponse execute(@RequestBody ExecuteRequest request) {
        return codeExecutionerService.execute(request.getLanguage(), request.getCode());
    }
}
