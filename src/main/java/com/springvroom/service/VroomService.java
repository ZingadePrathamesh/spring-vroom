package com.springvroom.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.springvroom.dtos.VroomRequestDTO;
import com.springvroom.dtos.VroomResponseDTO;
import jakarta.annotation.PreDestroy;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.Future;

@Service
@Slf4j
public class VroomService {

    private final ObjectMapper objectMapper = new ObjectMapper();
    @Value("${vroom.binary.path:/usr/local/bin/vroom}")
    private String vroomBinaryPath;
    private final ExecutorService executorService = Executors.newFixedThreadPool(4);

    public VroomResponseDTO solve(VroomRequestDTO request) {
        try {
            // Validate matrix dimensions
            if (request.getMatrix() != null && request.getDistanceMatrix() != null) {
                if (request.getMatrix().size() != request.getDistanceMatrix().size()) {
                    VroomResponseDTO errorResponse = new VroomResponseDTO();
                    errorResponse.setCode(1);
                    errorResponse.setError("Matrix and distances must have the same dimensions");
                    return errorResponse;
                }
                for (int i = 0; i < request.getMatrix().size(); i++) {
                    if (request.getMatrix().get(i).size() != request.getDistanceMatrix().get(i).size()) {
                        VroomResponseDTO errorResponse = new VroomResponseDTO();
                        errorResponse.setCode(1);
                        errorResponse.setError("Matrix and distances must have consistent row lengths");
                        return errorResponse;
                    }
                }
            }

            // Prepare input for VROOM: Remove 'distances' as VROOM doesn't support it
            Map<String, Object> inputMap = objectMapper.convertValue(request, Map.class);
            inputMap.remove("distances");
            String inputJson = objectMapper.writeValueAsString(inputMap);
            log.debug("VROOM input JSON: {}", inputJson);

            // Build process command
            List<String> command = new ArrayList<>();
            command.add(vroomBinaryPath);
            if (request.getOptions() != null) {
                if (Boolean.TRUE.equals(request.getOptions().getG()) && request.getMatrix() == null) {
                    command.add("-g");
                }
                if (request.getOptions().getThreads() != null && request.getOptions().getThreads() > 0) {
                    command.add("-t");
                    command.add(request.getOptions().getThreads().toString());
                }
                if (request.getOptions().getLogLevel() != null && !request.getOptions().getLogLevel().isEmpty()) {
                    command.add("-l");
                    command.add(request.getOptions().getLogLevel());
                }
            }
            log.debug("VROOM command: {}", command);

            Future<VroomResponseDTO> future = executorService.submit(() -> runVroomProcess(command, inputJson));
            VroomResponseDTO response = future.get(30, TimeUnit.SECONDS);

            // Post-process to add distances if provided
            if (request.getDistanceMatrix() != null) {
                calculateDistances(response, request.getDistanceMatrix());
            }

            return response;

        } catch (Exception e) {
            log.error("Error executing VROOM: {}", e.getMessage(), e);
            VroomResponseDTO errorResponse = new VroomResponseDTO();
            errorResponse.setCode(1);
            errorResponse.setError("Internal error: " + e.getMessage());
            return errorResponse;
        }
    }

    private void calculateDistances(VroomResponseDTO response, List<List<Long>> distanceMatrix) {
        long totalSummaryDistance = 0;
        for (VroomResponseDTO.Route route : response.getRoutes()) {
            long cumulativeDistance = 0;
            for (int i = 0; i < route.getSteps().size() - 1; i++) {
                VroomResponseDTO.Step currentStep = route.getSteps().get(i);
                VroomResponseDTO.Step nextStep = route.getSteps().get(i + 1);
                int fromIndex = currentStep.getLocation_index();
                int toIndex = nextStep.getLocation_index();
                long legDistance = distanceMatrix.get(fromIndex).get(toIndex);
                cumulativeDistance += legDistance;
                nextStep.setDistance(cumulativeDistance);
            }
            route.setDistance(cumulativeDistance);
            totalSummaryDistance += cumulativeDistance;
        }
        response.getSummary().setDistance(totalSummaryDistance);
    }

    private VroomResponseDTO runVroomProcess(List<String> command, String inputJson) throws IOException, InterruptedException {
        ProcessBuilder processBuilder = new ProcessBuilder(command);
        processBuilder.redirectErrorStream(false);
        log.debug("Starting VROOM process...");
        Process process = processBuilder.start();
        try {
            try (OutputStream stdin = process.getOutputStream()) {
                stdin.write(inputJson.getBytes(StandardCharsets.UTF_8));
                stdin.flush();
                log.debug("Sent JSON to VROOM stdin");
            }
            String output = new String(process.getInputStream().readAllBytes(), StandardCharsets.UTF_8);
            log.debug("VROOM stdout: {}", output);
            String errorOutput = new String(process.getErrorStream().readAllBytes(), StandardCharsets.UTF_8);
            if (!errorOutput.isEmpty()) {
                log.warn("VROOM stderr: {}", errorOutput);
            }
            int exitCode = process.waitFor();
            log.debug("VROOM exit code: {}", exitCode);
            if (exitCode != 0) {
                String userFriendlyError = errorOutput.contains("Invalid JSON") ? "Invalid input JSON format" :
                        errorOutput.contains("Matrix size") ? "Matrix size mismatch" :
                                errorOutput.contains("Unexpected location index") ? "Custom matrix required when using location_index" :
                                        "VROOM execution failed: " + errorOutput;
                log.error("VROOM process failed with exit code {}: {}", exitCode, userFriendlyError);
                throw new RuntimeException(userFriendlyError);
            }
            return objectMapper.readValue(output, VroomResponseDTO.class);
        } finally {
            if (process.isAlive()) {
                process.destroyForcibly();
                log.debug("VROOM process forcibly terminated");
            }
        }
    }

    @PreDestroy
    public void shutdown() {
        executorService.shutdown();
    }
}