package com.taskflow.api.controller;

import com.taskflow.api.dto.ErrorResponseDTO;
import com.taskflow.api.dto.TaskRequestDTO;
import com.taskflow.api.dto.TaskResponseDTO;
import com.taskflow.api.service.TaskService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/v1/tasks")
@Tag(name = "Tareas", description = "Operaciones para consultar y administrar tareas.")
public class TaskController {

    private final TaskService taskService;

    public TaskController(TaskService taskService) {
        this.taskService = taskService;
    }

    @Operation(summary = "Listar tareas", description = "Obtiene tareas con filtros opcionales por estado y texto.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Tareas obtenidas correctamente.")
    })
    @GetMapping
    public ResponseEntity<List<TaskResponseDTO>> getAllTasks(
            @RequestParam(required = false) Boolean completed,
            @RequestParam(required = false) String search) {
        return ResponseEntity.ok(taskService.getAllTasks(completed, search));
    }

    @Operation(summary = "Consultar tarea", description = "Obtiene una tarea usando su identificador.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Tarea encontrada."),
            @ApiResponse(responseCode = "404", description = "No se encontró la tarea.")
    })
    @GetMapping("/{id}")
    public ResponseEntity<TaskResponseDTO> getTaskById(@PathVariable Long id) {
        return taskService.getTaskById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @Operation(summary = "Crear tarea", description = "Registra una tarea nueva.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Tarea creada correctamente."),
            @ApiResponse(responseCode = "400", description = "Error de validación en los datos enviados.",
                    content = @Content(schema = @Schema(implementation = ErrorResponseDTO.class)))
    })
    @PostMapping
    public ResponseEntity<TaskResponseDTO> createTask(@Valid @RequestBody TaskRequestDTO requestDTO) {
        TaskResponseDTO createdTask = taskService.createTask(requestDTO);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(createdTask.id())
                .toUri();
        return ResponseEntity.created(location).body(createdTask);
    }

    @Operation(summary = "Actualizar tarea", description = "Reemplaza los datos de una tarea existente.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Tarea actualizada correctamente."),
            @ApiResponse(responseCode = "400", description = "Error de validación en los datos enviados.",
                    content = @Content(schema = @Schema(implementation = ErrorResponseDTO.class))),
            @ApiResponse(responseCode = "404", description = "No se encontró la tarea.")
    })
    @PutMapping("/{id}")
    public ResponseEntity<TaskResponseDTO> updateTask(
            @PathVariable Long id,
            @Valid @RequestBody TaskRequestDTO requestDTO) {
        return taskService.updateTask(id, requestDTO)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @Operation(summary = "Completar tarea", description = "Marca una tarea como completada.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Tarea marcada como completada."),
            @ApiResponse(responseCode = "404", description = "No se encontró la tarea.")
    })
    @PatchMapping("/{id}/complete")
    public ResponseEntity<TaskResponseDTO> markAsCompleted(@PathVariable Long id) {
        return taskService.markAsCompleted(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @Operation(summary = "Eliminar tarea", description = "Elimina una tarea usando su identificador.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Tarea eliminada correctamente."),
            @ApiResponse(responseCode = "404", description = "No se encontró la tarea.")
    })
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteTask(@PathVariable Long id) {
        if (taskService.deleteTask(id)) {
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.notFound().build();
    }
}
