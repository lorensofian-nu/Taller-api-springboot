package com.taskflow.api.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/health")
@Tag(name = "Estado", description = "Verificación de disponibilidad de la API.")
public class HealthCheckController {

    @Operation(summary = "Verificar salud", description = "Retorna el estado actual del servicio TaskFlow API.")
    @GetMapping()
    public Map<String, Object> checkHealth() {
        return Map.of(
                "status", "UP",
                "service", "TaskFlow API",
                "timestamp", LocalDateTime.now()
        );
    }
}
