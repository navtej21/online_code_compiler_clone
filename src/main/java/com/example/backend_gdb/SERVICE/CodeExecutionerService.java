package com.example.backend_gdb.SERVICE;

import com.example.backend_gdb.RESPONSE_DTO.ExecuteResponse;
import org.springframework.boot.autoconfigure.ssl.SslProperties;
import org.springframework.stereotype.Service;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

@Service
public class CodeExecutionerService {

    private static final int TIMEOUT_SECONDS = 10;

    public ExecuteResponse execute(String language, String code) {
        try {

            Path workDir = Files.createTempDirectory("exec-" + UUID.randomUUID());
            return switch (language.toLowerCase()) {
                case "python" -> runPython(workDir, code);
                case "java" -> runJava(workDir,code);
                default -> new ExecuteResponse("", "Unsupported language: " + language, -1);
            };
        } catch (IOException e) {
            return new ExecuteResponse("", "Internal error: " + e.getMessage(), -1);
        }
    }


    // since the java is not interpreter lang so we first compile it and then execute it (compiler driven)
    private ExecuteResponse runJava(Path workDir, String code) throws IOException {

        String className = extractPublicClassName(code);
        if (className == null) {
            return new ExecuteResponse("", "Could not find a public class in submitted code", -1);
        }



        // resolve the path
        Path javaFile = workDir.resolve(className + ".java");

        // write the content into the file
        Files.writeString(javaFile, code);


        ExecuteResponse compileResult = runProcess(
                new ProcessBuilder("javac", javaFile.toString()), workDir);
        if (compileResult.getExitCode() != 0) {
            return compileResult;
        }


        return runProcess(new ProcessBuilder("java", "-cp", workDir.toString(), className), workDir);
    }

    private String extractPublicClassName(String code) {
        // naive regex — good enough for Phase 1, not production-grade parsing
        var matcher = java.util.regex.Pattern.compile("public\\s+class\\s+(\\w+)").matcher(code);
        return matcher.find() ? matcher.group(1) : null;
    }





    private ExecuteResponse runPython(Path workDir, String code) throws IOException {
        Path scriptFile = workDir.resolve("script.py");
        Files.writeString(scriptFile, code);

        return runProcess(new ProcessBuilder("python", scriptFile.toString()), workDir);
    }

    private ExecuteResponse runProcess(ProcessBuilder pb, Path workDir) throws IOException {
        pb.directory(workDir.toFile());
        // pb.director(workDir.toFile());
        pb.redirectErrorStream(false);
        //seperation stderr,stdout,and the output
        Process process = pb.start();

        try {
            boolean finished = process.waitFor(TIMEOUT_SECONDS, TimeUnit.SECONDS);
            if (!finished) {
                process.destroyForcibly();
                return new ExecuteResponse("", "Execution timed out after " + TIMEOUT_SECONDS + "s", -1);
            }

            String stdout = new String(process.getInputStream().readAllBytes());
            String stderr = new String(process.getErrorStream().readAllBytes());
            return new ExecuteResponse(stdout, stderr, process.exitValue());

        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return new ExecuteResponse("", "Execution interrupted", -1);
        }
    }
}
