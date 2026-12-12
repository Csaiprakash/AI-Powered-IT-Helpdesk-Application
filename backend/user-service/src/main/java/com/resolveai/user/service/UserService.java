package com.resolveai.user.service;

import org.springframework.stereotype.Service;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;

import com.resolveai.user.repository.UserRepository;
import com.resolveai.user.repository.RoleRepository;
import com.resolveai.user.mapper.UserMapper;
import com.resolveai.user.dto.RegisterRequest;
import com.resolveai.user.dto.UserResponse;
import com.resolveai.user.entity.User;
import com.resolveai.user.entity.Role;
import com.resolveai.user.exception.DuplicateEmailException;
import com.resolveai.user.exception.RoleNotFoundException;

import java.util.Locale;
import java.nio.charset.StandardCharsets;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;

    public UserService(
            UserRepository userRepository,
            RoleRepository roleRepository,
            UserMapper userMapper,
            PasswordEncoder passwordEncoder) {

        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.userMapper = userMapper;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public UserResponse registerUser(RegisterRequest request) {

        String email = request.getEmail()
                .trim()
                .toLowerCase(Locale.ROOT);
        if (userRepository.existsByEmail(email)) {
            throw new DuplicateEmailException(
                    "Email is already registered");
        }

        Role role = roleRepository.findByName("ROLE_EMPLOYEE")
                .orElseThrow(() -> new RoleNotFoundException(
                        "Default employee role not found"));

        User user = new User();

        user.setName(request.getName());
        user.setEmail(email);
        user.setPassword(
                passwordEncoder.encode(request.getPassword()));
        user.setRole(role);
        user.setActive(true);

        User savedUser = userRepository.save(user);
        return userMapper.toUserResponse(savedUser);
    }
}