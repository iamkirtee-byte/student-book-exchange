package com.bookexchange.config;

import com.bookexchange.entity.Admin;
import com.bookexchange.repository.UserRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class AdminBootstrap {
    @Bean
    CommandLineRunner createInitialAdmin(UserRepository users, PasswordEncoder encoder,
                                         @Value("${ADMIN_EMAIL:}") String email,
                                         @Value("${ADMIN_PASSWORD:}") String password,
                                         @Value("${ADMIN_NAME:Platform Admin}") String name) {
        return args -> {
            // No public admin registration: create the initial admin only from explicit environment settings.
            if (email.isBlank() || password.isBlank() || users.existsByEmailIgnoreCase(email)) return;
            users.save(new Admin(name, email, encoder.encode(password)));
        };
    }
}
