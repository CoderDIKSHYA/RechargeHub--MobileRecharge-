/** ================================================================
 * AUTHOR  : Dikshya Runuwal
 * CLASS   : UserService
 * DESCRIPTION:
 *   Service layer for the User Service microservice.
 *   Handles user registration with password encoding,
 *   login with JWT token generation via Spring Security,
 *   and user profile retrieval by ID.
 *   Throws meaningful RuntimeExceptions for error scenarios.
 * ================================================================ */
package com.capg.RechargeHub.service;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.capg.RechargeHub.dto.AuthResponse;
import com.capg.RechargeHub.dto.LoginRequest;
import com.capg.RechargeHub.dto.UserRegistrationRequest;
import com.capg.RechargeHub.dto.UserResponse;
import com.capg.RechargeHub.entity.User;
import com.capg.RechargeHub.repository.UserRepository;
import com.capg.RechargeHub.security.JwtUtil;

@Service
public class UserService {

    private static final Logger logger = LogManager.getLogger(UserService.class);

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private JwtUtil jwtUtil;

    @Autowired
    private AuthenticationManager authenticationManager;

    public UserResponse registerUser(UserRegistrationRequest request) {

        logger.info("Register request received for email: {}", request.getEmail());

        if (userRepository.findByEmail(request.getEmail()).isPresent()) {
            logger.error("Registration failed - Email already exists: {}", request.getEmail());
            throw new RuntimeException("Email already exists");
        }

        User user = new User();
        user.setName(request.getName());
        user.setEmail(request.getEmail());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setPhoneNumber(request.getPhoneNumber());
        user.setRole("ROLE_USER");

        user = userRepository.save(user);

        logger.info("User registered successfully with ID: {}", user.getId());

        return mapToUserResponse(user);
    }

    public AuthResponse loginUser(LoginRequest request) {

        logger.info("Login attempt for email: {}", request.getEmail());

        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        request.getEmail(),
                        request.getPassword()
                )
        );

        if (authentication.isAuthenticated()) {

            User user = userRepository.findByEmail(request.getEmail())
                    .orElseThrow(() -> {
                        logger.error("User not found during login: {}", request.getEmail());
                        return new RuntimeException("User not found");
                    });

            String token = jwtUtil.generateToken(
                    user.getEmail(),
                    user.getRole(),
                    user.getId()
            );

            logger.info("Login successful for user: {}", user.getEmail());

            return new AuthResponse(token, mapToUserResponse(user));
        }

        logger.error("Invalid login attempt for email: {}", request.getEmail());
        throw new RuntimeException("Invalid credentials");
    }

    public UserResponse getUserById(Long id) {

        logger.info("Fetching user with ID: {}", id);

        User user = userRepository.findById(id)
                .orElseThrow(() -> {
                    logger.error("User not found with ID: {}", id);
                    return new RuntimeException("User not found");
                });

        logger.info("User fetched successfully: {}", user.getEmail());

        return mapToUserResponse(user);
    }

    private UserResponse mapToUserResponse(User user) {
        return new UserResponse(
                user.getId(),
                user.getName(),
                user.getEmail(),
                user.getRole(),
                user.getPhoneNumber(),
                user.getCreatedAt()
        );
    }
}