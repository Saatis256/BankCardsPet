package com.example.bankcards.config;

import com.example.bankcards.entity.Role;
import com.example.bankcards.entity.User;
import com.example.bankcards.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Set;

@Configuration
@RequiredArgsConstructor
@Slf4j
public class DataInitializer {
    
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    
    @Bean
    @Profile("!test")
    public CommandLineRunner initData() {
        return args -> {
            // Создаем admin пользователя, если его нет
            if (!userRepository.existsByUsername("admin")) {
                User admin = User.builder()
                        .username("admin")
                        .email("admin@bankcards.com")
                        .password(passwordEncoder.encode("admin123"))
                        .firstName("Admin")
                        .lastName("User")
                        .roles(Set.of(Role.ADMIN, Role.USER))
                        .enabled(true)
                        .build();
                
                userRepository.save(admin);
                log.info("Admin user created: username=admin, password=admin123");
            }
            
            // Создаем тестового пользователя, если его нет
            if (!userRepository.existsByUsername("user")) {
                User user = User.builder()
                        .username("user")
                        .email("user@bankcards.com")
                        .password(passwordEncoder.encode("user123"))
                        .firstName("John")
                        .lastName("Doe")
                        .roles(Set.of(Role.USER))
                        .enabled(true)
                        .build();
                
                userRepository.save(user);
                log.info("Test user created: username=user, password=user123");
            }
        };
    }
}
