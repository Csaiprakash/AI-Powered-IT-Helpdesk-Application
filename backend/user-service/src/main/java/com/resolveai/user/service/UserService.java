package com.resolveai.user.service;

import org.springframework.stereotype.Service;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import com.resolveai.user.repository.UserRepository;
import com.resolveai.user.repository.RoleRepository;
import com.resolveai.user.mapper.UserMapper;
import com.resolveai.user.dto.RegisterRequest;
import com.resolveai.user.dto.UserResponse;
import com.resolveai.user.dto.LoginRequest;
import com.resolveai.user.dto.LoginResponse;
import com.resolveai.user.entity.User;
import com.resolveai.user.entity.Role;
import com.resolveai.user.exception.DuplicateEmailException;
import com.resolveai.user.exception.RoleNotFoundException;
import com.resolveai.user.security.JwtUtil;
import java.util.List;

import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;

import com.resolveai.user.dto.UpdateStatusRequest;

import java.util.Locale;
import java.nio.charset.StandardCharsets;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtUtil jwtUtil;

    public UserService(
            UserRepository userRepository,
            RoleRepository roleRepository,
            UserMapper userMapper,
            PasswordEncoder passwordEncoder,
            AuthenticationManager authenticationManager,
            JwtUtil jwtUtil) {

        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.userMapper = userMapper;
        this.passwordEncoder = passwordEncoder;
        this.authenticationManager = authenticationManager;
        this.jwtUtil = jwtUtil;
    }

    // User Registration
    @Transactional
    public UserResponse registerUser(RegisterRequest request) {

        String email = request.getEmail()
                .trim()
                .toLowerCase(Locale.ROOT);

        if (userRepository.existsByEmail(email)) {
            throw new DuplicateEmailException(
                    "Email is already registered");
        }

        if (request.getPassword()
                .getBytes(StandardCharsets.UTF_8).length > 72) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Password must not exceed 72 bytes");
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

    // User Login
    public LoginResponse loginUser(LoginRequest request) {

        String email = request.getEmail()
                .trim()
                .toLowerCase(Locale.ROOT);

        Authentication authentication =
                authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(
                        email,
                        request.getPassword()
                    )
                );

        UserDetails userDetails =
                (UserDetails) authentication.getPrincipal();
        User user = userRepository.findByEmail(userDetails.getUsername())
        .orElseThrow(() -> new UsernameNotFoundException("User not found"));

        String token = jwtUtil.generateToken(userDetails,user.getId());

        String role = userDetails.getAuthorities()
                .iterator()
                .next()
                .getAuthority();

        return new LoginResponse(
                token,
                "Bearer",
                userDetails.getUsername(),
                role
        );
    }

    @Transactional(readOnly = true)
    public UserResponse getCurrentUser(String email) {

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new UsernameNotFoundException(
                    "User not found"));

        return userMapper.toUserResponse(user);
        }

        @Transactional(readOnly = true)
        public List<UserResponse> getAllUsers() {

        List<User> users = userRepository.findAll();

        return users.stream()
            .map(userMapper::toUserResponse)
            .toList();
        }

        @Transactional(readOnly = true)
        public UserResponse getUserById(Long id) {

                User user = userRepository.findById(id)
                        .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "User not found"));

                return userMapper.toUserResponse(user);
        }
        @Transactional
        public UserResponse updateUserStatus(
                Long id, UpdateStatusRequest request) {

                User user = userRepository.findById(id)
                        .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "User not found"));

                if ("ROLE_ADMIN".equals(user.getRole().getName())) {

                        throw new ResponseStatusException(
                        HttpStatus.FORBIDDEN,
                        "Administrator status cannot be modified");
                }

                user.setActive(request.getActive());

                User updatedUser = userRepository.save(user);

                return userMapper.toUserResponse(updatedUser);
        }
}