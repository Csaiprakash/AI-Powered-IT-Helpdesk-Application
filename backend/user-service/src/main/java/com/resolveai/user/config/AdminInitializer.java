package com.resolveai.user.config;

import org.springframework.stereotype.Component;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.transaction.annotation.Transactional;

import com.resolveai.user.entity.User;
import com.resolveai.user.entity.Role;
import com.resolveai.user.repository.UserRepository;
import com.resolveai.user.repository.RoleRepository;
import com.resolveai.user.exception.RoleNotFoundException;

import java.util.Locale;
import java.util.Optional;
import java.nio.charset.StandardCharsets;

@Component
@Order(2)
public class AdminInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;

    @Value("${admin.name:}")
    private String adminName;

    @Value("${admin.email:}")
    private String adminEmail;

    @Value("${admin.password:}")
    private String adminPassword;

    public AdminInitializer(
            UserRepository userRepository,
            RoleRepository roleRepository,
            PasswordEncoder passwordEncoder) {

        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public void run(String... args) {

        // Skip if administrator configuration is absent
        if (adminName.isBlank() &&
                adminEmail.isBlank() &&
                adminPassword.isBlank()) {
            return;
        }

        // Reject incomplete configuration
        if (adminName.isBlank() ||
                adminEmail.isBlank() ||
                adminPassword.isBlank()) {

            throw new IllegalStateException(
                    "Administrator configuration is incomplete");
        }

        String email = adminEmail.trim()
                .toLowerCase(Locale.ROOT);

        Optional<User> existingUser =
                userRepository.findByEmail(email);

        // Check whether the account already exists
        if (existingUser.isPresent()) {

            User user = existingUser.get();

            if (!"ROLE_ADMIN".equals(user.getRole().getName())) {

                throw new IllegalStateException(
                        "Administrator email belongs to a non-admin user");
            }

            return;
        }

        // Validate administrator password
        if (adminPassword.length() < 12 ||
                adminPassword.getBytes(StandardCharsets.UTF_8).length > 72) {

            throw new IllegalStateException(
                    "Invalid administrator password length");
        }

        // Retrieve administrator role
        Role role = roleRepository.findByName("ROLE_ADMIN")
                .orElseThrow(() -> new RoleNotFoundException(
                        "Administrator role not found"));

        // Create administrator account
        User admin = new User();

        admin.setName(adminName.trim());
        admin.setEmail(email);
        admin.setPassword(passwordEncoder.encode(adminPassword));
        admin.setRole(role);
        admin.setActive(true);

        userRepository.save(admin);
    }
}