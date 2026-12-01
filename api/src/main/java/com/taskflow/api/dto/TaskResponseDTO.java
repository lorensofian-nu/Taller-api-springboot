package com.taskflow.api.dto;

import com.taskflow.api.model.Task;
import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDateTime;

@Schema(description = "Información de una tarea.")
public record TaskResponseDTO(
        @Schema(description = "Identificador único de la tarea.", example = "1")
        Long id,
        @Schema(description = "Título de la tarea.", example = "Preparar presentación")
        String title,
        @Schema(description = "Descripción de la tarea.", example = "Revisar el contenido y las diapositivas")
        String description,
        @Schema(description = "Indica si la tarea está completada.", example = "false")
        boolean completed,
        @Schema(description = "Fecha y hora de creación de la tarea.", example = "2026-12-01T10:30:00")
        LocalDateTime createdAt
) {
    public static TaskResponseDTO fromEntity(Task task) {
        return new TaskResponseDTO(
                task.getId(),
                task.getTitle(),
                task.getDescription(),
                task.isCompleted(),
                task.getCreatedAt()
        );
    }
}
