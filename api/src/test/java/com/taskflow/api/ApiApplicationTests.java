package com.taskflow.api;

import com.taskflow.api.controller.CategoryController;
import com.taskflow.api.controller.TaskController;
import com.taskflow.api.dto.CategoryRequestDTO;
import com.taskflow.api.dto.CategoryResponseDTO;
import com.taskflow.api.dto.TaskRequestDTO;
import com.taskflow.api.dto.TaskResponseDTO;
import com.taskflow.api.exception.DuplicateResourceException;
import com.taskflow.api.exception.ResourceNotFoundException;
import com.taskflow.api.security.JwtAuthenticationFilter;
import com.taskflow.api.service.CategoryService;
import com.taskflow.api.service.TaskService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.FilterType;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.RequestPostProcessor;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(
        controllers = {TaskController.class, CategoryController.class},
        excludeFilters = @ComponentScan.Filter(type = FilterType.ASSIGNABLE_TYPE, classes = JwtAuthenticationFilter.class)
)
@AutoConfigureMockMvc(addFilters = false)
class ApiApplicationTests {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private TaskService taskService;

    @MockBean
    private CategoryService categoryService;

    @Test
    void createsTaskWithCreatedStatusAndLocationHeader() throws Exception {
        given(taskService.createTask(any(TaskRequestDTO.class))).willReturn(
                new TaskResponseDTO(1L, "Diseñar DTOs REST",
                        "Implementar Java Records y ResponseEntity en TaskFlow API", false,
                        LocalDateTime.of(2026, 1, 1, 12, 0)));

        mockMvc.perform(post("/api/v1/tasks")
                        .with(localApiPort())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"title":"Diseñar DTOs REST","description":"Implementar Java Records y ResponseEntity en TaskFlow API"}
                                """))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", "http://localhost:8081/api/v1/tasks/1"))
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.title").value("Diseñar DTOs REST"));
    }

    @Test
    void listsTasksUsingOptionalFilters() throws Exception {
        given(taskService.getAllTasks(false, "REST")).willReturn(List.of(
                new TaskResponseDTO(1L, "Diseñar DTOs REST", "", false,
                        LocalDateTime.of(2026, 1, 1, 12, 0))));

        mockMvc.perform(get("/api/v1/tasks").param("completed", "false").param("search", "REST"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].title").value("Diseñar DTOs REST"));
    }

    @Test
    void returnsNotFoundForMissingTask() throws Exception {
        given(taskService.getTaskById(99L)).willReturn(Optional.empty());

        mockMvc.perform(get("/api/v1/tasks/99"))
                .andExpect(status().isNotFound());
    }

    @Test
    void updatesTaskAndReturnsNotFoundWhenMissing() throws Exception {
        given(taskService.updateTask(99L, new TaskRequestDTO("Title", "Description")))
                .willReturn(Optional.empty());

        mockMvc.perform(put("/api/v1/tasks/99")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"Title\",\"description\":\"Description\"}"))
                .andExpect(status().isNotFound());
    }

    @Test
    void marksTaskAsCompletedAndReturnsOk() throws Exception {
        given(taskService.markAsCompleted(1L)).willReturn(Optional.of(
                new TaskResponseDTO(1L, "Task", "Description", true,
                        LocalDateTime.of(2026, 1, 1, 12, 0))));

        mockMvc.perform(patch("/api/v1/tasks/1/complete"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.completed").value(true));
    }

    @Test
    void deletesTaskWithNoContentOrNotFound() throws Exception {
        given(taskService.deleteTask(1L)).willReturn(true);
        given(taskService.deleteTask(99L)).willReturn(false);

        mockMvc.perform(delete("/api/v1/tasks/1"))
                .andExpect(status().isNoContent());
        mockMvc.perform(delete("/api/v1/tasks/99"))
                .andExpect(status().isNotFound());
    }

    @Test
    void createsCategoryWithCreatedStatusAndLocationHeader() throws Exception {
        given(categoryService.createCategory(any(CategoryRequestDTO.class))).willReturn(
                new CategoryResponseDTO(2L, "Estudio", "Cursos y prácticas"));

        mockMvc.perform(post("/api/v1/categories")
                        .with(localApiPort())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Estudio\",\"description\":\"Cursos y prácticas\"}"))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", "http://localhost:8081/api/v1/categories/2"))
                .andExpect(jsonPath("$.name").value("Estudio"));
    }

    @Test
    void listsAndDeletesCategoriesWithExpectedStatuses() throws Exception {
        given(categoryService.getAllCategories()).willReturn(List.of(
                new CategoryResponseDTO(2L, "Estudio", "Cursos y prácticas")));
        given(categoryService.deleteCategory(2L)).willReturn(true);
        given(categoryService.deleteCategory(99L)).willReturn(false);

        mockMvc.perform(get("/api/v1/categories"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].name").value("Estudio"));
        mockMvc.perform(delete("/api/v1/categories/2"))
                .andExpect(status().isNoContent());
        mockMvc.perform(delete("/api/v1/categories/99"))
                .andExpect(status().isNotFound());
    }

    @Test
    void returnsConflictForDuplicateCategory() throws Exception {
        given(categoryService.createCategory(any(CategoryRequestDTO.class)))
                .willThrow(new DuplicateResourceException("Ya existe una categoría con ese nombre"));

        mockMvc.perform(post("/api/v1/categories")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Estudio\",\"description\":\"Cursos y prácticas\"}"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409))
                .andExpect(jsonPath("$.error").value("Conflicto de Recurso"))
                .andExpect(jsonPath("$.message").value("Ya existe una categoría con ese nombre"))
                .andExpect(jsonPath("$.path").value("/api/v1/categories"));
    }

    @Test
    void returnsBadRequestWhenTaskTitleIsEmpty() throws Exception {
        mockMvc.perform(post("/api/v1/tasks")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"\",\"description\":\"Descripción válida\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.error").value("Error de Validación"))
                .andExpect(jsonPath("$.path").value("/api/v1/tasks"))
                .andExpect(jsonPath("$.validationErrors.title").exists());
    }

    @Test
    void returnsBadRequestWhenCategoryNameIsBlank() throws Exception {
        mockMvc.perform(post("/api/v1/categories")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"\",\"description\":\"Descripción válida\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.error").value("Error de Validación"))
                .andExpect(jsonPath("$.path").value("/api/v1/categories"))
                .andExpect(jsonPath("$.validationErrors.name").exists());
    }

    @Test
    void returnsStructuredNotFoundWhenResourceNotFoundExceptionIsThrown() throws Exception {
        given(taskService.getTaskById(404L))
                .willThrow(new ResourceNotFoundException("Tarea no encontrada con id: 404"));

        mockMvc.perform(get("/api/v1/tasks/404"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.error").value("Recurso No Encontrado"))
                .andExpect(jsonPath("$.message").value("Tarea no encontrada con id: 404"))
                .andExpect(jsonPath("$.path").value("/api/v1/tasks/404"));
    }

    @Test
    void returnsInternalServerErrorForUnexpectedException() throws Exception {
        given(taskService.getTaskById(500L))
                .willThrow(new RuntimeException("Fallo inesperado"));

        mockMvc.perform(get("/api/v1/tasks/500"))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.status").value(500))
                .andExpect(jsonPath("$.error").value("Error Interno del Servidor"))
                .andExpect(jsonPath("$.path").value("/api/v1/tasks/500"));
    }

    private static RequestPostProcessor localApiPort() {
        return request -> {
            request.setScheme("http");
            request.setServerName("localhost");
            request.setServerPort(8081);
            return request;
        };
    }

}
