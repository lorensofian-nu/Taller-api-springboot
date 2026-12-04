package com.taskflow.api.dto;

import com.taskflow.api.model.Rol;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

@Schema(description = "Datos para registrar un nuevo usuario")
public record RegisterRequestDTO(
        @NotBlank(message = "El nombre de usuario es obligatorio")
        @Size(min = 3, max = 50, message = "El nombre de usuario debe tener entre 3 y 50 caracteres")
        @Schema(example = "nuevo_dev")
        String username,

        @NotBlank(message = "La contraseña es obligatoria")
        @Size(min = 6, message = "La contraseña debe tener al menos 6 caracteres")
        @Schema(example = "dev12345")
        String password,

        @Schema(description = "Rol del usuario (USER, ADMIN, DEV). Por defecto USER.", example = "DEV")
        Rol rol
) {
}
