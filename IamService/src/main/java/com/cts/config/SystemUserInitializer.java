package com.cts.config;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.cts.entity.User;
import com.cts.repository.UserRepository;

@Configuration
public class SystemUserInitializer {

    @Bean
    CommandLineRunner initSystemUsers(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder) {

        return args -> {
            createIfNotExists(userRepository, passwordEncoder, "system_admin", "ADMIN", "admin@gmail.com");

            if (userRepository.findByUsername("system_admin").isEmpty()) {
                User admin = new User();
                admin.setUsername("system_admin");
                admin.setName("System Admin");
                admin.setPassword(passwordEncoder.encode("admin123")); 
                admin.setRole("ADMIN");
                admin.setStatus("ACTIVE");
                admin.setEmail("admin@gmail.com"); 
                userRepository.save(admin);
                System.out.println("Admin created successfully!");
            }
        };
    }

    private void createIfNotExists(
            UserRepository repository,
            PasswordEncoder encoder,
            String username,
            String role,
            String email) {

        if (repository.findByUsername(username).isEmpty()) {
            User user = new User();
            user.setUsername(username);
            user.setName(username);
            
            user.setPassword(encoder.encode("admin123")); 
            
            user.setRole(role);
            user.setStatus("ACTIVE");
            user.setEmail(email);
            repository.save(user);
            System.out.println(role + " created successfully with password 'admin123'!");
        }
    }
}