package com.taskflow.api;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.taskflow.api.config.SecurityConfig;
import com.taskflow.api.controller.AuthController;
import com.taskflow.api.controller.TaskController;
import com.taskflow.api.model.Rol;
import com.taskflow.api.model.User;
import com.taskflow.api.repository.UserRepository;
import com.taskflow.api.security.CustomUserDetailsService;
import com.taskflow.api.security.JwtAuthenticationFilter;
import com.taskflow.api.security.JwtProvider;
import com.taskflow.api.service.TaskService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.options;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = {AuthController.class, TaskController.class})
@Import({SecurityConfig.class, CustomUserDetailsService.class, JwtProvider.class, JwtAuthenticationFilter.class})
class AuthControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private JwtProvider jwtProvider;

    @MockBean
    private UserRepository userRepository;

    @MockBean
    private TaskService taskService;

    @Test
    void loginWithValidCredentialsReturns200AndJwtAndAllowsProtectedAccess() throws Exception {
        String encodedPassword = new BCryptPasswordEncoder().encode("admin123");
        given(userRepository.findByUsername("admin"))
                .willReturn(Optional.of(new User("admin", encodedPassword, Rol.ADMIN)));
        given(taskService.getAllTasks(null, null)).willReturn(List.of());

        // Consigna 3.1: Sin token debe responder 401 Unauthorized
        mockMvc.perform(get("/api/v1/tasks"))
                .andExpect(status().isUnauthorized());

        // Consigna 3.2: POST /api/v1/auth/login con admin / admin123 devuelve 200 OK y token Bearer
        MvcResult loginResult = mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"username":"admin","password":"admin123"}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.tokenType").value("Bearer"))
                .andExpect(jsonPath("$.token").isNotEmpty())
                .andReturn();

        JsonNode body = objectMapper.readTree(loginResult.getResponse().getContentAsString());
        String jwt = body.get("token").asText();

        assertThat(jwt.split("\\.")).hasSize(3);
        assertThat(jwtProvider.getRolFromToken(jwt)).isEqualTo("ADMIN");

        // Consigna 3.3: Con Authorization: Bearer <token> responde 200 OK
        mockMvc.perform(get("/api/v1/tasks")
                        .header("Authorization", "Bearer " + jwt))
                .andExpect(status().isOk());
    }

    @Test
    void loginWithInvalidCredentialsReturns401Unauthorized() throws Exception {
        String encodedPassword = new BCryptPasswordEncoder().encode("admin123");
        given(userRepository.findByUsername("admin"))
                .willReturn(Optional.of(new User("admin", encodedPassword, Rol.ADMIN)));

        mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"username":"admin","password":"wrong-password"}
                                """))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.status").value(401));
    }

    @Test
    void loginWithBlankCredentialsReturns400BadRequest() throws Exception {
        mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"username":"","password":""}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));
    }

    @Test
    void registerCreatesUserAndReturns201WithJwt() throws Exception {
        given(userRepository.existsByUsername("nuevo_dev")).willReturn(false);
        given(userRepository.save(any(User.class))).willAnswer(invocation -> invocation.getArgument(0));

        MvcResult registerResult = mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"username":"nuevo_dev","password":"dev12345","rol":"DEV"}
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.tokenType").value("Bearer"))
                .andExpect(jsonPath("$.token").isNotEmpty())
                .andReturn();

        String registerJwt = objectMapper.readTree(registerResult.getResponse().getContentAsString()).get("token").asText();
        assertThat(jwtProvider.getRolFromToken(registerJwt)).isEqualTo("DEV");
    }

    @Test
    void registerWithDuplicateUsernameReturns409Conflict() throws Exception {
        given(userRepository.existsByUsername("admin")).willReturn(true);

        mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"username":"admin","password":"admin123","rol":"ADMIN"}
                                """))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409));
    }

    @Test
    void listTasksAllowsDevAndDeniesUser() throws Exception {
        String encodedDevPass = new BCryptPasswordEncoder().encode("dev123");
        given(userRepository.findByUsername("dev"))
                .willReturn(Optional.of(new User("dev", encodedDevPass, Rol.DEV)));

        String encodedUserPass = new BCryptPasswordEncoder().encode("password123");
        given(userRepository.findByUsername("usuario"))
                .willReturn(Optional.of(new User("usuario", encodedUserPass, Rol.USER)));

        given(taskService.getAllTasks(null, null)).willReturn(List.of());

        MvcResult devLogin = mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"username":"dev","password":"dev123"}
                                """))
                .andExpect(status().isOk())
                .andReturn();
        String devJwt = objectMapper.readTree(devLogin.getResponse().getContentAsString()).get("token").asText();
        assertThat(jwtProvider.getRolFromToken(devJwt)).isEqualTo("DEV");

        mockMvc.perform(get("/api/v1/tasks")
                        .header("Authorization", "Bearer " + devJwt))
                .andExpect(status().isOk());

        MvcResult userLogin = mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"username":"usuario","password":"password123"}
                                """))
                .andExpect(status().isOk())
                .andReturn();
        String userJwt = objectMapper.readTree(userLogin.getResponse().getContentAsString()).get("token").asText();
        assertThat(jwtProvider.getRolFromToken(userJwt)).isEqualTo("USER");

        mockMvc.perform(get("/api/v1/tasks")
                        .header("Authorization", "Bearer " + userJwt))
                .andExpect(status().isForbidden());
    }

    @Test
    void corsPreflightFromAllowedOriginReturns200WithCorsHeaders() throws Exception {
        mockMvc.perform(options("/api/v1/tasks")
                        .header("Origin", "http://localhost:3000")
                        .header("Access-Control-Request-Method", "POST")
                        .header("Access-Control-Request-Headers", "Authorization, Content-Type"))
                .andExpect(status().isOk())
                .andExpect(header().string("Access-Control-Allow-Origin", "http://localhost:3000"))
                .andExpect(header().string("Access-Control-Max-Age", "3600"));
    }

    @Test
    void corsPreflightFromDisallowedOriginDoesNotReturnAllowOriginHeader() throws Exception {
        mockMvc.perform(options("/api/v1/tasks")
                        .header("Origin", "http://malicious-site.com")
                        .header("Access-Control-Request-Method", "POST")
                        .header("Access-Control-Request-Headers", "Authorization, Content-Type"))
                .andExpect(status().isForbidden())
                .andExpect(header().doesNotExist("Access-Control-Allow-Origin"));
    }
}
