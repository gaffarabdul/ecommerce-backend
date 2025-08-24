package com.ga.ecommercebe.controller;

import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/test")
@CrossOrigin(origins = "*", maxAge = 3600)
public class TestController {

    @GetMapping("/cors")
    public Map<String, String> testCors() {
        Map<String, String> response = new HashMap<>();
        response.put("status", "success");
        response.put("message", "CORS is working!");
        response.put("timestamp", java.time.LocalDateTime.now().toString());
        return response;
    }

    @GetMapping("/health")
    public Map<String, String> health() {
        Map<String, String> response = new HashMap<>();
        response.put("status", "UP");
        response.put("service", "E-Commerce Backend");
        response.put("timestamp", java.time.LocalDateTime.now().toString());
        return response;
    }
}
