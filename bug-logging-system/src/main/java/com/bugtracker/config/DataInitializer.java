package com.bugtracker.config;

import com.bugtracker.model.User;
import com.bugtracker.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class DataInitializer {

    @Bean
    public CommandLineRunner initData(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        return args -> {
            if (userRepository.count() == 0) {
                userRepository.save(new User("admin", passwordEncoder.encode("admin123"),
                        "ADMIN", "Admin User"));
                userRepository.save(new User("tester", passwordEncoder.encode("tester123"),
                        "TESTER", "Test User"));
                userRepository.save(new User("developer", passwordEncoder.encode("dev123"),
                        "DEVELOPER", "Developer User"));
            }
        };
    }
}
