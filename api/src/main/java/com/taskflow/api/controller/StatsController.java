package com.taskflow.api.controller;

import com.taskflow.api.dto.TaskStatsResponse;
import com.taskflow.api.service.TaskStatsService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/stats")
@Tag(name = "Estadísticas", description = "Resumen y métricas de las tareas registradas.")
public class StatsController {

    private final TaskStatsService taskStatsService;

    public StatsController(TaskStatsService taskStatsService){
        this.taskStatsService = taskStatsService;
    }

    @Operation(summary = "Obtener estadísticas", description = "Calcula el resumen general de tareas completadas y pendientes.")
    @GetMapping
    public TaskStatsResponse getStats() {
        return taskStatsService.calculateStats();
    }
}
