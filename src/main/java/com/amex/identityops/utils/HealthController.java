package com.amex.identityops.utils;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;


/**
 - Health check endpoints for Kubernetes probes
 */
@RestController
@RequestMapping("/health")
@Tag(name= "Healthcheck API", description = "APIs for health checks")
public class HealthController {

    /**
     - Liveness probe endpoint
     - Returns 200 OK if the application is running
     */
    @GetMapping
    @Operation(
            summary = "Liveness probe",
            description = "Returns 200 OK if the application is running."
    )
    public ResponseEntity<Map<String, String>> health() {
        Map<String, String> response = new HashMap<>();
        response.put("status","UP");
        return ResponseEntity.ok(response);
    }

    /**
     - Readiness probe endpoint
     - Returns 200 OK if the application is ready to serve traffic
     - You can add checks for database, external services, etc.
     */
    @GetMapping("/ready")
    @Operation(
            summary = "Readiness probe",
            description = "Returns 200 OK if the application is ready to serve traffic. Performs checks for database, external services, etc."
    )
    public ResponseEntity<Map<String, String>> ready() {
        Map<String, String> response = new HashMap<>();

        // Add your readiness checks here
        // For example: check database connection, external APIs, etc.
        boolean isReady = checkReadiness();

        if (isReady) {
            response.put("status", "READY");
            return ResponseEntity.ok(response);
        } else {
            response.put("status", "NOT_READY");
            return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE).body(response);
        }
    }

    /**
     - Add your custom readiness checks here
     - Returns true if all dependencies are available
     */
    private boolean checkReadiness() {
        // Example checks:
        // - Database connection
        // - Required services availability
        // - Required configuration loaded

        // For now, just return true
        // Add your actual checks as needed
        return true;
    }
}