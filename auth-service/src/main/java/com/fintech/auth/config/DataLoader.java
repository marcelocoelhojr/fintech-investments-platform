package com.fintech.auth.config;

import com.fintech.auth.model.User;
import com.fintech.auth.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class DataLoader implements CommandLineRunner {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        if (userRepository.existsByUsername("admin")) {
            log.info("Admin user already exists, skipping seed.");
            return;
        }

        log.info("Creating admin user...");

        User admin = User.builder()
                .username("admin")
                .email("admin@invest.com")
                .password(passwordEncoder.encode("123456"))
                .build();
        userRepository.save(admin);

        log.info("Admin user created (admin / 123456)");
    }
}
