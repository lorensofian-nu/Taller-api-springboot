package com.taskflow.api.config;

import com.taskflow.api.model.Rol;
import com.taskflow.api.model.User;
import com.taskflow.api.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

/**
 * Inicializa usuarios de prueba en la base de datos con contraseñas cifradas con BCrypt.
 */
@Configuration
public class DataInitializer {

    @Bean
    public CommandLineRunner initUsers(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        return args -> {
            if (!userRepository.existsByUsername("admin")) {
                userRepository.save(new User("admin", passwordEncoder.encode("admin123"), Rol.ADMIN));
            }
            if (!userRepository.existsByUsername("usuario")) {
                userRepository.save(new User("usuario", passwordEncoder.encode("password123"), Rol.USER));
            }
            if (!userRepository.existsByUsername("dev")) {
                userRepository.save(new User("dev", passwordEncoder.encode("dev123"), Rol.DEV));
            }
        };
    }
}
