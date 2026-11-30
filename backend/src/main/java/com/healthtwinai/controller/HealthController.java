package com.healthtwinai.controller;

import com.healthtwinai.client.MlServiceClient;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.Instant;
import java.util.HashMap;
import java.util.Map;

@RestController
public class HealthController {

    private final MlServiceClient mlServiceClient;

    public HealthController(MlServiceClient mlServiceClient) {
        this.mlServiceClient = mlServiceClient;
    }

    @GetMapping("/health")
    public ResponseEntity<Map<String, Object>> health() {
        Map<String, Object> status = new HashMap<>();
        status.put("status", "UP");
        status.put("service", "HealthTwin-AI-Backend");
        status.put("timestamp", Instant.now().toString());
        try {
            Map<String, Object> mlHealth = mlServiceClient.checkHealth();
            status.put("mlService", mlHealth.getOrDefault("status", "UP"));
        } catch (Exception e) {
            status.put("mlService", "DOWN");
        }
        return ResponseEntity.ok(status);
    }
}
