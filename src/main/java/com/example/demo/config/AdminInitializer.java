package com.example.demo.config;

import com.example.demo.model.Role;
import com.example.demo.model.User;
import com.example.demo.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.HashSet;
import java.util.Optional;
import java.util.Set;

@Component
public class AdminInitializer implements CommandLineRunner {

    private static final Logger logger = LoggerFactory.getLogger(AdminInitializer.class);

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Value("${admin.password}")
    private String adminPassword;

    @Override
    public void run(String... args) throws Exception {
        // Create Admin User
        if (userRepository.findByEmail("workshibashisdemo@gmail.com").isEmpty()) {
            User admin = new User();
            admin.setName("Admin");
            admin.setEmail("workshibashisdemo@gmail.com");
            admin.setPassword(passwordEncoder.encode(adminPassword));
            admin.setRoles(Set.of(Role.ADMIN));
            admin.setEnabled(true);
            userRepository.save(admin);
            logger.info("Admin user created: {}", admin.getEmail());
        }

        // Create Platform User
        if (userRepository.findByEmail("platform@skillswap.com").isEmpty()) {
            User platform = new User();
            platform.setName("Platform");
            platform.setEmail("platform@skillswap.com");
            platform.setPassword(passwordEncoder.encode("platform")); // Set a default password
            platform.setRoles(Set.of(Role.PLATFORM));
            platform.setEnabled(true);
            userRepository.save(platform);
            logger.info("Platform user created: {}", platform.getEmail());
        }

        // Create Escrow User
        if (userRepository.findByEmail("escrow@skillswap.com").isEmpty()) {
            User escrow = new User();
            escrow.setName("Escrow");
            escrow.setEmail("escrow@skillswap.com");
            escrow.setPassword(passwordEncoder.encode("escrow")); // Set a default password
            escrow.setRoles(Set.of(Role.ESCROW));
            escrow.setEnabled(true);
            userRepository.save(escrow);
            logger.info("Escrow user created: {}", escrow.getEmail());
        }
    }
}
