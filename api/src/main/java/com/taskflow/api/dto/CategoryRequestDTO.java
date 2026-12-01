package com.taskflow.api.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

@Schema(description = "Datos necesarios para crear una categoría.")
public record CategoryRequestDTO(
        @NotBlank(message = "El nombre de la categoría no puede estar vacío")
        @Schema(description = "Nombre de la categoría.", example = "Trabajo")
        String name,

        @Size(max = 255, message = "La descripción no puede superar los 255 caracteres")
        @Schema(description = "Descripción de la categoría.", example = "Tareas del trabajo")
        String description
) {
}
