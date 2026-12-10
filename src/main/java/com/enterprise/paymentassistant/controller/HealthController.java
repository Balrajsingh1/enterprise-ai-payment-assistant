
package com.enterprise.paymentassistant.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
public class HealthController {

    @GetMapping("/api/health")
    public Map<String, String> health() {

        return Map.of(
                "application",
                "Enterprise AI Payment Assistant",
                "status",
                "UP",
                "learningDay",
                "1"
        );
    }
}
