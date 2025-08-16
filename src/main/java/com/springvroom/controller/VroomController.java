package com.springvroom.controller;

import com.springvroom.dtos.VroomRequestDTO;
import com.springvroom.dtos.VroomResponseDTO;
import com.springvroom.service.VroomService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.nio.charset.StandardCharsets;
import java.util.Map;

@RestController
@RequestMapping("/api/vroom")
@Validated
public class VroomController {

    private final VroomService vroomService;

    public VroomController(VroomService vroomService) {
        this.vroomService = vroomService;
    }

    @PostMapping("/solve")
    public ResponseEntity<VroomResponseDTO> solve(@Valid @RequestBody VroomRequestDTO request) {
        VroomResponseDTO response = vroomService.solve(request);
        if (response.getCode() != null && response.getCode() != 0) {
            return ResponseEntity.badRequest().body(response);  // Return error details if VROOM fails
        }
        return ResponseEntity.ok(response);
    }

    @GetMapping("/health")
    public ResponseEntity<Map<String, String>> health() {
        try {
            Process process = new ProcessBuilder("vroom", "--version").start();
            int exitCode = process.waitFor();
            String version = new String(process.getInputStream().readAllBytes(), StandardCharsets.UTF_8);
            return ResponseEntity.ok(Map.of("status", "healthy", "vroomVersion", version.trim()));
        } catch (Exception e) {
            return ResponseEntity.status(500).body(Map.of("status", "unhealthy", "error", e.getMessage()));
        }
    }
}