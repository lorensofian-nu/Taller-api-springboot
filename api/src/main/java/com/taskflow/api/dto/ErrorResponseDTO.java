package com.taskflow.api.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import io.swagger.v3.oas.annotations.media.Schema;
import java.time.LocalDateTime;
import java.util.Map;

/**
 * Contrato estándar para respuestas de error de la API.
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
@Schema(description = "Estructura estándar de respuesta ante errores de la API")
public record ErrorResponseDTO(
    @Schema(description = "Código de estado HTTP", example = "400")
    int status,

    @Schema(description = "Título corto del tipo de error", example = "Error de Validación")
    String error,

    @Schema(description = "Mensaje descriptivo del error", example = "Uno o más campos enviados en la solicitud contienen valores inválidos.")
    String message,

    @Schema(description = "Ruta del endpoint que generó el error", example = "/api/v1/tasks")
    String path,

    @Schema(description = "Marca de tiempo en que ocurrió el error")
    LocalDateTime timestamp,

    @Schema(description = "Detalle de errores de validación por campo (solo cuando aplica)")
    Map<String, String> validationErrors
) {
    public ErrorResponseDTO(int status, String error, String message, String path) {
        this(status, error, message, path, LocalDateTime.now(), null);
    }
}
