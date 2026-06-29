package org.example.ai.config;

import lombok.RequiredArgsConstructor;
import org.example.ai.dto.request.RegisterRequest;
import org.example.ai.entity.User;
import org.example.ai.repository.UserRepository;
import org.example.ai.service.UserService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
@RequiredArgsConstructor
public class DataInitializer {

    private final UserRepository userRepository;
    private final UserService userService;
    private final PasswordEncoder passwordEncoder;

    @Bean
    public CommandLineRunner initData() {
        return args -> {
            createTestUserIfNotExists("testuser", "test@example.com", "123456", "MALE", 28);
            createTestUserIfNotExists("testgirl", "girl@example.com", "123456", "FEMALE", 26);
            createTestUserIfNotExists("testboy", "boy@example.com", "123456", "MALE", 30);
            createTestUserIfNotExists("testwoman", "woman@example.com", "123456", "FEMALE", 24);
        };
    }

    private void createTestUserIfNotExists(String username, String email, String password, String gender, int age) {
        if (!userRepository.existsByUsername(username)) {
            RegisterRequest request = new RegisterRequest();
            request.setUsername(username);
            request.setEmail(email);
            request.setPassword(password);
            request.setGender(gender);
            request.setAge(age);
            userService.register(request);
            System.out.println("Created test user: " + username);
        }
    }
}