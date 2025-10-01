package com.construction.config;

import com.construction.model.User;
import com.construction.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class PasswordFixer {

    @Bean
    public CommandLineRunner fixPlaintextPasswords(UserRepository userRepository, PasswordEncoder encoder){
        return args -> {
            for (User u : userRepository.findAll()) {
                String pwd = u.getPassword();
                if (pwd == null || pwd.isEmpty()) continue;
                // BCrypt hashes typically start with $2a$, $2b$, or $2y$
                if (!(pwd.startsWith("$2a$") || pwd.startsWith("$2b$") || pwd.startsWith("$2y$"))) {
                    u.setPassword(encoder.encode(pwd));
                    userRepository.save(u);
                }
            }
        };
    }
}


