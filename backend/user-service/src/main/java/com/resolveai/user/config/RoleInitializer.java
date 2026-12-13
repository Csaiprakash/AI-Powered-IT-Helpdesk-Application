package com.resolveai.user.config;

import org.springframework.stereotype.Component;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;

import com.resolveai.user.entity.Role;
import com.resolveai.user.repository.RoleRepository;

@Component
@Order(1)
public class RoleInitializer implements CommandLineRunner {

    private final RoleRepository roleRepository;

    public RoleInitializer(RoleRepository roleRepository) {
        this.roleRepository = roleRepository;
    }

    @Override
    public void run(String... args) {

        createRoleIfNotExists("ROLE_EMPLOYEE");
        createRoleIfNotExists("ROLE_ADMIN");
    }

    private void createRoleIfNotExists(String name) {

        if (!roleRepository.existsByName(name)) {

            Role role = new Role();
            role.setName(name);

            roleRepository.save(role);
        }
    }
}