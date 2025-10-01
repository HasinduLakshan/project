package com.construction.config;

import com.construction.model.Role;
import com.construction.model.User;
import com.construction.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class DataInitializer {

    @Bean
    public CommandLineRunner initAdmin(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        return args -> {
            String adminUsername = "admin";

            // Check if admin already exists
            if (!userRepository.existsByUsername(adminUsername)) {
                User admin = new User();
                admin.setUsername(adminUsername);
                admin.setEmail("admin@construction.com");
                admin.setFullName("System Administrator");
                admin.setPassword(passwordEncoder.encode("admin123"));
                admin.setRole(Role.ADMIN);
                admin.setIsActive(true);

                User savedAdmin = userRepository.save(admin);
                System.out.println("=== ADMIN USER CREATED ===");
                System.out.println("Username: admin");
                System.out.println("Password: admin123");
                System.out.println("Encoded Password: " + savedAdmin.getPassword());
                System.out.println("Role: " + savedAdmin.getRole());
                System.out.println("=============================");
            } else {
                System.out.println("Admin user already exists");
                // Optional: Update existing admin password if needed
                User existingAdmin = userRepository.findByUsername(adminUsername).orElse(null);
                if (existingAdmin != null) {
                    String currentPassword = existingAdmin.getPassword();
                    // If password is not properly encoded, fix it
                    if (currentPassword == null ||
                            (!currentPassword.startsWith("$2a$") &&
                                    !currentPassword.startsWith("$2b$") &&
                                    !currentPassword.startsWith("$2y$"))) {

                        existingAdmin.setPassword(passwordEncoder.encode("admin123"));
                        userRepository.save(existingAdmin);
                        System.out.println("Admin password updated and properly encoded");
                    }
                }
            }
        };
    }
}