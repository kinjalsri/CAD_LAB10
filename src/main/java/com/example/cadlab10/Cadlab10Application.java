package com.example.cadlab10;

import java.util.Map;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@SpringBootApplication
@RestController
public class Cadlab10Application {
    public static void main(String[] args) {
        SpringApplication.run(Cadlab10Application.class, args);
    }

    @GetMapping("/api/v1/status")
    public Map<String, String> status() {
        return Map.of("status", "UP");
    }

    @GetMapping("/healthz")
    public Map<String, String> health() {
        return Map.of("status", "UP");
    }
}